package com.movtery.zalithlauncher.ui.screens.game.content

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.context.copyLocalFile
import com.movtery.zalithlauncher.game.account.AccountsManager
import com.movtery.zalithlauncher.game.account.isLocalAccount
import com.movtery.zalithlauncher.game.account.isMicrosoftAccount
import com.movtery.zalithlauncher.game.account.microsoft.MINECRAFT_SERVICES_URL
import com.movtery.zalithlauncher.game.account.wardrobe.SkinModelType
import com.movtery.zalithlauncher.game.account.wardrobe.SkinType
import com.movtery.zalithlauncher.game.account.wardrobe.getLocalUUIDWithSkinModel
import com.movtery.zalithlauncher.game.account.wardrobe.isSlimModel
import com.movtery.zalithlauncher.game.account.wardrobe.validateSkinFile
import com.movtery.zalithlauncher.game.account.yggdrasil.uploadSkin
import com.movtery.zalithlauncher.game.addons.modloader.ModLoader
import com.movtery.zalithlauncher.game.download.addon.downloadSingleForVersions
import com.movtery.zalithlauncher.game.download.addon.platform.Platform
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformClasses
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformDependencyType
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformReleaseType
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformSearchData
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformSearchFilter
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformVersion
import com.movtery.zalithlauncher.game.download.addon.platform.getVersionById
import com.movtery.zalithlauncher.game.download.addon.platform.mirroredModrinthSource
import com.movtery.zalithlauncher.game.download.addon.platform.mirroredPlatformSearcher
import com.movtery.zalithlauncher.game.download.addon.platform.getVersions
import com.movtery.zalithlauncher.game.download.addon.platform.modrinth.models.ModrinthModLoaderCategory
import com.movtery.zalithlauncher.game.download.addon.platform.searchAddons
import com.movtery.zalithlauncher.game.launch.InGameSession
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.path.PathManager
import com.movtery.zalithlauncher.ui.AndroidStringText
import com.movtery.zalithlauncher.ui.androidText
import com.movtery.zalithlauncher.utils.file.calculateFileSha1
import com.movtery.zalithlauncher.utils.logging.Logger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

private const val TAG = "InGameContent"

enum class ContentTab(val labelRes: Int, val classes: PlatformClasses?) {
    SKIN(R.string.ingame_content_skin, null),
    SHADER(R.string.ingame_content_shader, PlatformClasses.SHADERS),
    MOD(R.string.ingame_content_mod, PlatformClasses.MOD),
    TEXTURE(R.string.ingame_content_texture, PlatformClasses.RESOURCE_PACK)
}

enum class InstallState { NONE, BUSY, INSTALLED, PENDING }

class InGameContentViewModel(val version: Version) : ViewModel() {
    var visible by mutableStateOf(false)
    /** Tombol "Mulai ulang" di panel skin meminta dialog konfirmasi */
    var requestRestart by mutableStateOf(false)
    var tab by mutableStateOf(ContentTab.SKIN)
        private set
    var query by mutableStateOf("")

    var results by mutableStateOf<List<PlatformSearchData>>(emptyList())
        private set
    var searching by mutableStateOf(false)
        private set
    var searchError by mutableStateOf<AndroidStringText?>(null)
        private set

    /** projectId -> status pemasangan */
    val states = mutableStateMapOf<String, InstallState>()

    private val gameVersion = version.getVersionInfo()?.minecraftVersion.orEmpty()
    val loader: ModLoader? = version.getVersionInfo()?.loaderInfos?.firstOrNull { it.loader.isLoader }?.loader

    /** Jumlah mod yang baru dipasang dan menunggu game dimulai ulang */
    val pendingMods: Int get() = states.values.count { it == InstallState.PENDING }

    private var searchJob: Job? = null
    private var searchSeq = 0
    private val scans = HashMap<ContentTab, Job>()
    /** projectId yang berkasnya sudah ada di folder game */
    private val existing = java.util.Collections.synchronizedSet(HashSet<String>())

    fun open() {
        visible = true
        loadSkins()
    }

    fun select(newTab: ContentTab) {
        if (newTab == tab) return
        tab = newTab
        trace("tab ${newTab.name}")
        query = ""
        results = emptyList()
        searchError = null
        if (newTab == ContentTab.SKIN) loadSkins() else {
            scanInstalled(newTab)
            search()
        }
    }

    private fun trace(message: String) {
        val runtime = Runtime.getRuntime()
        Logger.info(TAG, "$message, heap ${(runtime.totalMemory() - runtime.freeMemory()) / 1048576}/${runtime.maxMemory() / 1048576} MB")
    }

    private fun folderOf(tab: ContentTab): File? =
        tab.classes?.let { File(version.getGameDir(), it.versionFolder.folderName) }

