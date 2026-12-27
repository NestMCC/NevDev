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

import androidx.compose.foundation.clickable
import com.movtery.zalithlauncher.ui.components.FutBar
import com.movtery.zalithlauncher.ui.components.FutButton
import com.movtery.zalithlauncher.ui.components.TintIcon
import com.movtery.zalithlauncher.ui.components.IconTint
import com.movtery.zalithlauncher.ui.components.DepthTile
import com.movtery.zalithlauncher.ui.components.HeroBlock
import com.movtery.zalithlauncher.ui.components.HeroButton
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.text.style.TextOverflow
import com.movtery.zalithlauncher.ui.components.CyberButton
import com.movtery.zalithlauncher.ui.components.CyberPanel
import com.movtery.zalithlauncher.utils.formatDate
import java.util.Date
import androidx.compose.material3.Icon
import androidx.compose.ui.draw.alpha
import androidx.compose.foundation.layout.size
import androidx.compose.ui.res.painterResource
import com.movtery.zalithlauncher.ui.theme.NevGradientSurface
import com.movtery.zalithlauncher.ui.theme.nevGlow
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import com.movtery.zalithlauncher.ui.theme.RoundedCornerShape
import androidx.compose.ui.graphics.Brush
import com.movtery.zalithlauncher.ui.theme.NevRed
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.nonInteractiveScrollbar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavBackStack
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.ui.components.AnimatedDirection
import com.movtery.zalithlauncher.ui.components.BackgroundCard
import com.movtery.zalithlauncher.ui.components.MarqueeText
import com.movtery.zalithlauncher.ui.components.ScalingActionButton
import com.movtery.zalithlauncher.ui.components.ScalingLabel
import com.movtery.zalithlauncher.ui.components.animated
import com.movtery.zalithlauncher.ui.components.rememberAnimatedContext
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.screens.TitledNavKey
import com.movtery.zalithlauncher.ui.screens.content.elements.BaseFileItem
import com.movtery.zalithlauncher.ui.screens.content.elements.CreateNewDirDialog
import com.movtery.zalithlauncher.ui.screens.navigateTo
import com.movtery.zalithlauncher.utils.animation.getAnimateTween
import com.movtery.zalithlauncher.utils.file.sortWithFileName
import com.movtery.zalithlauncher.viewmodel.ScreenBackStackViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * 导航至FileSelectorScreen
 */
fun NavBackStack<TitledNavKey>.navigateToFileSelector(
    startPath: String,
    selectFile: Boolean,
    saveKey: TitledNavKey,
    onSelected: (path: String) -> Unit
) = this.navigateTo(
    screenKey = NormalNavKey.FileSelector(
        startPath = startPath,
        selectFile = selectFile,
        saveKey = saveKey,
        onSelected = onSelected
    ),
    useClassEquality = true
)

private sealed interface SelectorOperation {
    data object None : SelectorOperation
    /** 创建文件夹时 */
    data object CreateDir : SelectorOperation
}

@Composable
private fun SelectorOperation(
    operation: SelectorOperation,
    onChange: (SelectorOperation) -> Unit,
    currentPath: String,
    onCreatePath: (File) -> Unit,
) {
    when (operation) {
        SelectorOperation.None -> {}
        SelectorOperation.CreateDir -> {
            CreateNewDirDialog(
                onDismissRequest = { onChange(SelectorOperation.None) },
                createDir = {
                    onCreatePath(File(currentPath, it))
                }
            )
        }
    }
}

