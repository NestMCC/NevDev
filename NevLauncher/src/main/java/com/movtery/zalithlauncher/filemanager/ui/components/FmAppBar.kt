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

package com.movtery.zalithlauncher.filemanager.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxSize
import com.movtery.zalithlauncher.ui.theme.LocalNevStyle
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.drawBehind
import com.movtery.zalithlauncher.filemanager.ui.theme.fmMenuBorder
import com.movtery.zalithlauncher.filemanager.ui.theme.fmMenuContainerColor
import android.content.res.Configuration
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Checkbox
import com.movtery.zalithlauncher.ui.theme.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.filemanager.config.FmConfig
import com.movtery.zalithlauncher.filemanager.ui.theme.fmSecondaryTextColor
import com.movtery.zalithlauncher.filemanager.ui.theme.fmTopbarColors
import com.movtery.zalithlauncher.filemanager.viewmodel.SortConfig

/** 文件管理器顶部应用栏 */
@Composable
fun FmAppBar(
    currentPath: String,
    folderCount: Int,
    fileCount: Int,
    selectedCount: Int,
    multiSelect: Boolean,
    clipboardPresent: Boolean,
    showHidden: Boolean,
    onJump: () -> Unit,
    onPaste: () -> Unit,
    onRefresh: () -> Unit,
    onImportFile: () -> Unit,
    onImportDir: () -> Unit,
    onBrowseExternal: () -> Unit,
    onSearch: () -> Unit,
    searchEnabled: Boolean = true,
    onSortChange: (SortConfig) -> Unit,
    sortConfig: SortConfig,
    onToggleHidden: () -> Unit,
    onOpenTrash: () -> Unit,
    onExit: () -> Unit,
    onToggleOrientation: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    var sortExpanded by remember { mutableStateOf(false) }

    val neon = MaterialTheme.colorScheme.primary
    val neonEnd = MaterialTheme.colorScheme.tertiary
    TopAppBar(
        //Cyber: tanpa garis neon lurus di bawah bar; bingkai HUD layar penuh sudah ada di akar layar
        colors = fmTopbarColors(),
        navigationIcon = {
            //Default: tombol kembali bulat seperti halaman lain
            if (com.movtery.zalithlauncher.ui.theme.isNevDesign()) {
                IconButton(
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .background(com.movtery.zalithlauncher.ui.theme.tileDepthBrush(), androidx.compose.foundation.shape.CircleShape),
                    onClick = onExit
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_back),
                        contentDescription = stringResource(R.string.fm_nav_back)
                    )
                }
            }
        },
        title = {
          Row(
              verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
              horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp)
          ) {
            if (com.movtery.zalithlauncher.ui.theme.isNevDesign()) {
                Text(
                    modifier = Modifier.padding(start = 8.dp),
                    text = "File",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onJump() }
            ) {
                Text(
                    text = currentPath,
                    maxLines = 1,
                    overflow = TextOverflow.StartEllipsis,
                    style = if (LocalNevStyle.current.cyber) {
                        MaterialTheme.typography.titleMedium.copy(letterSpacing = androidx.compose.ui.unit.TextUnit(1.5f, androidx.compose.ui.unit.TextUnitType.Sp))
                    } else MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                val countsTexts = listOfNotNull(
                    stringResource(R.string.fm_count_folders, folderCount),
                    stringResource(R.string.fm_count_files, fileCount),
                    if (multiSelect && selectedCount > 0) {
                        stringResource(R.string.fm_count_selected, selectedCount)
                    } else null
                )
                AppBarSubTexts(
                    texts = countsTexts
                )
            }
          }
        },
        actions = {
            if (clipboardPresent) {
                IconButton(onClick = onPaste) {
                    Icon(
                        painter = painterResource(R.drawable.ic_assignment_filled),
                        contentDescription = stringResource(R.string.generic_paste)
                    )
                }
            }
            val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
            IconButton(onClick = onToggleOrientation) {
                if (isLandscape) {
                    Icon(
                        painter = painterResource(R.drawable.ic_fullscreen_exit),
                        contentDescription = null
                    )
                } else {
                    Icon(
                        painter = painterResource(R.drawable.ic_mobile_rotate_filled),
                        contentDescription = null
                    )
                }
            }
            //Cyber landscape: isi menu ⋮ dipindah ke baris tombol di atas daftar (FmCyberActions)
            val moreInline = LocalNevStyle.current.let { it.cyber || it.futuristic } && isLandscape
            val drawer = com.movtery.zalithlauncher.ui.theme.isNevDesign()
            if (!moreInline) IconButton(onClick = { menuExpanded = true }) {
                Icon(
                    painter = painterResource(R.drawable.ic_more_vert),
                    contentDescription = stringResource(R.string.generic_more)
                )
            }

            // 下拉菜单
            val menuItems: @Composable () -> Unit = {
                FmMenuItem(
                    text = {
                        Text(stringResource(R.string.generic_refresh))
                    },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(R.drawable.ic_refresh),
                            contentDescription = null
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onRefresh()
                    }
                )

                FmMenuItem(
                    text = {
                        Text(stringResource(R.string.fm_import_file))
                    },
                    enabled = !multiSelect,
                    leadingIcon = {
                        Icon(
                            painter = painterResource(R.drawable.ic_text_snippet_filled),
                            contentDescription = null
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onImportFile()
                    }
                )

                FmMenuItem(
                    text = {
                        Text(stringResource(R.string.fm_import_dir))
                    },
                    enabled = !multiSelect,
                    leadingIcon = {
                        Icon(
                            painter = painterResource(R.drawable.ic_create_new_folder_filled),
                            contentDescription = null
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onImportDir()
                    }
                )

                FmMenuItem(
                    text = {
                        Text(stringResource(R.string.fm_browse_external))
                    },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(R.drawable.ic_document_search_filled),
                            contentDescription = null
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onBrowseExternal()
                    }
                )

                FmMenuItem(
                    text = {
                        Text(stringResource(R.string.generic_search))
                    },
                    enabled = searchEnabled,
                    leadingIcon = {
                        Icon(
                            painter = painterResource(R.drawable.ic_search),
                            contentDescription = null
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onSearch()
                    }
                )

                SortSubmenu(
                    sortConfig = sortConfig,
                    expanded = sortExpanded,
                    onExpandedChange = { sortExpanded = it },
                    onSortChange = onSortChange
                )

                FmMenuItem(
                    text = {
                        Text(stringResource(R.string.fm_show_hidden))
                    },
                    trailingIcon = {
                        Row {
                            Spacer(Modifier.width(12.dp))
                            Checkbox(
                                checked = showHidden,
                                onCheckedChange = { onToggleHidden() }
                            )
                        }
                    },
                    onClick = onToggleHidden
                )

                FmMenuItem(
                    text = {
                        Text(stringResource(R.string.fm_trash))
                    },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(R.drawable.ic_delete_filled),
                            contentDescription = null
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onOpenTrash()
                    }
                )

                FmMenuItem(
                    text = {
                        Text(stringResource(R.string.fm_exit))
                    },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(R.drawable.ic_exit_to_app),
                            contentDescription = null
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onExit()
                    }
                )
            }
            if (!moreInline && drawer && menuExpanded) {
                //Default: menu jadi laci berubin di sisi kanan
                com.movtery.zalithlauncher.ui.theme.Dialog(
                    onDismissRequest = {
                        menuExpanded = false
                        sortExpanded = false
                    },
                    properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
                ) {
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        androidx.compose.material3.Surface(
                            modifier = Modifier.padding(8.dp).width(360.dp).heightIn(max = 520.dp),
                            shape = MaterialTheme.shapes.extraLarge,
                            color = fmMenuContainerColor()
                        ) {
                            @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
                            androidx.compose.foundation.layout.FlowRow(
                                modifier = Modifier
                                    .verticalScroll(rememberScrollState())
                                    .padding(10.dp),
                                maxItemsInEachRow = 2,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                menuItems()
                            }
                        }
                    }
                }
            }
            if (!moreInline && !drawer) DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = {
                    menuExpanded = false
                    sortExpanded = false
                },
                shape = MaterialTheme.shapes.large,
                containerColor = fmMenuContainerColor(),
                tonalElevation = 0.dp,
                border = fmMenuBorder(),
                shadowElevation = 12.dp
            ) {
                menuItems()
            }
        }
    )
}

