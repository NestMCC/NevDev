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

import com.movtery.zalithlauncher.ui.components.FutRings
import com.movtery.zalithlauncher.ui.components.CyberPanel
import com.movtery.zalithlauncher.ui.components.CyberButton
import com.movtery.zalithlauncher.ui.components.rememberAnimatedContext
import com.movtery.zalithlauncher.ui.components.HeroBlock
import com.movtery.zalithlauncher.ui.components.HeroButton
import androidx.compose.material3.Switch
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import com.movtery.zalithlauncher.ui.theme.CircleShape
import com.movtery.zalithlauncher.ui.theme.nevShape
import com.movtery.zalithlauncher.ui.theme.LocalNevStyle
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import com.movtery.zalithlauncher.ui.theme.NevRed
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.clip
import com.movtery.zalithlauncher.ui.theme.RoundedCornerShape
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.notification.NotificationManager
import com.movtery.zalithlauncher.path.PathManager
import com.movtery.zalithlauncher.path.URL_EASYTIER
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.terracotta.Terracotta
import com.movtery.zalithlauncher.ui.androidText
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.ui.components.AnimatedDirection
import com.movtery.zalithlauncher.ui.components.AnimatedRow
import com.movtery.zalithlauncher.ui.components.BackgroundCard
import com.movtery.zalithlauncher.ui.components.MarqueeText
import com.movtery.zalithlauncher.ui.components.NotificationCheck
import com.movtery.zalithlauncher.ui.components.OwnOutlinedTextField
import com.movtery.zalithlauncher.ui.components.SimpleAlertDialog
import com.movtery.zalithlauncher.ui.components.animated
import com.movtery.zalithlauncher.ui.components.verticalScrollWithBar
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.CardPosition
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.SettingsCard
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.SettingsCardColumn
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.SwitchSettingsCard
import com.movtery.zalithlauncher.utils.file.shareFile
import com.movtery.zalithlauncher.viewmodel.EventViewModel
import com.movtery.zalithlauncher.viewmodel.ScreenBackStackViewModel
import com.movtery.zalithlauncher.viewmodel.sendToast

@Composable
fun MultiplayerScreen(
    backScreenViewModel: ScreenBackStackViewModel,
    eventViewModel: EventViewModel
) {
    val context = LocalContext.current

    BaseScreen(
        screenKey = NormalNavKey.Multiplayer,
        currentKey = backScreenViewModel.mainScreen.currentKey
    ) { isVisible ->
        val shareLogs: () -> Unit = {
            val logFile = PathManager.FILE_TERRACOTTA_LOG
            if (logFile.exists()) {
                shareFile(context, logFile)
            } else {
                eventViewModel.sendToast(androidText(R.string.terracotta_export_log_share_null))
            }
        }
        if (com.movtery.zalithlauncher.ui.theme.LocalNevStyle.current.futuristic) {
            FuturisticMultiplayer(
                isVisible = isVisible,
                eventViewModel = eventViewModel,
                onShareLogs = shareLogs
            )
            return@BaseScreen
        }
        if (com.movtery.zalithlauncher.ui.theme.isBoxy()) {
            HeroMultiplayer(
                isVisible = isVisible,
                eventViewModel = eventViewModel,
                onShareLogs = shareLogs
            )
            return@BaseScreen
        }
        val modern = com.movtery.zalithlauncher.ui.theme.isNevDesign()
        if (modern) {
            NevMultiplayer(
                isVisible = isVisible,
                eventViewModel = eventViewModel,
                onShareLogs = shareLogs
            )
            return@BaseScreen
        }
        AnimatedRow(
            modifier = Modifier.fillMaxSize().then(if (modern) Modifier.padding(horizontal = 12.dp) else Modifier),
            isVisible = isVisible,
            stagger = false, //同时进行
        ) {
            val tutorial: @Composable () -> Unit = {
                AnimatedItem { ctx ->
                    TutorialMenu(
                        modifier = Modifier
                            .weight(if (modern) 0.65f else 0.5f)
                            .animated(ctx, from = AnimatedDirection.Left)
                            .padding(start = if (modern) 0.dp else 12.dp, end = if (modern) 12.dp else 0.dp)
                    )
                }
            }
            val menu: @Composable () -> Unit = {
                AnimatedItem { ctx ->
                    MainMenu(
                        modifier = Modifier
                            .weight(if (modern) 0.35f else 0.5f)
                            .animated(ctx, from = AnimatedDirection.Right)
                            .padding(start = if (modern) 12.dp else 0.dp, end = if (modern) 0.dp else 12.dp),
                        eventViewModel = eventViewModel,
                        onShareLogs = shareLogs
                    )
                }
            }
            if (modern) {
                menu()
                tutorial()
            } else {
                tutorial()
                menu()
            }
        }
    }
}

