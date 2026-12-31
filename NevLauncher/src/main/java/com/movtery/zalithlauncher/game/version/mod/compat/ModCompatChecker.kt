/*
 * Nev Launcher — pemeriksaan mod sebelum game dijalankan.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.movtery.zalithlauncher.game.version.mod.compat

import android.content.Context
import android.content.pm.PackageManager
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.moandjiezana.toml.Toml
import com.movtery.zalithlauncher.game.addons.modloader.ModLoader
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionFolders
import com.movtery.zalithlauncher.game.version.installed.utils.isBiggerOrEqualVer
import com.movtery.zalithlauncher.utils.isAdrenoGPU
import com.movtery.zalithlauncher.utils.logging.Logger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.InputStream
import java.util.zip.ZipInputStream

private const val TAG = "ModCompat"

/** Vulkan 1.2.0, syarat mod VulkanMod */
private const val VULKAN_1_2 = 0x402000

enum class ModProblemType {
    /** GPU/driver HP tidak mendukung */
    GPU,
    /** Dependensi belum terpasang */
    MISSING,
    /** Dependensi terpasang tetapi versinya tidak cocok */
    DEPENDENCY_VERSION,
    /** Tidak cocok dengan versi Minecraft */
    MINECRAFT_VERSION,
    /** Tidak cocok dengan versi mod loader */
    LOADER_VERSION,
    /** Dibuat untuk mod loader lain */
    WRONG_LOADER
}

data class ModProblem(
    val file: File,
    val modName: String,
    val type: ModProblemType,
    /** Nama dependensi atau loader terkait */
    val target: String = "",
    /** Syarat versi yang diminta mod */
    val required: String = ""
)

private enum class Family { FABRIC, QUILT, FORGE, NEOFORGE }

private class Dependency(val id: String, val predicates: List<String>, val mavenRange: String?) {
    val requirement: String get() = mavenRange ?: predicates.joinToString(" / ")
}

/** Isi satu berkas jar, termasuk mod yang dibundel di dalamnya */
private class JarInfo(val file: File) {
    var name: String = file.name
    var id: String = ""
    val families = mutableSetOf<Family>()
    /** id -> versi (null bila tidak diketahui) */
    val provides = mutableListOf<Pair<String, String?>>()
    /** dependensi wajib menurut tiap jenis metadata */
    val depends = mutableMapOf<Family, List<Dependency>>()
}

object ModCompatChecker {

    suspend fun check(context: Context, version: Version): List<ModProblem> = withContext(Dispatchers.IO) {
        runCatching {
            val info = version.getVersionInfo() ?: return@runCatching emptyList<ModProblem>()
            val loader = info.loaderInfos.firstOrNull {
                it.loader == ModLoader.FABRIC || it.loader == ModLoader.QUILT ||
                        it.loader == ModLoader.FORGE || it.loader == ModLoader.NEOFORGE
            } ?: return@runCatching emptyList()

            val jars = VersionFolders.MOD.getDir(version.getGameDir()).listFiles()
                ?.filter { it.isFile && it.name.endsWith(".jar", ignoreCase = true) }
                ?.map(::readJar)
                ?: return@runCatching emptyList()

            analyze(
                context = context,
                jars = jars,
                loader = loader.loader,
                loaderVersion = loader.version,
                mcVersion = info.minecraftVersion
            )
        }.onFailure {
            Logger.warning(TAG, "Failed to check mod compatibility", it)
        }.getOrDefault(emptyList())
    }

    /**
     * Mematikan mod bermasalah, lalu memeriksa ulang: mod yang bergantung pada mod yang baru
     * dimatikan ikut dimatikan.
     */
    suspend fun disableProblemMods(context: Context, version: Version) = withContext(Dispatchers.IO) {
        repeat(10) {
            val files = check(context, version).map { it.file }.distinct()
            if (files.isEmpty()) return@withContext
            val renamed = files.count { it.renameTo(File("${it.absolutePath}.disabled")) }
            if (renamed == 0) return@withContext
        }
    }