@Composable
fun AppBarSubTexts(
    texts: List<String>,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.basicMarquee(Int.MAX_VALUE),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        texts.forEach { text ->
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = fmSecondaryTextColor(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}


@Composable
private fun SortSubmenu(
    sortConfig: SortConfig,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onSortChange: (SortConfig) -> Unit
) {
    DropdownMenuItem(
        text = {
            Text(stringResource(R.string.sort_by))
        },
        trailingIcon = {
            val rotation by animateFloatAsState(
                if (expanded) 180f else 0f
            )
            Icon(
                modifier = Modifier.rotate(rotation),
                painter = painterResource(R.drawable.ic_arrow_drop_down_rounded),
                contentDescription = null
            )
        },
        onClick = { onExpandedChange(true) }
    )

    DropdownMenu(
        expanded = expanded,
        onDismissRequest = { onExpandedChange(false) },
        shape = MaterialTheme.shapes.large,
        containerColor = fmMenuContainerColor(),
        tonalElevation = 0.dp,
        border = fmMenuBorder(),
        shadowElevation = 12.dp
    ) {
        SortMenuItem(
            labelRes = R.string.fm_sort_name,
            candidate = sortConfig.copy(field = FmConfig.SortField.NAME),
            current = sortConfig,
            onSortChange = onSortChange
        )
        SortMenuItem(
            labelRes = R.string.fm_sort_size,
            candidate = sortConfig.copy(field = FmConfig.SortField.SIZE),
            current = sortConfig,
            onSortChange = onSortChange
        )
        SortMenuItem(
            labelRes = R.string.fm_sort_modified,
            candidate = sortConfig.copy(field = FmConfig.SortField.MODIFIED),
            current = sortConfig,
            onSortChange = onSortChange
        )
        DropdownMenuItem(
            text = {
                Text(stringResource(R.string.fm_sort_ascending))
            },
            trailingIcon = {
                Row {
                    Spacer(Modifier.width(12.dp))
                    Checkbox(
                        checked = sortConfig.ascending,
                        onCheckedChange = { onSortChange(sortConfig.copy(ascending = it)) }
                    )
                }
            },
            onClick = { onSortChange(sortConfig.copy(ascending = !sortConfig.ascending)) }
        )
        DropdownMenuItem(
            text = {
                Text(stringResource(R.string.fm_sort_folder_first))
            },
            trailingIcon = {
                Row {
                    Spacer(Modifier.width(12.dp))
                    Checkbox(
                        checked = sortConfig.folderFirst,
                        onCheckedChange = { onSortChange(sortConfig.copy(folderFirst = it)) }
                    )
                }
            },
            onClick = { onSortChange(sortConfig.copy(folderFirst = !sortConfig.folderFirst)) }
        )
    }
}

@Composable
private fun SortMenuItem(
    labelRes: Int,
    candidate: SortConfig,
    current: SortConfig,
    onSortChange: (SortConfig) -> Unit
) {
    DropdownMenuItem(
        text = {
            Text(stringResource(labelRes))
        },
        trailingIcon = {
            if (candidate.field == current.field) {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null
                )
            }
        },
        onClick = {
            onSortChange(candidate)
        }
    )
}


/**
 * Cyber (landscape): semua isi menu ⋮ sebagai tombol bulat neon, dipasang sejajar dengan
 * Kembali/Maju/Buat Baru/Induk di sisi kanan. Fungsinya sama persis dengan menu ⋮.
 */
@Composable
fun FmCyberActions(
    multiSelect: Boolean,
    showHidden: Boolean,
    searchEnabled: Boolean,
    sortConfig: SortConfig,
    onRefresh: () -> Unit,
    onImportFile: () -> Unit,
    onImportDir: () -> Unit,
    onBrowseExternal: () -> Unit,
    onSearch: () -> Unit,
    onSortChange: (SortConfig) -> Unit,
    onToggleHidden: () -> Unit,
    onOpenTrash: () -> Unit,
    onExit: () -> Unit
) {
    var sortExpanded by remember { mutableStateOf(false) }
    RailItem(painterResource(R.drawable.ic_refresh), R.string.generic_refresh, onRefresh, futIcon = R.drawable.ic_refresh)
    RailItem(painterResource(R.drawable.ic_text_snippet_filled), R.string.fm_import_file, onImportFile, futIcon = R.drawable.ic_text_snippet_filled, enabled = !multiSelect)
    RailItem(painterResource(R.drawable.ic_create_new_folder_filled), R.string.fm_import_dir, onImportDir, futIcon = R.drawable.ic_create_new_folder_filled, enabled = !multiSelect)
    RailItem(painterResource(R.drawable.ic_document_search_filled), R.string.fm_browse_external_short, onBrowseExternal, futIcon = R.drawable.ic_document_search_filled)
    RailItem(painterResource(R.drawable.ic_search), R.string.generic_search, onSearch, futIcon = R.drawable.ic_search, enabled = searchEnabled)
    androidx.compose.foundation.layout.Box {
        RailItem(painterResource(R.drawable.ic_sort), R.string.sort_by_short, { sortExpanded = true }, futIcon = R.drawable.ic_sort)
        DropdownMenu(
            expanded = sortExpanded,
            onDismissRequest = { sortExpanded = false },
            shape = MaterialTheme.shapes.large,
            containerColor = fmMenuContainerColor(),
            tonalElevation = 0.dp,
            border = fmMenuBorder(),
            shadowElevation = 12.dp
        ) {
            SortMenuItem(R.string.fm_sort_name, sortConfig.copy(field = FmConfig.SortField.NAME), sortConfig, onSortChange)
            SortMenuItem(R.string.fm_sort_size, sortConfig.copy(field = FmConfig.SortField.SIZE), sortConfig, onSortChange)
            SortMenuItem(R.string.fm_sort_modified, sortConfig.copy(field = FmConfig.SortField.MODIFIED), sortConfig, onSortChange)
            DropdownMenuItem(
                text = { Text(stringResource(R.string.fm_sort_ascending)) },
                trailingIcon = {
                    Row {
                        Spacer(Modifier.width(12.dp))
                        Checkbox(checked = sortConfig.ascending, onCheckedChange = { onSortChange(sortConfig.copy(ascending = it)) })
                    }
                },
                onClick = { onSortChange(sortConfig.copy(ascending = !sortConfig.ascending)) }
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.fm_sort_folder_first)) },
                trailingIcon = {
                    Row {
                        Spacer(Modifier.width(12.dp))
                        Checkbox(checked = sortConfig.folderFirst, onCheckedChange = { onSortChange(sortConfig.copy(folderFirst = it)) })
                    }
                },
                onClick = { onSortChange(sortConfig.copy(folderFirst = !sortConfig.folderFirst)) }
            )
        }
    }
    RailItem(
        painterResource(if (showHidden) R.drawable.ic_visibility_outlined else R.drawable.ic_visibility_off_outlined),
        R.string.fm_show_hidden_short,
        onToggleHidden,
        futIcon = if (showHidden) R.drawable.ic_visibility_outlined else R.drawable.ic_visibility_off_outlined
    )
    RailItem(painterResource(R.drawable.ic_delete_filled), R.string.fm_trash, onOpenTrash, futIcon = R.drawable.ic_delete_filled)
    RailItem(painterResource(R.drawable.ic_exit_to_app), R.string.fm_exit, onExit, futIcon = R.drawable.ic_exit_to_app)
}

@Composable
private fun FmMenuItem(
    text: @Composable () -> Unit,
    onClick: () -> Unit,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null
) {
    if (!com.movtery.zalithlauncher.ui.theme.isNevDesign()) {
        DropdownMenuItem(
            text = text,
            onClick = onClick,
            enabled = enabled,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon
        )
        return
    }
    androidx.compose.material3.Surface(
        modifier = Modifier.width(166.dp),
        onClick = onClick,
        enabled = enabled,
        shape = MaterialTheme.shapes.medium,
        color = com.movtery.zalithlauncher.ui.theme.NevRed.SurfaceHigh,
        contentColor = com.movtery.zalithlauncher.ui.theme.NevRed.OnPanel
    ) {
        Row(
            modifier = Modifier.heightIn(min = 52.dp).padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            leadingIcon?.invoke()
            androidx.compose.foundation.layout.Box(modifier = Modifier.weight(1f)) { text() }
            trailingIcon?.invoke()
        }
    }
}