@Composable
fun FileSelectorScreen(
    key: NormalNavKey.FileSelector,
    backScreenViewModel: ScreenBackStackViewModel,
    back: () -> Unit
) {
    //特殊情况：文件选择器仅作为临时使用的页面
    //不需要长期存储数据，所以，此处不应该使用 ViewModel

    var currentPath by remember(key.startPath) {
        mutableStateOf(key.startPath)
    }
    var files by remember { mutableStateOf<List<File>>(emptyList()) }
    var operation by remember { mutableStateOf<SelectorOperation>(SelectorOperation.None) }

    LaunchedEffect(currentPath, key.selectFile) {
        val loadedFiles = withContext(Dispatchers.IO) {
            val path = File(currentPath)
            path.listFiles()?.toList()?.filter {
                if (!key.selectFile) it.isDirectory else true
            }?.sortedWith { o1, o2 ->
                sortWithFileName(o1, o2)
            } ?: emptyList()
        }
        files = loadedFiles
    }

    val scope = rememberCoroutineScope()
    val createDir = { dirName: String ->
        scope.launch(Dispatchers.IO) {
            val newDir = File(currentPath, dirName)
            if (newDir.mkdirs()) {
                withContext(Dispatchers.Main) {
                    currentPath = newDir.absolutePath
                }
            }
        }
    }

    SelectorOperation(
        operation = operation,
        onChange = { operation = it },
        currentPath = currentPath,
        onCreatePath = { newDir ->
            createDir(newDir.name)
        }
    )

    BaseScreen(
        screenKey = key,
        currentKey = backScreenViewModel.mainScreen.currentKey,
        useClassEquality = true
    ) { isVisible ->
        if (com.movtery.zalithlauncher.ui.theme.LocalNevStyle.current.futuristic) {
            FuturisticFileSelector(
                isVisible = isVisible,
                startPath = key.startPath,
                currentPath = currentPath,
                files = files,
                selectFile = key.selectFile,
                updatePath = { currentPath = it },
                createDir = { operation = SelectorOperation.CreateDir },
                selectDir = {
                    val path = currentPath
                    key.onSelected(path)
                    back()
                }
            )
            return@BaseScreen
        }
        if (com.movtery.zalithlauncher.ui.theme.isBoxy()) {
            HeroFileSelector(
                isVisible = isVisible,
                startPath = key.startPath,
                currentPath = currentPath,
                files = files,
                selectFile = key.selectFile,
                updatePath = { currentPath = it },
                createDir = { operation = SelectorOperation.CreateDir },
                selectDir = {
                    val path = currentPath
                    key.onSelected(path)
                    back()
                }
            )
            return@BaseScreen
        }
        if (com.movtery.zalithlauncher.ui.theme.isModern()) {
            CyberFileSelector(
                isVisible = isVisible,
                startPath = key.startPath,
                currentPath = currentPath,
                files = files,
                selectFile = key.selectFile,
                updatePath = { currentPath = it },
                createDir = { operation = SelectorOperation.CreateDir },
                selectDir = {
                    val path = currentPath
                    key.onSelected(path)
                    back()
                }
            )
            return@BaseScreen
        }
        Row(
            modifier = Modifier
                .padding(all = 12.dp)
                .fillMaxSize()
        ) {
            LeftActionMenu(
                isVisible = isVisible,
                backEnabled = currentPath != key.startPath,
                backToParent = {
                    File(currentPath).parentFile?.let {
                        currentPath = it.absolutePath
                    }
                },
                createDir = { operation = SelectorOperation.CreateDir },
                selectDir = {
                    val path = currentPath
                    key.onSelected(path)
                    back()
                },
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(2.5f)
            )

            FilesLayout(
                isVisible = isVisible,
                currentPath = currentPath,
                updatePath = { path ->
                    currentPath = path
                },
                files = files,
                selectFile = key.selectFile,
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(7.5f)
                    .padding(start = 12.dp)
            )
        }
    }
}

@Composable
private fun LeftActionMenu(
    isVisible: Boolean,
    backEnabled: Boolean,
    backToParent: () -> Unit,
    selectDir: () -> Unit,
    createDir: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ctx = rememberAnimatedContext(isVisible = isVisible)

    if (com.movtery.zalithlauncher.ui.theme.LocalNevStyle.current.futuristic) {
        //Futuristik: panel "Alat" berisi kisi ubin ikon + label
        Column(
            modifier = modifier.animated(ctx, from = AnimatedDirection.Left),
            verticalArrangement = Arrangement.Bottom
        ) {
            com.movtery.zalithlauncher.ui.components.BackgroundCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Alat",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FuturisticToolTile(
                            modifier = Modifier.weight(1f),
                            icon = R.drawable.ic_arrow_back,
                            label = stringResource(R.string.files_back_to_parent),
                            enabled = backEnabled,
                            onClick = backToParent
                        )
                        FuturisticToolTile(
                            modifier = Modifier.weight(1f),
                            icon = R.drawable.ic_create_new_folder_filled,
                            label = stringResource(R.string.files_create_dir),
                            onClick = createDir
                        )
                        FuturisticToolTile(
                            modifier = Modifier.weight(1f),
                            icon = R.drawable.ic_check,
                            label = stringResource(R.string.files_select_dir),
                            highlighted = true,
                            onClick = selectDir
                        )
                    }
                }
            }
        }
        return
    }

    Column(
        modifier = modifier.animated(ctx, from = AnimatedDirection.Left),
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.Bottom),
    ) {
        ScalingActionButton(
            enabled = backEnabled,
            modifier = Modifier.fillMaxWidth(),
            onClick = backToParent
        ) {
            MarqueeText(text = stringResource(R.string.files_back_to_parent))
        }
        ScalingActionButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = createDir
        ) {
            MarqueeText(text = stringResource(R.string.files_create_dir))
        }
        ScalingActionButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = selectDir
        ) {
            MarqueeText(text = stringResource(R.string.files_select_dir))
        }
    }
}

