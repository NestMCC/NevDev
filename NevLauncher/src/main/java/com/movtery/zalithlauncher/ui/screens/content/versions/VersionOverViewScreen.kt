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

package com.movtery.zalithlauncher.ui.screens.content.versions

import com.movtery.zalithlauncher.ui.components.BackgroundCard
import com.movtery.zalithlauncher.ui.components.FutRings
import com.movtery.zalithlauncher.ui.components.FutButton
import com.movtery.zalithlauncher.ui.components.CyberCommand
import com.movtery.zalithlauncher.ui.components.CyberCommandTitle
import com.movtery.zalithlauncher.ui.components.CyberHexShape
import com.movtery.zalithlauncher.ui.components.cyberRings
import com.movtery.zalithlauncher.ui.screens.content.elements.VersionIconImage
import com.movtery.zalithlauncher.ui.theme.NevRed
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.text.font.FontWeight
import com.movtery.zalithlauncher.ui.components.HeroBlock
import com.movtery.zalithlauncher.ui.components.HeroSectionLabel
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import com.movtery.zalithlauncher.ui.theme.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.context.copyLocalFile
import com.movtery.zalithlauncher.contract.MediaPickerContract
import com.movtery.zalithlauncher.coroutine.Task
import com.movtery.zalithlauncher.coroutine.TaskSystem
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionFolders
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.ui.androidText
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.ui.components.AnimatedColumn
import com.movtery.zalithlauncher.ui.components.IconTextButton
import com.movtery.zalithlauncher.ui.components.SimpleAlertDialog
import com.movtery.zalithlauncher.ui.components.SimpleEditDialog
import com.movtery.zalithlauncher.ui.components.SimpleTaskDialog
import com.movtery.zalithlauncher.ui.components.animated
import com.movtery.zalithlauncher.ui.components.verticalScrollWithBar
import com.movtery.zalithlauncher.ui.screens.NestedNavKey
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.screens.TitledNavKey
import com.movtery.zalithlauncher.ui.screens.content.elements.DeleteVersionDialog
import com.movtery.zalithlauncher.ui.screens.content.elements.ImportFileButton
import com.movtery.zalithlauncher.ui.screens.content.elements.RenameVersionDialog
import com.movtery.zalithlauncher.ui.screens.content.home.version.VersionCardDir
import com.movtery.zalithlauncher.ui.screens.content.home.version.VersionCardManager
import com.movtery.zalithlauncher.ui.screens.content.versions.layouts.VersionChunkBackground
import com.movtery.zalithlauncher.ui.screens.content.versions.layouts.VersionOverviewItem
import com.movtery.zalithlauncher.utils.file.ensureDirectory
import com.movtery.zalithlauncher.utils.image.isImageFile
import com.movtery.zalithlauncher.utils.logging.Logger
import com.movtery.zalithlauncher.utils.string.getMessageOrToString
import com.movtery.zalithlauncher.viewmodel.ErrorViewModel
import com.movtery.zalithlauncher.viewmodel.EventViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.map
import org.apache.commons.io.FileUtils
import java.io.File

private const val TAG = "VersionOverView"