    private fun analyze(
        context: Context,
        jars: List<JarInfo>,
        loader: ModLoader,
        loaderVersion: String,
        mcVersion: String
    ): List<ModProblem> {
        val family = when (loader) {
            ModLoader.QUILT -> Family.QUILT
            ModLoader.FORGE -> Family.FORGE
            ModLoader.NEOFORGE -> Family.NEOFORGE
            else -> Family.FABRIC
        }
        //Sinytra Connector memungkinkan mod Fabric berjalan di Forge/NeoForge
        val hasConnector = jars.any { it.id == "connector" || it.id == "connectormod" }
        val release = ModVersionRules.isReleaseVersion(mcVersion)

        fun metadataOf(jar: JarInfo): Family? = when (family) {
            Family.FABRIC -> Family.FABRIC.takeIf { it in jar.families }
            Family.QUILT -> listOf(Family.QUILT, Family.FABRIC).firstOrNull { it in jar.families }
            Family.FORGE -> Family.FORGE.takeIf { it in jar.families }
            Family.NEOFORGE -> Family.NEOFORGE.takeIf { it in jar.families }
            //NeoForge 1.20.1 - 1.20.4 masih memakai mods.toml
                ?: Family.FORGE.takeIf { it in jar.families && release && !mcVersion.isBiggerOrEqualVer("1.20.5") }
        }

        val available = mutableMapOf<String, MutableList<String?>>()
        jars.filter { metadataOf(it) != null || hasConnector }
            .flatMap { it.provides }
            .forEach { (id, v) -> available.getOrPut(id) { mutableListOf() }.add(v) }

        val problems = mutableListOf<ModProblem>()
        jars.forEach { jar ->
            val metadata = metadataOf(jar)
            if (metadata == null) {
                if (jar.families.isNotEmpty() && !hasConnector) {
                    val made = jar.families.joinToString("/") { it.name.lowercase().replaceFirstChar(Char::uppercase) }
                    problems.add(ModProblem(jar.file, jar.name, ModProblemType.WRONG_LOADER, made, loader.displayName))
                }
                return@forEach
            }

            if (jar.id == "vulkanmod" && !supportsVulkanMod(context)) {
                problems.add(ModProblem(jar.file, jar.name, ModProblemType.GPU, "Vulkan 1.2"))
            }

            jar.depends[metadata].orEmpty().forEach dependencies@{ dependency ->
                fun matches(actual: String?) =
                    if (dependency.mavenRange != null) ModVersionRules.matchesMaven(actual, dependency.mavenRange)
                    else ModVersionRules.matchesFabric(actual, dependency.predicates)

                fun add(type: ModProblemType, target: String) {
                    problems.add(ModProblem(jar.file, jar.name, type, target, dependency.requirement))
                }

                when (dependency.id) {
                    "minecraft" -> if (release && !matches(mcVersion)) add(ModProblemType.MINECRAFT_VERSION, "Minecraft")
                    "fabricloader", "fabric-loader" ->
                        if (family == Family.FABRIC && !matches(loaderVersion)) add(ModProblemType.LOADER_VERSION, "Fabric Loader")
                    "forge" -> when {
                        family != Family.FORGE -> Unit
                        !matches(loaderVersion.substringAfterLast("$mcVersion-")) -> add(ModProblemType.LOADER_VERSION, "Forge")
                    }
                    "neoforge" -> if (family == Family.NEOFORGE && !matches(loaderVersion)) {
                        add(ModProblemType.LOADER_VERSION, "NeoForge")
                    }
                    "java", "mixinextras", "quilt_loader" -> Unit
                    else -> {
                        val versions = available[dependency.id]
                        if (versions == null) add(ModProblemType.MISSING, dependency.id)
                        else if (versions.none(::matches)) add(ModProblemType.DEPENDENCY_VERSION, dependency.id)
                    }
                }
            }
        }
        return problems.sortedBy { it.modName.lowercase() }
    }

    private fun supportsVulkanMod(context: Context): Boolean {
        //GPU Adreno bisa memakai driver Turnip yang lebih baru dari driver sistem
        if (isAdrenoGPU()) return true
        return context.packageManager.hasSystemFeature(PackageManager.FEATURE_VULKAN_HARDWARE_VERSION, VULKAN_1_2)
    }

    private fun readJar(file: File): JarInfo {
        val jar = JarInfo(file)
        runCatching {
            file.inputStream().buffered().use { read(it, jar, depth = 0) }
        }.onFailure {
            Logger.warning(TAG, "Failed to read mod: ${file.name}", it)
        }
        return jar
    }

    private fun read(input: InputStream, jar: JarInfo, depth: Int) {
        val zip = ZipInputStream(input)
        while (true) {
            val entry = zip.nextEntry ?: break
            val name = entry.name
            val text by lazy { zip.readBytes().decodeToString() }
            runCatching {
                when {
                    name == "fabric.mod.json" -> readFabric(parseJson(text), jar, depth)
                    name == "quilt.mod.json" -> readQuilt(parseJson(text), jar, depth)
                    name == "META-INF/mods.toml" -> readForge(text, Family.FORGE, jar, depth)
                    name == "META-INF/neoforge.mods.toml" -> readForge(text, Family.NEOFORGE, jar, depth)
                    depth < 3 && name.endsWith(".jar") &&
                            (name.startsWith("META-INF/jars/") || name.startsWith("META-INF/jarjar/")) ->
                        read(zip.readBytes().inputStream(), jar, depth + 1)
                }
            }.onFailure {
                Logger.warning(TAG, "Failed to read $name of ${jar.file.name}", it)
            }
        }
    }