@Composable
private fun TopPathHeader(
    path: String,
    modifier: Modifier = Modifier,
) {
    //bar path berbentuk kapsul dengan garis tepi gradasi
    val barShape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 6.dp)
            .border(1.dp, Brush.horizontalGradient(listOf(NevRed.Outline, NevRed.OutlineBright)), barShape)
            .background(NevRed.PanelBrush, barShape)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            text = stringResource(R.string.files_current_path, path),
            style = MaterialTheme.typography.labelLarge,
            maxLines = 2
        )
    }
}

@Composable
private fun FilesLayout(
    isVisible: Boolean,
    currentPath: String,
    files: List<File>,
    updatePath: (String) -> Unit,
    selectFile: Boolean,
    modifier: Modifier = Modifier
) {
    val ctx = rememberAnimatedContext(isVisible = isVisible)

    BackgroundCard(
        modifier = modifier.animated(ctx, from = AnimatedDirection.Right),
        shape = MaterialTheme.shapes.extraLarge
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopPathHeader(
                modifier = Modifier.fillMaxWidth(),
                path = currentPath
            )

            if (files.isNotEmpty()) {
                val scrollState = rememberLazyGridState()
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 260.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .nonInteractiveScrollbar(
                            state = scrollState.scrollIndicatorState!!,
                            orientation = Orientation.Vertical,
                        ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    state = scrollState,
                ) {
                    items(files, key = { it.absolutePath }) { file ->
                        FileItem(
                            modifier = Modifier.fillMaxWidth(),
                            file = file,
                            onClick = {
                                if (!selectFile && file.isDirectory) {
                                    updatePath(file.absolutePath)
                                }
                            }
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    ScalingLabel(
                        text = stringResource(R.string.files_no_selectable_content)
                    )
                }
            }
        }
    }
}

@Composable
private fun FileItem(
    modifier: Modifier = Modifier,
    file: File,
    onClick: () -> Unit = {},
    color: Color = NevRed.Panel,
    contentColor: Color = NevRed.OnPanel,
) {
    val scale = remember { Animatable(initialValue = 0.95f) }
    LaunchedEffect(Unit) {
        scale.animateTo(targetValue = 1f, animationSpec = getAnimateTween())
    }
    NevGradientSurface(
        modifier = modifier
            .nevGlow(RoundedCornerShape(18.dp), 6.dp, 0.4f)
            .graphicsLayer(scaleY = scale.value, scaleX = scale.value),
        color = color,
        contentColor = contentColor,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, NevRed.OutlineBright.copy(alpha = 0.6f)),
        onClick = onClick
    ) {
        BaseFileItem(
            file = file,
            modifier = Modifier.padding(all = 12.dp)
        )
    }
}

/** Ubin alat bergaya Futuristik: ikon emas + label di bawah, bingkai emas (terang saat disorot). */
@Composable
private fun FuturisticToolTile(
    icon: Int,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    highlighted: Boolean = false
) {
    val gold = MaterialTheme.colorScheme.primary
    val alpha = if (enabled) 1f else 0.4f
    com.movtery.zalithlauncher.ui.theme.NevGradientSurface(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            if (highlighted) 1.6.dp else 1.dp,
            gold.copy(alpha = if (highlighted) 0.95f else 0.5f * alpha)
        )
    ) {
        Column(
            modifier = Modifier
                .padding(vertical = 12.dp, horizontal = 4.dp)
                .alpha(alpha),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                modifier = Modifier.size(24.dp),
                painter = painterResource(icon),
                tint = gold,
                contentDescription = null
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
        }
    }
}