@Composable
fun VersionOverViewScreen(
    mainScreenKey: TitledNavKey?,
    versionsScreenKey: TitledNavKey?,
    backToMainScreen: () -> Unit,
    onExport: () -> Unit,
    eventViewModel: EventViewModel,
    version: Version,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit
) {
    if (!version.isValid()) {
        backToMainScreen()
        return
    }

    BaseScreen(
        levels1 = listOf(
            Pair(NestedNavKey.VersionSettings::class.java, mainScreenKey)
        ),
        Triple(NormalNavKey.Versions.OverView, versionsScreenKey, false)
    ) { isVisible ->
        var versionSummary by remember { mutableStateOf(version.getVersionSummary()) }
        var refreshVersionIcon by remember { mutableIntStateOf(0) }

        var iconFileExists by remember { mutableStateOf(version.getVersionIconFile().exists()) }

        var versionsOperation by remember { mutableStateOf<VersionsOperation>(VersionsOperation.None) }
        VersionsOperation(
            versionsOperation = versionsOperation,
            updateOperation = { versionsOperation = it },
            submitError = submitError,
            resetIcon = {
                val iconFile = version.getVersionIconFile()
                FileUtils.deleteQuietly(iconFile)
                refreshVersionIcon++
                iconFileExists = iconFile.exists()
            },
            setVersionSummary = { value ->
                version.getVersionConfig().apply {
                    this.versionSummary = value
                    save()
                }
                versionSummary = version.getVersionSummary()
            }
        )

        val info: @Composable (Modifier) -> Unit = { modifier ->
                VersionInfoLayout(
                    modifier = modifier,
                    version = version,
                    versionSummary = versionSummary,
                    iconFileExists = iconFileExists,
                    submitError = submitError,
                    refreshKey = refreshVersionIcon,
                    onIconPicked = {
                        iconFileExists = version.getVersionIconFile().exists()
                        versionsOperation = VersionsOperation.None
                        refreshVersionIcon++
                    },
                    resetIcon = { versionsOperation = VersionsOperation.ResetIconAlert }
                )
        }
        val management: @Composable (Modifier) -> Unit = { modifier ->
                VersionManagementLayout(
                    modifier = modifier,
                    version = version,
                    onShareLog = { logFile ->
                        eventViewModel.sendEvent(
                            EventViewModel.Event.LogShare.ShareGameLog(logFile)
                        )
                    },
                    onEditSummary = { versionsOperation = VersionsOperation.EditSummary(version) },
                    onRename = { versionsOperation = VersionsOperation.Rename(version) },
                    onExport = onExport,
                    onDelete = { versionsOperation = VersionsOperation.Delete(version) }
                )
        }
        val quickActions: @Composable (Modifier) -> Unit = { modifier ->
                VersionQuickActions(
                    modifier = modifier,
                    accessFolder = { path ->
                        val folder = if (path.isEmpty()) {
                            version.getGameDir()
                        } else {
                            File(version.getGameDir(), path)
                        }
                        runCatching {
                            folder.ensureDirectory()
                        }.onFailure { e ->
                            submitError(
                                ErrorViewModel.ThrowableMessage(
                                    title = androidText(R.string.error_create_dir, folder.absolutePath),
                                    message = androidText(e.getMessageOrToString())
                                )
                            )
                            return@VersionQuickActions
                        }
                        eventViewModel.sendEvent(
                            EventViewModel.Event.OpenFileManager(
                                rootPath = version.getGameHome(),
                                currentPath = folder.absolutePath,
                            )
                        )
                    }
                )
        }
        val cyber = com.movtery.zalithlauncher.ui.theme.LocalNevStyle.current.cyber

        AnimatedColumn(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScrollWithBar(state = rememberScrollState())
                .padding(all = 12.dp),
            isVisible = isVisible
        ) {
            if (com.movtery.zalithlauncher.ui.theme.LocalNevStyle.current.futuristic) {
                //Futuristik: versi di atas cincin, pengelolaan di kiri, operasi cepat di kanan
                AnimatedItem { ctx ->
                    Row(
                        modifier = Modifier.animated(ctx).fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        management(Modifier.weight(1f))
                        info(Modifier.weight(1.1f))
                        quickActions(Modifier.weight(1f))
                    }
                }
            } else if (cyber) {
                //Cyber: inti versi di kiri, dua daftar perintah di kanan
                AnimatedItem { ctx ->
                    Row(
                        modifier = Modifier.animated(ctx).fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        info(Modifier.weight(1f))
                        management(Modifier.weight(1.2f))
                        quickActions(Modifier.weight(1.2f))
                    }
                }
            } else {
                AnimatedItem { ctx -> info(Modifier.animated(ctx)) }
                AnimatedItem { ctx -> management(Modifier.animated(ctx)) }
                AnimatedItem { ctx -> quickActions(Modifier.animated(ctx)) }
            }
        }
    }
}

