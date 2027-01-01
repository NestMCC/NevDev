package com.movtery.zalithlauncher.game.download.modpack.create

import com.movtery.zalithlauncher.BuildKeys
import com.movtery.zalithlauncher.game.addons.modloader.ModLoader
import com.movtery.zalithlauncher.game.download.addon.platform.Platform
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformVersion
import com.movtery.zalithlauncher.game.download.addon.platform.modrinth.models.ModrinthVersion
import com.movtery.zalithlauncher.game.download.addon.platform.modrinth.models.getPrimary
import com.movtery.zalithlauncher.game.download.modpack.platform.curseforge.CurseForgeManifest
import com.movtery.zalithlauncher.game.download.modpack.platform.modrinth.ModrinthManifest
import com.movtery.zalithlauncher.utils.GSON
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/** Data modpack buatan pengguna. */
class ModpackSpec(
    val name: String,
    val versionId: String,
    val category: String,
    val gameVersion: String,
    val loader: ModLoader,
    val loaderVersion: String,
    val source: Platform,
    /** Versi berkas tiap mod; harus sudah melewati initFile. */
    val mods: List<PlatformVersion>,
    /** Logo dalam format PNG, boleh kosong. */
    val logo: File?
)

/** Ekstensi berkas modpack sesuai sumber mod. */
fun Platform.modpackExtension(): String = when (this) {
    Platform.MODRINTH -> "mrpack"
    Platform.CURSEFORGE -> "zip"
}

/**
 * Tulis [spec] menjadi berkas modpack: Modrinth -> .mrpack, CurseForge -> .zip (manifest.json).
 * Berkas hasilnya bisa dipasang lewat pengimpor modpack launcher.
 */
fun buildModpack(spec: ModpackSpec, output: File) {
    val (manifestName, manifest) = when (spec.source) {
        Platform.MODRINTH -> "modrinth.index.json" to GSON.toJson(spec.toModrinth())
        Platform.CURSEFORGE -> "manifest.json" to GSON.toJson(spec.toCurseForge())
    }
    output.parentFile?.mkdirs()
    ZipOutputStream(output.outputStream().buffered()).use { zip ->
        zip.putNextEntry(ZipEntry(manifestName))
        zip.write(manifest.toByteArray(Charsets.UTF_8))
        zip.closeEntry()
        //pengimpor mengharapkan folder overrides ada
        zip.putNextEntry(ZipEntry("overrides/"))
        zip.closeEntry()
        spec.logo?.takeIf { it.isFile }?.let { logo ->
            //ikon versi yang terpasang
            zip.putNextEntry(ZipEntry("overrides/${BuildKeys.LAUNCHER_IDENTIFIER}/VersionIcon.png"))
            logo.inputStream().use { it.copyTo(zip) }
            zip.closeEntry()
        }
    }
}

private fun ModpackSpec.toModrinth(): ModrinthManifest {
    val loaderKey = when (loader) {
        ModLoader.FORGE -> "forge"
        ModLoader.NEOFORGE -> "neoforge"
        ModLoader.QUILT -> "quilt-loader"
        else -> "fabric-loader"
    }
    return ModrinthManifest(
        game = "minecraft",
        formatVersion = 1,
        versionId = versionId,
        name = name,
        summary = category.takeIf { it.isNotBlank() },
        files = mods.map { mod ->
            val file = (mod as ModrinthVersion).files.getPrimary()!!
            ModrinthManifest.ManifestFile(
                path = "mods/${file.fileName}",
                hashes = ModrinthManifest.ManifestFile.Hashes(file.hashes.sha1, file.hashes.sha512),
                downloads = arrayOf(file.url),
                fileSize = file.size
            )
        }.toTypedArray(),
        dependencies = mapOf("minecraft" to gameVersion, loaderKey to loaderVersion)
    )
}

private fun ModpackSpec.toCurseForge(): CurseForgeManifest {
    val prefix = when (loader) {
        ModLoader.FORGE -> "forge"
        ModLoader.NEOFORGE -> "neoforge"
        ModLoader.QUILT -> "quilt"
        else -> "fabric"
    }
    return CurseForgeManifest(
        manifestType = "minecraftModpack",
        manifestVersion = 1,
        name = name,
        version = versionId,
        author = "Nev Launcher",
        overrides = "overrides",
        minecraft = CurseForgeManifest.Minecraft(
            gameVersion = gameVersion,
            modLoaders = listOf(
                CurseForgeManifest.Minecraft.ModLoader("$prefix-$loaderVersion", true)
            )
        ),
        files = mods.map { mod ->
            CurseForgeManifest.ManifestFile(
                projectID = mod.platformProjectId().toInt(),
                fileID = mod.platformId().toInt(),
                required = true
            )
        }
    )
}
