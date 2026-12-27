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

package com.movtery.zalithlauncher.ui.screens.content

import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Spacer
import androidx.compose.ui.draw.alpha
import androidx.compose.foundation.BorderStroke
import com.movtery.zalithlauncher.ui.components.FutRings
import com.movtery.zalithlauncher.ui.components.FutBar
import com.movtery.zalithlauncher.ui.components.FutButton
import com.movtery.zalithlauncher.ui.components.BackgroundCard
import com.movtery.zalithlauncher.ui.components.HeroBlock
import com.movtery.zalithlauncher.ui.components.HeroButton
import com.movtery.zalithlauncher.ui.components.HeroHeading
import androidx.compose.foundation.basicMarquee
import com.movtery.zalithlauncher.ui.theme.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import com.movtery.zalithlauncher.ui.androidText
import com.movtery.zalithlauncher.ui.screens.content.home.version.VersionCardDir
import com.movtery.zalithlauncher.ui.screens.content.home.version.VersionCardManager
import com.movtery.zalithlauncher.utils.string.getMessageOrToString
import kotlinx.coroutines.flow.map
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import coil3.compose.AsyncImage
import com.movtery.zalithlauncher.game.version.DropBackground
import com.movtery.zalithlauncher.ui.components.CyberButton
import com.movtery.zalithlauncher.ui.components.CyberPanel
import com.movtery.zalithlauncher.ui.screens.content.elements.CommonVersionInfoLayout
import com.movtery.zalithlauncher.ui.theme.NevRed
import com.movtery.zalithlauncher.ui.theme.nevShape
import com.movtery.zalithlauncher.ui.theme.NevGradientSurface
import android.os.Environment
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.nonInteractiveScrollbar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.movtery.zalithlauncher.R
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import com.movtery.zalithlauncher.ui.components.CyberCommand
import com.movtery.zalithlauncher.ui.components.CyberHexShape
import com.movtery.zalithlauncher.ui.components.CyberNumberTab
import com.movtery.zalithlauncher.ui.components.CyberSlantButton
import com.movtery.zalithlauncher.ui.components.cyberRings
import com.movtery.zalithlauncher.ui.screens.content.elements.VersionIconImage
import com.movtery.zalithlauncher.game.path.GamePathManager
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionComparator
import com.movtery.zalithlauncher.game.version.installed.VersionType
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.game.version.installed.cleanup.GameAssetCleaner
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.ui.activities.MainActivity
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.ui.components.AnimatedDirection
import com.movtery.zalithlauncher.ui.components.EdgeDirection
import com.movtery.zalithlauncher.ui.components.IconTextButton
import com.movtery.zalithlauncher.ui.components.MarqueeText
import com.movtery.zalithlauncher.ui.components.ScalingActionButton
import com.movtery.zalithlauncher.ui.components.ScalingLabel
import com.movtery.zalithlauncher.ui.components.animated
import com.movtery.zalithlauncher.ui.components.fadeEdge
import com.movtery.zalithlauncher.ui.components.rememberAnimatedContext
import com.movtery.zalithlauncher.ui.components.topBarWheelFallback
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.screens.content.elements.CleanupOperation
import com.movtery.zalithlauncher.ui.screens.content.elements.GamePathItemLayout
import com.movtery.zalithlauncher.ui.screens.content.elements.GamePathOperation
import com.movtery.zalithlauncher.ui.screens.content.elements.VersionCategory
import com.movtery.zalithlauncher.ui.screens.content.elements.VersionCategoryItem
import com.movtery.zalithlauncher.ui.screens.content.elements.VersionItemLayout
import com.movtery.zalithlauncher.ui.screens.content.elements.VersionsOperation
import com.movtery.zalithlauncher.ui.screens.content.elements.backgroundGlass
import com.movtery.zalithlauncher.ui.theme.cardColor
import com.movtery.zalithlauncher.ui.theme.onCardColor
import com.movtery.zalithlauncher.utils.canHandlePermission
import com.movtery.zalithlauncher.utils.checkStoragePermissions
import com.movtery.zalithlauncher.viewmodel.ErrorViewModel
import com.movtery.zalithlauncher.viewmodel.EventViewModel
import com.movtery.zalithlauncher.viewmodel.ScreenBackStackViewModel
import com.movtery.zalithlauncher.viewmodel.backgroundVisible
import com.movtery.zalithlauncher.viewmodel.sendKeepScreen
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.math.roundToInt

private class VersionsScreenViewModel : ViewModel() {
    /** 版本类别分类 */
    var versionCategory by mutableStateOf(VersionCategory.ALL)
        private set
    /** 重排序刷新key */
    var resortKey by mutableIntStateOf(0)
        private set

    /** 游戏路径相关操作 */
    var gamePathOperation by mutableStateOf<GamePathOperation>(GamePathOperation.None)

    /** 全部版本的数量 */
    var allVersionsCount by mutableIntStateOf(0)
    /** 原版版本数量 */
    var vanillaVersionsCount by mutableIntStateOf(0)
    /** 模组加载器版本数量 */
    var modloaderVersionsCount by mutableIntStateOf(0)

    fun startRefreshVersions() {
        if (!VersionsManager.isRefreshing.value) {
            VersionsManager.refresh("VersionsScreenViewModel.startRefreshVersions")
        }
    }

    private var currentJob: Job? = null
    private var mutex: Mutex = Mutex()

    /**
     * 变更当前版本列表的过滤类型
     */
    fun changeCategory(category: VersionCategory) {
        currentJob?.cancel()
        currentJob = viewModelScope.launch {
            mutex.withLock {
                this@VersionsScreenViewModel.versionCategory = category
            }
        }
    }

    /**
     * 重新排序当前版本列表
     */
    fun resortVersions() {
        resortKey++
    }

    /** 清理游戏文件操作 */
    var cleanupOperation by mutableStateOf<CleanupOperation>(CleanupOperation.None)

    /** 游戏无用资源清理者 */
    var cleaner by mutableStateOf<GameAssetCleaner?>(null)

    fun cleanUnusedFiles(
        onStart: () -> Unit = {},
        onStop: () -> Unit = {}
    ) {
        cleaner = GameAssetCleaner(
            scope = viewModelScope
        ).also {
            cleanupOperation = CleanupOperation.Clean
            it.start(
                onEnd = { count, size ->
                    cleaner = null
                    cleanupOperation = CleanupOperation.Success(count, size)
                    onStop()
                },
                onThrowable = { th ->
                    cleaner = null
                    cleanupOperation = CleanupOperation.Error(th)
                    onStop()
                }
            )
        }
        onStart()
    }

    fun cancelCleaner() {
        cleaner?.cancel()
        cleaner = null
        cleanupOperation = CleanupOperation.None
    }

    override fun onCleared() {
        cancelCleaner()
        currentJob?.cancel()
    }
}

@Composable
private fun rememberVersionViewModel() : VersionsScreenViewModel {
    return viewModel(
        key = NormalNavKey.VersionsManager.toString()
    ) {
        VersionsScreenViewModel()
    }
}

@Composable
private fun rememberVersions(
    versions: StateFlow<List<Version>>,
    viewModel: VersionsScreenViewModel,
): State<List<Version>> {
    val vers by versions.collectAsStateWithLifecycle()
    val category = viewModel.versionCategory
    val resortKey = viewModel.resortKey

    return remember(vers, category, resortKey) {
        derivedStateOf {
            viewModel.allVersionsCount = vers.size

            val vanillaVersions = vers
                .filter { ver -> ver.versionType == VersionType.VANILLA }
                .also { viewModel.vanillaVersionsCount = it.size }
            val modloaderVersions = vers
                .filter { ver -> ver.versionType == VersionType.MODLOADERS }
                .also { viewModel.modloaderVersionsCount = it.size }

            when (category) {
                VersionCategory.ALL -> vers
                VersionCategory.VANILLA -> vanillaVersions
                VersionCategory.MODLOADER -> modloaderVersions
            }.sortedWith(VersionComparator)
        }
    }
}