/** Pilih Lokasi gaya Cyber: jejak folder di atas, kisi folder, bilah pilih di bawah. */
@Composable
private fun CyberFileSelector(
    isVisible: Boolean,
    startPath: String,
    currentPath: String,
    files: List<File>,
    selectFile: Boolean,
    updatePath: (String) -> Unit,
    createDir: () -> Unit,
    selectDir: () -> Unit
) {
    val ctx = rememberAnimatedContext(isVisible = isVisible)
    //jejak folder: dari akar sampai folder sekarang
    val crumbs = remember(currentPath) {
        generateSequence(File(currentPath)) { it.parentFile }
            .filter { it.name.isNotEmpty() }
            .toList()
            .asReversed()
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .animated(ctx, from = AnimatedDirection.Right),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val crumbScroll = rememberScrollState()
            LaunchedEffect(currentPath, crumbScroll.maxValue) {
                crumbScroll.scrollTo(crumbScroll.maxValue)
            }
            Row(
                modifier = Modifier.weight(1f).horizontalScroll(crumbScroll),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                crumbs.forEach { dir ->
                    CyberButton(
                        text = dir.name,
                        primary = dir.absolutePath == currentPath,
                        //tidak boleh naik melewati folder awal
                        enabled = dir.absolutePath == startPath ||
                                dir.absolutePath.startsWith(startPath.trimEnd('/') + "/"),
                        onClick = { updatePath(dir.absolutePath) }
                    )
                }
            }
            CyberButton(
                text = stringResource(R.string.files_create_dir),
                icon = R.drawable.ic_create_new_folder_filled,
                onClick = createDir
            )
        }

        if (com.movtery.zalithlauncher.ui.theme.isNevDesign()) {
            //Default: satu panel berisi ubin folder lima kolom, tombol aksi di bawahnya
            CyberPanel(modifier = Modifier.fillMaxWidth().weight(1f)) {
                if (files.isNotEmpty()) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(5),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(files, key = { it.absolutePath }) { file ->
                            DepthTile(
                                title = file.name,
                                subtitle = formatDate(
                                    date = Date(file.lastModified()),
                                    pattern = stringResource(R.string.date_format)
                                ),
                                leading = {
                                    TintIcon(
                                        icon = if (file.isDirectory) R.drawable.ic_folder_outlined
                                        else R.drawable.ic_description_outlined,
                                        tint = if (file.isDirectory) IconTint.Gold else IconTint.Teal
                                    )
                                },
                                onClick = {
                                    if (!selectFile && file.isDirectory) updatePath(file.absolutePath)
                                }
                            )
                        }
                    }
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        ScalingLabel(text = stringResource(R.string.files_no_selectable_content))
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CyberButton(
                    text = stringResource(R.string.files_back_to_parent),
                    icon = R.drawable.ic_arrow_back,
                    enabled = currentPath != startPath,
                    onClick = {
                        File(currentPath).parentFile?.let { updatePath(it.absolutePath) }
                    }
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.weight(1f))
                CyberButton(
                    text = stringResource(R.string.files_select_dir),
                    icon = R.drawable.ic_check,
                    primary = true,
                    onClick = selectDir
                )
            }
            return@Column
        }

        if (files.isNotEmpty()) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 150.dp),
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(files, key = { it.absolutePath }) { file ->
                    CyberPanel(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            if (!selectFile && file.isDirectory) updatePath(file.absolutePath)
                        }
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                modifier = Modifier.size(22.dp),
                                painter = painterResource(
                                    if (file.isDirectory) R.drawable.ic_folder_outlined
                                    else R.drawable.ic_description_outlined
                                ),
                                contentDescription = null,
                                tint = NevRed.AccentText
                            )
                            MarqueeText(
                                text = file.name,
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = formatDate(
                                    date = Date(file.lastModified()),
                                    pattern = stringResource(R.string.date_format)
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = NevRed.Muted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center
            ) {
                ScalingLabel(text = stringResource(R.string.files_no_selectable_content))
            }
        }

        CyberPanel(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(start = 14.dp, top = 6.dp, end = 6.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.files_current_path, currentPath),
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                CyberButton(
                    text = stringResource(R.string.files_back_to_parent),
                    icon = R.drawable.ic_arrow_back,
                    enabled = currentPath != startPath,
                    onClick = {
                        File(currentPath).parentFile?.let { updatePath(it.absolutePath) }
                    }
                )
                CyberButton(
                    text = stringResource(R.string.files_select_dir),
                    icon = R.drawable.ic_check,
                    primary = true,
                    onClick = selectDir
                )
            }
        }
    }
}