private sealed interface MultiplayerOperation {
    data object None : MultiplayerOperation
    data object Notice : MultiplayerOperation
    /** 没有通知权限，提醒用户 */
    data object WarningNotification : MultiplayerOperation
}

@Composable
private fun MultiplayerOperation(
    operation: MultiplayerOperation,
    onChange: (MultiplayerOperation) -> Unit,
    onNoticeRead: () -> Unit,
    onNoticeRefused: () -> Unit
) {
    when (operation) {
        is MultiplayerOperation.None -> {}
        is MultiplayerOperation.Notice -> {
            SimpleAlertDialog(
                title = stringResource(R.string.generic_warning),
                text = stringResource(R.string.terracotta_status_uninitialized_desc),
                dismissByDialog = false,
                onDismiss = onNoticeRefused,
                onConfirm = onNoticeRead
            )
        }
        is MultiplayerOperation.WarningNotification -> {
            NotificationCheck(
                text = stringResource(R.string.notification_data_terracotta_message),
                onGranted = {
                    onChange(MultiplayerOperation.None)
                },
                onIgnore = {
                    onChange(MultiplayerOperation.None)
                },
                onDismiss = {
                    onChange(MultiplayerOperation.None)
                }
            )
        }
    }
}

/**
 * 主菜单：所有主要操作都在这里
 */
@Composable
private fun MainMenu(
    modifier: Modifier = Modifier,
    eventViewModel: EventViewModel,
    onShareLogs: () -> Unit
) {
    val context = LocalContext.current
    var operation by remember { mutableStateOf<MultiplayerOperation>(MultiplayerOperation.None) }

    MultiplayerOperation(
        operation = operation,
        onChange = { operation = it },
        onNoticeRead = {
            AllSettings.terracottaNoticeVer.save(Terracotta.TERRACOTTA_USER_NOTICE_VERSION)
            operation = if (!NotificationManager.checkNotificationEnabled(context)) {
                MultiplayerOperation.WarningNotification
            } else {
                MultiplayerOperation.None
            }
        },
        onNoticeRefused = {
            AllSettings.enableTerracotta.save(false)
            operation = MultiplayerOperation.None
        }
    )

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
//        //关于地区的警告
//        BackgroundCard(
//            modifier = Modifier.fillMaxWidth(),
//            colors = CardDefaults.cardColors().copy(
//                containerColor = MaterialTheme.colorScheme.secondaryContainer,
//                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
//            ),
//            shape = MaterialTheme.shapes.extraLarge
//        ) {
//            Text(
//                modifier = Modifier.padding(all = 16.dp),
//                text = stringResource(R.string.terracotta_warning_region),
//                style = MaterialTheme.typography.titleSmall
//            )
//        }

        val onToggleTerracotta: (Boolean) -> Unit = { value ->
            if (value) {
                when {
                    AllSettings.terracottaNoticeVer.getValue() < Terracotta.TERRACOTTA_USER_NOTICE_VERSION -> {
                        //未阅读公告
                        operation = MultiplayerOperation.Notice
                    }
                    !NotificationManager.checkNotificationEnabled(context) -> {
                        operation = MultiplayerOperation.WarningNotification
                    }
                }
            }
        }

        //多人联机设置菜单
        SettingsCardColumn(
            modifier = Modifier.fillMaxWidth(),
            connected = false
        ) {
            //启用多人联机
            if (com.movtery.zalithlauncher.ui.theme.isModern()) {
                CyberPowerCard(
                    checked = AllSettings.enableTerracotta.state,
                    onToggle = { value ->
                        AllSettings.enableTerracotta.save(value)
                        onToggleTerracotta(value)
                    }
                )
            } else SwitchSettingsCard(
                modifier = Modifier.fillMaxWidth(),
                position = if (com.movtery.zalithlauncher.ui.theme.isNevDesign()) CardPosition.Single else CardPosition.Top,
                unit = AllSettings.enableTerracotta,
                title = stringResource(R.string.terracotta_enable),
                verticalAlignment = Alignment.CenterVertically,
                onCheckedChange = onToggleTerracotta
            )

            // 自定义服务器节点
            SwitchSettingsCard(
                modifier = Modifier.fillMaxWidth(),
                position = if (com.movtery.zalithlauncher.ui.theme.isNevDesign()) CardPosition.Single else CardPosition.Middle,
                unit = AllSettings.enableTerracottaNodes,
                title = stringResource(R.string.terracotta_custom_note_list),
                verticalAlignment = Alignment.CenterVertically,
                enabled = AllSettings.enableTerracotta.state,
                columnLayout = {
                    AnimatedVisibility(
                        visible = AllSettings.enableTerracotta.state && AllSettings.enableTerracottaNodes.state,
                    ) {
                        OwnOutlinedTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = AllSettings.terracottaNodes.state,
                            onValueChange = { value ->
                                AllSettings.terracottaNodes.save(value)
                            },
                            label = {
                                Text(text = stringResource(R.string.terracotta_custom_note_list_hint))
                            },
                            textStyle = MaterialTheme.typography.labelMedium,
                            singleLine = true,
                            shape = MaterialTheme.shapes.large,
                        )
                    }
                }
            )

            val terracottaEnabled = AllSettings.enableTerracotta.state

            //samakan layout dengan kartu "Aktifkan Multiplayer" / "Node Server EasyTier Kustom":
            //bentuk (28dp), gaya teks (titleSmall) dan tinggi (isi 32dp + padding 16dp) yang sama
            val cardPadding = PaddingValues(horizontal = 16.dp, vertical = 22.dp)

            //分享联机核心日志
            SettingsCard(
                modifier = Modifier.fillMaxWidth(),
                position = if (com.movtery.zalithlauncher.ui.theme.isNevDesign()) CardPosition.Single else CardPosition.Middle,
                title = stringResource(R.string.terracotta_export_log_share),
                outerShape = 28.dp,
                innerShape = 4.dp,
                innerPadding = cardPadding,
                onClick = onShareLogs,
                enabled = terracottaEnabled
            )

            //关于 EasyTier
            SettingsCard(
                modifier = Modifier.fillMaxWidth(),
                position = if (com.movtery.zalithlauncher.ui.theme.isNevDesign()) CardPosition.Single else CardPosition.Bottom,
                title = stringResource(R.string.terracotta_easytier),
                outerShape = 28.dp,
                innerShape = 4.dp,
                innerPadding = cardPadding,
                onClick = {
                    eventViewModel.sendEvent(EventViewModel.Event.OpenLink(URL_EASYTIER))
                }
            )
        }
    }
}