@Composable
fun VersionsManageScreen(
    backScreenViewModel: ScreenBackStackViewModel,
    navigateToVersions: (Version) -> Unit,
    navigateToExport: (Version) -> Unit,
    eventViewModel: EventViewModel,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit
) {
    val viewModel = rememberVersionViewModel()

    val versions by rememberVersions(VersionsManager.versions, viewModel)
    val currentVersion by VersionsManager.currentVersion.collectAsStateWithLifecycle()
    val isRefreshing by VersionsManager.isRefreshing.collectAsStateWithLifecycle()

    GamePathOperation(
        gamePathOperation = viewModel.gamePathOperation,
        changeState = { viewModel.gamePathOperation = it },
        submitError = submitError
    )

    BaseScreen(
        screenKey = NormalNavKey.VersionsManager,
        currentKey = backScreenViewModel.mainScreen.currentKey
    ) { isVisible ->
        val cyber = com.movtery.zalithlauncher.ui.theme.isModern()
        val openFileSelector: (String) -> Unit = { startPath ->
            backScreenViewModel.mainScreen.backStack.navigateToFileSelector(
                startPath = startPath,
                selectFile = false,
                saveKey = NormalNavKey.VersionsManager
            ) { path ->
                viewModel.gamePathOperation = GamePathOperation.AddNewPath(path)
            }
        }
        val hero = com.movtery.zalithlauncher.ui.theme.isBoxy()
        val futuristic = com.movtery.zalithlauncher.ui.theme.LocalNevStyle.current.futuristic
        if (cyber || hero || futuristic) {
            if (futuristic) {
                FuturisticVersionsLayout(
                    isVisible = isVisible,
                    isRefreshing = isRefreshing,
                    versions = versions,
                    currentVersion = currentVersion,
                    viewModel = viewModel,
                    openFileSelector = openFileSelector,
                    navigateToVersions = navigateToVersions,
                    navigateToExport = navigateToExport,
                    submitError = submitError,
                    onInstall = { backScreenViewModel.navigateToDownload() }
                )
            } else if (hero) {
                HeroVersionsLayout(
                    isVisible = isVisible,
                    isRefreshing = isRefreshing,
                    versions = versions,
                    currentVersion = currentVersion,
                    viewModel = viewModel,
                    openFileSelector = openFileSelector,
                    navigateToVersions = navigateToVersions,
                    navigateToExport = navigateToExport,
                    submitError = submitError,
                    onInstall = { backScreenViewModel.navigateToDownload() }
                )
            } else if (com.movtery.zalithlauncher.ui.theme.LocalNevStyle.current.cyber) {
                CyberHudVersionsLayout(
                    isVisible = isVisible,
                    isRefreshing = isRefreshing,
                    versions = versions,
                    currentVersion = currentVersion,
                    viewModel = viewModel,
                    openFileSelector = openFileSelector,
                    navigateToVersions = navigateToVersions,
                    navigateToExport = navigateToExport,
                    submitError = submitError,
                    onInstall = { backScreenViewModel.navigateToDownload() }
                )
            } else {
                CyberVersionsLayout(
                    isVisible = isVisible,
                    isRefreshing = isRefreshing,
                    versions = versions,
                    currentVersion = currentVersion,
                    viewModel = viewModel,
                    openFileSelector = openFileSelector,
                    navigateToVersions = navigateToVersions,
                    navigateToExport = navigateToExport,
                    submitError = submitError,
                    onInstall = { backScreenViewModel.navigateToDownload() }
                )
            }
            CleanupOperation(
                operation = viewModel.cleanupOperation,
                changeOperation = { viewModel.cleanupOperation = it },
                cleaner = viewModel.cleaner,
                onClean = {
                    viewModel.cleanUnusedFiles(
                        onStart = { eventViewModel.sendKeepScreen(true) },
                        onStop = { eventViewModel.sendKeepScreen(false) }
                    )
                },
                onCancel = {
                    viewModel.cancelCleaner()
                    eventViewModel.sendKeepScreen(false)
                },
                submitError = submitError
            )
            return@BaseScreen
        }
        Row {
            LeftMenu(
                isVisible = isVisible,
                isRefreshing = isRefreshing,
                swapToFileSelector = { path ->
                    backScreenViewModel.mainScreen.backStack.navigateToFileSelector(
                        startPath = path,
                        selectFile = false,
                        saveKey = NormalNavKey.VersionsManager
                    ) { path ->
                        viewModel.gamePathOperation = GamePathOperation.AddNewPath(path)
                    }
                },
                onCleanupGameFiles = {
                    if (viewModel.cleanupOperation == CleanupOperation.None) {
                        viewModel.cleanupOperation = CleanupOperation.Tip
                    }
                },
                changePathOperation = {
                    viewModel.gamePathOperation = it
                },
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(2.5f)
            )

            VersionsLayout(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(7.5f),
                isVisible = isVisible,
                isRefreshing = isRefreshing,
                versions = versions,
                currentVersion = currentVersion,
                versionCategory = viewModel.versionCategory,
                onCategoryChange = { viewModel.changeCategory(it) },
                allVersionsCount = viewModel.allVersionsCount,
                vanillaVersionsCount = viewModel.vanillaVersionsCount,
                modloaderVersionsCount = viewModel.modloaderVersionsCount,
                navigateToVersions = navigateToVersions,
                navigateToExport = navigateToExport,
                submitError = submitError,
                onRefresh = {
                    viewModel.startRefreshVersions()
                },
                onVersionPinned = {
                    viewModel.resortVersions()
                },
                onInstall = {
                    backScreenViewModel.navigateToDownload()
                }
            )

            CleanupOperation(
                operation = viewModel.cleanupOperation,
                changeOperation = { viewModel.cleanupOperation = it },
                cleaner = viewModel.cleaner,
                onClean = {
                    viewModel.cleanUnusedFiles(
                        onStart = {
                            eventViewModel.sendKeepScreen(true)
                        },
                        onStop = {
                            eventViewModel.sendKeepScreen(false)
                        }
                    )
                },
                onCancel = {
                    viewModel.cancelCleaner()
                    eventViewModel.sendKeepScreen(false)
                },
                submitError = submitError
            )
        }
    }
}

