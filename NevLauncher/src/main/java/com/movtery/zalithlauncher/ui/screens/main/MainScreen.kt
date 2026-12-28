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

package com.movtery.zalithlauncher.ui.screens.main

import com.movtery.zalithlauncher.ui.components.currentLook
import com.movtery.zalithlauncher.ui.components.UiLook
import androidx.compose.ui.draw.shadow
import com.movtery.zalithlauncher.ui.theme.glassAlpha
import com.movtery.zalithlauncher.ui.theme.nevGlow
import com.movtery.zalithlauncher.ui.theme.cyberBackdrop
import com.movtery.zalithlauncher.ui.theme.cyberScreenFrame
import com.movtery.zalithlauncher.ui.theme.liquidBackdrop
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import com.movtery.zalithlauncher.ui.theme.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.entryProvider
import com.movtery.zalithlauncher.BuildKeys
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.coroutine.TaskSystem
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.path.PathManager
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.ui.theme.NevRed
import com.movtery.zalithlauncher.ui.theme.nevShape
import com.movtery.zalithlauncher.ui.theme.nevPillShape
import com.movtery.zalithlauncher.ui.theme.NavRailSide
import com.movtery.zalithlauncher.ui.theme.LocalNevStyle
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.BorderStroke
import com.movtery.zalithlauncher.ui.AndroidStringText
import com.movtery.zalithlauncher.ui.androidText
import com.movtery.zalithlauncher.ui.components.BackgroundCard
import com.movtery.zalithlauncher.ui.components.CardTitleLayout
import com.movtery.zalithlauncher.ui.components.TextRailItem
import com.movtery.zalithlauncher.ui.guide.sendStartGuideOnce
import com.movtery.zalithlauncher.ui.screens.BackStackNavKey
import com.movtery.zalithlauncher.ui.screens.NavStateHost
import com.movtery.zalithlauncher.ui.screens.NestedNavDisplay
import com.movtery.zalithlauncher.ui.screens.NestedNavKey
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.screens.TitledNavKey
import com.movtery.zalithlauncher.ui.screens.content.AccountManageScreen
import com.movtery.zalithlauncher.ui.screens.content.DownloadScreen
import com.movtery.zalithlauncher.ui.screens.content.FileSelectorScreen
import com.movtery.zalithlauncher.ui.screens.content.LauncherScreen
import com.movtery.zalithlauncher.ui.screens.content.LicenseScreen
import com.movtery.zalithlauncher.ui.screens.content.LogViewScreen
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import com.movtery.zalithlauncher.ui.screens.content.DonateScreen
import com.movtery.zalithlauncher.ui.screens.content.MultiplayerScreen
import com.movtery.zalithlauncher.ui.screens.content.ServerHubScreen
import com.movtery.zalithlauncher.ui.screens.content.SettingsScreen
import com.movtery.zalithlauncher.ui.screens.content.VersionExportScreen
import com.movtery.zalithlauncher.ui.screens.content.VersionSettingsScreen
import com.movtery.zalithlauncher.ui.screens.content.VersionsManageScreen
import com.movtery.zalithlauncher.ui.screens.content.WebViewScreen
import com.movtery.zalithlauncher.ui.screens.content.addoninfo.AddonInfoScreen
import com.movtery.zalithlauncher.ui.screens.content.navigateToDownload
import com.movtery.zalithlauncher.ui.screens.navigateTo
import com.movtery.zalithlauncher.ui.screens.onBack
import com.movtery.zalithlauncher.ui.screens.rememberTransitionSpec
import com.movtery.zalithlauncher.ui.theme.backgroundColor
import com.movtery.zalithlauncher.ui.theme.cardColor
import com.movtery.zalithlauncher.ui.theme.festivals.FestivalTitleText
import com.movtery.zalithlauncher.ui.theme.onBackgroundColor
import com.movtery.zalithlauncher.ui.theme.onCardColor
import com.movtery.zalithlauncher.utils.animation.getAnimateTween
import com.movtery.zalithlauncher.utils.festival.LocalFestivals
import com.movtery.zalithlauncher.utils.file.formatFileSize
import com.movtery.zalithlauncher.viewmodel.ErrorViewModel
import com.movtery.zalithlauncher.viewmodel.EventViewModel
import com.movtery.zalithlauncher.viewmodel.LocalBackgroundViewModel
import com.movtery.zalithlauncher.viewmodel.ModifyVersionViewModel
import com.movtery.zalithlauncher.viewmodel.ModpackImportViewModel
import com.movtery.zalithlauncher.viewmodel.ScreenBackStackViewModel
import com.movtery.zalithlauncher.viewmodel.sendKeepScreen
import com.movtery.zalithlauncher.viewmodel.sendToast