/**
 * 教程Tab分区
 * @param text 板块标题字符串资源
 */
private data class TabItem(
    val text: Int
)

/**
 * 教程菜单
 */
@Composable
private fun TutorialMenu(
    modifier: Modifier = Modifier
) {
    BackgroundCard(
        modifier = modifier
            .fillMaxHeight()
            .padding(vertical = 12.dp),
        shape = MaterialTheme.shapes.extraLarge
    ) {
        val tabs = remember {
            listOf(
                TabItem(R.string.terracotta_confirm_title),
                TabItem(R.string.terracotta_tutorial_host_tab),
                TabItem(R.string.terracotta_tutorial_guest_tab)
            )
        }

        val pagerState = rememberPagerState(pageCount = { tabs.size })
        var selectedTabIndex by remember { mutableIntStateOf(0) }

        LaunchedEffect(selectedTabIndex) {
            pagerState.animateScrollToPage(selectedTabIndex)
        }

        //顶贴标签栏：渐变胶囊标签
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tabs.forEachIndexed { index, item ->
                val selected = index == selectedTabIndex
                val tabShape = if (com.movtery.zalithlauncher.ui.theme.LocalNevStyle.current.cyber) nevShape(18.dp) else RoundedCornerShape(50)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(tabShape)
                        .border(
                            1.dp,
                            if (selected) NevRed.OutlineBright else NevRed.Outline.copy(alpha = 0.7f),
                            tabShape
                        )
                        .background(
                            if (selected) NevRed.Gradient
                            else NevRed.solid(NevRed.SurfaceHigh)
                        )
                        .clickable { selectedTabIndex = index }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    MarqueeText(
                        text = stringResource(item.text),
                        color = if (selected) NevRed.OnGradient else NevRed.OnPanel,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    )
                }
            }
        }

        HorizontalPager(
            state = pagerState,
            userScrollEnabled = false,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            when(page) {
                0 -> {
                    //用户须知
                    SingleTitleColumn(
                        modifier = Modifier.fillMaxSize(),
                        title = stringResource(R.string.terracotta_confirm_title),
                        text = {
                            BodyText(stringResource(R.string.terracotta_confirm_software))
                            BodyText(stringResource(R.string.terracotta_confirm_p2p))
                            BodyText(stringResource(R.string.terracotta_confirm_law))
                        }
                    )
                }
                1 -> {
                    //房主教程
                    if (com.movtery.zalithlauncher.ui.theme.isModern()) {
                        CyberStepColumn(
                            modifier = Modifier.fillMaxSize(),
                            title = stringResource(R.string.terracotta_tutorial_host_tip),
                            steps = listOf(
                                stringResource(R.string.terracotta_tutorial_step_enable_multiplayer),
                                stringResource(R.string.terracotta_tutorial_step_open_multiplayer_menu),
                                stringResource(R.string.terracotta_tutorial_host_step_become_host),
                                stringResource(R.string.terracotta_tutorial_host_step_open_lan),
                                stringResource(R.string.terracotta_tutorial_step_vpn_permission),
                                stringResource(R.string.terracotta_tutorial_host_step_copy_invite),
                                stringResource(R.string.terracotta_tutorial_host_step_send_invite)
                            ),
                            noteTitle = stringResource(R.string.terracotta_tutorial_note_title),
                            notes = listOf(
                                stringResource(R.string.terracotta_tutorial_step_offline_account_support),
                                stringResource(R.string.terracotta_tutorial_step_interoperability)
                            )
                        )
                    } else DoubleTitleColumn(
                        modifier = Modifier.fillMaxSize(),
                        firstTitle = stringResource(R.string.terracotta_tutorial_host_tip),
                        firstText = {
                            BodyText(stringResource(R.string.terracotta_tutorial_step_enable_multiplayer))
                            BodyText(stringResource(R.string.terracotta_tutorial_step_open_multiplayer_menu))
                            BodyText(stringResource(R.string.terracotta_tutorial_host_step_become_host))
                            BodyText(stringResource(R.string.terracotta_tutorial_host_step_open_lan))
                            BodyText(stringResource(R.string.terracotta_tutorial_step_vpn_permission))
                            BodyText(stringResource(R.string.terracotta_tutorial_host_step_copy_invite))
                            BodyText(stringResource(R.string.terracotta_tutorial_host_step_send_invite))
                        },
                        secondTitle = stringResource(R.string.terracotta_tutorial_note_title),
                        secondText = {
                            BodyText(stringResource(R.string.terracotta_tutorial_step_offline_account_support))
                            BodyText(stringResource(R.string.terracotta_tutorial_step_interoperability))
                        }
                    )
                }
                2 -> {
                    //房客教程
                    if (com.movtery.zalithlauncher.ui.theme.isModern()) {
                        CyberStepColumn(
                            modifier = Modifier.fillMaxSize(),
                            title = stringResource(R.string.terracotta_tutorial_guest_tip),
                            steps = listOf(
                                stringResource(R.string.terracotta_tutorial_step_enable_multiplayer),
                                stringResource(R.string.terracotta_tutorial_step_open_multiplayer_menu),
                                stringResource(R.string.terracotta_tutorial_guest_step_become_guest),
                                stringResource(R.string.terracotta_tutorial_step_vpn_permission),
                                stringResource(R.string.terracotta_tutorial_guest_step_join_room)
                            ),
                            noteTitle = stringResource(R.string.terracotta_tutorial_note_title),
                            notes = listOf(
                                stringResource(R.string.terracotta_tutorial_step_offline_account_support),
                                stringResource(R.string.terracotta_tutorial_step_interoperability),
                                stringResource(R.string.terracotta_tutorial_guest_step_alternate_server)
                            )
                        )
                    } else DoubleTitleColumn(
                        modifier = Modifier.fillMaxSize(),
                        firstTitle = stringResource(R.string.terracotta_tutorial_guest_tip),
                        firstText = {
                            BodyText(stringResource(R.string.terracotta_tutorial_step_enable_multiplayer))
                            BodyText(stringResource(R.string.terracotta_tutorial_step_open_multiplayer_menu))
                            BodyText(stringResource(R.string.terracotta_tutorial_guest_step_become_guest))
                            BodyText(stringResource(R.string.terracotta_tutorial_step_vpn_permission))
                            BodyText(stringResource(R.string.terracotta_tutorial_guest_step_join_room))
                        },
                        secondTitle = stringResource(R.string.terracotta_tutorial_note_title),
                        secondText = {
                            BodyText(stringResource(R.string.terracotta_tutorial_step_offline_account_support))
                            BodyText(stringResource(R.string.terracotta_tutorial_step_interoperability))
                            BodyText(stringResource(R.string.terracotta_tutorial_guest_step_alternate_server))
                        }
                    )
                }
            }
        }
    }
}