@Composable
private fun VersionInfoLayout(
    modifier: Modifier = Modifier,
    version: Version,
    versionSummary: String,
    iconFileExists: Boolean,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit,
    refreshKey: Any? = null,
    onIconPicked: () -> Unit = {},
    resetIcon: () -> Unit = {}
) {
    val context = LocalContext.current
    val errorImportImageText = stringResource(R.string.error_import_image)
    val iconFile = remember {
        version.getVersionIconFile()
    }

    val cyber = com.movtery.zalithlauncher.ui.theme.LocalNevStyle.current.cyber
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

    //添加卡片到主界面、自定义图标
    val actionButtons: @Composable () -> Unit = {
        IconTextButton(
            onClick = { VersionCardManager.addCard(version) },
            painter = painterResource(R.drawable.ic_add_box_outlined),
            contentDescription = stringResource(R.string.home_add_version_card),
            text = stringResource(R.string.home_add_version_card),
            enabled = !cardExists
        )

        ImportFileButton(
            contract = MediaPickerContract(
                allowImages = true,
                allowVideos = false,
                allowMultiple = false
            ),
            onLaunch = { launcher ->
                launcher.launch(Unit)
            },
            progressOutput = { uri ->
                uri?.get(0)?.let { result ->
                    TaskSystem.submitTask(
                        Task.runTask(
                            dispatcher = Dispatchers.IO,
                            task = {
                                context.copyLocalFile(result, iconFile)
                                if (!iconFile.isImageFile()) error("The selected file is not an image!")
                            },
                            onError = { e ->
                                Logger.error(TAG, "Failed to import icon!", e)
                                FileUtils.deleteQuietly(iconFile)
                                submitError(
                                    ErrorViewModel.ThrowableMessage(
                                        title = androidText(errorImportImageText),
                                        message = androidText(e.getMessageOrToString())
                                    )
                                )
                            },
                            onFinally = onIconPicked
                        )
                    )
                }
            },
            painter = painterResource(R.drawable.ic_image_outlined),
            text = stringResource(R.string.versions_overview_custom_version_icon)
        )
        if (iconFileExists) {
            IconTextButton(
                onClick = resetIcon,
                painter = painterResource(R.drawable.ic_restart_alt),
                contentDescription = stringResource(R.string.versions_overview_reset_version_icon),
                text = stringResource(R.string.versions_overview_reset_version_icon)
            )
        }
    }

    if (com.movtery.zalithlauncher.ui.theme.LocalNevStyle.current.futuristic) {
        Column(
            modifier = modifier,
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Spacer(Modifier.height(16.dp))
            VersionIconImage(version = version, modifier = Modifier.size(80.dp), refreshKey = refreshKey)
            FutRings(modifier = Modifier.fillMaxWidth().height(64.dp))
            Text(
                modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE),
                text = version.getVersionName(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
            Text(
                modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE),
                text = versionSummary,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1
            )
            BackgroundCard(shape = MaterialTheme.shapes.extraLarge) {
                FlowRow(
                    modifier = Modifier.padding(8.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    actionButtons()
                }
            }
        }
        return
    }

    if (cyber) {
        val outline = NevRed.OutlineBright
        Column(
            modifier = modifier,
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier.size(132.dp).cyberRings(NevRed.Outline),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 92.dp, height = 80.dp)
                        .background(NevRed.SurfaceHigh, CyberHexShape)
                        .border(2.dp, outline, CyberHexShape),
                    contentAlignment = Alignment.Center
                ) {
                    VersionIconImage(
                        version = version,
                        modifier = Modifier.size(40.dp),
                        refreshKey = refreshKey
                    )
                }
            }
            Text(
                modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE),
                text = version.getVersionName(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE),
                text = versionSummary,
                style = MaterialTheme.typography.labelSmall,
                color = NevRed.Muted,
                maxLines = 1
            )
            FlowRow(horizontalArrangement = Arrangement.Center) {
                actionButtons()
            }
        }
        return
    }

    VersionChunkBackground(
        modifier = modifier,
        paddingValues = PaddingValues(all = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            VersionOverviewItem(
                modifier = Modifier
                    .padding(start = 4.dp)
                    .weight(1f),
                version = version,
                versionSummary = versionSummary,
                refreshKey = refreshKey
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                actionButtons()
            }
        }
    }
}