@Composable
private fun LeftMenu(
    isVisible: Boolean,
    isRefreshing: Boolean,
    swapToFileSelector: (path: String) -> Unit,
    onCleanupGameFiles: () -> Unit,
    changePathOperation: (GamePathOperation) -> Unit,
    modifier: Modifier = Modifier
) {
    val ctx = rememberAnimatedContext(isVisible = isVisible)

    Column(
        modifier = modifier.animated(ctx, from = AnimatedDirection.Left),
    ) {
        val gamePaths by GamePathManager.gamePathData.collectAsStateWithLifecycle()
        val currentPath by GamePathManager.currentPath.collectAsStateWithLifecycle()
        val context = LocalContext.current

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(
                start = 12.dp,
                top = 12.dp,
                bottom = 12.dp
            )
        ) {
            items(gamePaths, key = { it.id }) { pathItem ->
                GamePathItemLayout(
                    item = pathItem,
                    selected = currentPath == pathItem.path,
                    enabled = canHandlePermission,
                    onClick = {
                        if (!isRefreshing) { //避免频繁刷新，防止currentGameInfo意外重置
                            if (pathItem.id == GamePathManager.DEFAULT_ID) {
                                GamePathManager.saveDefaultPath()
                            } else {
                                (context as? MainActivity)?.let { activity ->
                                    checkStoragePermissions(
                                        activity = activity,
                                        message = activity.getString(R.string.versions_manage_game_storage_permissions),
                                        messageSdk30 = activity.getString(R.string.versions_manage_game_storage_permissions_sdk30),
                                        hasPermission = {
                                            GamePathManager.saveCurrentPath(pathItem.id)
                                        }
                                    )
                                }
                            }
                        }
                    },
                    onDelete = {
                        changePathOperation(GamePathOperation.DeletePath(pathItem))
                    },
                    onRename = {
                        changePathOperation(GamePathOperation.RenamePath(pathItem))
                    }
                )
            }
        }

        ScalingActionButton(
            modifier = Modifier
                .padding(start = 12.dp)
                .padding(top = 8.dp)
                .fillMaxWidth(),
            onClick = {
                (context as? MainActivity)?.let { activity ->
                    checkStoragePermissions(
                        activity = activity,
                        message = activity.getString(R.string.versions_manage_game_path_storage_permissions),
                        messageSdk30 = activity.getString(R.string.versions_manage_game_path_storage_permissions_sdk30),
                        hasPermission = {
                            swapToFileSelector(Environment.getExternalStorageDirectory().absolutePath)
                        }
                    )
                }
            },
            enabled = canHandlePermission
        ) {
            MarqueeText(text = stringResource(R.string.versions_manage_game_path_add_new))
        }

        ScalingActionButton(
            modifier = Modifier
                .padding(start = 12.dp, top = 8.dp, bottom = 12.dp)
                .fillMaxWidth(),
            onClick = onCleanupGameFiles
        ) {
            MarqueeText(text = stringResource(R.string.versions_manage_cleanup))
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun VersionsLayout(
    modifier: Modifier = Modifier,
    isVisible: Boolean,
    isRefreshing: Boolean,
    versions: List<Version>,
    currentVersion: Version?,
    versionCategory: VersionCategory,
    onCategoryChange: (VersionCategory) -> Unit,
    allVersionsCount: Int,
    vanillaVersionsCount: Int,
    modloaderVersionsCount: Int,
    navigateToVersions: (Version) -> Unit,
    navigateToExport: (Version) -> Unit,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit,
    onRefresh: () -> Unit,
    onVersionPinned: () -> Unit,
    onInstall: () -> Unit,
) {
    val ctx = rememberAnimatedContext(isVisible = isVisible)

    PullToRefreshBox(
        modifier = modifier.animated(ctx),
        isRefreshing = false,
        enabled = !isRefreshing,
        onRefresh = onRefresh
    ) {
        if (isRefreshing) { //版本正在刷新中
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                LoadingIndicator()
            }
        } else {
            var versionsOperation by remember { mutableStateOf<VersionsOperation>(VersionsOperation.None) }
            VersionsOperation(
                versionsOperation = versionsOperation,
                updateVersionsOperation = { versionsOperation = it },
                submitError = submitError
            )

            // 操作栏滚动吸附
            val density = LocalDensity.current
            val topAppBarState = rememberTopAppBarState()
            val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(topAppBarState)
            val headerTopPaddingPx = with(density) { 12.dp.toPx() }
            var headerHeightPx by remember { mutableIntStateOf(0) }

            // 操作栏阴影跟随滚动线性过渡
            val listState = rememberLazyListState()
            val listScrolledFraction = remember(listState, headerTopPaddingPx) {
                derivedStateOf {
                    if (listState.firstVisibleItemIndex > 0) 1f
                    else {
                        val rampPx = headerTopPaddingPx + (listState.layoutInfo.visibleItemsInfo.firstOrNull()?.size ?: 0)
                        (listState.firstVisibleItemScrollOffset / rampPx.coerceAtLeast(1f)).coerceIn(0f, 1f)
                    }
                }
            }
            val barShownFraction = remember(topAppBarState) {
                derivedStateOf { 1f - topAppBarState.collapsedFraction }
            }
            //背景可见时不使用阴影，因为卡片会半透明化
            val withShadow = !backgroundVisible()

            //悬浮操作栏的阴影在图层块内读取滚动比例，滚动时只更新图层不重组
            val barShape = MaterialTheme.shapes.large
            val barShadowModifier = Modifier.graphicsLayer {
                if (withShadow) {
                    shadowElevation = 5.dp.toPx() * listScrolledFraction.value * barShownFraction.value
                }
                shape = barShape
            }

            Box(modifier = Modifier.fillMaxSize()) {
                if (versions.isNotEmpty()) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .nestedScroll(scrollBehavior.nestedScrollConnection)
                            .topBarWheelFallback(topAppBarState)
                            .nonInteractiveScrollbar(
                                state = listState.scrollIndicatorState!!,
                                orientation = Orientation.Vertical,
                            )
                            .clipToBounds()
                            .topFade {
                                (headerHeightPx + headerTopPaddingPx + 80f) *
                                        listScrolledFraction.value *
                                        barShownFraction.value
                            },
                        contentPadding = PaddingValues(
                            start = 12.dp,
                            top = with(density) {
                                (headerHeightPx + topAppBarState.heightOffset).coerceAtLeast(0f).toDp()
                            },
                            end = 12.dp,
                            bottom = 12.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        state = listState,
                    ) {
                        items(versions, key = { it.toString() }) { version ->
                            VersionItemLayout(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .animateItem(),
                                version = version,
                                selected = version == currentVersion,
                                submitError = submitError,
                                onSelected = {
                                    if (version == currentVersion) return@VersionItemLayout
                                    if (!VersionsManager.saveVersion(version)) {
                                        //不允许选择无效版本
                                        versionsOperation = VersionsOperation.InvalidDelete(version)
                                    }
                                },
                                onSettingsClick = {
                                    navigateToVersions(version)
                                },
                                onRenameClick = { versionsOperation = VersionsOperation.Rename(version) },
                                onCopyClick = { versionsOperation = VersionsOperation.Copy(version) },
                                onExportClick = { navigateToExport(version) },
                                onDeleteClick = { versionsOperation = VersionsOperation.Delete(version) },
                                onPinned = onVersionPinned
                            )
                        }
                    }
                } else {
                    Box(modifier = Modifier.fillMaxSize()) {
                        ScalingLabel(
                            modifier = Modifier.align(Alignment.Center),
                            text = stringResource(R.string.versions_manage_no_versions)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .zIndex(1f)
                        .onSizeChanged {
                            headerHeightPx = it.height
                            topAppBarState.heightOffsetLimit = -it.height.toFloat()
                        }
                        .offset { IntOffset(x = 0, y = topAppBarState.heightOffset.roundToInt()) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                            .padding(all = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val blur = AllSettings.backgroundBlur.state
                        val cardColor = cardColor()

                        NevGradientSurface(
                            modifier = Modifier
                                .height(IntrinsicSize.Max)
                                .then(barShadowModifier),
                            color = cardColor,
                            contentColor = onCardColor(),
                            shape = MaterialTheme.shapes.large,
                            border = com.movtery.zalithlauncher.ui.theme.boxyBorder(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .backgroundGlass(blur, cardColor)
                                    .padding(all = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconTextButton(
                                    onClick = onRefresh,
                                    painter = painterResource(R.drawable.ic_refresh),
                                    contentDescription = stringResource(R.string.generic_refresh),
                                    text = stringResource(R.string.generic_refresh)
                                )
                                IconTextButton(
                                    onClick = onInstall,
                                    painter = painterResource(R.drawable.ic_download),
                                    contentDescription = stringResource(R.string.versions_manage_install_new),
                                    text = stringResource(R.string.versions_manage_install_new),
                                )
                            }
                        }

                        // 版本分类
                        NevGradientSurface(
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .height(IntrinsicSize.Max)
                                .then(barShadowModifier),
                            color = cardColor,
                            contentColor = onCardColor(),
                            shape = MaterialTheme.shapes.large,
                            border = com.movtery.zalithlauncher.ui.theme.boxyBorder(),
                        ) {
                            val scrollState = rememberScrollState()
                            Row(
                                modifier = Modifier
                                    .backgroundGlass(blur, cardColor)
                                    .fadeEdge(
                                        state = scrollState,
                                        length = 32.dp,
                                        direction = EdgeDirection.Horizontal
                                    )
                                    .horizontalScroll(state = scrollState)
                                    .padding(all = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                VersionCategoryItem(
                                    value = VersionCategory.ALL,
                                    versionsCount = allVersionsCount,
                                    selected = versionCategory == VersionCategory.ALL,
                                    onClick = { onCategoryChange(VersionCategory.ALL) }
                                )
                                VersionCategoryItem(
                                    value = VersionCategory.VANILLA,
                                    versionsCount = vanillaVersionsCount,
                                    selected = versionCategory == VersionCategory.VANILLA,
                                    onClick = { onCategoryChange(VersionCategory.VANILLA) }
                                )
                                VersionCategoryItem(
                                    value = VersionCategory.MODLOADER,
                                    versionsCount = modloaderVersionsCount,
                                    selected = versionCategory == VersionCategory.MODLOADER,
                                    onClick = { onCategoryChange(VersionCategory.MODLOADER) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * 在组件顶部绘制指定像素高度的线性渐隐；高度在绘制阶段读取，随滚动只触发重绘
 */
private fun Modifier.topFade(heightPx: () -> Float): Modifier = this
    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
    .drawWithContent {
        drawContent()
        val height = heightPx()
        if (height <= 0f) return@drawWithContent
        inset(
            left = 0f,
            top = 0f,
            right = 0f,
            bottom = (size.height - height).coerceAtLeast(0f)
        ) {
            drawRect(
                brush = TopFadeBrush,
                blendMode = BlendMode.DstOut
            )
        }
    }

/** 顶部渐隐使用的固定渐变 */
private val TopFadeBrush = Brush.verticalGradient(0f to Color.Black, 1f to Color.Transparent)
/** Daftar Versi gaya Hero: folder game di kiri, daftar versi berupa blok di kanan. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun HeroVersionsLayout(
    isVisible: Boolean,
    isRefreshing: Boolean,
    versions: List<Version>,
    currentVersion: Version?,
    viewModel: VersionsScreenViewModel,
    openFileSelector: (String) -> Unit,
    navigateToVersions: (Version) -> Unit,
    navigateToExport: (Version) -> Unit,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit,
    onInstall: () -> Unit
) {
    val ctx = rememberAnimatedContext(isVisible = isVisible)
    val context = LocalContext.current
    val gamePaths by GamePathManager.gamePathData.collectAsStateWithLifecycle()
    val currentPath by GamePathManager.currentPath.collectAsStateWithLifecycle()

    var versionsOperation by remember { mutableStateOf<VersionsOperation>(VersionsOperation.None) }
    VersionsOperation(
        versionsOperation = versionsOperation,
        updateVersionsOperation = { versionsOperation = it },
        submitError = submitError
    )

    val select: (Version) -> Unit = select@{ version ->
        if (version == currentVersion) return@select
        if (!VersionsManager.saveVersion(version)) {
            //不允许选择无效版本
            versionsOperation = VersionsOperation.InvalidDelete(version)
        }
    }
    val togglePin: (Version) -> Unit = { version ->
        runCatching {
            version.setPinnedAndSave(!version.pinnedState)
        }.onFailure { e ->
            submitError(
                ErrorViewModel.ThrowableMessage(
                    title = androidText(R.string.versions_config_failed_to_save),
                    message = androidText(e.getMessageOrToString())
                )
            )
        }.onSuccess {
            viewModel.resortVersions()
        }
    }
    val addFolder = {
        (context as? MainActivity)?.let { activity ->
            checkStoragePermissions(
                activity = activity,
                message = activity.getString(R.string.versions_manage_game_path_storage_permissions),
                messageSdk30 = activity.getString(R.string.versions_manage_game_path_storage_permissions_sdk30),
                hasPermission = {
                    openFileSelector(Environment.getExternalStorageDirectory().absolutePath)
                }
            )
        }
        Unit
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .animated(ctx),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        //folder game
        Column(
            modifier = Modifier.weight(2.6f).fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                items(gamePaths, key = { it.id }) { item ->
                    val notDefault = item.id != GamePathManager.DEFAULT_ID
                    HeroBlock(
                        modifier = Modifier.fillMaxWidth(),
                        selected = currentPath == item.path,
                        onClick = {
                            if (canHandlePermission && !isRefreshing) {
                                if (!notDefault) {
                                    GamePathManager.saveDefaultPath()
                                } else {
                                    (context as? MainActivity)?.let { activity ->
                                        checkStoragePermissions(
                                            activity = activity,
                                            message = activity.getString(R.string.versions_manage_game_storage_permissions),
                                            messageSdk30 = activity.getString(R.string.versions_manage_game_storage_permissions_sdk30),
                                            hasPermission = {
                                                GamePathManager.saveCurrentPath(item.id)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 12.dp, top = 4.dp, end = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (notDefault) item.title else stringResource(R.string.versions_manage_game_path_default),
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1
                                )
                                Text(
                                    modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE),
                                    text = item.path,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1
                                )
                            }
                            var expanded by remember { mutableStateOf(false) }
                            Box {
                                IconButton(
                                    enabled = notDefault,
                                    onClick = { expanded = true }
                                ) {
                                    Icon(
                                        modifier = Modifier.size(20.dp),
                                        painter = painterResource(R.drawable.ic_more_horiz),
                                        contentDescription = stringResource(R.string.generic_more)
                                    )
                                }
                                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                    DropdownMenuItem(
                                        text = { Text(text = stringResource(R.string.generic_rename)) },
                                        onClick = {
                                            viewModel.gamePathOperation = GamePathOperation.RenamePath(item)
                                            expanded = false
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(text = stringResource(R.string.generic_delete)) },
                                        onClick = {
                                            viewModel.gamePathOperation = GamePathOperation.DeletePath(item)
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
            HeroButton(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(R.string.versions_manage_game_path_add_new),
                icon = R.drawable.ic_add,
                primary = true,
                enabled = canHandlePermission,
                onClick = addFolder
            )
            HeroButton(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(R.string.versions_manage_cleanup),
                onClick = {
                    if (viewModel.cleanupOperation == CleanupOperation.None) {
                        viewModel.cleanupOperation = CleanupOperation.Tip
                    }
                }
            )
        }

        //daftar versi
        Column(
            modifier = Modifier.weight(7.4f).fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            HeroHeading(title = stringResource(R.string.versions_list_heading) + " · " + versions.size) {
                HeroButton(
                    text = null,
                    icon = R.drawable.ic_refresh,
                    description = stringResource(R.string.generic_refresh),
                    enabled = !isRefreshing,
                    onClick = { viewModel.startRefreshVersions() }
                )
                HeroButton(
                    text = stringResource(R.string.versions_manage_install_new),
                    icon = R.drawable.ic_download,
                    primary = true,
                    onClick = onInstall
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                listOf(
                    VersionCategory.ALL to viewModel.allVersionsCount,
                    VersionCategory.VANILLA to viewModel.vanillaVersionsCount,
                    VersionCategory.MODLOADER to viewModel.modloaderVersionsCount
                ).forEach { (category, count) ->
                    HeroButton(
                        text = stringResource(category.textRes) + " (" + count + ")",
                        primary = viewModel.versionCategory == category,
                        onClick = { viewModel.changeCategory(category) }
                    )
                }
            }
            PullToRefreshBox(
                modifier = Modifier.fillMaxWidth().weight(1f),
                isRefreshing = false,
                enabled = !isRefreshing,
                onRefresh = { viewModel.startRefreshVersions() }
            ) {
                when {
                    isRefreshing -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        LoadingIndicator()
                    }
                    versions.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        ScalingLabel(text = stringResource(R.string.versions_manage_no_versions))
                    }
                    else -> LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        items(versions, key = { it.toString() }) { version ->
                            HeroBlock(
                                modifier = Modifier.fillMaxWidth(),
                                selected = version == currentVersion,
                                onClick = { select(version) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 12.dp, top = 8.dp, end = 8.dp, bottom = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CommonVersionInfoLayout(
                                        modifier = Modifier.weight(1f),
                                        version = version
                                    )
                                    HeroButton(
                                        text = null,
                                        icon = if (version.pinnedState) R.drawable.ic_pinned_filled else R.drawable.ic_pinned_outlined,
                                        description = stringResource(R.string.versions_manage_pin),
                                        enabled = version.isValid(),
                                        onClick = { togglePin(version) }
                                    )
                                    HeroButton(
                                        text = null,
                                        icon = R.drawable.ic_settings_filled,
                                        description = stringResource(R.string.versions_manage_settings),
                                        enabled = version.isValid(),
                                        onClick = { navigateToVersions(version) }
                                    )
                                    CyberVersionMenu(
                                        version = version,
                                        onPin = { togglePin(version) },
                                        onRename = { versionsOperation = VersionsOperation.Rename(version) },
                                        onCopy = { versionsOperation = VersionsOperation.Copy(version) },
                                        onExport = { navigateToExport(version) },
                                        onDelete = { versionsOperation = VersionsOperation.Delete(version) }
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

/** Daftar Versi gaya Cyber: folder game dan filter di atas, versi terpilih besar, versi lain di samping. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CyberVersionsLayout(
    isVisible: Boolean,
    isRefreshing: Boolean,
    versions: List<Version>,
    currentVersion: Version?,
    viewModel: VersionsScreenViewModel,
    openFileSelector: (String) -> Unit,
    navigateToVersions: (Version) -> Unit,
    navigateToExport: (Version) -> Unit,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit,
    onInstall: () -> Unit
) {
    val ctx = rememberAnimatedContext(isVisible = isVisible)
    val context = LocalContext.current
    val gamePaths by GamePathManager.gamePathData.collectAsStateWithLifecycle()
    val currentPath by GamePathManager.currentPath.collectAsStateWithLifecycle()

    var versionsOperation by remember { mutableStateOf<VersionsOperation>(VersionsOperation.None) }
    VersionsOperation(
        versionsOperation = versionsOperation,
        updateVersionsOperation = { versionsOperation = it },
        submitError = submitError
    )

    val select: (Version) -> Unit = select@{ version ->
        if (version == currentVersion) return@select
        if (!VersionsManager.saveVersion(version)) {
            //不允许选择无效版本
            versionsOperation = VersionsOperation.InvalidDelete(version)
        }
    }
    val togglePin: (Version) -> Unit = { version ->
        runCatching {
            version.setPinnedAndSave(!version.pinnedState)
        }.onFailure { e ->
            submitError(
                ErrorViewModel.ThrowableMessage(
                    title = androidText(R.string.versions_config_failed_to_save),
                    message = androidText(e.getMessageOrToString())
                )
            )
        }.onSuccess {
            viewModel.resortVersions()
        }
    }
    val menu: @Composable (Version) -> Unit = { version ->
        CyberVersionMenu(
            version = version,
            onPin = { togglePin(version) },
            onRename = { versionsOperation = VersionsOperation.Rename(version) },
            onCopy = { versionsOperation = VersionsOperation.Copy(version) },
            onExport = { navigateToExport(version) },
            onDelete = { versionsOperation = VersionsOperation.Delete(version) }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .animated(ctx),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        //folder game + aksi
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                gamePaths.forEach { item ->
                    val notDefault = item.id != GamePathManager.DEFAULT_ID
                    CyberPanel(
                        selected = currentPath == item.path,
                        onClick = {
                            if (canHandlePermission && !isRefreshing) {
                                if (!notDefault) {
                                    GamePathManager.saveDefaultPath()
                                } else {
                                    (context as? MainActivity)?.let { activity ->
                                        checkStoragePermissions(
                                            activity = activity,
                                            message = activity.getString(R.string.versions_manage_game_storage_permissions),
                                            messageSdk30 = activity.getString(R.string.versions_manage_game_storage_permissions_sdk30),
                                            hasPermission = {
                                                GamePathManager.saveCurrentPath(item.id)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 12.dp, top = 3.dp, end = 3.dp, bottom = 3.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.widthIn(max = 150.dp)) {
                                Text(
                                    text = if (notDefault) item.title else stringResource(R.string.versions_manage_game_path_default),
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1
                                )
                                Text(
                                    modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE),
                                    text = item.path,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1
                                )
                            }
                            var expanded by remember { mutableStateOf(false) }
                            Box {
                                IconButton(
                                    modifier = Modifier.size(32.dp),
                                    enabled = notDefault,
                                    onClick = { expanded = true }
                                ) {
                                    Icon(
                                        modifier = Modifier.size(18.dp),
                                        painter = painterResource(R.drawable.ic_more_horiz),
                                        contentDescription = stringResource(R.string.generic_more)
                                    )
                                }
                                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                    DropdownMenuItem(
                                        text = { Text(text = stringResource(R.string.generic_rename)) },
                                        onClick = {
                                            viewModel.gamePathOperation = GamePathOperation.RenamePath(item)
                                            expanded = false
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(text = stringResource(R.string.generic_delete)) },
                                        onClick = {
                                            viewModel.gamePathOperation = GamePathOperation.DeletePath(item)
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
                CyberButton(
                    text = stringResource(R.string.versions_manage_game_path_add_new),
                    icon = R.drawable.ic_add,
                    enabled = canHandlePermission,
                    onClick = {
                        (context as? MainActivity)?.let { activity ->
                            checkStoragePermissions(
                                activity = activity,
                                message = activity.getString(R.string.versions_manage_game_path_storage_permissions),
                                messageSdk30 = activity.getString(R.string.versions_manage_game_path_storage_permissions_sdk30),
                                hasPermission = {
                                    openFileSelector(Environment.getExternalStorageDirectory().absolutePath)
                                }
                            )
                        }
                    }
                )
                CyberButton(
                    text = stringResource(R.string.versions_manage_cleanup),
                    onClick = {
                        if (viewModel.cleanupOperation == CleanupOperation.None) {
                            viewModel.cleanupOperation = CleanupOperation.Tip
                        }
                    }
                )
            }
        }

        //filter + segarkan + instal baru
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    VersionCategory.ALL to viewModel.allVersionsCount,
                    VersionCategory.VANILLA to viewModel.vanillaVersionsCount,
                    VersionCategory.MODLOADER to viewModel.modloaderVersionsCount
                ).forEach { (category, count) ->
                    CyberButton(
                        text = stringResource(category.textRes) + " (" + count + ")",
                        primary = viewModel.versionCategory == category,
                        onClick = { viewModel.changeCategory(category) }
                    )
                }
            }
            CyberButton(
                text = null,
                icon = R.drawable.ic_refresh,
                description = stringResource(R.string.generic_refresh),
                enabled = !isRefreshing,
                onClick = { viewModel.startRefreshVersions() }
            )
            CyberButton(
                text = stringResource(R.string.versions_manage_install_new),
                icon = R.drawable.ic_download,
                primary = true,
                onClick = onInstall
            )
        }

        PullToRefreshBox(
            modifier = Modifier.fillMaxWidth().weight(1f),
            isRefreshing = false,
            enabled = !isRefreshing,
            onRefresh = { viewModel.startRefreshVersions() }
        ) {
            val hero = versions.firstOrNull { it == currentVersion } ?: versions.firstOrNull()
            when {
                isRefreshing -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    LoadingIndicator()
                }
                hero == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    ScalingLabel(text = stringResource(R.string.versions_manage_no_versions))
                }
                else -> {
                    val others = versions.filter { it != hero }
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CyberHeroVersion(
                            modifier = Modifier.weight(if (others.isEmpty()) 1f else 1.3f).fillMaxHeight(),
                            version = hero,
                            selected = hero == currentVersion,
                            onSelect = { select(hero) },
                            onSettings = { navigateToVersions(hero) },
                            onPin = { togglePin(hero) },
                            menu = { menu(hero) }
                        )
                        if (others.isNotEmpty()) {
                            LazyColumn(
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(versions, key = { it.toString() }) { version ->
                                    CyberPanel(
                                        modifier = Modifier.fillMaxWidth(),
                                        //versi aktif tetap ada di daftar, ditandai warna utama
                                        selected = version == currentVersion,
                                        onClick = { select(version) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(start = 12.dp, top = 8.dp, end = 8.dp, bottom = 8.dp),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            CommonVersionInfoLayout(
                                                modifier = Modifier.weight(1f),
                                                version = version
                                            )
                                            CyberButton(
                                                text = null,
                                                icon = R.drawable.ic_settings_filled,
                                                description = stringResource(R.string.versions_manage_settings),
                                                enabled = version.isValid(),
                                                onClick = { navigateToVersions(version) }
                                            )
                                            menu(version)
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
}

/** Daftar Versi gaya Futuristik: folder di kiri, versi terpilih di atas cincin, daftar di kanan, bilah aksi di bawah. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun FuturisticVersionsLayout(
    isVisible: Boolean,
    isRefreshing: Boolean,
    versions: List<Version>,
    currentVersion: Version?,
    viewModel: VersionsScreenViewModel,
    openFileSelector: (String) -> Unit,
    navigateToVersions: (Version) -> Unit,
    navigateToExport: (Version) -> Unit,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit,
    onInstall: () -> Unit
) {
    val ctx = rememberAnimatedContext(isVisible = isVisible)
    val context = LocalContext.current
    val gamePaths by GamePathManager.gamePathData.collectAsStateWithLifecycle()
    val currentPath by GamePathManager.currentPath.collectAsStateWithLifecycle()

    var versionsOperation by remember { mutableStateOf<VersionsOperation>(VersionsOperation.None) }
    VersionsOperation(
        versionsOperation = versionsOperation,
        updateVersionsOperation = { versionsOperation = it },
        submitError = submitError
    )

    val select: (Version) -> Unit = select@{ version ->
        if (version == currentVersion) return@select
        if (!VersionsManager.saveVersion(version)) {
            //不允许选择无效版本
            versionsOperation = VersionsOperation.InvalidDelete(version)
        }
    }
    val togglePin: (Version) -> Unit = { version ->
        runCatching {
            version.setPinnedAndSave(!version.pinnedState)
        }.onFailure { e ->
            submitError(
                ErrorViewModel.ThrowableMessage(
                    title = androidText(R.string.versions_config_failed_to_save),
                    message = androidText(e.getMessageOrToString())
                )
            )
        }.onSuccess {
            viewModel.resortVersions()
        }
    }
    val menu: @Composable (Version) -> Unit = { version ->
        CyberVersionMenu(
            version = version,
            onPin = { togglePin(version) },
            onRename = { versionsOperation = VersionsOperation.Rename(version) },
            onCopy = { versionsOperation = VersionsOperation.Copy(version) },
            onExport = { navigateToExport(version) },
            onDelete = { versionsOperation = VersionsOperation.Delete(version) }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 8.dp, end = 12.dp, top = 4.dp, bottom = 10.dp)
            .animated(ctx),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            //folder game
            BackgroundCard(
                modifier = Modifier.weight(0.9f).fillMaxHeight(),
                shape = MaterialTheme.shapes.extraLarge
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        gamePaths.forEach { item ->
                            val notDefault = item.id != GamePathManager.DEFAULT_ID
                            val selected = currentPath == item.path
                            val accent = MaterialTheme.colorScheme.primary
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.large,
                                color = if (selected) accent.copy(alpha = 0.2f) else Color.Transparent,
                                border = BorderStroke(1.dp, accent.copy(alpha = if (selected) 1f else 0.4f)),
                        onClick = {
                            if (canHandlePermission && !isRefreshing) {
                                if (!notDefault) {
                                    GamePathManager.saveDefaultPath()
                                } else {
                                    (context as? MainActivity)?.let { activity ->
                                        checkStoragePermissions(
                                            activity = activity,
                                            message = activity.getString(R.string.versions_manage_game_storage_permissions),
                                            messageSdk30 = activity.getString(R.string.versions_manage_game_storage_permissions_sdk30),
                                            hasPermission = {
                                                GamePathManager.saveCurrentPath(item.id)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 12.dp, top = 6.dp, end = 2.dp, bottom = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (notDefault) item.title else stringResource(R.string.versions_manage_game_path_default),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                        Text(
                                            modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE),
                                            text = item.path,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                    }
                                    var expanded by remember { mutableStateOf(false) }
                                    Box {
                                        IconButton(
                                            modifier = Modifier.size(32.dp),
                                            enabled = notDefault,
                                            onClick = { expanded = true }
                                        ) {
                                            Icon(
                                                modifier = Modifier.size(18.dp),
                                                painter = painterResource(R.drawable.ic_more_horiz),
                                                contentDescription = stringResource(R.string.generic_more)
                                            )
                                        }
                                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                    DropdownMenuItem(
                                        text = { Text(text = stringResource(R.string.generic_rename)) },
                                        onClick = {
                                            viewModel.gamePathOperation = GamePathOperation.RenamePath(item)
                                            expanded = false
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(text = stringResource(R.string.generic_delete)) },
                                        onClick = {
                                            viewModel.gamePathOperation = GamePathOperation.DeletePath(item)
                                            expanded = false
                                        }
                                    )
                                }
                                    }
                                }
                            }
                        }
                    }
                    FutButton(
                        modifier = Modifier.fillMaxWidth(),
                        text = stringResource(R.string.versions_manage_game_path_add_new),
                        icon = R.drawable.ic_add,
                        enabled = canHandlePermission,
                    onClick = {
                        (context as? MainActivity)?.let { activity ->
                            checkStoragePermissions(
                                activity = activity,
                                message = activity.getString(R.string.versions_manage_game_path_storage_permissions),
                                messageSdk30 = activity.getString(R.string.versions_manage_game_path_storage_permissions_sdk30),
                                hasPermission = {
                                    openFileSelector(Environment.getExternalStorageDirectory().absolutePath)
                                }
                            )
                        }
                    }

                    )
                    FutButton(
                        modifier = Modifier.fillMaxWidth(),
                        text = stringResource(R.string.versions_manage_cleanup),
                        onClick = {
                            if (viewModel.cleanupOperation == CleanupOperation.None) {
                                viewModel.cleanupOperation = CleanupOperation.Tip
                            }
                        }
                    )
                }
            }

            //versi terpilih di atas cincin cahaya
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                currentVersion?.let { v ->
                    VersionIconImage(version = v, modifier = Modifier.size(84.dp))
                    FutRings(modifier = Modifier.fillMaxWidth().height(70.dp))
                    Text(
                        modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE),
                        text = v.getVersionName(),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                    Text(
                        modifier = Modifier.alpha(0.75f),
                        text = v.getVersionInfo()?.getInfoString().orEmpty(),
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1
                    )
                }
            }

            //daftar versi
            BackgroundCard(
                modifier = Modifier.weight(1.35f).fillMaxHeight(),
                shape = MaterialTheme.shapes.extraLarge
            ) {
                PullToRefreshBox(
                    modifier = Modifier.fillMaxSize(),
                    isRefreshing = false,
                    enabled = !isRefreshing,
                    onRefresh = { viewModel.startRefreshVersions() }
                ) {
                    when {
                        isRefreshing -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            LoadingIndicator()
                        }
                        versions.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            ScalingLabel(text = stringResource(R.string.versions_manage_no_versions))
                        }
                        else -> LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(versions, key = { it.toString() }) { version ->
                                val selected = version == currentVersion
                                val accent = MaterialTheme.colorScheme.primary
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = MaterialTheme.shapes.large,
                                    color = if (selected) accent.copy(alpha = 0.2f) else Color.Transparent,
                                    border = BorderStroke(1.dp, accent.copy(alpha = if (selected) 1f else 0.4f)),
                                    onClick = { select(version) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        androidx.compose.material3.RadioButton(
                                            selected = selected,
                                            onClick = { select(version) }
                                        )
                                        CommonVersionInfoLayout(
                                            modifier = Modifier.weight(1f),
                                            version = version
                                        )
                                        IconButton(
                                            modifier = Modifier.size(34.dp),
                                            enabled = version.isValid(),
                                            onClick = { togglePin(version) }
                                        ) {
                                            Icon(
                                                modifier = Modifier
                                                    .size(20.dp)
                                                    .alpha(if (version.pinnedState) 1f else 0.45f),
                                                painter = painterResource(R.drawable.ic_pinned_filled),
                                                contentDescription = stringResource(R.string.versions_manage_pin)
                                            )
                                        }
                                        IconButton(
                                            modifier = Modifier.size(34.dp),
                                            enabled = version.isValid(),
                                            onClick = { navigateToVersions(version) }
                                        ) {
                                            Icon(
                                                modifier = Modifier.size(20.dp),
                                                painter = painterResource(R.drawable.ic_settings_filled),
                                                contentDescription = stringResource(R.string.versions_manage_settings)
                                            )
                                        }
                                        menu(version)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        FutBar {
            FutButton(
                text = stringResource(R.string.generic_refresh),
                icon = R.drawable.ic_refresh,
                enabled = !isRefreshing,
                onClick = { viewModel.startRefreshVersions() }
            )
            FutButton(
                text = stringResource(R.string.versions_manage_install_new),
                icon = R.drawable.ic_download,
                primary = true,
                onClick = onInstall
            )
            Spacer(Modifier.width(12.dp))
            listOf(
                VersionCategory.ALL to viewModel.allVersionsCount,
                VersionCategory.VANILLA to viewModel.vanillaVersionsCount,
                VersionCategory.MODLOADER to viewModel.modloaderVersionsCount
            ).forEach { (category, count) ->
                FutButton(
                    text = stringResource(category.textRes) + " (" + count + ")",
                    primary = viewModel.versionCategory == category,
                    onClick = { viewModel.changeCategory(category) }
                )
            }
        }
    }
}

@Composable
private fun CyberHeroVersion(
    modifier: Modifier,
    version: Version,
    selected: Boolean,
    onSelect: () -> Unit,
    onSettings: () -> Unit,
    onPin: () -> Unit,
    menu: @Composable () -> Unit
) {
    val context = LocalContext.current
    val shape = nevShape(32.dp)
    val base = NevRed.PanelDeep
    val art = remember(version) {
        DropBackground.assetFor(context, version.getVersionInfo()?.minecraftVersion)
    }
    Box(
        modifier = modifier
            .clip(shape)
            .background(base)
            .border(1.dp, NevRed.OutlineBright, shape)
    ) {
        if (art != null) {
            AsyncImage(
                modifier = Modifier.fillMaxSize(),
                model = "file:///android_asset/$art",
                contentDescription = null,
                contentScale = ContentScale.Crop
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color.Transparent, base.copy(alpha = 0.95f))))
        )
        Column(
            modifier = Modifier.fillMaxSize().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.Bottom)
        ) {
            CyberPanel(modifier = Modifier.fillMaxWidth()) {
                CommonVersionInfoLayout(
                    modifier = Modifier.padding(10.dp),
                    version = version,
                    iconSize = 44.dp
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!selected) {
                    CyberButton(
                        text = stringResource(R.string.cyber_select),
                        icon = R.drawable.ic_check,
                        primary = true,
                        onClick = onSelect
                    )
                }
                CyberButton(
                    text = stringResource(R.string.versions_manage_settings),
                    icon = R.drawable.ic_settings_filled,
                    primary = selected,
                    enabled = version.isValid(),
                    onClick = onSettings
                )
                CyberButton(
                    text = null,
                    icon = if (version.pinnedState) R.drawable.ic_pinned_filled else R.drawable.ic_pinned_outlined,
                    description = stringResource(R.string.versions_manage_pin),
                    enabled = version.isValid(),
                    onClick = onPin
                )
                menu()
            }
        }
    }
}

/**
 * Daftar Versi khas Cyber (HUD): tab folder bernomor, daftar versi bernomor, inti heksagon,
 * dan semua aksi versi aktif sebagai daftar perintah.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CyberHudVersionsLayout(
    isVisible: Boolean,
    isRefreshing: Boolean,
    versions: List<Version>,
    currentVersion: Version?,
    viewModel: VersionsScreenViewModel,
    openFileSelector: (String) -> Unit,
    navigateToVersions: (Version) -> Unit,
    navigateToExport: (Version) -> Unit,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit,
    onInstall: () -> Unit
) {
    val ctx = rememberAnimatedContext(isVisible = isVisible)
    val context = LocalContext.current
    val gamePaths by GamePathManager.gamePathData.collectAsStateWithLifecycle()
    val currentPath by GamePathManager.currentPath.collectAsStateWithLifecycle()

    var versionsOperation by remember { mutableStateOf<VersionsOperation>(VersionsOperation.None) }
    VersionsOperation(
        versionsOperation = versionsOperation,
        updateVersionsOperation = { versionsOperation = it },
        submitError = submitError
    )

    val select: (Version) -> Unit = select@{ version ->
        if (version == currentVersion) return@select
        if (!VersionsManager.saveVersion(version)) {
            //不允许选择无效版本
            versionsOperation = VersionsOperation.InvalidDelete(version)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .animated(ctx),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        //tab folder bernomor + aksi
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                gamePaths.forEachIndexed { index, item ->
                    val notDefault = item.id != GamePathManager.DEFAULT_ID
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CyberNumberTab(
                            number = index + 1,
                            text = if (notDefault) item.title else stringResource(R.string.versions_manage_game_path_default),
                            selected = currentPath == item.path,
                            onClick = {
                                if (canHandlePermission && !isRefreshing) {
                                    if (!notDefault) {
                                        GamePathManager.saveDefaultPath()
                                    } else {
                                        (context as? MainActivity)?.let { activity ->
                                            checkStoragePermissions(
                                                activity = activity,
                                                message = activity.getString(R.string.versions_manage_game_storage_permissions),
                                                messageSdk30 = activity.getString(R.string.versions_manage_game_storage_permissions_sdk30),
                                                hasPermission = {
                                                    GamePathManager.saveCurrentPath(item.id)
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        )
                        if (notDefault) {
                            var expanded by remember { mutableStateOf(false) }
                            Box {
                                IconButton(
                                    modifier = Modifier.size(32.dp),
                                    onClick = { expanded = true }
                                ) {
                                    Icon(
                                        modifier = Modifier.size(18.dp),
                                        painter = painterResource(R.drawable.ic_more_horiz),
                                        contentDescription = stringResource(R.string.generic_more)
                                    )
                                }
                                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                    DropdownMenuItem(
                                        text = { Text(text = stringResource(R.string.generic_rename)) },
                                        onClick = {
                                            viewModel.gamePathOperation = GamePathOperation.RenamePath(item)
                                            expanded = false
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(text = stringResource(R.string.generic_delete)) },
                                        onClick = {
                                            viewModel.gamePathOperation = GamePathOperation.DeletePath(item)
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
                CyberSlantButton(
                    text = "+ " + stringResource(R.string.versions_manage_game_path_add_new),
                    enabled = canHandlePermission,
                    onClick = {
                        (context as? MainActivity)?.let { activity ->
                            checkStoragePermissions(
                                activity = activity,
                                message = activity.getString(R.string.versions_manage_game_path_storage_permissions),
                                messageSdk30 = activity.getString(R.string.versions_manage_game_path_storage_permissions_sdk30),
                                hasPermission = {
                                    openFileSelector(Environment.getExternalStorageDirectory().absolutePath)
                                }
                            )
                        }
                    }
                )
            }
            CyberSlantButton(
                text = stringResource(R.string.versions_manage_cleanup),
                onClick = {
                    if (viewModel.cleanupOperation == CleanupOperation.None) {
                        viewModel.cleanupOperation = CleanupOperation.Tip
                    }
                }
            )
            CyberSlantButton(
                text = "\u27F3",
                enabled = !isRefreshing,
                onClick = { viewModel.startRefreshVersions() }
            )
            CyberSlantButton(
                text = "+ " + stringResource(R.string.versions_manage_install_new),
                primary = true,
                onClick = onInstall
            )
        }
        //lokasi folder aktif
        Text(
            modifier = Modifier.fillMaxWidth().basicMarquee(iterations = Int.MAX_VALUE),
            text = currentPath,
            style = MaterialTheme.typography.labelSmall,
            color = NevRed.Muted,
            maxLines = 1
        )

        PullToRefreshBox(
            modifier = Modifier.fillMaxWidth().weight(1f),
            isRefreshing = false,
            enabled = !isRefreshing,
            onRefresh = { viewModel.startRefreshVersions() }
        ) {
            val active = versions.firstOrNull { it == currentVersion } ?: versions.firstOrNull()
            when {
                isRefreshing -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    LoadingIndicator()
                }
                active == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    ScalingLabel(text = stringResource(R.string.versions_manage_no_versions))
                }
                else -> Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LazyColumn(modifier = Modifier.weight(1.1f).fillMaxHeight()) {
                        itemsIndexed(versions, key = { _, v -> v.toString() }) { index, version ->
                            CyberHudVersionRow(
                                number = index + 1,
                                version = version,
                                selected = version == currentVersion,
                                onClick = { select(version) }
                            )
                        }
                    }
                    CyberHudCore(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        version = active,
                        selected = active == currentVersion,
                        onSelect = { select(active) }
                    )
                    CyberHudCommands(
                        modifier = Modifier.weight(0.9f).fillMaxHeight(),
                        version = active,
                        onSettings = { navigateToVersions(active) },
                        onPin = {
                            runCatching {
                                active.setPinnedAndSave(!active.pinnedState)
                            }.onFailure { e ->
                                submitError(
                                    ErrorViewModel.ThrowableMessage(
                                        title = androidText(R.string.versions_config_failed_to_save),
                                        message = androidText(e.getMessageOrToString())
                                    )
                                )
                            }.onSuccess {
                                viewModel.resortVersions()
                            }
                        },
                        onRename = { versionsOperation = VersionsOperation.Rename(active) },
                        onCopy = { versionsOperation = VersionsOperation.Copy(active) },
                        onExport = { navigateToExport(active) },
                        onDelete = { versionsOperation = VersionsOperation.Delete(active) }
                    )
                }
            }
        }

        //filter
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf(
                VersionCategory.ALL to viewModel.allVersionsCount,
                VersionCategory.VANILLA to viewModel.vanillaVersionsCount,
                VersionCategory.MODLOADER to viewModel.modloaderVersionsCount
            ).forEach { (category, count) ->
                CyberSlantButton(
                    text = stringResource(category.textRes) + " (" + count + ")",
                    primary = viewModel.versionCategory == category,
                    onClick = { viewModel.changeCategory(category) }
                )
            }
        }
    }
}

/** Keterangan singkat versi: versi Minecraft dan mod loader. */
@Composable
private fun cyberVersionSubtitle(version: Version): String {
    if (!version.isValid()) return stringResource(R.string.versions_manage_invalid)
    val info = version.getVersionInfo() ?: return ""
    val loaders = info.loaderInfos.joinToString(" \u00B7 ") { it.loader.displayName + " " + it.version }
    return if (loaders.isEmpty()) info.minecraftVersion else info.minecraftVersion + " \u00B7 " + loaders
}

@Composable
private fun CyberHudVersionRow(
    number: Int,
    version: Version,
    selected: Boolean,
    onClick: () -> Unit
) {
    val line = NevRed.Outline
    val accent = MaterialTheme.colorScheme.primary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (selected) Brush.horizontalGradient(listOf(accent.copy(alpha = 0.4f), Color.Transparent))
                else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
            )
            .clickable(onClick = onClick)
            .drawBehind {
                if (selected) drawRect(accent, size = Size(3.dp.toPx(), size.height))
                drawLine(
                    line, Offset(0f, size.height), Offset(size.width, size.height), 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 4.dp.toPx()))
                )
            }
            .padding(horizontal = 8.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "[" + number.toString().padStart(2, '0') + "]",
            style = MaterialTheme.typography.labelMedium,
            color = NevRed.AccentText
        )
        VersionIconImage(modifier = Modifier.size(26.dp), version = version)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE),
                text = version.getVersionName(),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = NevRed.OnPanel,
                maxLines = 1
            )
            Text(
                text = cyberVersionSubtitle(version),
                style = MaterialTheme.typography.labelSmall,
                color = NevRed.Muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (version.pinnedState) {
            Icon(
                modifier = Modifier.size(14.dp),
                painter = painterResource(R.drawable.ic_pinned_filled),
                contentDescription = stringResource(R.string.versions_manage_pin),
                tint = NevRed.AccentText
            )
        }
    }
}

/** Heksagon bergambar drop di dalam cincin HUD, dengan nama versi aktif. */
@Composable
private fun CyberHudCore(
    modifier: Modifier,
    version: Version,
    selected: Boolean,
    onSelect: () -> Unit
) {
    val context = LocalContext.current
    val art = remember(version) {
        DropBackground.assetFor(context, version.getVersionInfo()?.minecraftVersion)
    }
    BoxWithConstraints(modifier = modifier, contentAlignment = Alignment.Center) {
        val ring = minOf(maxWidth, maxHeight - if (selected) 52.dp else 92.dp).coerceIn(72.dp, 210.dp)
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier.size(ring).cyberRings(NevRed.OutlineBright),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(ring * 0.78f, ring * 0.68f)
                        .clip(CyberHexShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .padding(2.dp)
                        .clip(CyberHexShape)
                        .background(NevRed.PanelDeep),
                    contentAlignment = Alignment.Center
                ) {
                    if (art != null) {
                        AsyncImage(
                            modifier = Modifier.fillMaxSize(),
                            model = "file:///android_asset/$art",
                            contentDescription = null,
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        VersionIconImage(modifier = Modifier.size(ring * 0.32f), version = version)
                    }
                }
            }
            Text(
                modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE),
                text = version.getVersionName().uppercase(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                letterSpacing = 3.sp,
                color = NevRed.OnPanel,
                maxLines = 1
            )
            Text(
                text = cyberVersionSubtitle(version),
                style = MaterialTheme.typography.labelSmall,
                color = NevRed.Muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!selected) {
                CyberSlantButton(
                    text = stringResource(R.string.cyber_select),
                    primary = true,
                    onClick = onSelect
                )
            }
        }
    }
}

/** Semua aksi versi aktif (isi sama dengan menu ⋯). */
@Composable
private fun CyberHudCommands(
    modifier: Modifier,
    version: Version,
    onSettings: () -> Unit,
    onPin: () -> Unit,
    onRename: () -> Unit,
    onCopy: () -> Unit,
    onExport: () -> Unit,
    onDelete: () -> Unit
) {
    val cardExists by remember(version) {
        VersionCardManager.cards.map { states ->
            states.any {
                it.record.versionName == version.getVersionName() &&
                        it.record.dir == VersionCardDir.fromGameHome(version.getGameHome())
            }
        }
    }.collectAsStateWithLifecycle(
        VersionCardManager.hasCard(version.getVersionName(), version.getGameHome())
    )
    val valid = version.isValid()
    Column(modifier = modifier.verticalScroll(rememberScrollState())) {
        CyberCommand(1, stringResource(R.string.versions_manage_settings), onSettings, enabled = valid)
        CyberCommand(
            2,
            stringResource(R.string.versions_manage_pin) + if (version.pinnedState) " \u2713" else "",
            onPin,
            enabled = valid
        )
        CyberCommand(3, stringResource(R.string.generic_rename), onRename)
        CyberCommand(4, stringResource(R.string.generic_copy), onCopy)
        CyberCommand(5, stringResource(R.string.versions_export), onExport)
        CyberCommand(
            6,
            stringResource(R.string.home_add_version_card),
            { VersionCardManager.addCard(version) },
            enabled = valid && !cardExists
        )
        CyberCommand(7, stringResource(R.string.generic_delete), onDelete, danger = true)
    }
}

/** Menu ⋯ satu versi (isi sama dengan daftar biasa). */
@Composable
private fun CyberVersionMenu(
    version: Version,
    onPin: () -> Unit,
    onRename: () -> Unit,
    onCopy: () -> Unit,
    onExport: () -> Unit,
    onDelete: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val cardExists by remember(version) {
        VersionCardManager.cards.map { states ->
            states.any {
                it.record.versionName == version.getVersionName() &&
                        it.record.dir == VersionCardDir.fromGameHome(version.getGameHome())
            }
        }
    }.collectAsStateWithLifecycle(
        VersionCardManager.hasCard(version.getVersionName(), version.getGameHome())
    )
    Box {
        if (com.movtery.zalithlauncher.ui.theme.isBoxy()) {
            HeroButton(
                text = null,
                icon = R.drawable.ic_more_horiz,
                description = stringResource(R.string.generic_more),
                onClick = { expanded = true }
            )
        } else {
            CyberButton(
                text = null,
                icon = R.drawable.ic_more_horiz,
                description = stringResource(R.string.generic_more),
                onClick = { expanded = true }
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            @Composable
            fun item(textRes: Int, enabled: Boolean = true, onClick: () -> Unit) {
                DropdownMenuItem(
                    text = { Text(text = stringResource(textRes)) },
                    enabled = enabled,
                    onClick = {
                        onClick()
                        expanded = false
                    }
                )
            }
            item(R.string.versions_manage_pin, version.isValid(), onPin)
            item(R.string.generic_rename, onClick = onRename)
            item(R.string.generic_copy, onClick = onCopy)
            item(R.string.versions_export, onClick = onExport)
            item(R.string.home_add_version_card, version.isValid() && !cardExists) {
                VersionCardManager.addCard(version)
            }
            item(R.string.generic_delete, onClick = onDelete)
        }
    }
}