@Composable
fun MainScreen(
    screenBackStackModel: ScreenBackStackViewModel,
    eventViewModel: EventViewModel,
    modpackImportViewModel: ModpackImportViewModel,
    modifyVersionViewModel: ModifyVersionViewModel,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit
) {
    //监控当前是否有任务正在进行
    var taskRunning by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        TaskSystem.tasksFlow.collect { tasks ->
            val noTasks = tasks.isEmpty()
            eventViewModel.sendKeepScreen(!noTasks)
            taskRunning = noTasks
        }
    }

    val isTaskMenuExpanded = AllSettings.launcherTaskMenuExpanded.state

    fun changeTasksExpandedState() {
        AllSettings.launcherTaskMenuExpanded.save(!isTaskMenuExpanded)
    }

    /** 回到主页面通用函数 */
    val toMainScreen: () -> Unit = {
        screenBackStackModel.mainScreen.clearWith(NormalNavKey.LauncherMain)
    }

    val mainScreenKey = screenBackStackModel.mainScreen.currentKey
    val inLauncherScreen = mainScreenKey == null || mainScreenKey is NormalNavKey.LauncherMain
    //beranda hero: layar penuh tanpa side rail; menu pindah jadi teks di bawah judul
    val heroLayout = AllSettings.launcherDesignStyle.state == com.movtery.zalithlauncher.ui.theme.DesignStyleType.HERO
    val heroHome = heroLayout && inLauncherScreen
    //beranda Cyber memenuhi layar (bingkai mentok atas); bar judul menumpang di atasnya tanpa garis HUD
    val cyberHome = LocalNevStyle.current.bottomDock && !heroLayout && inLauncherScreen

    val isBackgroundValid = LocalBackgroundViewModel.current?.isValid == true
    val launcherBackgroundOpacity = AllSettings.launcherBackgroundOpacity.state.toFloat() / 100f

    val backgroundColor = if (isBackgroundValid) {
        backgroundColor().copy(alpha = launcherBackgroundOpacity)
    } else backgroundColor()

    val railSide = AllSettings.launcherNavRailSide.state
    val floatingRail = LocalNevStyle.current.floatingRail
    //Futuristik: kolom kiri berisi panel pil (logo + menu berlabel), bukan rail ikon
    val futuristic = LocalNevStyle.current.futuristic
    //Cyber: menu navigasi berupa dock horizontal di bawah layar, bukan kolom samping
    val bottomDock = LocalNevStyle.current.bottomDock
    val hudStart = NevRed.GradientStart
    val hudEnd = NevRed.GradientEnd
    val toSettingsScreen: () -> Unit = {
        screenBackStackModel.mainScreen.removeAndNavigateTo(
            removes = screenBackStackModel.clearBeforeNavKeys,
            screenKey = screenBackStackModel.settingsScreen
        )
    }
    val toDownloadScreen: () -> Unit = { screenBackStackModel.navigateToDownload() }
    val toServerHubScreen: () -> Unit = {
        screenBackStackModel.mainScreen.removeAndNavigateTo(
            removes = screenBackStackModel.clearBeforeNavKeys,
            screenKey = NormalNavKey.ServerHub
        )
    }
    val toMultiplayerScreen: () -> Unit = {
        screenBackStackModel.mainScreen.removeAndNavigateTo(
            removes = screenBackStackModel.clearBeforeNavKeys,
            screenKey = NormalNavKey.Multiplayer
        )
    }
    val toDonateScreen: () -> Unit = {
        screenBackStackModel.mainScreen.removeAndNavigateTo(
            removes = screenBackStackModel.clearBeforeNavKeys,
            screenKey = NormalNavKey.Donate
        )
    }
    val openFileManager: () -> Unit = {
        eventViewModel.sendEvent(
            EventViewModel.Event.OpenFileManager(
                rootPath = PathManager.DIR_FILES_EXTERNAL.absolutePath
            )
        )
    }
    val installerReady by com.movtery.zalithlauncher.components.ComponentInstaller.ready.collectAsStateWithLifecycle()
    val playFromDock: () -> Unit = {
        if (installerReady) {
            eventViewModel.sendEvent(EventViewModel.Event.Launch.Game(null))
        } else {
            eventViewModel.sendToast(androidText(R.string.components_wait_toast))
        }
    }
    //Default: menu utama berupa dok melayang di bawah layar
    val nevDock = com.movtery.zalithlauncher.ui.theme.isNevDesign() && !bottomDock
    val rail: @Composable () -> Unit = {
    if (nevDock) {
        ModernDock(
            items = listOfNotNull(
                DockItem(stringResource(R.string.hero_nav_home), R.drawable.ic_home_filled, inLauncherScreen) { if (!inLauncherScreen) toMainScreen() },
                DockItem("File", R.drawable.ic_folder_filled, false, openFileManager),
                if (com.movtery.zalithlauncher.LiteMode.enabled) null else DockItem(stringResource(R.string.server_hub_title), R.drawable.ic_dns_outlined, mainScreenKey is NormalNavKey.ServerHub) { if (mainScreenKey !is NormalNavKey.ServerHub) toServerHubScreen() },
                DockItem(stringResource(R.string.terracotta), R.drawable.ic_group_filled, mainScreenKey is NormalNavKey.Multiplayer) { if (mainScreenKey !is NormalNavKey.Multiplayer) toMultiplayerScreen() },
                DockItem(stringResource(R.string.donate_menu), R.drawable.ic_favorite_filled, mainScreenKey is NormalNavKey.Donate) { if (mainScreenKey !is NormalNavKey.Donate) toDonateScreen() },
                DockItem(stringResource(R.string.generic_download), R.drawable.ic_download_2_filled, mainScreenKey is NestedNavKey.Download) { if (mainScreenKey !is NestedNavKey.Download) toDownloadScreen() },
                DockItem(stringResource(R.string.generic_setting), R.drawable.ic_settings_filled, mainScreenKey is NestedNavKey.Settings) { if (mainScreenKey !is NestedNavKey.Settings) toSettingsScreen() }
            )
        )
    } else SideRail(
        modifier = if (bottomDock) {
            Modifier.fillMaxWidth()
        } else {
            Modifier
                .fillMaxHeight()
                .width(if (futuristic) 168.dp else if (floatingRail) 92.dp else 84.dp)
        },
        futuristic = futuristic && !bottomDock,
        inHomeScreen = inLauncherScreen,
        toHomeScreen = toMainScreen,
        floating = floatingRail && !bottomDock,
        dock = bottomDock,
        onPlay = if (bottomDock) playFromDock else null,
        contentColor = onBackgroundColor(),
        inServerHubScreen = mainScreenKey is NormalNavKey.ServerHub,
        inMultiplayerScreen = mainScreenKey is NormalNavKey.Multiplayer,
        inDonateScreen = mainScreenKey is NormalNavKey.Donate,
        inDownloadScreen = mainScreenKey is NestedNavKey.Download,
        inSettingsScreen = mainScreenKey is NestedNavKey.Settings,
        toSettingsScreen = toSettingsScreen,
        toDownloadScreen = toDownloadScreen,
        toServerHubScreen = toServerHubScreen,
        toMultiplayerScreen = toMultiplayerScreen,
        toDonateScreen = toDonateScreen,
        openFileManager = openFileManager
    )
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = backgroundColor,
        contentColor = onBackgroundColor()
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .then(if (bottomDock) Modifier.cyberBackdrop(grid = false).cyberScreenFrame() else Modifier)
        ) {
        if (railSide == NavRailSide.START && !bottomDock && !heroLayout && !nevDock) rail()
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {
            val topBar: @Composable () -> Unit = {
            TopBar(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    ,
                mainScreenKey = mainScreenKey,
                inLauncherScreen = inLauncherScreen,
                showHomeButton = !heroLayout,
                //di beranda, logo + nama digeser mentok ke tepi kiri layar (di atas rail)
                titleStartShift = if (railSide == NavRailSide.START && !bottomDock && !heroLayout && !futuristic && !nevDock) {
                    -(if (floatingRail) 92.dp else 84.dp)
                } else 0.dp,
                taskRunning = taskRunning,
                isTasksExpanded = isTaskMenuExpanded,
                contentColor = onBackgroundColor(),
                onScreenBack = {
                    screenBackStackModel.mainScreen.backStack.removeFirstOrNull()
                },
                toMainScreen = toMainScreen,
                changeExpandedState = {
                    changeTasksExpandedState()
                },
            )
            }
            if (!heroHome && !cyberHome) {
                topBar()
                if (heroLayout) {
                    HeroTextNav(
                        toHome = toMainScreen,
                        toServer = toServerHubScreen,
                        toMultiplayer = toMultiplayerScreen,
                        toDonate = toDonateScreen,
                        toDownload = toDownloadScreen,
                        toSettings = toSettingsScreen,
                        inServer = mainScreenKey is NormalNavKey.ServerHub,
                        inMultiplayer = mainScreenKey is NormalNavKey.Multiplayer,
                        inDonate = mainScreenKey is NormalNavKey.Donate,
                        inDownload = mainScreenKey is NestedNavKey.Download,
                        inSettings = mainScreenKey is NestedNavKey.Settings
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                NavStateHost(rootKey = screenBackStackModel.mainScreen) {
                    NavigationUI(
                        modifier = Modifier.fillMaxSize(),
                        screenBackStackModel = screenBackStackModel,
                        toMainScreen = toMainScreen,
                        eventViewModel = eventViewModel,
                        modpackImportViewModel = modpackImportViewModel,
                        modifyVersionViewModel = modifyVersionViewModel,
                        submitError = submitError
                    )
                }

                if (cyberHome) {
                    Box(modifier = Modifier.align(Alignment.TopStart)) { topBar() }
                }

                if (heroHome) {
                    //beranda hero memenuhi layar; judul + menu teks menumpang di atasnya
                    Column(modifier = Modifier.align(Alignment.TopStart)) {
                        topBar()
                        //di atas latar foto/video: teks selalu putih
                        CompositionLocalProvider(LocalContentColor provides Color.White) {
                            HeroTextNav(
                                toHome = toMainScreen,
                                inHome = true,
                                toServer = toServerHubScreen,
                                toMultiplayer = toMultiplayerScreen,
                                toDonate = toDonateScreen,
                                toDownload = toDownloadScreen,
                                toSettings = toSettingsScreen
                            )
                        }
                    }
                }

                val styledTasks = currentLook() != UiLook.OTHER
                TaskMenu(
                    isExpanded = isTaskMenuExpanded,
                    modifier = if (styledTasks) {
                        //tata letak per gaya memakai seluruh area layar
                        Modifier.fillMaxSize()
                    } else {
                        Modifier
                            .fillMaxWidth(0.6f)
                            .widthIn(max = 460.dp)
                            .align(Alignment.Center)
                            .padding(all = 6.dp)
                    }
                ) {
                    changeTasksExpandedState()
                }
            }

            //beranda Cyber memakai karusel menu sendiri (CyberHome), jadi dock bawah hanya di layar lain
            if (bottomDock && !heroLayout && !inLauncherScreen) rail()
            if (nevDock && !heroLayout) rail()
        }
        if (railSide == NavRailSide.END && !bottomDock && !heroLayout && !nevDock) rail()
        }
    }
}