@Composable
private fun VersionManagementLayout(
    modifier: Modifier = Modifier,
    version: Version,
    onShareLog: (File) -> Unit,
    onEditSummary: () -> Unit,
    onRename: () -> Unit,
    onExport: () -> Unit,
    onDelete: () -> Unit,
) {
    val logFile = remember(version) {
        version.getLatestLog()
    }
    val logExists = remember(logFile) {
        logFile.exists()
    }

    var showAnalysis by remember { mutableStateOf(false) }
    if (showAnalysis) {
        com.movtery.zalithlauncher.ui.components.CrashAnalysisDialog(
            logFile = logFile,
            context = "Minecraft ${version.getVersionName()}",
            onDismiss = { showAnalysis = false }
        )
    }

    if (com.movtery.zalithlauncher.ui.theme.isBoxy()) {
        HeroTileGrid(
            modifier = modifier,
            title = stringResource(R.string.versions_settings_overview_management),
            tiles = listOf(
                HeroTile(R.string.versions_overview_edit_version_summary, R.drawable.ic_edit_outlined, onClick = onEditSummary),
                HeroTile(R.string.versions_manage_rename_version, R.drawable.ic_edit_filled, onClick = onRename),
                HeroTile(R.string.versions_export, R.drawable.ic_folder_zip_filled, onClick = onExport),
                HeroTile(R.string.versions_manage_delete_version, R.drawable.ic_delete_outlined, danger = true, onClick = onDelete),
                HeroTile(R.string.versions_overview_log, R.drawable.ic_description_outlined, enabled = logExists) { onShareLog(logFile) },
                HeroTile(R.string.crash_ai_button, R.drawable.ic_info_outlined, enabled = logExists) { showAnalysis = true }
            )
        )
        return
    }

    if (com.movtery.zalithlauncher.ui.theme.LocalNevStyle.current.futuristic) {
        FuturisticActionList(
            modifier = modifier,
            title = stringResource(R.string.versions_settings_overview_management)
        ) {
            val row = Modifier.fillMaxWidth()
            FutButton(stringResource(R.string.versions_overview_edit_version_summary), onEditSummary, row)
            FutButton(stringResource(R.string.versions_manage_rename_version), onRename, row)
            FutButton(stringResource(R.string.versions_export), onExport, row)
            FutButton(stringResource(R.string.versions_overview_log), { onShareLog(logFile) }, row, enabled = logExists)
            FutButton(stringResource(R.string.crash_ai_button), { showAnalysis = true }, row, enabled = logExists)
            FutButton(stringResource(R.string.versions_manage_delete_version), onDelete, row, danger = true)
        }
        return
    }

    if (com.movtery.zalithlauncher.ui.theme.LocalNevStyle.current.cyber) {
        Column(modifier = modifier) {
            CyberCommandTitle(stringResource(R.string.versions_settings_overview_management))
            CyberCommand(1, stringResource(R.string.versions_overview_edit_version_summary), onEditSummary)
            CyberCommand(2, stringResource(R.string.versions_manage_rename_version), onRename)
            CyberCommand(3, stringResource(R.string.versions_export), onExport)
            CyberCommand(4, stringResource(R.string.versions_overview_log), { onShareLog(logFile) }, enabled = logExists)
            CyberCommand(5, stringResource(R.string.crash_ai_button), { showAnalysis = true }, enabled = logExists)
            CyberCommand(6, stringResource(R.string.versions_manage_delete_version), onDelete, danger = true)
        }
        return
    }

    VersionChunkBackground(
        modifier = modifier,
        paddingValues = PaddingValues(all = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp)
        ) {
            Text(
                modifier = Modifier
                    .padding(horizontal = 8.dp)
                    .padding(top = 4.dp, bottom = 8.dp),
                text = stringResource(R.string.versions_settings_overview_management),
                style = MaterialTheme.typography.labelLarge
            )

            FlowRow {
                OutlinedButton(
                    modifier = Modifier.padding(end = 12.dp),
                    onClick = onEditSummary
                ) {
                    Text(
                        text = stringResource(R.string.versions_overview_edit_version_summary)
                    )
                }
                OutlinedButton(
                    modifier = Modifier.padding(end = 12.dp),
                    onClick = onRename
                ) {
                    Text(
                        text = stringResource(R.string.versions_manage_rename_version)
                    )
                }
                OutlinedButton(
                    modifier = Modifier.padding(end = 12.dp),
                    onClick = onExport
                ) {
                    Text(
                        text = stringResource(R.string.versions_export)
                    )
                }
                OutlinedButton(
                    modifier = Modifier.padding(end = 12.dp),
                    enabled = logExists,
                    onClick = {
                        onShareLog(logFile)
                    }
                ) {
                    Text(
                        text = stringResource(R.string.versions_overview_log)
                    )
                }
                OutlinedButton(
                    modifier = Modifier.padding(end = 12.dp),
                    enabled = logExists,
                    onClick = { showAnalysis = true }
                ) {
                    Text(
                        text = stringResource(R.string.crash_ai_button)
                    )
                }
                OutlinedButton(
                    onClick = onDelete,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                ) {
                    Text(
                        text = stringResource(R.string.versions_manage_delete_version)
                    )
                }
            }
        }
    }
}

