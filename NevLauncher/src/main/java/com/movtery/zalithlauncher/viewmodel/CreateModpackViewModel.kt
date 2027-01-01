package com.movtery.zalithlauncher.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.movtery.zalithlauncher.game.addons.modloader.ModLoader
import com.movtery.zalithlauncher.game.addons.modloader.fabriclike.fabric.FabricVersions
import com.movtery.zalithlauncher.game.addons.modloader.fabriclike.quilt.QuiltVersions
import com.movtery.zalithlauncher.game.addons.modloader.forgelike.forge.ForgeVersions
import com.movtery.zalithlauncher.game.addons.modloader.forgelike.neoforge.NeoForgeVersions
import com.movtery.zalithlauncher.game.download.addon.platform.Platform
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformClasses
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformDependencyType
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformDisplayLabel
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformReleaseType
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformSearchData
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformSearchFilter
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformVersion
import com.movtery.zalithlauncher.game.download.addon.platform.curseforge.models.CurseForgeModLoader
import com.movtery.zalithlauncher.game.download.addon.platform.getProjectByVersion
import com.movtery.zalithlauncher.game.download.addon.platform.getVersionById
import com.movtery.zalithlauncher.game.download.addon.platform.getVersions
import com.movtery.zalithlauncher.game.download.addon.platform.modrinth.models.ModrinthModLoaderCategory
import com.movtery.zalithlauncher.game.download.addon.platform.searchAddons
import com.movtery.zalithlauncher.game.download.modpack.create.ModpackSpec
import com.movtery.zalithlauncher.game.download.modpack.create.buildModpack
import com.movtery.zalithlauncher.game.download.modpack.create.modpackExtension
import com.movtery.zalithlauncher.game.versioninfo.MinecraftVersion
import com.movtery.zalithlauncher.game.versioninfo.MinecraftVersions
import com.movtery.zalithlauncher.ui.AndroidStringText
import com.movtery.zalithlauncher.utils.logging.Logger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File

private const val TAG = "CreateModpackVM"

/** Mod yang sudah masuk daftar modpack. */
class PickedMod(
    val projectId: String,
    val title: String,
    val iconUrl: String?,
    val version: PlatformVersion,
    /** Ditambahkan otomatis karena dibutuhkan mod lain. */
    val dependency: Boolean
)

sealed interface ModpackMessage {
    data object None : ModpackMessage
    /** Tidak ada versi mod yang cocok. */
    data class NoVersion(val title: String) : ModpackMessage
    /** Dependensi wajib yang tidak bisa ditambahkan. */
    data class MissingDependency(val title: String) : ModpackMessage
    /** Mod loader tidak tersedia untuk versi Minecraft ini. */
    data object NoLoader : ModpackMessage
    data class Failed(val reason: String) : ModpackMessage
}

enum class BuildAction { Install, Export }

class CreateModpackViewModel : ViewModel() {
    var name by mutableStateOf("")
    var category by mutableStateOf("")
    var packVersion by mutableStateOf("1.0.0")
    var logo by mutableStateOf<File?>(null)
        private set

    var gameVersion by mutableStateOf("")
        private set
    var loader by mutableStateOf(ModLoader.FABRIC)
        private set
    var source by mutableStateOf(Platform.MODRINTH)
        private set

    var releaseVersions by mutableStateOf<List<String>>(emptyList())
        private set

    var query by mutableStateOf("")
    var results by mutableStateOf<List<PlatformSearchData>>(emptyList())
        private set
    var searching by mutableStateOf(false)
        private set
    var searchError by mutableStateOf<AndroidStringText?>(null)
        private set

    val picked = mutableStateListOf<PickedMod>()
    /** projectId -> daftar versi yang cocok */
    val versions = mutableStateMapOf<String, List<PlatformVersion>>()
    /** projectId -> versi yang dipilih di daftar pencarian */
    val chosen = mutableStateMapOf<String, PlatformVersion>()
    val loading = mutableStateMapOf<String, Boolean>()