@Composable
private fun <E: TitledNavKey> TopBar(
    mainScreenKey: E?,
    inLauncherScreen: Boolean,
    taskRunning: Boolean,
    isTasksExpanded: Boolean,
    modifier: Modifier = Modifier,
    showHomeButton: Boolean = true,
    titleStartShift: androidx.compose.ui.unit.Dp = 0.dp,
    contentColor: Color,
    onScreenBack: () -> Unit,
    toMainScreen: () -> Unit,
    changeExpandedState: () -> Unit,
) {
    val festivals = LocalFestivals.current

    CompositionLocalProvider(
        LocalContentColor provides contentColor
    ) {
        ConstraintLayout(modifier = modifier) {
            val (backCenter, title, endButtons) = createRefs()

            val backDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher

            Row(
                modifier = Modifier
                    .constrainAs(backCenter) {
                        start.linkTo(parent.start)
                        top.linkTo(parent.top)
                        bottom.linkTo(parent.bottom)
                    }
                    .fillMaxHeight()
            ) {
                AnimatedVisibility(
                    visible = !inLauncherScreen
                ) {
                    Row(modifier = Modifier.fillMaxHeight()) {
                        Spacer(Modifier.width(12.dp))

                        //tombol kembali: bentuk, isi, dan garis tepi mengikuti tema desain aktif
                        val cyberBack = LocalNevStyle.current.cyber
                        val backShape = if (cyberBack) androidx.compose.foundation.shape.CircleShape else nevPillShape()
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterVertically)
                                .size(width = if (cyberBack) 36.dp else 46.dp, height = if (cyberBack) 36.dp else 34.dp)
                                .background(NevRed.Panel.glassAlpha(0.7f), backShape)
                                .border(1.dp, NevRed.Outline, backShape)
                                .clip(backShape)
                                .clickable {
                                    if (!inLauncherScreen) {
                                        //不在主屏幕时才允许返回
                                        backDispatcher?.onBackPressed() ?: run {
                                            onScreenBack()
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                modifier = Modifier.size(22.dp),
                                painter = painterResource(R.drawable.ic_arrow_back),
                                tint = NevRed.OnPanel,
                                contentDescription = stringResource(R.string.generic_back)
                            )
                        }

                    }
                }
            }
            val parentRes = mainScreenKey?.title
            val childRes = (mainScreenKey as? BackStackNavKey<*>)?.currentKey?.title

            Crossfade(
                modifier = Modifier.constrainAs(title) {
                    centerVerticallyTo(parent)
                    start.linkTo(backCenter.end, margin = 12.dp)
                },
                targetState = parentRes to childRes
            ) { (parent, child) ->
                val cyberTitle = LocalNevStyle.current.cyber
                val style = if (cyberTitle) MaterialTheme.typography.titleMedium.copy(letterSpacing = 4.sp, fontWeight = FontWeight.Bold)
                    else if (com.movtery.zalithlauncher.ui.theme.isNevDesign()) MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    else MaterialTheme.typography.titleMedium
                val softWarp = false
                val maxLines = 1

                if (parent == null && LocalNevStyle.current.futuristic) {
                    //Futuristik: logo sudah ada di kolom kiri; di sini cukup pil "Beranda"
                    val chipShape = nevPillShape()
                    Row(
                        modifier = Modifier
                            .background(NevRed.Panel.glassAlpha(0.6f), chipShape)
                            .border(BorderStroke(1.dp, NevRed.Outline), chipShape)
                            .padding(start = 4.dp, end = 14.dp, top = 3.dp, bottom = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(androidx.compose.foundation.shape.CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                modifier = Modifier.size(16.dp),
                                painter = painterResource(R.drawable.ic_home_filled),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                        Text(
                            text = stringResource(R.string.hero_nav_home),
                            style = style,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                } else if (parent == null && LocalNevStyle.current.cyber) {
                    //Cyber: logo + nama sudah ada di tengah beranda (CyberHome), jadi pojok kiri atas dikosongkan
                } else if (parent == null) {
                    Row(
                        modifier = Modifier.offset(x = titleStartShift),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        //logo Nev Launcher di sebelah kiri nama
                        Image(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(6.dp)),
                            painter = painterResource(R.drawable.img_nev_logo),
                            contentDescription = BuildKeys.LAUNCHER_NAME,
                            contentScale = ContentScale.Fit
                        )

                        if (festivals.isEmpty()) {
                            //"NEV" merah, sisanya putih, huruf besar tebal seperti referensi
                            val name = BuildKeys.LAUNCHER_NAME.trim()
                            val first = name.substringBefore(' ').uppercase()
                            val rest = name.substringAfter(' ', "").uppercase()
                            Text(
                                text = buildAnnotatedString {
                                    if (LocalNevStyle.current.cyber) {
                                        withStyle(SpanStyle(color = NevRed.GradientEnd)) { append("> ") }
                                    }
                                    withStyle(SpanStyle(color = NevRed.GradientStart)) { append(first) }
                                    if (rest.isNotEmpty()) append(" $rest")
                                    if (LocalNevStyle.current.cyber) {
                                        withStyle(SpanStyle(color = NevRed.GradientEnd)) { append("_") }
                                    }
                                },
                                style = style,
                                fontWeight = FontWeight.ExtraBold,
                                softWrap = softWarp,
                                maxLines = maxLines
                            )
                        } else {
                            FestivalTitleText(
                                festivals = festivals,
                                style = style,
                                maxLines = maxLines
                            )
                        }
                    }
                } else {
                    val titleText = if (child != null) {
                        androidText(parent, androidText(" - "), child)
                    } else {
                        parent
                    }

                    Column {
                        AndroidStringText(
                            text = titleText,
                            style = style,
                            softWrap = softWarp,
                            maxLines = maxLines
                        )
                        if (cyberTitle) {
                            //garis neon pendek di bawah judul halaman
                            Box(
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(width = 64.dp, height = 2.dp)
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .constrainAs(endButtons) {
                        top.linkTo(parent.top)
                        bottom.linkTo(parent.bottom)
                        end.linkTo(parent.end, margin = 12.dp)
                    },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AnimatedVisibility(
                    visible = !(isTasksExpanded || taskRunning),
                    enter = slideInVertically(
                        initialOffsetY = { -50 }
                    ) + fadeIn(),
                    exit = slideOutVertically(
                        targetOffsetY = { -50 }
                    ) + fadeOut()
                ) {
                    Row(
                        modifier = Modifier
                            .clip(shape = MaterialTheme.shapes.large)
                            .clickable { changeExpandedState() }
                            .padding(all = 8.dp)
                            .width(120.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LinearProgressIndicator(modifier = Modifier.weight(1f))
                        Icon(
                            modifier = Modifier.size(22.dp),
                            painter = painterResource(R.drawable.ic_assignment_filled),
                            contentDescription = stringResource(R.string.main_task_menu)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SideRail(
    modifier: Modifier = Modifier,
    contentColor: Color,
    inServerHubScreen: Boolean,
    inMultiplayerScreen: Boolean,
    inDonateScreen: Boolean,
    inDownloadScreen: Boolean,
    inSettingsScreen: Boolean,
    toSettingsScreen: () -> Unit,
    toDownloadScreen: () -> Unit,
    toServerHubScreen: () -> Unit,
    toMultiplayerScreen: () -> Unit,
    toDonateScreen: () -> Unit,
    openFileManager: () -> Unit,
    floating: Boolean = false,
    dock: Boolean = false,
    futuristic: Boolean = false,
    inHomeScreen: Boolean = false,
    toHomeScreen: () -> Unit = {},
    onPlay: (() -> Unit)? = null,
) {
    val railItems: @Composable () -> Unit = {
            SideRailItem(
                selected = inHomeScreen,
                painter = painterResource(R.drawable.ic_home_filled),
                text = stringResource(R.string.hero_nav_home),
                onClick = { if (!inHomeScreen) toHomeScreen() }
            )
            SideRailItem(
                selected = false,
                painter = painterResource(R.drawable.ic_folder_filled),
                text = "File",
                onClick = openFileManager
            )
            if (!com.movtery.zalithlauncher.LiteMode.enabled) SideRailItem(
                selected = inServerHubScreen,
                painter = painterResource(R.drawable.ic_dns_outlined),
                text = stringResource(R.string.server_hub_title),
                onClick = { if (!inServerHubScreen) toServerHubScreen() }
            )
            SideRailItem(
                selected = inMultiplayerScreen,
                painter = painterResource(R.drawable.ic_group_filled),
                text = stringResource(R.string.terracotta),
                onClick = { if (!inMultiplayerScreen) toMultiplayerScreen() }
            )
            SideRailItem(
                selected = inDonateScreen,
                painter = painterResource(R.drawable.ic_favorite_filled),
                text = stringResource(R.string.donate_menu),
                onClick = { if (!inDonateScreen) toDonateScreen() }
            )
            SideRailItem(
                selected = inDownloadScreen,
                painter = painterResource(R.drawable.ic_download_2_filled),
                text = stringResource(R.string.generic_download),
                onClick = { if (!inDownloadScreen) toDownloadScreen() }
            )
            SideRailItem(
                selected = inSettingsScreen,
                painter = painterResource(R.drawable.ic_settings_filled),
                text = stringResource(R.string.generic_setting),
                onClick = { if (!inSettingsScreen) toSettingsScreen() }
            )
    }

    CompositionLocalProvider(LocalContentColor provides contentColor) {
        if (futuristic) {
            FuturisticRail(
                modifier = modifier,
                inHomeScreen = inHomeScreen,
                inServerHubScreen = inServerHubScreen,
                inMultiplayerScreen = inMultiplayerScreen,
                inDonateScreen = inDonateScreen,
                inDownloadScreen = inDownloadScreen,
                inSettingsScreen = inSettingsScreen,
                toHomeScreen = toHomeScreen,
                toSettingsScreen = toSettingsScreen,
                toDownloadScreen = toDownloadScreen,
                toServerHubScreen = toServerHubScreen,
                toMultiplayerScreen = toMultiplayerScreen,
                toDonateScreen = toDonateScreen,
                openFileManager = openFileManager
            )
        } else if (dock) {
            //Cyber: nav pil di bawah tengah ala beranda baru: panah pindah halaman, tombol Beranda, pil nama halaman, tombol main kecil
            data class Dest(val label: String, val icon: Int, val selected: Boolean, val go: () -> Unit)
            val dests = listOfNotNull(
                if (com.movtery.zalithlauncher.LiteMode.enabled) null
                else Dest(stringResource(R.string.server_hub_title), R.drawable.ic_dns_outlined, inServerHubScreen) { toServerHubScreen() },
                Dest(stringResource(R.string.terracotta), R.drawable.ic_group_filled, inMultiplayerScreen) { toMultiplayerScreen() },
                Dest(stringResource(R.string.donate_menu), R.drawable.ic_favorite_filled, inDonateScreen) { toDonateScreen() },
                Dest(stringResource(R.string.generic_download), R.drawable.ic_download_2_filled, inDownloadScreen) { toDownloadScreen() },
                Dest(stringResource(R.string.generic_setting), R.drawable.ic_settings_filled, inSettingsScreen) { toSettingsScreen() },
                Dest("File", R.drawable.ic_folder_filled, false) { openFileManager() },
            )
            val cur = dests.indexOfFirst { it.selected }
            val neon = MaterialTheme.colorScheme.primary
            val glass = Color(0xFF05080F).copy(alpha = 0.62f)
            val goTo: (Int) -> Unit = { d ->
                val n = dests.size
                val next = if (cur < 0) (if (d > 0) 0 else n - 1) else (cur + d + n) % n
                dests[next].go()
            }
            Box(
                modifier = modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    com.movtery.zalithlauncher.ui.screens.content.CyberRoundButton(R.drawable.ic_keyboard_arrow_left, glass, neon, onClick = { goTo(-1) })
                    com.movtery.zalithlauncher.ui.screens.content.CyberRoundButton(R.drawable.ic_home_filled, glass, neon, onClick = { if (!inHomeScreen) toHomeScreen() })
                    Row(
                        modifier = Modifier
                            .width(190.dp)
                            .height(38.dp)
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .background(neon.copy(alpha = 0.25f))
                            .border(1.dp, neon.copy(alpha = 0.75f), androidx.compose.foundation.shape.CircleShape),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        val d = dests.getOrNull(cur)
                        if (d != null) {
                            Icon(
                                modifier = Modifier.size(16.dp),
                                painter = painterResource(d.icon),
                                contentDescription = null,
                                tint = neon
                            )
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(
                            text = d?.label ?: stringResource(R.string.hero_nav_home),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                    com.movtery.zalithlauncher.ui.screens.content.CyberRoundButton(R.drawable.ic_keyboard_arrow_right, glass, neon, onClick = { goTo(1) })
                    if (onPlay != null) {
                        com.movtery.zalithlauncher.ui.screens.content.CyberRoundButton(R.drawable.ic_play_arrow_filled, glass, neon, onClick = onPlay)
                    }
                }
            }
        } else if (floating) {
            //kapsul kaca melayang di tengah; label menu tetap tampil
            val capsule = nevShape(26.dp)
            Box(
                modifier = modifier.padding(start = 4.dp, end = 4.dp, top = 44.dp, bottom = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .border(
                            BorderStroke(
                                1.dp,
                                Brush.verticalGradient(
                                    listOf(NevRed.OutlineBright.copy(alpha = 0.85f), NevRed.Outline)
                                )
                            ),
                            capsule
                        )
                        .background(NevRed.Panel.glassAlpha(0.72f), capsule)
                        .padding(all = 6.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    content = { railItems() }
                )
            }
        } else {
            Column(
                modifier = modifier
                    .padding(top = 52.dp, bottom = 12.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                content = { railItems() }
            )
        }
    }
}

@Composable
private fun SideRailItem(
    selected: Boolean,
    painter: Painter,
    text: String,
    onClick: () -> Unit
) {
    val cyber = LocalNevStyle.current.cyber
    val neon = MaterialTheme.colorScheme.primary
    val tint = when {
        selected && cyber -> neon
        selected -> NevRed.OnGradient
        else -> LocalContentColor.current
    }
    val selectedBrush = NevRed.GradientDiagonal
    val itemShape = nevShape(18.dp)
    //ikon di atas, label di bawah; item terpilih berlatar pil bergradasi
    Column(
        modifier = Modifier
            .width(72.dp)
            .then(if (selected) Modifier.nevGlow(itemShape, 10.dp, 0.9f) else Modifier)
            .clip(itemShape)
            .then(
                when {
                    //Cyber: item aktif = kotak neon berbingkai + garis terang di bawah, bukan blok gradasi
                    selected && cyber -> Modifier
                        .background(neon.copy(alpha = 0.14f))
                        .border(1.dp, neon, itemShape)
                        .drawBehind {
                            drawLine(
                                color = neon,
                                start = Offset(size.width * 0.2f, size.height - 1.dp.toPx()),
                                end = Offset(size.width * 0.8f, size.height - 1.dp.toPx()),
                                strokeWidth = 3.dp.toPx()
                            )
                        }
                    selected -> Modifier.background(selectedBrush)
                    else -> Modifier
                }
            )
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(
            modifier = Modifier.size(26.dp),
            painter = painter,
            contentDescription = text,
            tint = tint
        )
        Text(
            text = if (cyber) text.uppercase() else text,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun TopBarRailItem(
    selected: Boolean,
    painter: Painter,
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    textStyle: TextStyle = MaterialTheme.typography.labelMedium
) {
    TextRailItem(
        modifier = modifier,
        onClick = onClick,
        text = {
            AnimatedVisibility(visible = selected) {
                Row {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = text,
                        style = textStyle
                    )
                }
            }
        },
        icon = {
            Icon(
                painter = painter,
                contentDescription = text
            )
        },
        selected = selected,
        selectedPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        unSelectedPadding = PaddingValues(all = 8.dp),
    )
}

@Composable
private fun NavigationUI(
    modifier: Modifier = Modifier,
    screenBackStackModel: ScreenBackStackViewModel,
    toMainScreen: () -> Unit,
    eventViewModel: EventViewModel,
    modpackImportViewModel: ModpackImportViewModel,
    modifyVersionViewModel: ModifyVersionViewModel,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit
) {
    val backStack = screenBackStackModel.mainScreen.backStack
    val currentKey = backStack.lastOrNull()

    LaunchedEffect(currentKey) {
        screenBackStackModel.mainScreen.currentKey = currentKey
    }

    if (backStack.isNotEmpty()) {
        /** 导航至版本详细信息屏幕 */
        val navigateToVersions: (Version) -> Unit = { version ->
            screenBackStackModel.mainScreen.navigateTo(
                screenKey = NestedNavKey.VersionSettings(version),
                useClassEquality = true
            )
        }
        /** 导航至整合包导出屏幕 */
        val navigateToExport: (Version) -> Unit = { version ->
            screenBackStackModel.mainScreen.removeAndNavigateTo(
                remove = NestedNavKey.VersionSettings::class,
                screenKey = NestedNavKey.VersionExport(version),
                useClassEquality = true
            )
        }

        NestedNavDisplay(
            ownerKey = screenBackStackModel.mainScreen,
            backStack = backStack,
            modifier = modifier,
            onBack = {
                onBack(backStack)
            },
            transitionSpec = rememberTransitionSpec(),
            popTransitionSpec = rememberTransitionSpec(),
            entryProvider = entryProvider {
                entry<NormalNavKey.LauncherMain> {
                    LauncherScreen(
                        backStackViewModel = screenBackStackModel,
                        navigateToVersions = navigateToVersions,
                        onLaunchGame = { version ->
                            eventViewModel.sendEvent(
                                EventViewModel.Event.Launch.Game(version)
                            )
                        },
                        onQuickPlayServer = { version, address ->
                            val target = (version ?: VersionsManager.currentVersion.value)?.takeIf { it.isValid() }
                            if (target != null) {
                                eventViewModel.sendEvent(
                                    EventViewModel.Event.Launch.PlayServer(target, address)
                                )
                            } else {
                                eventViewModel.sendToast(androidText(R.string.game_launch_no_version))
                                screenBackStackModel.mainScreen.navigateTo(NormalNavKey.VersionsManager)
                            }
                        },
                        onOpenLink = {
                            eventViewModel.sendEvent(EventViewModel.Event.OpenLink(it))
                        },
                        onOpenFileManager = {
                            eventViewModel.sendEvent(
                                EventViewModel.Event.OpenFileManager(
                                    rootPath = PathManager.DIR_FILES_EXTERNAL.absolutePath
                                )
                            )
                        },
                        startGuideOnce = { keys ->
                            eventViewModel.sendStartGuideOnce(keys)
                        }
                    )
                }
                entry<NestedNavKey.Settings> { key ->
                    SettingsScreen(
                        key = key,
                        backStackViewModel = screenBackStackModel,
                        openLicenseScreen = { raw ->
                            backStack.navigateTo(NormalNavKey.License(raw))
                        },
                        eventViewModel = eventViewModel,
                        submitError = submitError
                    )
                }
                entry<NormalNavKey.License> { key ->
                    LicenseScreen(
                        key = key,
                        backStackViewModel = screenBackStackModel
                    )
                }
                entry<NormalNavKey.AccountManager> { key ->
                    AccountManageScreen(
                        key = key,
                        backStackViewModel = screenBackStackModel,
                        backToMainScreen = toMainScreen,
                        openLink = { url ->
                            eventViewModel.sendEvent(EventViewModel.Event.OpenLink(url))
                        },
                        eventViewModel = eventViewModel,
                        submitError = submitError
                    )
                }
                entry<NormalNavKey.WebScreen> { key ->
                    WebViewScreen(
                        key = key,
                        backStackViewModel = screenBackStackModel,
                        eventViewModel = eventViewModel
                    )
                }
                entry<NormalNavKey.VersionsManager> {
                    VersionsManageScreen(
                        backScreenViewModel = screenBackStackModel,
                        navigateToVersions = navigateToVersions,
                        navigateToExport = navigateToExport,
                        eventViewModel = eventViewModel,
                        submitError = submitError
                    )
                }
                entry<NormalNavKey.FileSelector> { key ->
                    FileSelectorScreen(
                        key = key,
                        backScreenViewModel = screenBackStackModel
                    ) {
                        backStack.removeLastOrNull()
                    }
                }
                entry<NestedNavKey.VersionSettings> { key ->
                    VersionSettingsScreen(
                        key = key,
                        modifyViewModel = modifyVersionViewModel,
                        backScreenViewModel = screenBackStackModel,
                        backToMainScreen = toMainScreen,
                        onExportModpack = {
                            navigateToExport(key.version)
                        },
                        eventViewModel = eventViewModel,
                        submitError = submitError
                    )
                }
                entry<NestedNavKey.VersionExport> { key ->
                    VersionExportScreen(
                        key = key,
                        backScreenViewModel = screenBackStackModel,
                        eventViewModel = eventViewModel,
                        backToMainScreen = toMainScreen
                    )
                }
                entry<NestedNavKey.Download> { key ->
                    DownloadScreen(
                        key = key,
                        backScreenViewModel = screenBackStackModel,
                        eventViewModel = eventViewModel,
                        modpackImportViewModel = modpackImportViewModel,
                        submitError = submitError
                    )
                }
                entry<NestedNavKey.AddonInfo> { key ->
                    AddonInfoScreen(
                        key = key,
                        mainScreenKey = screenBackStackModel.mainScreen.currentKey,
                        addonInfoScreenKey = key.currentKey,
                        eventViewModel = eventViewModel,
                        submitError = submitError,
                    )
                }
                entry<NormalNavKey.ServerHub> {
                    ServerHubScreen(
                        backScreenViewModel = screenBackStackModel,
                        onQuickPlay = { version, address ->
                            val target = (version ?: VersionsManager.currentVersion.value)?.takeIf { it.isValid() }
                            if (target != null) {
                                eventViewModel.sendEvent(
                                    EventViewModel.Event.Launch.PlayServer(target, address)
                                )
                            } else {
                                eventViewModel.sendToast(androidText(R.string.game_launch_no_version))
                                screenBackStackModel.mainScreen.navigateTo(NormalNavKey.VersionsManager)
                            }
                        }
                    )
                }
                entry<NormalNavKey.Multiplayer> {
                    MultiplayerScreen(
                        backScreenViewModel = screenBackStackModel,
                        eventViewModel = eventViewModel
                    )
                }
                entry<NormalNavKey.Donate> {
                    DonateScreen(
                        backScreenViewModel = screenBackStackModel,
                        eventViewModel = eventViewModel
                    )
                }
                entry<NormalNavKey.LogView> { key ->
                    LogViewScreen(
                        key = key,
                        backStackViewModel = screenBackStackModel,
                    )
                }
            }
        )
    } else {
        Box(modifier)
    }
}

@Composable
private fun TaskMenu(
    isExpanded: Boolean,
    modifier: Modifier = Modifier,
    changeExpandedState: () -> Unit = {}
) {
    val tasks by TaskSystem.tasksFlow.collectAsStateWithLifecycle()
    val show = isExpanded && tasks.isNotEmpty()

    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    AnimatedVisibility(
        modifier = modifier,
        enter = scaleIn(initialScale = 0.9f, animationSpec = getAnimateTween()) + fadeIn(),
        exit = scaleOut(targetScale = 0.9f, animationSpec = getAnimateTween()) + fadeOut(),
        visible = show
    ) {
        val look = currentLook()
        if (look != UiLook.OTHER) {
            StyledTaskMenu(look = look, tasks = tasks, onCollapse = changeExpandedState)
            return@AnimatedVisibility
        }
        BackgroundCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = 6.dp),
            influencedByBackground = false,
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(
                containerColor = backgroundColor(),
                contentColor = onBackgroundColor()
            ),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp)
        ) {
            Column {
                CardTitleLayout(blur = 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .padding(top = 8.dp, bottom = 4.dp)
                    ) {
                        IconButton(
                            modifier = Modifier
                                .size(28.dp)
                                .align(Alignment.CenterStart),
                            onClick = changeExpandedState
                        ) {
                            Icon(
                                modifier = Modifier.size(28.dp),
                                painter = painterResource(R.drawable.ic_arrow_left_rounded),
                                contentDescription = stringResource(R.string.generic_collapse)
                            )
                        }

                        Text(
                            modifier = Modifier.align(Alignment.Center),
                            text = stringResource(R.string.main_task_menu)
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier.heightIn(max = 320.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    items(tasks, key = { it.id }) { task ->
                        val taskProgress by task.progress.collectAsStateWithLifecycle()
                        val taskMessage by task.message.collectAsStateWithLifecycle()
                        val rateBytesPerSec by task.rateBytesPerSec.collectAsStateWithLifecycle()

                        TaskItem(
                            taskProgress = taskProgress,
                            taskMessage = taskMessage,
                            rateBytesPerSec = rateBytesPerSec,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                        ) {
                            //取消任务
                            TaskSystem.cancelTask(task.id)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TaskItem(
    taskProgress: Float,
    taskMessage: AndroidStringText?,
    rateBytesPerSec: Long?,
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.large,
    color: Color = cardColor(false),
    contentColor: Color = onCardColor(),
    onCancelClick: () -> Unit = {}
) {
    Surface(
        modifier = modifier,
        shape = shape,
        border = com.movtery.zalithlauncher.ui.theme.boxyBorder(),
        color = color,
        contentColor = contentColor,
    ) {
        Row(
            modifier = Modifier.padding(all = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                modifier = Modifier
                    .size(24.dp)
                    .align(Alignment.CenterVertically),
                onClick = onCancelClick
            ) {
                Icon(
                    modifier = Modifier.size(20.dp),
                    painter = painterResource(R.drawable.ic_close),
                    contentDescription = stringResource(R.string.generic_cancel)
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically)
            ) {
                taskMessage?.let { message ->
                    AndroidStringText(
                        text = message,
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                if (taskProgress < 0) { //负数则代表不确定
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    LinearProgressIndicator(
                        progress = { taskProgress },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    taskProgress.takeIf { it >= 0f }?.let { progress ->
                        Text(
                            text = "${(progress * 100).toInt()}%",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                    rateBytesPerSec?.let { bytes ->
                        val text = remember(bytes) { "${formatFileSize(bytes)}/s" }
                        Text(
                            text = text,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }
    }
}

private class DockItem(val label: String, val icon: Int, val selected: Boolean, val onClick: () -> Unit)

/** Dok menu gaya Default: kapsul melayang; hanya halaman aktif yang menampilkan namanya. */
@Composable
private fun ModernDock(items: List<DockItem>) {
    Box(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .shadow(10.dp, androidx.compose.foundation.shape.CircleShape)
                .background(com.movtery.zalithlauncher.ui.theme.panelDepthBrush(), androidx.compose.foundation.shape.CircleShape)
                .border(1.dp, com.movtery.zalithlauncher.ui.theme.topHighlight(), androidx.compose.foundation.shape.CircleShape)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                Row(
                    modifier = Modifier
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .background(
                            if (item.selected) com.movtery.zalithlauncher.ui.theme.accentDepthBrush()
                            else androidx.compose.ui.graphics.SolidColor(Color.Transparent)
                        )
                        .clickable(onClick = item.onClick)
                        .height(36.dp)
                        .padding(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val tint = if (item.selected) MaterialTheme.colorScheme.onPrimary else NevRed.OnPanel
                    Icon(
                        modifier = Modifier.size(20.dp),
                        painter = painterResource(item.icon),
                        contentDescription = item.label,
                        tint = tint
                    )
                    if (item.selected) {
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = tint,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

/** Menu teks di bawah judul "NEV LAUNCHER" pada beranda hero (pengganti ikon side rail). */
@Composable
private fun HeroTextNav(
    toHome: () -> Unit,
    toServer: () -> Unit,
    toMultiplayer: () -> Unit,
    toDonate: () -> Unit,
    toDownload: () -> Unit,
    toSettings: () -> Unit,
    modifier: Modifier = Modifier,
    inHome: Boolean = false,
    inServer: Boolean = false,
    inMultiplayer: Boolean = false,
    inDonate: Boolean = false,
    inDownload: Boolean = false,
    inSettings: Boolean = false
) {
    class Item(val label: String, val selected: Boolean, val action: () -> Unit)
    val items = listOfNotNull(
        Item(stringResource(R.string.hero_nav_home), inHome, toHome),
        if (com.movtery.zalithlauncher.LiteMode.enabled) null else Item(stringResource(R.string.server_hub_title), inServer, toServer),
        Item(stringResource(R.string.terracotta), inMultiplayer, toMultiplayer),
        Item(stringResource(R.string.donate_menu), inDonate, toDonate),
        Item(stringResource(R.string.generic_download), inDownload, toDownload),
        Item(stringResource(R.string.generic_setting), inSettings, toSettings)
    )
    androidx.compose.foundation.layout.Row(
        modifier = modifier
            .padding(start = 16.dp, top = 4.dp)
            .horizontalScroll(androidx.compose.foundation.rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        items.forEach { item ->
            val style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.sp
            )
            val label = item.label.uppercase()
            Column(
                modifier = Modifier
                    .width(androidx.compose.foundation.layout.IntrinsicSize.Max)
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = { if (!item.selected) item.action() })
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                //tanpa garis tepi: cukup bayangan tipis agar terbaca di atas gambar latar
                Text(
                    text = label,
                    style = style.copy(
                        shadow = androidx.compose.ui.graphics.Shadow(
                            color = Color.Black.copy(alpha = 0.6f),
                            offset = androidx.compose.ui.geometry.Offset(0f, 2f),
                            blurRadius = 4f
                        )
                    ),
                    color = if (item.selected) NevRed.GradientStart else LocalContentColor.current,
                    maxLines = 1,
                    softWrap = false
                )
                //garis bawah menandai halaman yang sedang tampil
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(if (item.selected) NevRed.GradientStart else Color.Transparent)
                )
            }
        }
    }
}


/** Satu baris menu Futuristik: lingkaran emas berisi ikon + label, dalam pil berbingkai emas. */
@Composable
private fun FuturisticRailItem(
    selected: Boolean,
    painter: Painter,
    text: String,
    onClick: () -> Unit
) {
    val shape = nevPillShape()
    val primary = MaterialTheme.colorScheme.primary
    val onPrimary = MaterialTheme.colorScheme.onPrimary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .then(
                if (selected) Modifier.background(NevRed.GradientDiagonal, shape)
                else Modifier.background(NevRed.Panel.glassAlpha(0.55f), shape)
            )
            .border(
                BorderStroke(1.dp, if (selected) Color.Transparent else NevRed.Outline.copy(alpha = 0.9f)),
                shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 5.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(androidx.compose.foundation.shape.CircleShape)
                .background(if (selected) onPrimary else primary),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                modifier = Modifier.size(18.dp),
                painter = painter,
                contentDescription = text,
                tint = if (selected) primary else onPrimary
            )
        }
        Text(
            modifier = Modifier.weight(1f),
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) onPrimary else LocalContentColor.current,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Kolom kiri Futuristik: kartu logo di atas, lalu panel berisi menu pil berlabel. */
@Composable
private fun FuturisticRail(
    modifier: Modifier,
    inHomeScreen: Boolean,
    inServerHubScreen: Boolean,
    inMultiplayerScreen: Boolean,
    inDonateScreen: Boolean,
    inDownloadScreen: Boolean,
    inSettingsScreen: Boolean,
    toHomeScreen: () -> Unit,
    toSettingsScreen: () -> Unit,
    toDownloadScreen: () -> Unit,
    toServerHubScreen: () -> Unit,
    toMultiplayerScreen: () -> Unit,
    toDonateScreen: () -> Unit,
    openFileManager: () -> Unit,
) {
    val panelShape = nevShape(26.dp)
    val panelBorder = BorderStroke(
        1.dp,
        Brush.verticalGradient(listOf(NevRed.OutlineBright.copy(alpha = 0.9f), NevRed.Outline))
    )
    Column(
        modifier = modifier.padding(start = 8.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        //kartu logo
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(NevRed.Panel.glassAlpha(0.7f), panelShape)
                .border(panelBorder, panelShape)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Image(
                modifier = Modifier
                    .size(34.dp)
                    .clip(androidx.compose.foundation.shape.CircleShape),
                painter = painterResource(R.drawable.img_nev_logo),
                contentDescription = BuildKeys.LAUNCHER_NAME,
                contentScale = ContentScale.Fit
            )
            Column {
                Text(
                    text = BuildKeys.LAUNCHER_NAME.trim(),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = NevRed.GradientStart,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "LAUNCHER",
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 1.5.sp,
                    color = LocalContentColor.current.copy(alpha = 0.7f),
                    maxLines = 1
                )
            }
        }

        //panel menu: tinggi mengikuti isi menu (bingkai berhenti tepat di bawah item terakhir); bila layar pendek tetap bisa digulir
        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .fillMaxWidth()
                .background(NevRed.Panel.glassAlpha(0.6f), panelShape)
                .border(panelBorder, panelShape)
                .verticalScroll(rememberScrollState())
                .padding(all = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FuturisticRailItem(
                selected = inHomeScreen,
                painter = painterResource(R.drawable.ic_home_filled),
                text = stringResource(R.string.hero_nav_home),
                onClick = { if (!inHomeScreen) toHomeScreen() }
            )
            FuturisticRailItem(
                selected = false,
                painter = painterResource(R.drawable.ic_folder_filled),
                text = "File",
                onClick = openFileManager
            )
            FuturisticRailItem(
                selected = inServerHubScreen,
                painter = painterResource(R.drawable.ic_dns_outlined),
                text = stringResource(R.string.server_hub_title),
                onClick = { if (!inServerHubScreen) toServerHubScreen() }
            )
            FuturisticRailItem(
                selected = inMultiplayerScreen,
                painter = painterResource(R.drawable.ic_group_filled),
                text = stringResource(R.string.terracotta),
                onClick = { if (!inMultiplayerScreen) toMultiplayerScreen() }
            )
            FuturisticRailItem(
                selected = inDownloadScreen,
                painter = painterResource(R.drawable.ic_download_2_filled),
                text = stringResource(R.string.generic_download),
                onClick = { if (!inDownloadScreen) toDownloadScreen() }
            )
            FuturisticRailItem(
                selected = inDonateScreen,
                painter = painterResource(R.drawable.ic_favorite_filled),
                text = stringResource(R.string.donate_menu),
                onClick = { if (!inDonateScreen) toDonateScreen() }
            )
            FuturisticRailItem(
                selected = inSettingsScreen,
                painter = painterResource(R.drawable.ic_settings_filled),
                text = stringResource(R.string.generic_setting),
                onClick = { if (!inSettingsScreen) toSettingsScreen() }
            )
        }
    }
}