    /** Cocokkan berkas yang sudah ada dengan proyek di platform agar tidak terpasang ganda. */
    private fun scanInstalled(target: ContentTab): Job = scans.getOrPut(target) {
        viewModelScope.launch(Dispatchers.IO) {
            val files = folderOf(target)?.listFiles()?.filter { it.isFile } ?: return@launch
            val limit = Semaphore(2)
            coroutineScope {
                files.map { file ->
                    async {
                        limit.withPermit {
                            runCatching {
                                //hanya Modrinth: pencarian di menu ini juga hanya Modrinth
                                val sha1 = calculateFileSha1(file)
                                mirroredPlatformSearcher(
                                    searchers = mirroredModrinthSource(),
                                    printLog = false
                                ) { it.getVersionByLocalFile(file, sha1) }?.platformProjectId()
                            }.getOrNull()
                        }
                    }
                }.awaitAll()
            }.filterNotNull().forEach { id ->
                existing.add(id)
                if (states[id] == null) states[id] = InstallState.INSTALLED
            }
        }
    }

    fun search() {
        val classes = tab.classes ?: return
        searchJob?.cancel()
        val seq = ++searchSeq
        if (classes == PlatformClasses.MOD && loader == null) {
            searching = false
            results = emptyList()
            searchError = androidText(R.string.ingame_content_no_loader)
            return
        }
        val modloader = if (classes != PlatformClasses.MOD) null else when (loader) {
            ModLoader.FORGE -> ModrinthModLoaderCategory.FORGE
            ModLoader.NEOFORGE -> ModrinthModLoaderCategory.NEOFORGE
            else -> ModrinthModLoaderCategory.FABRIC
        }
        val filter = PlatformSearchFilter(
            searchName = query.trim(),
            gameVersion = gameVersion,
            modloader = modloader,
            limit = 15
        )
        searchJob = viewModelScope.launch(Dispatchers.IO) {
            searching = true
            searchError = null
            results = emptyList()
            searchAddons(
                searchPlatform = Platform.MODRINTH,
                searchFilter = filter,
                platformClasses = classes,
                onSuccess = { result ->
                    if (seq == searchSeq) {
                        results = result.getAddonPage(classes).data.map { it.first }
                        trace("search done: ${results.size} results")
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

    private suspend fun bestVersion(projectId: String, classes: PlatformClasses): PlatformVersion? {
        val all = getVersions(projectID = projectId, platform = Platform.MODRINTH)
            .filter { it.initFile(projectId) }
            .sortedByDescending { it.platformDatePublished() }
        var matching = all.filter { gameVersion in it.platformGameVersion() }
        if (classes == PlatformClasses.MOD) {
            matching = matching.filter { matchesLoader(it) }
        } else if (matching.isEmpty()) {
            //shader/tekstur biasanya tetap jalan di versi yang lebih baru
            matching = all
        }
        return matching.firstOrNull { it.platformReleaseType() == PlatformReleaseType.RELEASE }
            ?: matching.firstOrNull()
    }

    private fun matchesLoader(v: PlatformVersion): Boolean {
        val names = v.platformLoaders().map { it.getDisplayName().lowercase() }
        if (names.isEmpty()) return true
        val accepted = if (loader == ModLoader.QUILT) listOf(ModLoader.QUILT, ModLoader.FABRIC)
        else listOfNotNull(loader)
        return accepted.any { it.displayName.lowercase() in names }
    }

    fun install(projectId: String, onMessage: (AndroidStringText) -> Unit) {
        val target = tab
        val classes = target.classes ?: return
        if (states[projectId] != null) return
        states[projectId] = InstallState.BUSY
        viewModelScope.launch {
            try {
                scanInstalled(target).join()
                if (projectId in existing) {
                    states[projectId] = InstallState.INSTALLED
                    return@launch
                }

                val queue = ArrayDeque<Pair<String, PlatformVersion>>()
                val files = LinkedHashMap<String, PlatformVersion>()
                withContext(Dispatchers.IO) {
                    val root = bestVersion(projectId, classes) ?: return@withContext
                    queue.add(projectId to root)
                    var guard = 0
                    while (queue.isNotEmpty() && guard++ < 100) {
                        val (id, v) = queue.removeFirst()
                        if (id in files) continue
                        files[id] = v
                        if (classes != PlatformClasses.MOD) continue
                        v.platformDependencies()
                            .filter { it.type == PlatformDependencyType.REQUIRED }
                            .forEach { dep ->
                                var depVersion = dep.versionId?.let { getVersionById(it, Platform.MODRINTH) }
                                val depId = dep.projectId ?: depVersion?.platformProjectId() ?: return@forEach
                                if (depId in files || states[depId] != null) return@forEach
                                val usable = depVersion?.let {
                                    it.initFile(depId) && gameVersion in it.platformGameVersion() && matchesLoader(it)
                                } == true
                                if (!usable) depVersion = bestVersion(depId, classes)
                                val resolved = depVersion
                                if (resolved == null) {
                                    onMessage(androidText(R.string.ingame_content_missing_dependency))
                                } else {
                                    queue.add(depId to resolved)
                                }
                            }
                    }
                }
                if (files.isEmpty()) {
                    states.remove(projectId)
                    onMessage(androidText(R.string.ingame_content_no_version))
                    return@launch
                }

                val done = if (classes == PlatformClasses.MOD) InstallState.PENDING else InstallState.INSTALLED
                val folder = classes.versionFolder.folderName
                files.forEach { (id, v) ->
                    if (File(File(version.getGameDir(), folder), v.platformFileName()).exists()) {
                        states[id] = InstallState.INSTALLED
                    } else {
                        states[id] = InstallState.BUSY
                        downloadSingleForVersions(
                            version = v,
                            versions = listOf(version),
                            folder = folder,
                            onFileCopied = { _, _ ->
                                states[id] = done
                                onMessage(androidText(R.string.ingame_content_installed_toast))
                            },
                            onFileCancelled = { _, _ -> states.remove(id) },
                            submitError = { error ->
                                states.remove(id)
                                onMessage(error.message)
                            }
                        )
                    }
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                Logger.warning(TAG, "Failed to install $projectId", e)
                states.remove(projectId)
                onMessage(androidText(e.message ?: e.javaClass.simpleName))
            }
        }
    }

    // ---- Skin ----

    private val library get() = File(PathManager.DIR_ACCOUNT_SKIN, "library")

    val skins = mutableStateListOf<File>()
    var selectedSkin by mutableStateOf<File?>(null)
    var slim by mutableStateOf(false)
    var applying by mutableStateOf(false)
        private set

    private fun loadSkins() {
        viewModelScope.launch {
            val list = withContext(Dispatchers.IO) {
                library.mkdirs()
                //skin yang sedang dipakai ikut masuk lemari
                InGameSession.account?.getSkinFile()?.takeIf { it.exists() }?.let { current ->
                    val hash = calculateFileSha1(current)
                    val copy = File(library, "$hash.png")
                    if (!copy.exists()) current.copyTo(copy)
                }
                library.listFiles()?.filter { it.extension == "png" }
                    ?.sortedByDescending { it.lastModified() }.orEmpty()
            }
            skins.clear()
            skins.addAll(list)
            if (selectedSkin == null) {
                slim = InGameSession.account?.skinModelType == SkinModelType.ALEX
                selectedSkin = list.firstOrNull()
            }
        }
    }

    fun importSkin(context: Context, uri: Uri, onMessage: (AndroidStringText) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val temp = File(PathManager.DIR_CACHE, "skin_ingame_${UUID.randomUUID()}.png")
            try {
                context.copyLocalFile(uri, temp)
                //hanya skin 64x64 (sama seperti di launcher)
                if (validateSkinFile(temp) != SkinType.DualLayer) {
                    onMessage(androidText(R.string.account_change_skin_invalid))
                    return@launch
                }
                library.mkdirs()
                val target = File(library, "${calculateFileSha1(temp)}.png")
                temp.copyTo(target, true)
                val isSlim = target.isSlimModel()
                withContext(Dispatchers.Main) {
                    skins.remove(target)
                    skins.add(0, target)
                    selectedSkin = target
                    slim = isSlim
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                onMessage(androidText(e.message ?: e.javaClass.simpleName))
            } finally {
                temp.delete()
            }
        }
    }

    fun applySkin(onMessage: (AndroidStringText) -> Unit) {
        val file = selectedSkin ?: return
        val account = InGameSession.account ?: return
        val owner = InGameSession.launchAccount ?: return
        val model = if (slim) SkinModelType.ALEX else SkinModelType.STEVE
        if (applying) return
        applying = true
        viewModelScope.launch {
            try {
                when {
                    owner.isLocalAccount() -> {
                        val live = withContext(Dispatchers.IO) {
                            file.copyTo(account.getSkinFile().also { it.parentFile?.mkdirs() }, true)
                            account.skinModelType = model
                            val live = InGameSession.applyOfflineSkin?.invoke(account) == true
                            //UUID baru dipakai pada peluncuran berikutnya
                            val saved = owner.copy(
                                profileId = getLocalUUIDWithSkinModel(owner.username, model),
                                skinModelType = model
                            )
                            AccountsManager.suspendSaveAccount(saved)
                            InGameSession.launchAccount = saved
                            live
                        }
                        onMessage(
                            androidText(
                                if (live) R.string.ingame_content_skin_rejoin
                                else R.string.ingame_content_skin_restart
                            )
                        )
                    }
                    owner.isMicrosoftAccount() && account.isMicrosoftAccount() -> {
                        withContext(Dispatchers.IO) {
                            uploadSkin(MINECRAFT_SERVICES_URL, owner.accessToken, file, model)
                        }
                        onMessage(androidText(R.string.ingame_content_skin_rejoin))
                    }
                    else -> onMessage(androidText(R.string.ingame_content_skin_unsupported))
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                Logger.warning(TAG, "Failed to change skin", e)
                onMessage(androidText(R.string.ingame_content_skin_failed))
            } finally {
                applying = false
            }
        }
    }
}
