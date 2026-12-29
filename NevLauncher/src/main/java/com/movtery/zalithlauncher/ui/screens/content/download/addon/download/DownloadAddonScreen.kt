/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.movtery.zalithlauncher.ui.screens.content.download.addon.download

import java.io.File
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.game.download.addon.isAutoInstallable
import com.movtery.zalithlauncher.ui.components.HeroBlock
import com.movtery.zalithlauncher.ui.components.HeroButton
import com.movtery.zalithlauncher.ui.theme.Dialog
import com.movtery.zalithlauncher.utils.formatNumberByLocale
import com.movtery.zalithlauncher.utils.getTimeAgo
import coil3.compose.AsyncImage
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.Icon
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.runtime.saveable.rememberSaveable
import com.movtery.zalithlauncher.ui.toAndroidString
import com.movtery.zalithlauncher.ui.theme.NevRed
import com.movtery.zalithlauncher.ui.theme.nevShape
import com.movtery.zalithlauncher.ui.components.CyberButton
import com.movtery.zalithlauncher.ui.components.CyberPanel
import com.movtery.zalithlauncher.ui.components.CyberDialog
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import com.movtery.zalithlauncher.ui.theme.RoundedCornerShape
import com.movtery.zalithlauncher.ui.theme.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.download.addon.favorites.FavoriteProjectsRepository
import com.movtery.zalithlauncher.game.download.addon.platform.Platform
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformClasses
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformProject
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformReleaseType
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformVersion
import com.movtery.zalithlauncher.game.download.addon.platform.cacheKey
import com.movtery.zalithlauncher.game.download.addon.platform.getProject
import com.movtery.zalithlauncher.game.download.addon.platform.getVersionById
import com.movtery.zalithlauncher.game.download.addon.platform.getVersions
import com.movtery.zalithlauncher.game.download.addon.platform.isAllNull
import com.movtery.zalithlauncher.game.download.addon.utils.getMcmodTitle
import com.movtery.zalithlauncher.game.download.addon.utils.getTranslations
import com.movtery.zalithlauncher.game.version.mod.InstalledMod
import com.movtery.zalithlauncher.game.versioninfo.filterRelease
import com.movtery.zalithlauncher.ui.AndroidStringText
import com.movtery.zalithlauncher.ui.androidText
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.ui.components.AnimatedDirection
import com.movtery.zalithlauncher.ui.components.BackgroundCard
import com.movtery.zalithlauncher.ui.components.CheckChip
import com.movtery.zalithlauncher.ui.components.ScalingLabel
import com.movtery.zalithlauncher.ui.components.ShimmerBox
import com.movtery.zalithlauncher.ui.components.SimpleTextInputField
import com.movtery.zalithlauncher.ui.components.animated
import com.movtery.zalithlauncher.ui.components.rememberAnimatedContext
import com.movtery.zalithlauncher.ui.screens.NestedNavKey
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.screens.TitledNavKey
import com.movtery.zalithlauncher.ui.screens.content.download.addon.elements.AddonIcon
import com.movtery.zalithlauncher.ui.screens.content.download.addon.elements.AddonVersionItemLayout
import com.movtery.zalithlauncher.ui.screens.content.download.addon.elements.ClassesIdentifier
import com.movtery.zalithlauncher.ui.screens.content.download.addon.elements.DependencyEntry
import com.movtery.zalithlauncher.ui.screens.content.download.addon.elements.DownloadAddonState
import com.movtery.zalithlauncher.ui.screens.content.download.addon.elements.DownloadAddonVersionLoading
import com.movtery.zalithlauncher.ui.screens.content.download.addon.elements.FavoriteIdentifier
import com.movtery.zalithlauncher.ui.screens.content.download.addon.elements.ProjectUrlsContent
import com.movtery.zalithlauncher.ui.screens.content.download.addon.elements.ScreenshotItemLayout
import com.movtery.zalithlauncher.ui.screens.content.download.addon.elements.VersionInfoMap
import com.movtery.zalithlauncher.ui.screens.content.download.addon.elements.initAll
import com.movtery.zalithlauncher.ui.screens.content.download.addon.elements.mapWithVersions
import com.movtery.zalithlauncher.ui.theme.onCardColor
import com.movtery.zalithlauncher.viewmodel.EventViewModel
import io.ktor.client.plugins.ClientRequestException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import org.jackhuang.hmcl.addon.AddonProjectInfo
import kotlin.time.Duration.Companion.milliseconds