    private fun parseJson(text: String): JsonObject = JsonParser.parseString(text).asJsonObject

    private fun JsonElement?.string(): String? =
        this?.takeIf { it.isJsonPrimitive }?.asString

    private fun JsonElement?.strings(): List<String> = when {
        this == null -> emptyList()
        isJsonArray -> asJsonArray.mapNotNull { it.string() }
        else -> listOfNotNull(string())
    }

    private fun readFabric(json: JsonObject, jar: JarInfo, depth: Int) {
        val id = json.get("id").string() ?: return
        val version = json.get("version").string()
        jar.families.add(Family.FABRIC)
        jar.provides.add(id to version)
        json.get("provides").strings().forEach { jar.provides.add(it to version) }

        //hanya dependensi mod utama yang dicek, mod bundelan diurus oleh loader
        if (depth > 0) return
        jar.id = id
        json.get("name").string()?.let { jar.name = it }
        if (json.get("environment").string() == "server") return
        jar.depends[Family.FABRIC] = json.getAsJsonObject("depends")?.entrySet()
            ?.map { (key, value) -> Dependency(key, value.strings(), null) }
            ?: emptyList()
    }

    private fun readQuilt(json: JsonObject, jar: JarInfo, depth: Int) {
        val loader = json.getAsJsonObject("quilt_loader") ?: return
        val id = loader.get("id").string() ?: return
        val version = loader.get("version").string()
        jar.families.add(Family.QUILT)
        jar.provides.add(id to version)
        loader.get("provides")?.takeIf { it.isJsonArray }?.asJsonArray?.forEach { element ->
            val provided = if (element.isJsonObject) element.asJsonObject.get("id").string() else element.string()
            if (provided != null) jar.provides.add(provided.substringAfter(':') to version)
        }
        if (depth > 0) return
        jar.id = id
        loader.getAsJsonObject("metadata")?.get("name").string()?.let { jar.name = it }
        jar.depends[Family.QUILT] = loader.get("depends")?.takeIf { it.isJsonArray }?.asJsonArray?.mapNotNull { element ->
            if (!element.isJsonObject) return@mapNotNull element.string()?.let { Dependency(it.substringAfter(':'), emptyList(), null) }
            val dependency = element.asJsonObject
            if (dependency.get("optional")?.asBoolean == true) return@mapNotNull null
            val dependencyId = dependency.get("id").string() ?: return@mapNotNull null
            Dependency(dependencyId.substringAfter(':'), dependency.get("versions").strings(), null)
        } ?: emptyList()
    }

    private fun readForge(text: String, family: Family, jar: JarInfo, depth: Int) {
        val toml = Toml().read(text).toMap()
        val mods = (toml["mods"] as? List<*>)?.filterIsInstance<Map<*, *>>().orEmpty()
        jar.families.add(family)
        mods.forEach { mod ->
            val id = mod["modId"] as? String ?: return@forEach
            //"${file.jarVersion}" tidak diketahui dari sini
            jar.provides.add(id to (mod["version"] as? String)?.takeUnless { it.startsWith("$") })
        }
        if (depth > 0) return
        mods.firstOrNull()?.let { mod ->
            (mod["modId"] as? String)?.let { jar.id = it }
            (mod["displayName"] as? String)?.let { jar.name = it }
        }
        jar.depends[family] = (toml["dependencies"] as? Map<*, *>)?.values
            ?.flatMap { (it as? List<*>).orEmpty() }
            ?.filterIsInstance<Map<*, *>>()
            ?.mapNotNull { dependency ->
                val id = dependency["modId"] as? String ?: return@mapNotNull null
                val type = dependency["type"] as? String
                val mandatory = dependency["mandatory"] as? Boolean
                val required = type?.equals("required", ignoreCase = true) ?: (mandatory ?: true)
                if (!required || (dependency["side"] as? String).equals("SERVER", ignoreCase = true)) {
                    return@mapNotNull null
                }
                Dependency(id, emptyList(), dependency["versionRange"] as? String ?: "")
            }
            ?: emptyList()
    }
}