/**
 * 单标题文本Column，标题+正文的布局
 */
@Composable
private fun SingleTitleColumn(
    modifier: Modifier = Modifier,
    title: String,
    text: @Composable ColumnScope.() -> Unit,
    scrollState: ScrollState = rememberScrollState()
) {
    TitleTextLayout(
        modifier = modifier
            .verticalScrollWithBar(scrollState)
            .padding(all = 16.dp),
        title = title,
        text = text
    )
}

/**
 * 双标题文本Column，第一个标题+文本+第二个标题+文本
 */
@Composable
private fun DoubleTitleColumn(
    modifier: Modifier = Modifier,
    firstTitle: String,
    secondTitle: String,
    firstText: @Composable ColumnScope.() -> Unit,
    secondText: @Composable ColumnScope.() -> Unit,
    scrollState: ScrollState = rememberScrollState()
) {
    Column(
        modifier = modifier
            .verticalScrollWithBar(scrollState)
            .padding(all = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TitleTextLayout(firstTitle, firstText)
        TitleTextLayout(secondTitle, secondText)
    }
}

@Composable
private fun TitleTextLayout(
    title: String,
    text: @Composable ColumnScope.() -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            content = text
        )
    }
}

@Composable
private fun BodyText(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        modifier = modifier,
        text = text,
        style = MaterialTheme.typography.bodySmall
    )
}
/** Cyber: kartu besar berisi tombol bulat untuk menyalakan / mematikan multiplayer. */
@Composable
private fun CyberPowerCard(
    checked: Boolean,
    onToggle: (Boolean) -> Unit
) {
    val accent = NevRed.GradientStart
    BackgroundCard(
        modifier = Modifier.fillMaxWidth(),
        shape = nevShape(28.dp),
        onClick = { onToggle(!checked) }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(78.dp)
                    .clip(CircleShape)
                    .background(if (checked) accent else Color.Transparent)
                    .border(3.dp, accent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (checked) "ON" else "OFF",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    color = if (checked) NevRed.OnGradient else accent
                )
            }
            Text(
                modifier = Modifier.weight(1f),
                text = stringResource(R.string.terracotta_enable),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/** Cyber: panduan sebagai langkah bernomor. */
@Composable
private fun CyberStepColumn(
    title: String,
    steps: List<String>,
    noteTitle: String,
    notes: List<String>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .verticalScrollWithBar(rememberScrollState())
            .padding(all = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(text = title, style = MaterialTheme.typography.titleMedium)
        steps.forEachIndexed { index, step ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = (index + 1).toString().padStart(2, '0'),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = NevRed.AccentText
                )
                BodyText(step.trim().removePrefix("-").trim())
            }
        }
        Text(
            modifier = Modifier.padding(top = 6.dp),
            text = noteTitle,
            style = MaterialTheme.typography.titleSmall
        )
        notes.forEach { BodyText(it) }
    }
}