@Composable
private fun VersionQuickActions(
    modifier: Modifier = Modifier,
    accessFolder: (folderName: String) -> Unit = {}
) {
    if (com.movtery.zalithlauncher.ui.theme.isBoxy()) {
        HeroTileGrid(
            modifier = modifier,
            title = stringResource(R.string.versions_settings_overview_quick_actions),
            tiles = listOf(
                "" to R.string.versions_overview_version_folder,
                VersionFolders.SAVES.folderName to R.string.versions_overview_saves_folder,
                VersionFolders.RESOURCE_PACK.folderName to R.string.versions_overview_resource_pack_folder,
                VersionFolders.SHADERS.folderName to R.string.versions_overview_shaders_pack_folder,
                VersionFolders.MOD.folderName to R.string.versions_overview_mod_folder,
                "screenshots" to R.string.versions_overview_screenshot_folder,
                "logs" to R.string.versions_overview_logs_folder,
                "crash-reports" to R.string.versions_overview_crash_report_folder
            ).map { (folder, textRes) ->
                HeroTile(textRes, R.drawable.ic_folder_outlined) { accessFolder(folder) }
            }
        )
        return
    }

    if (com.movtery.zalithlauncher.ui.theme.LocalNevStyle.current.futuristic) {
        FuturisticActionList(
            modifier = modifier,
            title = stringResource(R.string.versions_settings_overview_quick_actions)
        ) {
            listOf(
                "" to R.string.versions_overview_version_folder,
                VersionFolders.SAVES.folderName to R.string.versions_overview_saves_folder,
                VersionFolders.RESOURCE_PACK.folderName to R.string.versions_overview_resource_pack_folder,
                VersionFolders.SHADERS.folderName to R.string.versions_overview_shaders_pack_folder,
                VersionFolders.MOD.folderName to R.string.versions_overview_mod_folder,
                "screenshots" to R.string.versions_overview_screenshot_folder,
                "logs" to R.string.versions_overview_logs_folder,
                "crash-reports" to R.string.versions_overview_crash_report_folder
            ).forEach { (folder, textRes) ->
                FutButton(stringResource(textRes), { accessFolder(folder) }, Modifier.fillMaxWidth())
            }
        }
        return
    }

    if (com.movtery.zalithlauncher.ui.theme.LocalNevStyle.current.cyber) {
        Column(modifier = modifier) {
            CyberCommandTitle(stringResource(R.string.versions_settings_overview_quick_actions))
            listOf(
                "" to R.string.versions_overview_version_folder,
                VersionFolders.SAVES.folderName to R.string.versions_overview_saves_folder,
                VersionFolders.RESOURCE_PACK.folderName to R.string.versions_overview_resource_pack_folder,
                VersionFolders.SHADERS.folderName to R.string.versions_overview_shaders_pack_folder,
                VersionFolders.MOD.folderName to R.string.versions_overview_mod_folder,
                "screenshots" to R.string.versions_overview_screenshot_folder,
                "logs" to R.string.versions_overview_logs_folder,
                "crash-reports" to R.string.versions_overview_crash_report_folder
            ).forEachIndexed { index, (folder, textRes) ->
                CyberCommand(index + 7, stringResource(textRes), { accessFolder(folder) })
            }
        }
        return
    }

    VersionChunkBackground(
        modifier = modifier,
        paddingValues = PaddingValues(all = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp)
        ) {
            Text(
                modifier = Modifier
                    .padding(horizontal = 8.dp)
                    .padding(top = 4.dp, bottom = 8.dp),
                text = stringResource(R.string.versions_settings_overview_quick_actions),
                style = MaterialTheme.typography.labelLarge
            )

            FlowRow {
                OutlinedButton(
                    modifier = Modifier.padding(end = 12.dp),
                    onClick = { accessFolder("") }
                ) {
                    Text(
                        text = stringResource(R.string.versions_overview_version_folder)
                    )
                }
                OutlinedButton(
                    modifier = Modifier.padding(end = 12.dp),
                    onClick = { accessFolder(VersionFolders.SAVES.folderName) }
                ) {
                    Text(
                        text = stringResource(R.string.versions_overview_saves_folder)
                    )
                }
                OutlinedButton(
                    modifier = Modifier.padding(end = 12.dp),
                    onClick = { accessFolder(VersionFolders.RESOURCE_PACK.folderName) }
                ) {
                    Text(
                        text = stringResource(R.string.versions_overview_resource_pack_folder)
                    )
                }
                OutlinedButton(
                    modifier = Modifier.padding(end = 12.dp),
                    onClick = { accessFolder(VersionFolders.SHADERS.folderName) }
                ) {
                    Text(
                        text = stringResource(R.string.versions_overview_shaders_pack_folder)
                    )
                }
                OutlinedButton(
                    modifier = Modifier.padding(end = 12.dp),
                    onClick = { accessFolder(VersionFolders.MOD.folderName) }
                ) {
                    Text(
                        text = stringResource(R.string.versions_overview_mod_folder)
                    )
                }
                OutlinedButton(
                    modifier = Modifier.padding(end = 12.dp),
                    onClick = { accessFolder("screenshots") }
                ) {
                    Text(
                        text = stringResource(R.string.versions_overview_screenshot_folder)
                    )
                }
                OutlinedButton(
                    modifier = Modifier.padding(end = 12.dp),
                    onClick = { accessFolder("logs") }
                ) {
                    Text(
                        text = stringResource(R.string.versions_overview_logs_folder)
                    )
                }
                OutlinedButton(
                    modifier = Modifier.padding(end = 12.dp),
                    onClick = { accessFolder("crash-reports") }
                ) {
                    Text(
                        text = stringResource(R.string.versions_overview_crash_report_folder)
                    )
                }
            }
        }
    }
}