private class DownloadScreenViewModel(
    private val platform: Platform,
    private val projectId: String,
    initialClasses: PlatformClasses
): ViewModel() {
    /**
     * 资源类型，优先使用项目详情返回的准确类型
     */
    var classes by mutableStateOf(initialClasses)
        private set

    //版本
    private var _versionsList by mutableStateOf<List<VersionInfoMap>>(emptyList())
    //未经映射的原始版本数据，类型修正后用于重新映射
    private var rawVersions: List<PlatformVersion> = emptyList()
    var versionsResult by mutableStateOf<DownloadAddonState<List<VersionInfoMap>>>(DownloadAddonState.Getting())
    var versionsLoading by mutableStateOf<DownloadAddonVersionLoading>(DownloadAddonVersionLoading.None)
        private set

    /** Pasang otomatis hanya sekali selama halaman proyek ini terbuka */
    var autoInstallDone = false

    var showOnlyMCRelease by mutableStateOf(true)
    var searchMCVersion by mutableStateOf("")

    fun filterWith(
        showOnlyMCRelease: Boolean = this.showOnlyMCRelease,
        searchMCVersion: String = this.searchMCVersion
    ) {
        this.showOnlyMCRelease = showOnlyMCRelease
        this.searchMCVersion = searchMCVersion
        viewModelScope.launch {
            versionsLoading = DownloadAddonVersionLoading.None
            val infos = _versionsList.filterInfos()
            versionsResult = DownloadAddonState.Success(infos)
        }
    }

    private fun List<VersionInfoMap>.filterInfos(): List<VersionInfoMap> {
        return filter { info ->
            (!showOnlyMCRelease || filterRelease(info.gameVersion)) &&
                    (searchMCVersion.isEmpty() || info.gameVersion.contains(searchMCVersion, true))
        }
    }

    /**
     * 类型修正后，使用原始版本数据重新映射版本列表
     */
    private fun remapVersions() {
        if (rawVersions.isEmpty()) return
        _versionsList = rawVersions.mapWithVersions(classes)
        versionsResult = DownloadAddonState.Success(_versionsList.filterInfos())
    }

    fun getVersions() {
        viewModelScope.launch {
            versionsResult = DownloadAddonState.Getting()
            //重新加载时重试此前获取失败的依赖项目
            failedDependencyProjects.clear()
            if (platform == Platform.CURSEFORGE) {
                versionsLoading = DownloadAddonVersionLoading.StartLoadPage
            }

            getVersions(
                projectID = projectId,
                platform = platform,
                pageCallback = { chunk, page ->
                    versionsLoading = DownloadAddonVersionLoading.LoadingPage(chunk, page)
                },
                onSuccess = { result ->
                    val versions: List<PlatformVersion> = result.initAll(projectId)
                    rawVersions = versions

                    //版本列表先行展示，依赖项目信息改为后台缓存，不再阻塞列表加载
                    _versionsList = versions.mapWithVersions(classes)
                    versionsResult = DownloadAddonState.Success(_versionsList.filterInfos())
                    versionsLoading = DownloadAddonVersionLoading.None

                    if (classes == PlatformClasses.MOD_PACK) return@getVersions
                    val dependencies = versions
                        .flatMap { it.platformDependencies() }
                        .distinctBy { it.cacheKey() }
                    if (dependencies.isEmpty()) return@getVersions

                    viewModelScope.launch {
                        val semaphore = Semaphore(8)
                        dependencies.map { dependency ->
                            async {
                                semaphore.withPermit {
                                    cacheDependencyProject(
                                        platform = dependency.platform,
                                        dependency = dependency
                                    )
                                }
                            }
                        }.awaitAll()
                    }
                },
                onError = {
                    versionsResult = it
                    versionsLoading = DownloadAddonVersionLoading.None
                }
            )
        }
    }

    //项目信息
    var projectResult by mutableStateOf<DownloadAddonState<Pair<PlatformProject, AddonProjectInfo?>>>(DownloadAddonState.Getting())

    fun getProject() {
        viewModelScope.launch {
            projectResult = DownloadAddonState.Getting()
            getProject(
                projectID = projectId,
                platform = platform,
                onSuccess = { result ->
                    //以项目详情返回的类型为准
                    val accurateClasses = result.platformClasses(classes)
                    if (accurateClasses != classes) {
                        classes = accurateClasses
                        remapVersions()
                    }
                    val mcmod = classes.getTranslations()?.getInfoByCurseForgeId(result.platformSlug())
                    projectResult = DownloadAddonState.Success(Pair(result, mcmod))
                },
                onError = { state, _ ->
                    projectResult = state
                }
            )
        }
    }

    //缓存依赖项目
    val cachedDependencyProject = mutableStateMapOf<String, PlatformProject>()
    //该依赖项目未找到，但是多个版本同时依赖这个不存在的项目
    //就会进行很多次无效的访问，非常耗时
    //需要记录不存在的依赖项目的id，避免下次继续获取
    val notFoundDependencyProjects = mutableStateListOf<String>()
    //依赖项目信息获取失败，在对话框里展示占位项
    val failedDependencyProjects = mutableStateListOf<String>()

    /**
     * 缓存依赖项目
     */
    private suspend fun cacheDependencyProject(
        platform: Platform,
        dependency: PlatformVersion.PlatformDependency
    ) {
        val key = dependency.cacheKey()
        if (notFoundDependencyProjects.contains(key) || cachedDependencyProject.containsKey(key)) return

        try {
            val projectId = dependency.projectId ?: run {
                //依赖只标注了精确版本，先通过版本反查其所属项目
                getVersionById(
                    versionId = dependency.versionId
                        ?: error("The dependency does not provide a project id or a version id."),
                    platform = platform,
                    printLog = false
                ).platformProjectId()
            }
            getProject<PlatformProject>(
                projectID = projectId,
                platform = platform,
                onSuccess = { result ->
                    cachedDependencyProject[key] = result
                },
                onError = { _, e ->
                    if (e.isNotFound()) {
                        notFoundDependencyProjects.add(key)
                    } else {
                        if (!failedDependencyProjects.contains(key)) failedDependencyProjects.add(key)
                    }
                }
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            if (e.isNotFound()) {
                notFoundDependencyProjects.add(key)
            } else {
                if (!failedDependencyProjects.contains(key)) failedDependencyProjects.add(key)
            }
        }
    }

    init {
        //初始化后，获取项目、版本信息
        getVersions()
        getProject()
    }

    override fun onCleared() {
        viewModelScope.cancel()
    }
}

/**
 * 平台的接口是否返回了未找到
 */
private fun Throwable.isNotFound(): Boolean =
    this is ClientRequestException && response.status.value == 404

@Composable
private fun rememberDownloadAddonViewModel(
    key: NormalNavKey.DownloadAddon
): DownloadScreenViewModel {
    return viewModel(
        key = key.toString()
    ) {
        DownloadScreenViewModel(
            platform = key.platform,
            projectId = key.projectId,
            initialClasses = key.classes
        )
    }
}

/**
 * @param parentScreenKey 父屏幕Key
 * @param parentCurrentKey 父屏幕当前Key
 * @param currentKey 当前的Key
 * @param installedChecker 查询版本本地是否已安装，null 则不进行已安装标注
 */
@Composable
fun DownloadAddonScreen(
    mainScreenKey: TitledNavKey?,
    parentScreenKey: TitledNavKey,
    parentCurrentKey: TitledNavKey?,
    currentKey: TitledNavKey?,
    key: NormalNavKey.DownloadAddon,
    eventViewModel: EventViewModel,
    onItemClicked: (PlatformClasses, PlatformVersion, iconUrl: String?, deps: List<DependencyEntry>) -> Unit,
    nestedNavKeyClass: Class<out TitledNavKey>? = null,
    versionsUIWeight: Float = 6.5f,
    projectUIWeight: Float = 3.5f,
    installedChecker: ((PlatformVersion) -> InstalledMod?)? = null,
    /** Langsung pasang file yang cocok dengan versi game aktif saat halaman dibuka */
    autoInstall: Boolean = false,
    /** false selama daftar mod terpasang masih diperiksa */
    autoInstallReady: Boolean = true,
    /** true bila proyek ini sudah terpasang */
    alreadyInstalled: Boolean = false,
) {
    val viewModel: DownloadScreenViewModel = rememberDownloadAddonViewModel(key)

    BaseScreen(
        levels1 = listOf(
            Pair(nestedNavKeyClass ?: NestedNavKey.Download::class.java, mainScreenKey)
        ),
        Triple(parentScreenKey, parentCurrentKey, false),
        Triple(key, currentKey, false),
    ) { isVisible ->
        val itemClicked: (PlatformVersion) -> Unit = { version ->
            val deps = version.platformDependencies().mapNotNull { dep ->
                val depKey = dep.cacheKey()
                val project = viewModel.cachedDependencyProject[depKey]
                when {
                    project != null -> DependencyEntry(dep, project)
                    viewModel.notFoundDependencyProjects.contains(depKey) ->
                        DependencyEntry(dep, null, notFound = true)
                    viewModel.failedDependencyProjects.contains(depKey) ->
                        DependencyEntry(dep, null)
                    //依赖项目信息仍在获取中
                    else -> null
                }
            }
            onItemClicked(viewModel.classes, version, key.iconUrl, deps)
        }
        val versions = viewModel.versionsResult
        val projectLoaded = viewModel.projectResult is DownloadAddonState.Success
        LaunchedEffect(isVisible, versions, projectLoaded, autoInstallReady) {
            if (!autoInstall || !isVisible || viewModel.autoInstallDone || !autoInstallReady) return@LaunchedEffect
            if (versions !is DownloadAddonState.Success || !projectLoaded) return@LaunchedEffect
            val classes = viewModel.classes
            if (classes != PlatformClasses.MOD && classes != PlatformClasses.RESOURCE_PACK &&
                classes != PlatformClasses.SHADERS
            ) return@LaunchedEffect
            val target = VersionsManager.currentVersion.value?.takeIf { it.isValid() } ?: return@LaunchedEffect
            val candidates = versions.result
                .flatMap { it.versions }
                .distinctBy { it.platformId() }
                .filter { it.isAutoInstallable(target, classes) }
                .sortedByDescending { it.platformDatePublished() }
            val best = candidates.firstOrNull { it.platformReleaseType() == PlatformReleaseType.RELEASE }
                ?: candidates.firstOrNull { it.platformReleaseType() == PlatformReleaseType.BETA }
                ?: candidates.firstOrNull()
                ?: return@LaunchedEffect
            viewModel.autoInstallDone = true
            //Jangan pasang ulang: proyek sudah terpasang, atau file yang sama sudah ada di foldernya
            val folder = File(target.getGameDir(), classes.versionFolder.folderName)
            val exists = candidates.any {
                File(folder, it.platformFileName()).exists() ||
                        File(folder, it.platformFileName() + ".disabled").exists()
            }
            if (!alreadyInstalled && !exists) itemClicked(best)
        }
        if (com.movtery.zalithlauncher.ui.theme.isBoxy()) {
            val heroCtx = rememberAnimatedContext(isVisible = isVisible)
            HeroAddonPage(
                modifier = Modifier.fillMaxSize().animated(heroCtx),
                viewModel = viewModel,
                platform = key.platform,
                projectId = key.projectId,
                installedChecker = installedChecker,
                openLink = { url -> eventViewModel.sendEvent(EventViewModel.Event.OpenLink(url)) },
                onItemClicked = itemClicked
            )
            return@BaseScreen
        }
        if (com.movtery.zalithlauncher.ui.theme.isNevDesign()) {
            val nevCtx = rememberAnimatedContext(isVisible = isVisible)
            NevAddonPage(
                modifier = Modifier.fillMaxSize().animated(nevCtx),
                viewModel = viewModel,
                platform = key.platform,
                projectId = key.projectId,
                installedChecker = installedChecker,
                openLink = { url -> eventViewModel.sendEvent(EventViewModel.Event.OpenLink(url)) },
                onItemClicked = itemClicked
            )
            return@BaseScreen
        }
        if (com.movtery.zalithlauncher.ui.theme.LocalNevStyle.current.cyber) {
            val cyberCtx = rememberAnimatedContext(isVisible = isVisible)
            CyberAddonPage(
                modifier = Modifier.fillMaxSize().animated(cyberCtx),
                viewModel = viewModel,
                platform = key.platform,
                projectId = key.projectId,
                installedChecker = installedChecker,
                openLink = { url -> eventViewModel.sendEvent(EventViewModel.Event.OpenLink(url)) },
                onItemClicked = itemClicked
            )
            return@BaseScreen
        }
        Row(
            modifier = Modifier.fillMaxSize()
        ) {
            val versionCtx = rememberAnimatedContext(isVisible = isVisible)
            Versions(
                modifier = Modifier
                    .weight(versionsUIWeight)
                    .fillMaxHeight()
                    .animated(versionCtx),
                viewModel = viewModel,
                installedChecker = installedChecker,
                onReload = { viewModel.getVersions() },
                onItemClicked = itemClicked,
            )

            val projectCtx = rememberAnimatedContext(isVisible = isVisible)
            ProjectInfo(
                modifier = Modifier
                    .weight(projectUIWeight)
                    .fillMaxHeight()
                    .padding(vertical = 12.dp)
                    .padding(end = 12.dp)
                    .animated(projectCtx, from = AnimatedDirection.Right),
                projectResult = viewModel.projectResult,
                platform = key.platform,
                projectId = key.projectId,
                classes = viewModel.classes,
                onReload = { viewModel.getProject() },
                openLink = { url ->
                    eventViewModel.sendEvent(EventViewModel.Event.OpenLink(url))
                }
            )
        }
    }
}

/**
 * 所有版本列表
 */
@Composable
private fun Versions(
    modifier: Modifier = Modifier,
    viewModel: DownloadScreenViewModel,
    installedChecker: ((PlatformVersion) -> InstalledMod?)? = null,
    onReload: () -> Unit = {},
    onItemClicked: (PlatformVersion) -> Unit = {}
) {
    when (val versions = viewModel.versionsResult) {
        is DownloadAddonState.Getting -> {
            Box(
                modifier.padding(all = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier.animateContentSize()
                    ) {
                        when (val state = viewModel.versionsLoading) {
                            is DownloadAddonVersionLoading.None -> {}
                            is DownloadAddonVersionLoading.StartLoadPage -> {
                                Text(
                                    text = stringResource(R.string.download_addon_loading_page_data),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                            }
                            is DownloadAddonVersionLoading.LoadingPage -> {
                                Text(
                                    text = stringResource(R.string.download_addon_loaded_chunk_page, state.chunk, state.page),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                    LinearWavyProgressIndicator(
                        modifier = Modifier.width(168.dp),
                        wavelength = 32.dp
                    )
                }
            }
        }
        is DownloadAddonState.Success -> {
            Column(modifier = modifier) {
                //简单过滤条件
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    //pilih otomatis file terbaru yang cocok dengan versi game (dan Fabric) yang sedang dipakai
                    val autoVersion = remember(versions.result, viewModel.classes) {
                        if (viewModel.classes == PlatformClasses.MOD_PACK) {
                            null
                        } else {
                            val candidates = versions.result
                                .filter { it.isAdapt }
                                .flatMap { it.versions }
                                .distinctBy { it.platformId() }
                                .sortedByDescending { it.platformDatePublished() }
                            candidates.firstOrNull { it.platformReleaseType() == PlatformReleaseType.RELEASE }
                                ?: candidates.firstOrNull { it.platformReleaseType() == PlatformReleaseType.BETA }
                                ?: candidates.firstOrNull()
                        }
                    }
                    if (autoVersion != null) {
                        FilledTonalButton(
                            onClick = { onItemClicked(autoVersion) },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.download_addon_auto_install_button),
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1
                            )
                        }
                    }

                    CheckChip(
                        selected = viewModel.showOnlyMCRelease,
                        onClick = {
                            viewModel.filterWith(showOnlyMCRelease = viewModel.showOnlyMCRelease.not())
                        },
                        label = {
                            Text(text = stringResource(R.string.download_addon_show_only_mc_release))
                        },
                    )

                    SimpleTextInputField(
                        modifier = Modifier.weight(1f),
                        value = viewModel.searchMCVersion,
                        onValueChange = { viewModel.filterWith(searchMCVersion = it) },
                        singleLine = true,
                        textStyle = TextStyle(color = onCardColor()).copy(fontSize = 12.sp),
                        hint = {
                            Text(
                                text = stringResource(R.string.download_addon_search_mc_versions),
                                style = TextStyle(color = onCardColor()).copy(fontSize = 12.sp)
                            )
                        }
                    )
                }

                HorizontalDivider(
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .fillMaxWidth(),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                )

                val scrollState = rememberLazyListState()

                LaunchedEffect(Unit) {
                    delay(100L.milliseconds)
                    runCatching {
                        val result = versions.result
                        val index = versions.result.indexOfFirst { it.isAdapt }
                        if (index >= 0 && index < result.size) {
                            //自动滚动到适配的资源版本
                            scrollState.animateScrollToItem(index)
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    state = scrollState
                ) {
                    items(
                        items = versions.result,
                        key = { "${it.gameVersion}_${it.loader?.getDisplayName()}" }
                    ) { info ->
                        AddonVersionItemLayout(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            infoMap = info,
                            installedChecker = installedChecker,
                            onItemClicked = onItemClicked
                        )
                    }
                }
            }
        }
        is DownloadAddonState.Error -> {
            Box(modifier.padding(all = 12.dp)) {
                ScalingLabel(
                    modifier = Modifier.align(Alignment.Center),
                    text = {
                        AndroidStringText(
                            text = androidText(
                                R.string.download_addon_failed_to_get_versions,
                                versions.message
                            )
                        )
                    },
                    onClick = onReload
                )
            }
        }
    }
}

/**
 * 项目信息板块
 */
@Composable
private fun ProjectInfo(
    modifier: Modifier = Modifier,
    projectResult: DownloadAddonState<Pair<PlatformProject, AddonProjectInfo?>>,
    platform: Platform,
    projectId: String,
    classes: PlatformClasses,
    onReload: () -> Unit = {},
    openLink: (url: String) -> Unit = {}
) {
    val context = LocalContext.current
    BackgroundCard(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge
    ) {
        Box(modifier = Modifier) {
            when (projectResult) {
                is DownloadAddonState.Getting -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(all = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        //图标、标题、简介的骨架
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                ShimmerBox(
                                    modifier = Modifier
                                        .clip(shape = RoundedCornerShape(10.dp))
                                        .size(72.dp)
                                )
                                Column(
                                    modifier = Modifier.padding(top = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    //标题
                                    ShimmerBox(
                                        modifier = Modifier
                                            .fillMaxWidth(0.6f)
                                            .height(20.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                    )
                                    //简介
                                    ShimmerBox(
                                        modifier = Modifier
                                            .fillMaxWidth(0.9f)
                                            .height(16.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                    )
                                }
                            }
                        }
                    }
                }
                is DownloadAddonState.Success -> {
                    val (project, mcmod) = projectResult.result
                    //项目基本信息
                    val platform = remember { project.platform() }
                    val iconUrl = remember { project.platformIconUrl() }
                    val title = remember { project.platformTitle() }
                    val summary = remember { project.platformSummary() }
                    val urls = remember(classes) { project.platformUrls(classes) }
                    val screenshots = remember { project.platformScreenshots() }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(all = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        //图标、标题、简介
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                AddonIcon(
                                    modifier = Modifier.clip(shape = RoundedCornerShape(10.dp)),
                                    size = 72.dp,
                                    iconUrl = iconUrl
                                )
                                //标题、简介
                                Column(
                                    modifier = Modifier.padding(top = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = mcmod.getMcmodTitle(title, context),
                                        style = MaterialTheme.typography.titleMedium,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = summary,
                                        style = MaterialTheme.typography.bodyMedium,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }

                        //相关链接
                        if (!urls.isAllNull()) {
                            item {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.download_addon_links),
                                        style = MaterialTheme.typography.titleMedium
                                    )

                                    ProjectUrlsContent(
                                        platform = platform,
                                        urls = urls,
                                        mcmod = mcmod,
                                        openLink = openLink,
                                    )
                                }
                            }
                        }

                        //屏幕截图
                        items(screenshots) { screenshot ->
                            ScreenshotItemLayout(
                                modifier = Modifier.fillMaxWidth(),
                                screenshot = screenshot
                            )
                        }
                    }
                }
                is DownloadAddonState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(all = 12.dp)
                    ) {
                        ScalingLabel(
                            modifier = Modifier.align(Alignment.Center),
                            text = {
                                AndroidStringText(
                                    text = androidText(
                                        R.string.download_addon_failed_to_get_project,
                                        projectResult.message
                                    )
                                )
                            },
                            onClick = onReload
                        )
                    }
                }
            }

            // 资源类型、收藏开关
            Row(
                modifier = Modifier.padding(all = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ClassesIdentifier(
                    classes = classes,
                    iconSize = 16.dp,
                    textStyle = MaterialTheme.typography.labelMedium
                )

                val isFavorite = FavoriteProjectsRepository.isFavorite(platform, projectId)
                FavoriteIdentifier(
                    isFavorite = isFavorite,
                    iconSize = 16.dp,
                    textStyle = MaterialTheme.typography.labelMedium,
                    onClick = {
                        if (isFavorite) {
                            FavoriteProjectsRepository.unfavorite(platform, projectId)
                        } else {
                            //项目数据未就绪时无法生成收藏缓存，忽略此次操作
                            (projectResult as? DownloadAddonState.Success)
                                ?.result?.first?.let { project ->
                                    FavoriteProjectsRepository.favorite(project, classes)
                                }
                        }
                    }
                )
            }
        }
    }
}
/**
 * Halaman versi proyek gaya Cyber: info + tautan di atas, daftar versi MC di kiri,
 * file di kanan dengan tombol Pasang, screenshot di bawahnya.
 */
@Composable
private fun CyberAddonPage(
    modifier: Modifier,
    viewModel: DownloadScreenViewModel,
    platform: Platform,
    projectId: String,
    installedChecker: ((PlatformVersion) -> InstalledMod?)?,
    openLink: (url: String) -> Unit,
    onItemClicked: (PlatformVersion) -> Unit
) {
    val context = LocalContext.current
    val projectResult = viewModel.projectResult
    val project = (projectResult as? DownloadAddonState.Success)?.result?.first
    val mcmod = (projectResult as? DownloadAddonState.Success)?.result?.second
    val screenshots = remember(project) { project?.platformScreenshots().orEmpty() }
    var preview by remember { mutableStateOf<PlatformProject.Screenshot?>(null) }

    preview?.let { shot ->
        CyberDialog(onDismissRequest = { preview = null }, fillHeight = false) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ScreenshotItemLayout(modifier = Modifier.fillMaxWidth(), screenshot = shot)
                CyberButton(
                    modifier = Modifier.fillMaxWidth(),
                    text = stringResource(R.string.generic_close),
                    onClick = { preview = null }
                )
            }
        }
    }

    Column(
        modifier = modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        //kepala: ikon, judul, ringkasan, favorit
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (project != null) {
                AddonIcon(
                    modifier = Modifier.clip(nevShape(16.dp)),
                    size = 44.dp,
                    iconUrl = remember(project) { project.platformIconUrl() }
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = mcmod.getMcmodTitle(project.platformTitle(), context),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = project.platformSummary(),
                        style = MaterialTheme.typography.bodySmall,
                        color = NevRed.Muted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else if (projectResult is DownloadAddonState.Error) {
                CyberButton(
                    modifier = Modifier.weight(1f),
                    text = androidText(
                        R.string.download_addon_failed_to_get_project,
                        projectResult.message
                    ).toAndroidString(context),
                    onClick = { viewModel.getProject() }
                )
            } else {
                Box(modifier = Modifier.weight(1f)) {
                    LinearWavyProgressIndicator(modifier = Modifier.width(168.dp))
                }
            }
            ClassesIdentifier(
                classes = viewModel.classes,
                iconSize = 16.dp,
                textStyle = MaterialTheme.typography.labelMedium
            )
            val isFavorite = FavoriteProjectsRepository.isFavorite(platform, projectId)
            FavoriteIdentifier(
                isFavorite = isFavorite,
                iconSize = 16.dp,
                textStyle = MaterialTheme.typography.labelMedium,
                onClick = {
                    if (isFavorite) {
                        FavoriteProjectsRepository.unfavorite(platform, projectId)
                    } else {
                        project?.let { FavoriteProjectsRepository.favorite(it, viewModel.classes) }
                    }
                }
            )
        }

        //tautan proyek
        if (project != null) {
            val urls = remember(project, viewModel.classes) { project.platformUrls(viewModel.classes) }
            if (!urls.isAllNull()) {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ProjectUrlsContent(
                        platform = remember(project) { project.platform() },
                        urls = urls,
                        mcmod = mcmod,
                        openLink = openLink
                    )
                }
            }
        }

        when (val versions = viewModel.versionsResult) {
            is DownloadAddonState.Getting -> {
                Box(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        when (val state = viewModel.versionsLoading) {
                            is DownloadAddonVersionLoading.None -> {}
                            is DownloadAddonVersionLoading.StartLoadPage -> {
                                Text(text = stringResource(R.string.download_addon_loading_page_data))
                            }
                            is DownloadAddonVersionLoading.LoadingPage -> {
                                Text(text = stringResource(R.string.download_addon_loaded_chunk_page, state.chunk, state.page))
                            }
                        }
                        LinearWavyProgressIndicator(modifier = Modifier.width(168.dp))
                    }
                }
            }
            is DownloadAddonState.Error -> {
                Box(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CyberButton(
                        text = androidText(
                            R.string.download_addon_failed_to_get_versions,
                            versions.message
                        ).toAndroidString(context),
                        onClick = { viewModel.getVersions() }
                    )
                }
            }
            is DownloadAddonState.Success -> {
                val list = versions.result
                //filter
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val autoVersion = remember(list, viewModel.classes) {
                        if (viewModel.classes == PlatformClasses.MOD_PACK) {
                            null
                        } else {
                            val candidates = list
                                .filter { it.isAdapt }
                                .flatMap { it.versions }
                                .distinctBy { it.platformId() }
                                .sortedByDescending { it.platformDatePublished() }
                            candidates.firstOrNull { it.platformReleaseType() == PlatformReleaseType.RELEASE }
                                ?: candidates.firstOrNull { it.platformReleaseType() == PlatformReleaseType.BETA }
                                ?: candidates.firstOrNull()
                        }
                    }
                    if (autoVersion != null) {
                        CyberButton(
                            text = stringResource(R.string.download_addon_auto_install_button),
                            primary = true,
                            onClick = { onItemClicked(autoVersion) }
                        )
                    }
                    CyberButton(
                        text = stringResource(R.string.download_addon_show_only_mc_release),
                        icon = if (viewModel.showOnlyMCRelease) R.drawable.ic_check else null,
                        primary = viewModel.showOnlyMCRelease,
                        onClick = {
                            viewModel.filterWith(showOnlyMCRelease = !viewModel.showOnlyMCRelease)
                        }
                    )
                    SimpleTextInputField(
                        modifier = Modifier.weight(1f),
                        value = viewModel.searchMCVersion,
                        onValueChange = { viewModel.filterWith(searchMCVersion = it) },
                        shape = nevShape(16.dp),
                        singleLine = true,
                        textStyle = TextStyle(color = onCardColor()).copy(fontSize = 12.sp),
                        hint = {
                            Text(
                                text = stringResource(R.string.download_addon_search_mc_versions),
                                style = TextStyle(color = onCardColor()).copy(fontSize = 12.sp)
                            )
                        }
                    )
                }

                var selectedKey by rememberSaveable { mutableStateOf<String?>(null) }
                val keyOf: (VersionInfoMap) -> String = { "${it.gameVersion}_${it.loader?.getDisplayName()}" }
                val selected = list.firstOrNull { keyOf(it) == selectedKey }
                    ?: list.firstOrNull { it.isAdapt }
                    ?: list.firstOrNull()

                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val railState = rememberLazyListState()
                    LaunchedEffect(Unit) {
                        val index = list.indexOfFirst { it.isAdapt }
                        if (index >= 0) railState.scrollToItem(index)
                    }
                    LazyColumn(
                        modifier = Modifier.width(170.dp).fillMaxHeight(),
                        state = railState,
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        items(list, key = keyOf) { info ->
                            val installed = installedChecker != null &&
                                    info.versions.any { installedChecker(it) != null }
                            CyberPanel(
                                modifier = Modifier.fillMaxWidth(),
                                selected = info === selected,
                                onClick = { selectedKey = keyOf(info) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = info.gameVersion,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                        info.loader?.let { loader ->
                                            Text(
                                                text = loader.getDisplayName(),
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                    if (installed) {
                                        Icon(
                                            modifier = Modifier.size(14.dp),
                                            painter = painterResource(R.drawable.ic_check),
                                            contentDescription = null
                                        )
                                    } else if (info.isAdapt) {
                                        Text(text = "★", style = MaterialTheme.typography.labelSmall)
                                    }
                                    Text(
                                        text = info.versions.size.toString(),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                        }
                    }

                    val fileState = rememberLazyListState()
                    LaunchedEffect(selected?.let(keyOf)) {
                        fileState.scrollToItem(0)
                    }
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        state = fileState,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(selected?.versions.orEmpty()) { version ->
                            CyberAddonFile(
                                version = version,
                                installed = installedChecker?.invoke(version),
                                onClick = { onItemClicked(version) }
                            )
                        }
                        if (screenshots.isNotEmpty()) {
                            item {
                                LazyRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(screenshots) { shot ->
                                        AsyncImage(
                                            modifier = Modifier
                                                .width(150.dp)
                                                .height(84.dp)
                                                .clip(nevShape(16.dp))
                                                .background(NevRed.PanelDeep)
                                                .clickable { preview = shot },
                                            model = shot.imageUrl,
                                            contentDescription = shot.title,
                                            contentScale = ContentScale.Crop
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NevAddonPage(
    modifier: Modifier,
    viewModel: DownloadScreenViewModel,
    platform: Platform,
    projectId: String,
    installedChecker: ((PlatformVersion) -> InstalledMod?)?,
    openLink: (url: String) -> Unit,
    onItemClicked: (PlatformVersion) -> Unit
) {
    val context = LocalContext.current
    val projectResult = viewModel.projectResult
    val project = (projectResult as? DownloadAddonState.Success)?.result?.first
    val mcmod = (projectResult as? DownloadAddonState.Success)?.result?.second
    val screenshots = remember(project) { project?.platformScreenshots().orEmpty() }
    var preview by remember { mutableStateOf<PlatformProject.Screenshot?>(null) }

    preview?.let { shot ->
        CyberDialog(onDismissRequest = { preview = null }, fillHeight = false) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ScreenshotItemLayout(modifier = Modifier.fillMaxWidth(), screenshot = shot)
                CyberButton(
                    modifier = Modifier.fillMaxWidth(),
                    text = stringResource(R.string.generic_close),
                    onClick = { preview = null }
                )
            }
        }
    }

    Row(
        modifier = modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        //kiri: filter + daftar versi dalam satu panel
        Column(
            modifier = Modifier.weight(0.66f).fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
        when (val versions = viewModel.versionsResult) {
            is DownloadAddonState.Getting -> {
                Box(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        when (val state = viewModel.versionsLoading) {
                            is DownloadAddonVersionLoading.None -> {}
                            is DownloadAddonVersionLoading.StartLoadPage -> {
                                Text(text = stringResource(R.string.download_addon_loading_page_data))
                            }
                            is DownloadAddonVersionLoading.LoadingPage -> {
                                Text(text = stringResource(R.string.download_addon_loaded_chunk_page, state.chunk, state.page))
                            }
                        }
                        LinearWavyProgressIndicator(modifier = Modifier.width(168.dp))
                    }
                }
            }
            is DownloadAddonState.Error -> {
                Box(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CyberButton(
                        text = androidText(
                            R.string.download_addon_failed_to_get_versions,
                            versions.message
                        ).toAndroidString(context),
                        onClick = { viewModel.getVersions() }
                    )
                }
            }
            is DownloadAddonState.Success -> {
                val list = versions.result
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val autoVersion = remember(list, viewModel.classes) {
                        if (viewModel.classes == PlatformClasses.MOD_PACK) {
                            null
                        } else {
                            val candidates = list
                                .filter { it.isAdapt }
                                .flatMap { it.versions }
                                .distinctBy { it.platformId() }
                                .sortedByDescending { it.platformDatePublished() }
                            candidates.firstOrNull { it.platformReleaseType() == PlatformReleaseType.RELEASE }
                                ?: candidates.firstOrNull { it.platformReleaseType() == PlatformReleaseType.BETA }
                                ?: candidates.firstOrNull()
                        }
                    }
                    if (autoVersion != null) {
                        CyberButton(
                            text = stringResource(R.string.download_addon_auto_install_button),
                            primary = true,
                            onClick = { onItemClicked(autoVersion) }
                        )
                    }
                    CyberButton(
                        text = stringResource(R.string.download_addon_show_only_mc_release),
                        icon = if (viewModel.showOnlyMCRelease) R.drawable.ic_check else null,
                        primary = viewModel.showOnlyMCRelease,
                        onClick = {
                            viewModel.filterWith(showOnlyMCRelease = !viewModel.showOnlyMCRelease)
                        }
                    )
                    SimpleTextInputField(
                        modifier = Modifier.weight(1f),
                        value = viewModel.searchMCVersion,
                        onValueChange = { viewModel.filterWith(searchMCVersion = it) },
                        shape = nevShape(16.dp),
                        singleLine = true,
                        textStyle = TextStyle(color = onCardColor()).copy(fontSize = 12.sp),
                        hint = {
                            Text(
                                text = stringResource(R.string.download_addon_search_mc_versions),
                                style = TextStyle(color = onCardColor()).copy(fontSize = 12.sp)
                            )
                        }
                    )
                }

                //seri pertama yang cocok terbuka, lainnya bisa dibuka-tutup
                val keyOf: (VersionInfoMap) -> String = { "${it.gameVersion}_${it.loader?.getDisplayName()}" }
                var openKeys by rememberSaveable { mutableStateOf<String?>(null) }
                val firstKey = (list.firstOrNull { it.isAdapt } ?: list.firstOrNull())?.let(keyOf).orEmpty()
                val opened = (openKeys ?: firstKey).split('|')

                CyberPanel(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        list.forEach { info ->
                            val infoKey = keyOf(info)
                            val expanded = infoKey in opened
                            item(key = infoKey) {
                                val installed = installedChecker != null &&
                                        info.versions.any { installedChecker(it) != null }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            openKeys = (if (expanded) opened - infoKey else opened + infoKey)
                                                .joinToString("|")
                                        }
                                        .padding(vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = listOfNotNull(info.gameVersion, info.loader?.getDisplayName())
                                                .joinToString(" · ") + if (info.isAdapt) "  ★" else "",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = NevRed.AccentText,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = info.versions.size.toString() + " file",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NevRed.Muted
                                        )
                                    }
                                    if (installed) {
                                        Icon(
                                            modifier = Modifier.size(16.dp),
                                            painter = painterResource(R.drawable.ic_check),
                                            contentDescription = null
                                        )
                                    }
                                    Text(text = if (expanded) "▴" else "▾")
                                }
                            }
                            if (expanded) {
                                items(info.versions) { version ->
                                    NevAddonFile(
                                        version = version,
                                        installed = installedChecker?.invoke(version),
                                        onClick = { onItemClicked(version) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        }

        //kanan: gambar, judul, ringkasan, dan tautan proyek
        CyberPanel(modifier = Modifier.weight(0.34f).fillMaxHeight()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (project != null) {
                    screenshots.firstOrNull()?.let { shot ->
                        AsyncImage(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                                .clip(nevShape(16.dp))
                                .clickable { preview = shot },
                            model = shot.imageUrl,
                            contentDescription = shot.title,
                            contentScale = ContentScale.Crop
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AddonIcon(
                            modifier = Modifier.clip(nevShape(14.dp)),
                            size = 40.dp,
                            iconUrl = remember(project) { project.platformIconUrl() }
                        )
                        Text(
                            modifier = Modifier.weight(1f),
                            text = mcmod.getMcmodTitle(project.platformTitle(), context),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = project.platformSummary(),
                        style = MaterialTheme.typography.bodySmall,
                        color = NevRed.Muted
                    )
                } else if (projectResult is DownloadAddonState.Error) {
                    CyberButton(
                        modifier = Modifier.fillMaxWidth(),
                        text = androidText(
                            R.string.download_addon_failed_to_get_project,
                            projectResult.message
                        ).toAndroidString(context),
                        onClick = { viewModel.getProject() }
                    )
                } else {
                    LinearWavyProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ClassesIdentifier(
                        classes = viewModel.classes,
                        iconSize = 16.dp,
                        textStyle = MaterialTheme.typography.labelMedium
                    )
                    val isFavorite = FavoriteProjectsRepository.isFavorite(platform, projectId)
                    FavoriteIdentifier(
                        isFavorite = isFavorite,
                        iconSize = 16.dp,
                        textStyle = MaterialTheme.typography.labelMedium,
                        onClick = {
                            if (isFavorite) {
                                FavoriteProjectsRepository.unfavorite(platform, projectId)
                            } else {
                                project?.let { FavoriteProjectsRepository.favorite(it, viewModel.classes) }
                            }
                        }
                    )
                }
                if (project != null) {
                    val urls = remember(project, viewModel.classes) { project.platformUrls(viewModel.classes) }
                    if (!urls.isAllNull()) {
                        ProjectUrlsContent(
                            platform = remember(project) { project.platform() },
                            urls = urls,
                            mcmod = mcmod,
                            openLink = openLink
                        )
                    }
                }
                if (screenshots.size > 1) {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(screenshots.drop(1)) { shot ->
                            AsyncImage(
                                modifier = Modifier
                                    .width(120.dp)
                                    .height(68.dp)
                                    .clip(nevShape(14.dp))
                                    .background(NevRed.SurfaceHigh)
                                    .clickable { preview = shot },
                                model = shot.imageUrl,
                                contentDescription = shot.title,
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Satu baris file proyek di dalam panel. */
@Composable
private fun NevAddonFile(
    version: PlatformVersion,
    installed: InstalledMod?,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val releaseType = remember(version) { version.platformReleaseType() }
    Column(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(
            modifier = Modifier.padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = remember(version) { version.platformDisplayName() },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(releaseType.textRes) + "  ·  ⭳ " +
                            formatNumberByLocale(context, remember(version) { version.platformDownloadCount() }) +
                            "  ·  " + getTimeAgo(context = context, pastInstant = remember(version) { version.platformDatePublished() }),
                    style = MaterialTheme.typography.labelSmall,
                    color = releaseType.color,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (installed != null) {
                Icon(
                    modifier = Modifier.size(18.dp),
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = installed.versionName,
                    tint = NevRed.AccentText
                )
            }
            CyberButton(
                text = null,
                icon = R.drawable.ic_download,
                description = stringResource(R.string.cyber_addon_install),
                primary = true,
                onClick = onClick
            )
        }
        androidx.compose.material3.HorizontalDivider(color = NevRed.Outline.copy(alpha = 0.35f))
    }
}

/** Satu file proyek: jenis rilis, nama, jumlah unduhan, umur, tombol Pasang. */
@Composable
private fun CyberAddonFile(
    version: PlatformVersion,
    installed: InstalledMod?,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val releaseType = remember(version) { version.platformReleaseType() }
    CyberPanel(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Row(
            modifier = Modifier.padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                modifier = Modifier
                    .border(1.dp, releaseType.color, nevShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                text = releaseType.name.take(1),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = releaseType.color
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = remember(version) { version.platformDisplayName() },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(releaseType.textRes) + "  ·  ⭳ " +
                            formatNumberByLocale(context, remember(version) { version.platformDownloadCount() }) +
                            "  ·  " + getTimeAgo(context = context, pastInstant = remember(version) { version.platformDatePublished() }),
                    style = MaterialTheme.typography.labelSmall,
                    color = NevRed.Muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (installed != null) {
                Icon(
                    modifier = Modifier.size(18.dp),
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = installed.versionName,
                    tint = NevRed.AccentText
                )
            }
            CyberButton(
                text = stringResource(R.string.cyber_addon_install),
                icon = R.drawable.ic_download,
                primary = true,
                onClick = onClick
            )
        }
    }
}

/**
 * Halaman versi proyek gaya Hero: info proyek di kiri, daftar versi MC (bisa dibuka-tutup)
 * beserta file di kanan, screenshot di bawahnya.
 */
@Composable
private fun HeroAddonPage(
    modifier: Modifier,
    viewModel: DownloadScreenViewModel,
    platform: Platform,
    projectId: String,
    installedChecker: ((PlatformVersion) -> InstalledMod?)?,
    openLink: (url: String) -> Unit,
    onItemClicked: (PlatformVersion) -> Unit
) {
    val context = LocalContext.current
    val projectResult = viewModel.projectResult
    val project = (projectResult as? DownloadAddonState.Success)?.result?.first
    val mcmod = (projectResult as? DownloadAddonState.Success)?.result?.second
    val screenshots = remember(project) { project?.platformScreenshots().orEmpty() }
    var preview by remember { mutableStateOf<PlatformProject.Screenshot?>(null) }

    preview?.let { shot ->
        Dialog(onDismissRequest = { preview = null }) {
            HeroBlock {
                Column(
                    modifier = Modifier.padding(12.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ScreenshotItemLayout(modifier = Modifier.fillMaxWidth(), screenshot = shot)
                    HeroButton(
                        modifier = Modifier.fillMaxWidth(),
                        text = stringResource(R.string.generic_close),
                        onClick = { preview = null }
                    )
                }
            }
        }
    }

    Row(
        modifier = modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        //info proyek
        HeroBlock(modifier = Modifier.width(220.dp).fillMaxHeight()) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (project != null) {
                    AddonIcon(
                        size = 56.dp,
                        iconUrl = remember(project) { project.platformIconUrl() }
                    )
                    Text(
                        text = mcmod.getMcmodTitle(project.platformTitle(), context).uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = project.platformSummary(),
                        style = MaterialTheme.typography.bodySmall,
                        color = NevRed.Muted
                    )
                } else if (projectResult is DownloadAddonState.Error) {
                    HeroButton(
                        modifier = Modifier.fillMaxWidth(),
                        text = androidText(
                            R.string.download_addon_failed_to_get_project,
                            projectResult.message
                        ).toAndroidString(context),
                        onClick = { viewModel.getProject() }
                    )
                } else {
                    LinearWavyProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                ClassesIdentifier(
                    classes = viewModel.classes,
                    iconSize = 16.dp,
                    textStyle = MaterialTheme.typography.labelMedium
                )
                val isFavorite = FavoriteProjectsRepository.isFavorite(platform, projectId)
                FavoriteIdentifier(
                    isFavorite = isFavorite,
                    iconSize = 16.dp,
                    textStyle = MaterialTheme.typography.labelMedium,
                    onClick = {
                        if (isFavorite) {
                            FavoriteProjectsRepository.unfavorite(platform, projectId)
                        } else {
                            project?.let { FavoriteProjectsRepository.favorite(it, viewModel.classes) }
                        }
                    }
                )
                if (project != null) {
                    val urls = remember(project, viewModel.classes) { project.platformUrls(viewModel.classes) }
                    if (!urls.isAllNull()) {
                        ProjectUrlsContent(
                            platform = remember(project) { project.platform() },
                            urls = urls,
                            mcmod = mcmod,
                            openLink = openLink
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier.weight(1f).fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
        when (val versions = viewModel.versionsResult) {
            is DownloadAddonState.Getting -> {
                Box(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        when (val state = viewModel.versionsLoading) {
                            is DownloadAddonVersionLoading.None -> {}
                            is DownloadAddonVersionLoading.StartLoadPage -> {
                                Text(text = stringResource(R.string.download_addon_loading_page_data))
                            }
                            is DownloadAddonVersionLoading.LoadingPage -> {
                                Text(text = stringResource(R.string.download_addon_loaded_chunk_page, state.chunk, state.page))
                            }
                        }
                        LinearWavyProgressIndicator(modifier = Modifier.width(168.dp))
                    }
                }
            }
            is DownloadAddonState.Error -> {
                Box(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    HeroButton(
                        text = androidText(
                            R.string.download_addon_failed_to_get_versions,
                            versions.message
                        ).toAndroidString(context),
                        onClick = { viewModel.getVersions() }
                    )
                }
            }
            is DownloadAddonState.Success -> {
                val list = versions.result
                //filter
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val autoVersion = remember(list, viewModel.classes) {
                        if (viewModel.classes == PlatformClasses.MOD_PACK) {
                            null
                        } else {
                            val candidates = list
                                .filter { it.isAdapt }
                                .flatMap { it.versions }
                                .distinctBy { it.platformId() }
                                .sortedByDescending { it.platformDatePublished() }
                            candidates.firstOrNull { it.platformReleaseType() == PlatformReleaseType.RELEASE }
                                ?: candidates.firstOrNull { it.platformReleaseType() == PlatformReleaseType.BETA }
                                ?: candidates.firstOrNull()
                        }
                    }
                    if (autoVersion != null) {
                        HeroButton(
                            text = stringResource(R.string.download_addon_auto_install_button),
                            primary = true,
                            onClick = { onItemClicked(autoVersion) }
                        )
                    }
                    HeroButton(
                        text = stringResource(R.string.download_addon_show_only_mc_release),
                        icon = if (viewModel.showOnlyMCRelease) R.drawable.ic_check else null,
                        primary = viewModel.showOnlyMCRelease,
                        onClick = {
                            viewModel.filterWith(showOnlyMCRelease = !viewModel.showOnlyMCRelease)
                        }
                    )
                    SimpleTextInputField(
                        modifier = Modifier.weight(1f),
                        value = viewModel.searchMCVersion,
                        onValueChange = { viewModel.filterWith(searchMCVersion = it) },
                        singleLine = true,
                        textStyle = TextStyle(color = onCardColor()).copy(fontSize = 12.sp),
                        hint = {
                            Text(
                                text = stringResource(R.string.download_addon_search_mc_versions),
                                style = TextStyle(color = onCardColor()).copy(fontSize = 12.sp)
                            )
                        }
                    )
                }

                val keyOf: (VersionInfoMap) -> String = { "${it.gameVersion}_${it.loader?.getDisplayName()}" }
                var openKey by rememberSaveable { mutableStateOf<String?>(null) }
                LaunchedEffect(Unit) {
                    if (openKey == null) {
                        openKey = (list.firstOrNull { it.isAdapt } ?: list.firstOrNull())?.let(keyOf)
                    }
                }

                val listState = rememberLazyListState()
                LaunchedEffect(Unit) {
                    val index = list.indexOfFirst { it.isAdapt }
                    if (index >= 0) listState.scrollToItem(index)
                }
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    state = listState,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    list.forEach { info ->
                        val infoKey = keyOf(info)
                        val open = infoKey == openKey
                        item(key = infoKey) {
                            val installed = installedChecker != null &&
                                    info.versions.any { installedChecker(it) != null }
                            HeroBlock(
                                modifier = Modifier.fillMaxWidth(),
                                selected = open,
                                onClick = { openKey = if (open) "" else infoKey }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = info.gameVersion,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Black,
                                        maxLines = 1
                                    )
                                    Text(
                                        modifier = Modifier.weight(1f),
                                        text = info.loader?.getDisplayName().orEmpty(),
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                    if (installed) {
                                        Icon(
                                            modifier = Modifier.size(14.dp),
                                            painter = painterResource(R.drawable.ic_check),
                                            contentDescription = null
                                        )
                                    } else if (info.isAdapt) {
                                        Text(text = "★", style = MaterialTheme.typography.labelSmall)
                                    }
                                    Text(
                                        text = info.versions.size.toString(),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                    Text(
                                        text = if (open) "▲" else "▼",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                        }
                        if (open) {
                            items(info.versions) { version ->
                                HeroAddonFile(
                                    version = version,
                                    installed = installedChecker?.invoke(version),
                                    onClick = { onItemClicked(version) }
                                )
                            }
                        }
                    }
                    if (screenshots.isNotEmpty()) {
                        item {
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                items(screenshots) { shot ->
                                    AsyncImage(
                                        modifier = Modifier
                                            .width(150.dp)
                                            .height(84.dp)
                                            .background(NevRed.PanelDeep)
                                            .clickable { preview = shot },
                                        model = shot.imageUrl,
                                        contentDescription = shot.title,
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        }
    }
}

/** Baris file gaya Hero. Satu file proyek: jenis rilis, nama, jumlah unduhan, umur, tombol Pasang. */
@Composable
private fun HeroAddonFile(
    version: PlatformVersion,
    installed: InstalledMod?,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val releaseType = remember(version) { version.platformReleaseType() }
    HeroBlock(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Row(
            modifier = Modifier.padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                modifier = Modifier
                    .border(1.dp, releaseType.color, nevShape(4.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                text = releaseType.name.take(1),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = releaseType.color
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = remember(version) { version.platformDisplayName() },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(releaseType.textRes) + "  ·  ⭳ " +
                            formatNumberByLocale(context, remember(version) { version.platformDownloadCount() }) +
                            "  ·  " + getTimeAgo(context = context, pastInstant = remember(version) { version.platformDatePublished() }),
                    style = MaterialTheme.typography.labelSmall,
                    color = NevRed.Muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (installed != null) {
                Icon(
                    modifier = Modifier.size(18.dp),
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = installed.versionName,
                    tint = NevRed.OnPanel
                )
            }
            HeroButton(
                text = stringResource(R.string.cyber_addon_install),
                icon = R.drawable.ic_download,
                primary = true,
                onClick = onClick
            )
        }
    }
}