/** Multiplayer gaya Hero: bilah saklar besar, panduan tiga kolom, aksi di bawah. */
@Composable
private fun HeroMultiplayer(
    isVisible: Boolean,
    eventViewModel: EventViewModel,
    onShareLogs: () -> Unit
) {
    val context = LocalContext.current
    var operation by remember { mutableStateOf<MultiplayerOperation>(MultiplayerOperation.None) }
    MultiplayerOperation(
        operation = operation,
        onChange = { operation = it },
        onNoticeRead = {
            AllSettings.terracottaNoticeVer.save(Terracotta.TERRACOTTA_USER_NOTICE_VERSION)
            operation = if (!NotificationManager.checkNotificationEnabled(context)) {
                MultiplayerOperation.WarningNotification
            } else {
                MultiplayerOperation.None
            }
        },
        onNoticeRefused = {
            AllSettings.enableTerracotta.save(false)
            operation = MultiplayerOperation.None
        }
    )

    val ctx = rememberAnimatedContext(isVisible = isVisible)
    val enabled = AllSettings.enableTerracotta.state
    val toggle: () -> Unit = {
        val value = !enabled
        AllSettings.enableTerracotta.save(value)
        if (value) {
            when {
                AllSettings.terracottaNoticeVer.getValue() < Terracotta.TERRACOTTA_USER_NOTICE_VERSION -> {
                    operation = MultiplayerOperation.Notice
                }
                !NotificationManager.checkNotificationEnabled(context) -> {
                    operation = MultiplayerOperation.WarningNotification
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .animated(ctx),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        HeroBlock(modifier = Modifier.fillMaxWidth(), selected = enabled, onClick = toggle) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.terracotta_enable).uppercase(),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Black
                )
                Switch(checked = enabled, onCheckedChange = { toggle() })
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val offline = stringResource(R.string.terracotta_tutorial_step_offline_account_support)
            val interop = stringResource(R.string.terracotta_tutorial_step_interoperability)
            HeroGuideColumn(
                modifier = Modifier.weight(1f),
                number = "01",
                title = stringResource(R.string.terracotta_confirm_title),
                lines = listOf(
                    stringResource(R.string.terracotta_confirm_software),
                    stringResource(R.string.terracotta_confirm_p2p),
                    stringResource(R.string.terracotta_confirm_law)
                )
            )
            HeroGuideColumn(
                modifier = Modifier.weight(1f),
                number = "02",
                title = stringResource(R.string.terracotta_tutorial_host_tab),
                lines = listOf(
                    stringResource(R.string.terracotta_tutorial_host_tip),
                    "1. " + stringResource(R.string.terracotta_tutorial_step_enable_multiplayer),
                    "2. " + stringResource(R.string.terracotta_tutorial_step_open_multiplayer_menu),
                    "3. " + stringResource(R.string.terracotta_tutorial_host_step_become_host),
                    "4. " + stringResource(R.string.terracotta_tutorial_host_step_open_lan),
                    "5. " + stringResource(R.string.terracotta_tutorial_step_vpn_permission),
                    "6. " + stringResource(R.string.terracotta_tutorial_host_step_copy_invite),
                    "7. " + stringResource(R.string.terracotta_tutorial_host_step_send_invite),
                    stringResource(R.string.terracotta_tutorial_note_title),
                    offline,
                    interop
                )
            )
            HeroGuideColumn(
                modifier = Modifier.weight(1f),
                number = "03",
                title = stringResource(R.string.terracotta_tutorial_guest_tab),
                lines = listOf(
                    stringResource(R.string.terracotta_tutorial_guest_tip),
                    "1. " + stringResource(R.string.terracotta_tutorial_step_enable_multiplayer),
                    "2. " + stringResource(R.string.terracotta_tutorial_step_open_multiplayer_menu),
                    "3. " + stringResource(R.string.terracotta_tutorial_guest_step_become_guest),
                    "4. " + stringResource(R.string.terracotta_tutorial_step_vpn_permission),
                    "5. " + stringResource(R.string.terracotta_tutorial_guest_step_join_room),
                    stringResource(R.string.terracotta_tutorial_note_title),
                    offline,
                    interop,
                    stringResource(R.string.terracotta_tutorial_guest_step_alternate_server)
                )
            )
        }

        if (enabled && AllSettings.enableTerracottaNodes.state) {
            OwnOutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = AllSettings.terracottaNodes.state,
                onValueChange = { value -> AllSettings.terracottaNodes.save(value) },
                label = { Text(text = stringResource(R.string.terracotta_custom_note_list_hint)) },
                textStyle = MaterialTheme.typography.labelMedium,
                singleLine = true,
                shape = MaterialTheme.shapes.large,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            HeroButton(
                modifier = Modifier.weight(1f),
                text = stringResource(R.string.terracotta_custom_note_list),
                primary = AllSettings.enableTerracottaNodes.state,
                enabled = enabled,
                onClick = {
                    AllSettings.enableTerracottaNodes.save(!AllSettings.enableTerracottaNodes.state)
                }
            )
            HeroButton(
                modifier = Modifier.weight(1f),
                text = stringResource(R.string.terracotta_export_log_share),
                enabled = enabled,
                onClick = onShareLogs
            )
            HeroButton(
                modifier = Modifier.weight(1f),
                text = stringResource(R.string.terracotta_easytier),
                onClick = { eventViewModel.sendEvent(EventViewModel.Event.OpenLink(URL_EASYTIER)) }
            )
        }
    }
}