private data class HeroTile(
    val textRes: Int,
    val icon: Int,
    val enabled: Boolean = true,
    val danger: Boolean = false,
    val onClick: () -> Unit
)

/** Kisi ubin 4 kolom gaya Hero. */
@Composable
private fun HeroTileGrid(
    title: String,
    tiles: List<HeroTile>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        HeroSectionLabel(text = title)
        tiles.chunked(4).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                row.forEach { tile ->
                    HeroBlock(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        enabled = tile.enabled,
                        onClick = tile.onClick
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val tint = if (tile.danger) MaterialTheme.colorScheme.error else LocalContentColor.current
                            Icon(
                                modifier = Modifier.size(20.dp),
                                painter = painterResource(tile.icon),
                                contentDescription = null,
                                tint = tint
                            )
                            Text(
                                text = stringResource(tile.textRes),
                                style = MaterialTheme.typography.labelMedium,
                                color = tint,
                                maxLines = 2
                            )
                        }
                    }
                }
                repeat(4 - row.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

/**
 * 版本概览操作
 */
sealed interface VersionsOperation {
    data object None: VersionsOperation
    data object ResetIconAlert: VersionsOperation
    data class EditSummary(val version: Version): VersionsOperation
    data class Rename(val version: Version): VersionsOperation
    data class Delete(val version: Version): VersionsOperation
    data class RunTask(val title: Int, val task: suspend () -> Unit): VersionsOperation
}

@Composable
private fun VersionsOperation(
    versionsOperation: VersionsOperation,
    updateOperation: (VersionsOperation) -> Unit,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit,
    resetIcon: () -> Unit = {},
    setVersionSummary: (String) -> Unit = {}
) {
    when(versionsOperation) {
        is VersionsOperation.None -> {}
        is VersionsOperation.ResetIconAlert -> {
            SimpleAlertDialog(
                title = stringResource(R.string.generic_reset),
                text = stringResource(R.string.versions_overview_reset_version_icon_message),
                onDismiss = { updateOperation(VersionsOperation.None) },
                onConfirm = {
                    resetIcon()
                    updateOperation(VersionsOperation.None)
                }
            )
        }
        is VersionsOperation.Rename -> {
            RenameVersionDialog(
                version = versionsOperation.version,
                onDismissRequest = { updateOperation(VersionsOperation.None) },
                onConfirm = {
                    updateOperation(
                        VersionsOperation.RunTask(
                            title = R.string.versions_manage_rename_version,
                            task = {
                                VersionsManager.renameVersion(versionsOperation.version, it)
                                VersionCardManager.onVersionRenamed(
                                    gameHome = versionsOperation.version.getGameHome(),
                                    oldName = versionsOperation.version.getVersionName(),
                                    newName = it
                                )
                            }
                        )
                    )
                }
            )
        }
        is VersionsOperation.Delete -> {
            val version = versionsOperation.version

            DeleteVersionDialog(
                version = version,
                onDismissRequest = { updateOperation(VersionsOperation.None) },
                onConfirm = { title, task ->
                    updateOperation(
                        VersionsOperation.RunTask(
                            title = title,
                            task = task
                        )
                    )
                }
            )
        }
        is VersionsOperation.EditSummary -> {
            val version = versionsOperation.version
            var value by remember { mutableStateOf(version.getVersionConfig().versionSummary) }

            SimpleEditDialog(
                title = stringResource(R.string.versions_overview_edit_version_summary),
                value = value,
                onValueChange = { value = it },
                label = {
                    Text(text = stringResource(R.string.versions_overview_edit_version_summary_label))
                },
                singleLine = true,
                onDismissRequest = { updateOperation(VersionsOperation.None) },
                onConfirm = {
                    setVersionSummary(value)
                    updateOperation(VersionsOperation.None)
                }
            )
        }
        is VersionsOperation.RunTask -> {
            val errorMessage = stringResource(R.string.versions_manage_task_error)
            SimpleTaskDialog(
                title = stringResource(versionsOperation.title),
                task = versionsOperation.task,
                context = Dispatchers.IO,
                onDismiss = { updateOperation(VersionsOperation.None) },
                onError = { e ->
                    Logger.error(TAG, "Failed to run task.", e)
                    submitError(
                        ErrorViewModel.ThrowableMessage(
                            title = androidText(errorMessage),
                            message = androidText(e.getMessageOrToString())
                        )
                    )
                }
            )
        }
    }
}


/** Panel daftar aksi gaya Futuristik. */
@Composable
private fun FuturisticActionList(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    BackgroundCard(modifier = modifier, shape = MaterialTheme.shapes.extraLarge) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                modifier = Modifier.padding(start = 6.dp, bottom = 4.dp),
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            content()
        }
    }
}