    var message by mutableStateOf<ModpackMessage>(ModpackMessage.None)

    var building by mutableStateOf(false)
        private set
    /** Berkas siap diekspor, menunggu lokasi simpan dari pengguna. */
    var pendingExport by mutableStateOf<File?>(null)

    private var searchJob: Job? = null
    private var searchSeq = 0
    private val addMutex = Mutex()

    init {
        loadGameVersions()
    }

    fun loadGameVersions() {
        viewModelScope.launch {
            try {
                MinecraftVersions.refreshVersions()
                releaseVersions = MinecraftVersions.allVersions.value
                    .filter { it.type == MinecraftVersion.Type.Release }
                    .map { it.version.id }
                if (gameVersion.isEmpty()) {
                    gameVersion = releaseVersions.firstOrNull().orEmpty()
                    search()
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                Logger.warning(TAG, "Failed to load Minecraft versions", e)
                message = ModpackMessage.Failed(e.message ?: e.javaClass.simpleName)
            }
        }
    }

    /** Ganti versi/loader/sumber; daftar mod lama tidak berlaku lagi. */
    fun changeTarget(
        newGameVersion: String = gameVersion,
        newLoader: ModLoader = loader,
        newSource: Platform = source
    ) {
        if (newGameVersion == gameVersion && newLoader == loader && newSource == source) return
        gameVersion = newGameVersion
        loader = newLoader
        source = newSource
        viewModelScope.launch {
            //tunggu penambahan mod yang sedang berjalan agar tidak bercampur
            addMutex.withLock {
                picked.clear()
                versions.clear()
                chosen.clear()
            }
        }
        search()
    }

    private fun searchLoader(): PlatformDisplayLabel = when (source) {
        Platform.MODRINTH -> when (loader) {
            ModLoader.FORGE -> ModrinthModLoaderCategory.FORGE
            ModLoader.NEOFORGE -> ModrinthModLoaderCategory.NEOFORGE
            //Quilt juga menjalankan mod Fabric
            else -> ModrinthModLoaderCategory.FABRIC
        }
        Platform.CURSEFORGE -> when (loader) {
            ModLoader.FORGE -> CurseForgeModLoader.FORGE
            ModLoader.NEOFORGE -> CurseForgeModLoader.NEOFORGE
            else -> CurseForgeModLoader.FABRIC
        }
    }

    fun search() {
        searchJob?.cancel()
        val seq = ++searchSeq
        val platform = source
        val filter = PlatformSearchFilter(
            searchName = query.trim(),
            gameVersion = gameVersion,
            modloader = searchLoader(),
            limit = 30
        )
        searchJob = viewModelScope.launch(Dispatchers.IO) {
            searching = true
            searchError = null
            results = emptyList()
            searchAddons(
                searchPlatform = platform,
                searchFilter = filter,
                platformClasses = PlatformClasses.MOD,
                onSuccess = { result ->
                    //abaikan hasil pencarian lama
                    if (seq == searchSeq) {
                        results = result.getAddonPage(PlatformClasses.MOD).data.map { it.first }
                        searching = false
                    }
                },
                onError = { error ->
                    if (seq == searchSeq) {
                        searchError = error.message
                        searching = false
                    }
                }
            )
        }
    }

    private fun PlatformVersion.matches(gameVersion: String, loader: ModLoader): Boolean {
        if (gameVersion !in platformGameVersion()) return false
        val names = platformLoaders().map { it.getDisplayName().lowercase() }
        if (names.isEmpty()) return true
        val accepted = when (loader) {
            ModLoader.QUILT -> listOf(ModLoader.QUILT, ModLoader.FABRIC)
            else -> listOf(loader)
        }
        return accepted.any { it.displayName.lowercase() in names }
    }

    private suspend fun fetchVersions(projectId: String, platform: Platform): List<PlatformVersion> {
        versions[projectId]?.let { return it }
        val game = gameVersion
        val load = loader
        val list = withContext(Dispatchers.IO) {
            getVersions(projectID = projectId, platform = platform)
                .filter { it.initFile(projectId) && it.matches(game, load) }
                .sortedByDescending { it.platformDatePublished() }
        }
        if (game == gameVersion && load == loader && platform == source) versions[projectId] = list
        return list
    }

    private fun List<PlatformVersion>.best(): PlatformVersion? =
        firstOrNull { it.platformReleaseType() == PlatformReleaseType.RELEASE } ?: firstOrNull()

    fun loadVersions(projectId: String) {
        if (projectId in versions || loading[projectId] == true) return
        viewModelScope.launch {
            loading[projectId] = true
            try {
                fetchVersions(projectId, source)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                message = ModpackMessage.Failed(e.message ?: e.javaClass.simpleName)
            } finally {
                loading.remove(projectId)
            }
        }
    }

    fun isPicked(projectId: String) = picked.any { it.projectId == projectId }

    /** Pilih versi; bila mod sudah ada di daftar, versinya langsung diganti. */
    fun chooseVersion(projectId: String, version: PlatformVersion) {
        chosen[projectId] = version
        val index = picked.indexOfFirst { it.projectId == projectId }
        if (index >= 0) {
            val old = picked[index]
            picked[index] = PickedMod(old.projectId, old.title, old.iconUrl, version, old.dependency)
            //versi lain bisa butuh dependensi lain
            val platform = source
            viewModelScope.launch {
                loading[projectId] = true
                try {
                    addMutex.withLock {
                        if (platform == source) addDependencies(version, old.title, platform)
                    }
                } finally {
                    loading.remove(projectId)
                }
            }
        }
    }

    fun remove(projectId: String) {
        picked.removeAll { it.projectId == projectId }
    }

    fun toggle(data: PlatformSearchData) {
        val id = data.platformId()
        if (isPicked(id)) {
            remove(id)
            return
        }
        if (loading[id] == true) return
        val platform = source
        viewModelScope.launch {
            loading[id] = true
            try {
                addMutex.withLock {
                    val version = chosen[id] ?: fetchVersions(id, platform).best()
                    if (platform != source) return@withLock
                    if (version == null) {
                        message = ModpackMessage.NoVersion(data.platformTitle())
                    } else if (!isPicked(id)) {
                        picked.add(PickedMod(id, data.platformTitle(), data.platformIconUrl(), version, false))
                        addDependencies(version, data.platformTitle(), platform)
                    }
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                Logger.warning(TAG, "Failed to add mod $id", e)
                message = ModpackMessage.Failed(e.message ?: e.javaClass.simpleName)
            } finally {
                loading.remove(id)
            }
        }
    }

    private suspend fun addDependencies(root: PlatformVersion, rootTitle: String, platform: Platform) {
        val queue = ArrayDeque(root.platformDependencies())
        var guard = 0
        while (queue.isNotEmpty() && guard++ < 100) {
            val dependency = queue.removeFirst()
            if (dependency.type != PlatformDependencyType.REQUIRED) continue
            try {
                var version: PlatformVersion? = dependency.versionId
                    ?.takeIf { platform == Platform.MODRINTH }
                    ?.let { getVersionById(it, platform) }
                val projectId = dependency.projectId ?: version?.platformProjectId() ?: continue
                if (isPicked(projectId)) continue
                if (version != null && !(version.initFile(projectId) && version.matches(gameVersion, loader))) {
                    version = null
                }
                val resolved = version ?: fetchVersions(projectId, platform).best()
                if (resolved == null) {
                    message = ModpackMessage.MissingDependency(rootTitle)
                    continue
                }
                val project = getProjectByVersion(projectId, platform)
                picked.add(PickedMod(projectId, project.platformTitle(), project.platformIconUrl(), resolved, true))
                queue.addAll(resolved.platformDependencies())
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                Logger.warning(TAG, "Failed to resolve a dependency of $rootTitle", e)
                message = ModpackMessage.MissingDependency(rootTitle)
            }
        }
    }

    fun estimatedSize(): Long = picked.sumOf { it.version.platformFileSize() }

    fun setLogo(context: Context, uri: Uri) {
        val app = context.applicationContext
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val source = app.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: return@launch
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeByteArray(source, 0, source.size, bounds)
                val options = BitmapFactory.Options().apply {
                    inSampleSize = (maxOf(bounds.outWidth, bounds.outHeight) / 256).coerceAtLeast(1)
                }
                val bitmap = BitmapFactory.decodeByteArray(source, 0, source.size, options)
                    ?: return@launch
                val dir = workDir(app)
                dir.listFiles { file -> file.name.startsWith("logo_") }?.forEach { it.delete() }
                val output = File(dir, "logo_${System.currentTimeMillis()}.png")
                output.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
                bitmap.recycle()
                logo = output
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                message = ModpackMessage.Failed(e.message ?: e.javaClass.simpleName)
            }
        }
    }