@Composable
private fun HeroGuideColumn(
    number: String,
    title: String,
    lines: List<String>,
    modifier: Modifier = Modifier
) {
    HeroBlock(modifier = modifier.fillMaxHeight()) {
        Column(
            modifier = Modifier
                .verticalScrollWithBar(rememberScrollState())
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = number,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black,
                color = NevRed.Muted
            )
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Black
            )
            lines.forEach { BodyText(it) }
        }
    }
}

/** Multiplayer gaya Default: tombol daya besar di kiri, panduan dan node server di kanan. */
@Composable
private fun NevMultiplayer(
    isVisible: Boolean,
    eventViewModel: EventViewModel,
    onShareLogs: () -> Unit
) {
    val context = LocalContext.current
    var operation by remember { mutableStateOf<MultiplayerOperation>(MultiplayerOperation.None) }

    MultiplayerOperation(
        operation = operation,
        onChange = { operation = it },
        onNoticeRead = {
            AllSettings.terracottaNoticeVer.save(Terracotta.TERRACOTTA_USER_NOTICE_VERSION)
            operation = if (!NotificationManager.checkNotificationEnabled(context)) {
                MultiplayerOperation.WarningNotification
            } else {
                MultiplayerOperation.None
            }
        },
        onNoticeRefused = {
            AllSettings.enableTerracotta.save(false)
            operation = MultiplayerOperation.None
        }
    )

    val enabled = AllSettings.enableTerracotta.state
    val toggle: () -> Unit = {
        val value = !AllSettings.enableTerracotta.state
        AllSettings.enableTerracotta.save(value)
        if (value) {
            when {
                AllSettings.terracottaNoticeVer.getValue() < Terracotta.TERRACOTTA_USER_NOTICE_VERSION -> {
                    operation = MultiplayerOperation.Notice
                }
                !NotificationManager.checkNotificationEnabled(context) -> {
                    operation = MultiplayerOperation.WarningNotification
                }
            }
        }
    }

    val ctx = com.movtery.zalithlauncher.ui.components.rememberAnimatedContext(isVisible = isVisible)
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp)
            .animated(ctx, from = AnimatedDirection.Right),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        CyberPanel(
            modifier = Modifier
                .weight(0.35f)
                .fillMaxHeight()
                .padding(vertical = 12.dp),
            onClick = toggle
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically)
            ) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(
                            if (enabled) com.movtery.zalithlauncher.ui.theme.accentDepthBrush()
                            else com.movtery.zalithlauncher.ui.theme.tileDepthBrush()
                        )
                        .border(1.dp, com.movtery.zalithlauncher.ui.theme.topHighlight(), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    //lambang daya digambar sendiri: lingkaran terbuka + garis tegak
                    val tint = if (enabled) MaterialTheme.colorScheme.onPrimary else NevRed.OnPanel
                    androidx.compose.foundation.Canvas(modifier = Modifier.size(40.dp)) {
                        val stroke = androidx.compose.ui.graphics.drawscope.Stroke(
                            width = 4.dp.toPx(),
                            cap = androidx.compose.ui.graphics.StrokeCap.Round
                        )
                        drawArc(color = tint, startAngle = -55f, sweepAngle = 290f, useCenter = false, style = stroke)
                        drawLine(
                            color = tint,
                            start = androidx.compose.ui.geometry.Offset(size.width / 2, -2.dp.toPx()),
                            end = androidx.compose.ui.geometry.Offset(size.width / 2, size.height * 0.45f),
                            strokeWidth = 4.dp.toPx(),
                            cap = androidx.compose.ui.graphics.StrokeCap.Round
                        )
                    }
                }
                Text(
                    text = stringResource(if (enabled) R.string.mp_power_on else R.string.mp_power_off),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.mp_power_hint),
                    style = MaterialTheme.typography.labelSmall,
                    color = NevRed.Muted
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CyberButton(
                        text = stringResource(R.string.mp_log_core),
                        enabled = enabled,
                        onClick = onShareLogs
                    )
                    CyberButton(
                        text = stringResource(R.string.terracotta_easytier),
                        onClick = {
                            eventViewModel.sendEvent(EventViewModel.Event.OpenLink(URL_EASYTIER))
                        }
                    )
                }
            }
        }
        Column(
            modifier = Modifier
                .weight(0.65f)
                .fillMaxHeight()
        ) {
            TutorialMenu(modifier = Modifier.weight(1f).fillMaxWidth())
            SwitchSettingsCard(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                position = CardPosition.Single,
                unit = AllSettings.enableTerracottaNodes,
                title = stringResource(R.string.terracotta_custom_note_list),
                verticalAlignment = Alignment.CenterVertically,
                enabled = enabled,
                columnLayout = {
                    AnimatedVisibility(
                        visible = enabled && AllSettings.enableTerracottaNodes.state,
                    ) {
                        OwnOutlinedTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = AllSettings.terracottaNodes.state,
                            onValueChange = { value -> AllSettings.terracottaNodes.save(value) },
                            label = { Text(text = stringResource(R.string.terracotta_custom_note_list_hint)) },
                            textStyle = MaterialTheme.typography.labelMedium,
                            singleLine = true,
                            shape = MaterialTheme.shapes.large,
                        )
                    }
                }
            )
        }
    }
}