/** Pilih Lokasi gaya Hero: jalur di atas, ubin folder rapat, tombol aksi di bawah. */
@Composable
private fun HeroFileSelector(
    isVisible: Boolean,
    startPath: String,
    currentPath: String,
    files: List<File>,
    selectFile: Boolean,
    updatePath: (String) -> Unit,
    createDir: () -> Unit,
    selectDir: () -> Unit
) {
    val ctx = rememberAnimatedContext(isVisible = isVisible)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .animated(ctx, from = AnimatedDirection.Right),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        HeroBlock(modifier = Modifier.fillMaxWidth()) {
            Text(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                text = stringResource(R.string.files_current_path, currentPath),
                style = MaterialTheme.typography.labelLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (files.isNotEmpty()) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 180.dp),
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                items(files, key = { it.absolutePath }) { file ->
                    HeroBlock(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            if (!selectFile && file.isDirectory) updatePath(file.absolutePath)
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                modifier = Modifier.size(20.dp),
                                painter = painterResource(
                                    if (file.isDirectory) R.drawable.ic_folder_outlined
                                    else R.drawable.ic_description_outlined
                                ),
                                contentDescription = null
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                MarqueeText(
                                    text = file.name,
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Text(
                                    text = formatDate(
                                        date = Date(file.lastModified()),
                                        pattern = stringResource(R.string.date_format)
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NevRed.Muted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center
            ) {
                ScalingLabel(text = stringResource(R.string.files_no_selectable_content))
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HeroButton(
                text = stringResource(R.string.files_back_to_parent),
                icon = R.drawable.ic_arrow_back,
                enabled = currentPath != startPath,
                onClick = {
                    File(currentPath).parentFile?.let { updatePath(it.absolutePath) }
                }
            )
            Box(modifier = Modifier.weight(1f))
            HeroButton(
                text = stringResource(R.string.files_create_dir),
                icon = R.drawable.ic_create_new_folder_filled,
                onClick = createDir
            )
            HeroButton(
                text = stringResource(R.string.files_select_dir),
                icon = R.drawable.ic_check,
                primary = true,
                onClick = selectDir
            )
        }
    }
}

/** Pilih Lokasi gaya Futuristik: jejak folder kapsul, kisi folder kapsul, bilah aksi di bawah. */
@Composable
private fun FuturisticFileSelector(
    isVisible: Boolean,
    startPath: String,
    currentPath: String,
    files: List<File>,
    selectFile: Boolean,
    updatePath: (String) -> Unit,
    createDir: () -> Unit,
    selectDir: () -> Unit
) {
    val ctx = rememberAnimatedContext(isVisible = isVisible)
    val crumbs = remember(currentPath) {
        generateSequence(File(currentPath)) { it.parentFile }
            .filter { it.name.isNotEmpty() }
            .toList()
            .asReversed()
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 8.dp, end = 12.dp, top = 4.dp, bottom = 10.dp)
            .animated(ctx, from = AnimatedDirection.Right),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val crumbScroll = rememberScrollState()
        LaunchedEffect(currentPath, crumbScroll.maxValue) {
            crumbScroll.scrollTo(crumbScroll.maxValue)
        }
        FutBar(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.weight(1f).horizontalScroll(crumbScroll),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                crumbs.forEach { dir ->
                    FutButton(
                        text = dir.name,
                        primary = dir.absolutePath == currentPath,
                        //tidak boleh naik melewati folder awal
                        enabled = dir.absolutePath == startPath ||
                                dir.absolutePath.startsWith(startPath.trimEnd('/') + "/"),
                        onClick = { updatePath(dir.absolutePath) }
                    )
                }
            }
        }

        if (files.isNotEmpty()) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 190.dp),
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(files, key = { it.absolutePath }) { file ->
                    val openable = !selectFile && file.isDirectory
                    BackgroundCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = openable) { updatePath(file.absolutePath) }
                                .padding(start = 8.dp, top = 8.dp, end = 12.dp, bottom = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(
                                        MaterialTheme.colorScheme.primary,
                                        androidx.compose.foundation.shape.CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    modifier = Modifier.size(20.dp),
                                    painter = painterResource(
                                        if (file.isDirectory) R.drawable.ic_folder_outlined
                                        else R.drawable.ic_description_outlined
                                    ),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                MarqueeText(
                                    text = file.name,
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Text(
                                    modifier = Modifier.alpha(0.6f),
                                    text = formatDate(
                                        date = Date(file.lastModified()),
                                        pattern = stringResource(R.string.date_format)
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1
                                )
                            }
                            if (openable) Text(text = "\u203A", style = MaterialTheme.typography.titleLarge)
                        }
                    }
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                ScalingLabel(text = stringResource(R.string.files_no_selectable_content))
            }
        }

        FutBar {
            FutButton(
                text = stringResource(R.string.files_back_to_parent),
                icon = R.drawable.ic_arrow_back,
                enabled = currentPath != startPath,
                onClick = { File(currentPath).parentFile?.let { updatePath(it.absolutePath) } }
            )
            FutButton(
                text = stringResource(R.string.files_create_dir),
                icon = R.drawable.ic_create_new_folder_filled,
                onClick = createDir
            )
            FutButton(
                text = stringResource(R.string.files_select_dir),
                icon = R.drawable.ic_check,
                primary = true,
                onClick = selectDir
            )
        }
    }
}