    private fun workDir(context: Context) =
        File(context.cacheDir, "nev_modpack_create").apply { mkdirs() }

    private suspend fun latestLoaderVersion(gameVersion: String, loader: ModLoader): String? = when (loader) {
        ModLoader.FORGE -> ForgeVersions.fetchForgeList(gameVersion)
            ?.let { list -> list.firstOrNull { it.isRecommended } ?: list.firstOrNull() }
            ?.getAddonVersion()
        ModLoader.NEOFORGE -> NeoForgeVersions.fetchNeoForgeList(gameVersion = gameVersion)
            ?.let { list -> list.firstOrNull { !it.isBeta } ?: list.firstOrNull() }
            ?.getAddonVersion()
        ModLoader.QUILT -> QuiltVersions.fetchQuiltLoaderList(gameVersion)
            ?.let { list -> list.firstOrNull { !it.version.contains('-') } ?: list.firstOrNull() }
            ?.version
        else -> FabricVersions.fetchFabricLoaderList(gameVersion)
            ?.let { list -> list.firstOrNull { it.stable } ?: list.firstOrNull() }
            ?.version
    }

    /** Buat berkas modpack, lalu pasang lewat [onInstall] atau siapkan untuk diekspor. */
    fun build(context: Context, action: BuildAction, onInstall: (File) -> Unit) {
        if (building || loading.isNotEmpty()) return
        val app = context.applicationContext
        building = true
        viewModelScope.launch {
            try {
                val game = gameVersion
                val load = loader
                val platform = source
                val mods = picked.map { it.version }
                val loaderVersion = latestLoaderVersion(game, load)
                if (loaderVersion == null) {
                    message = ModpackMessage.NoLoader
                    return@launch
                }
                val spec = ModpackSpec(
                    name = name.trim(),
                    versionId = packVersion.trim().ifEmpty { "1.0.0" },
                    category = category.trim(),
                    gameVersion = game,
                    loader = load,
                    loaderVersion = loaderVersion,
                    source = platform,
                    mods = mods,
                    logo = logo
                )
                val fileName = spec.name.replace(Regex("[^\\p{L}\\p{N} ._-]"), "").trim()
                    .ifEmpty { "modpack" }
                val output = File(workDir(app), "$fileName.${platform.modpackExtension()}")
                withContext(Dispatchers.IO) { buildModpack(spec, output) }
                when (action) {
                    BuildAction.Install -> onInstall(output)
                    BuildAction.Export -> pendingExport = output
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                Logger.error(TAG, "Failed to build the modpack", e)
                message = ModpackMessage.Failed(e.message ?: e.javaClass.simpleName)
            } finally {
                building = false
            }
        }
    }

    fun export(context: Context, target: Uri) {
        val file = pendingExport ?: return
        pendingExport = null
        val app = context.applicationContext
        viewModelScope.launch(Dispatchers.IO) {
            try {
                app.contentResolver.openOutputStream(target)?.use { out ->
                    file.inputStream().use { it.copyTo(out) }
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                message = ModpackMessage.Failed(e.message ?: e.javaClass.simpleName)
            }
        }
    }
}