/** Multiplayer gaya Futuristik: panduan di kiri, tombol daya di atas cincin, opsi di kanan. */
@Composable
private fun FuturisticMultiplayer(
    isVisible: Boolean,
    eventViewModel: EventViewModel,
    onShareLogs: () -> Unit
) {
    val context = LocalContext.current
    var operation by remember { mutableStateOf<MultiplayerOperation>(MultiplayerOperation.None) }
    MultiplayerOperation(
        operation = operation,
        onChange = { operation = it },
        onNoticeRead = {
            AllSettings.terracottaNoticeVer.save(Terracotta.TERRACOTTA_USER_NOTICE_VERSION)
            operation = if (!NotificationManager.checkNotificationEnabled(context)) {
                MultiplayerOperation.WarningNotification
            } else {
                MultiplayerOperation.None
            }
        },
        onNoticeRefused = {
            AllSettings.enableTerracotta.save(false)
            operation = MultiplayerOperation.None
        }
    )

    val enabled = AllSettings.enableTerracotta.state
    val toggle: () -> Unit = {
        val value = !enabled
        AllSettings.enableTerracotta.save(value)
        if (value) {
            when {
                AllSettings.terracottaNoticeVer.getValue() < Terracotta.TERRACOTTA_USER_NOTICE_VERSION -> {
                    operation = MultiplayerOperation.Notice
                }
                !NotificationManager.checkNotificationEnabled(context) -> {
                    operation = MultiplayerOperation.WarningNotification
                }
            }
        }
    }

    AnimatedRow(
        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
        isVisible = isVisible,
        stagger = false,
    ) {
        AnimatedItem { ctx ->
            TutorialMenu(
                modifier = Modifier
                    .weight(1.2f)
                    .animated(ctx, from = AnimatedDirection.Left)
            )
        }
        AnimatedItem { ctx ->
            androidx.compose.foundation.layout.BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .animated(ctx, from = AnimatedDirection.Bottom)
            ) {
                val accent = MaterialTheme.colorScheme.primary
                val onColor = MaterialTheme.colorScheme.onPrimary
                val offColor = MaterialTheme.colorScheme.onSurface
                val button = minOf(maxWidth * 0.55f, maxHeight * 0.36f)
                val ringsHeight = maxHeight * 0.16f
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(button)
                            .clip(CircleShape)
                            .background(if (enabled) accent else Color.Transparent)
                            .border(6.dp, accent, CircleShape)
                            .clickable(onClick = toggle),
                        contentAlignment = Alignment.Center
                    ) {
                        //lambang daya
                        androidx.compose.foundation.Canvas(modifier = Modifier.size(button * 0.4f)) {
                            val color = if (enabled) onColor else offColor
                            val width = size.minDimension * 0.1f
                            val stroke = androidx.compose.ui.graphics.drawscope.Stroke(
                                width = width,
                                cap = androidx.compose.ui.graphics.StrokeCap.Round
                            )
                            drawArc(color, startAngle = -60f, sweepAngle = 300f, useCenter = false, style = stroke)
                            drawLine(
                                color = color,
                                start = androidx.compose.ui.geometry.Offset(size.width / 2f, -width / 2f),
                                end = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height * 0.45f),
                                strokeWidth = width,
                                cap = androidx.compose.ui.graphics.StrokeCap.Round
                            )
                        }
                    }
                    FutRings(modifier = Modifier.fillMaxWidth().padding(top = 16.dp).height(ringsHeight))
                    Text(
                        modifier = Modifier.padding(top = 12.dp),
                        text = stringResource(R.string.terracotta_enable),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Text(
                        text = stringResource(if (enabled) R.string.terracotta_power_on else R.string.terracotta_power_off),
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }
        AnimatedItem { ctx ->
            BackgroundCard(
                modifier = Modifier
                    .weight(0.9f)
                    .fillMaxHeight()
                    .animated(ctx, from = AnimatedDirection.Right)
                    .padding(vertical = 12.dp),
                shape = MaterialTheme.shapes.extraLarge
            ) {
              Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
              ) {
                Text(
                    text = stringResource(R.string.terracotta_options).uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 3.sp
                )
                SwitchSettingsCard(
                    modifier = Modifier.fillMaxWidth(),
                    position = CardPosition.Single,
                    unit = AllSettings.enableTerracottaNodes,
                    title = stringResource(R.string.terracotta_custom_note_list),
                    verticalAlignment = Alignment.CenterVertically,
                    enabled = enabled,
                    columnLayout = {
                        AnimatedVisibility(visible = enabled && AllSettings.enableTerracottaNodes.state) {
                            OwnOutlinedTextField(
                                modifier = Modifier.fillMaxWidth(),
                                value = AllSettings.terracottaNodes.state,
                                onValueChange = { AllSettings.terracottaNodes.save(it) },
                                label = { Text(text = stringResource(R.string.terracotta_custom_note_list_hint)) },
                                textStyle = MaterialTheme.typography.labelMedium,
                                singleLine = true,
                                shape = MaterialTheme.shapes.large,
                            )
                        }
                    }
                )
                SettingsCard(
                    modifier = Modifier.fillMaxWidth(),
                    position = CardPosition.Single,
                    title = stringResource(R.string.terracotta_export_log_share),
                    onClick = onShareLogs,
                    enabled = enabled
                )
                SettingsCard(
                    modifier = Modifier.fillMaxWidth(),
                    position = CardPosition.Single,
                    title = stringResource(R.string.terracotta_easytier),
                    onClick = {
                        eventViewModel.sendEvent(EventViewModel.Event.OpenLink(URL_EASYTIER))
                    }
                )
              }
            }
        }
    }
}
