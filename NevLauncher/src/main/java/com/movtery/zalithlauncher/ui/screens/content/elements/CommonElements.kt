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

package com.movtery.zalithlauncher.ui.screens.content.elements
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.drawBehind
import com.movtery.zalithlauncher.ui.components.CyberHexShape
import com.movtery.zalithlauncher.ui.components.CyberSlantShape
import com.movtery.zalithlauncher.ui.components.CyberSlantButton
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.ui.draw.alpha
import com.movtery.zalithlauncher.ui.theme.NevRed
import com.movtery.zalithlauncher.ui.components.CyberButton
import com.movtery.zalithlauncher.ui.components.CyberPanel
import com.movtery.zalithlauncher.ui.components.CyberHeader
import com.movtery.zalithlauncher.ui.components.CyberDialog
import com.movtery.zalithlauncher.ui.theme.isSolidTone
import com.movtery.zalithlauncher.ui.theme.NevGradientSurface

import android.net.Uri
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContract
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import com.movtery.zalithlauncher.ui.theme.CircleShape
import com.movtery.zalithlauncher.ui.theme.RoundedCornerShape
import com.movtery.zalithlauncher.ui.theme.Button
import androidx.compose.material3.CircularProgressIndicator
import com.movtery.zalithlauncher.ui.theme.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.movtery.zalithlauncher.ui.theme.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.context.copyLocalFile
import com.movtery.zalithlauncher.context.getFileName
import com.movtery.zalithlauncher.contract.extensionToMimeType
import com.movtery.zalithlauncher.coroutine.Task
import com.movtery.zalithlauncher.coroutine.TaskLogOutput
import com.movtery.zalithlauncher.coroutine.TaskStage
import com.movtery.zalithlauncher.coroutine.TitledTask
import com.movtery.zalithlauncher.ui.AndroidStringText
import com.movtery.zalithlauncher.ui.androidText
import com.movtery.zalithlauncher.ui.components.IconTextButton
import com.movtery.zalithlauncher.ui.components.MarqueeText
import com.movtery.zalithlauncher.ui.components.TaskLogCard
import com.movtery.zalithlauncher.ui.components.rememberDialogMaxHeight
import com.movtery.zalithlauncher.ui.screens.TitledNavKey
import com.movtery.zalithlauncher.ui.theme.cardColor
import com.movtery.zalithlauncher.ui.theme.onCardColor
import com.movtery.zalithlauncher.utils.file.checkExtensionOrThrow
import com.movtery.zalithlauncher.utils.file.formatFileSize
import com.movtery.zalithlauncher.utils.platform.bytesToMB
import com.movtery.zalithlauncher.utils.platform.getTotalMemory
import com.movtery.zalithlauncher.utils.platform.getUsedMemory
import com.movtery.zalithlauncher.utils.string.getMessageOrToString
import com.movtery.zalithlauncher.viewmodel.ErrorViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import kotlin.time.Duration.Companion.milliseconds

/**
 * [androidx.compose.material3.DisabledAlpha]
 */
const val DisabledAlpha = 0.38f

@Composable
fun CategoryIcon(
    @DrawableRes
    icon: Int,
    @StringRes
    textRes: Int
) {
    Icon(
        painter = painterResource(icon),
        contentDescription = stringResource(textRes),
        modifier = Modifier.size(24.dp)
    )
}

data class CategoryItem(
    val key: TitledNavKey,
    val icon: @Composable () -> Unit,
    val textRes: Int,
    val division: Boolean = false
)

/**
 * 排序方式枚举
 */
enum class SortByEnum(val textRes: Int) {
    /** 按照名称排序 */
    Name(R.string.sort_by_name),
    /** 按照文件名称排序 */
    FileName(R.string.sort_by_file_name),
    /** 按照文件上次修改时间排序 */
    FileModifiedTime(R.string.sort_by_last_modified),
    /** 按照上次游玩时间排序 */
    LastPlayed(R.string.sort_by_last_played)
}

/**
 * 通用的排序方式下来菜单
 * @param enums 当前菜单支持的排序方式
 * @param currentEnum 当前的排序方式
 * @param onEnumChanged 变更当前的排序方式
 * @param isAscending 当前是否为升序
 * @param onToggleSortOrder 切换当前的排序顺序
 */
@Composable
fun SortByDropdownMenu(
    expanded: Boolean,
    onClose: () -> Unit,
    enums: List<SortByEnum>,
    currentEnum: SortByEnum,
    onEnumChanged: (SortByEnum) -> Unit,
    isAscending: Boolean,
    onToggleSortOrder: () -> Unit
) {
    DropdownMenu(
        border = com.movtery.zalithlauncher.ui.theme.boxyBorder(),
        expanded = expanded,
        onDismissRequest = onClose,
        shape = MaterialTheme.shapes.large
    ) {
        enums.forEach { item ->
            DropdownMenuItem(
                text = { Text(stringResource(item.textRes)) },
                onClick = {
                    onEnumChanged(item)
                },
                trailingIcon = if (item == currentEnum) {
                    {
                        IconButton(
                            onClick = onToggleSortOrder
                        ) {
                            val rotation by animateFloatAsState(
                                if (isAscending) 0f else 180f
                            )
                            Icon(
                                modifier = Modifier.rotate(rotation),
                                painter = painterResource(R.drawable.ic_keyboard_double_arrow_up),
                                contentDescription = null
                            )
                        }
                    }
                } else null
            )
        }
    }
}

/**
 * 多 Uri 导入文件任务构建器
 * @param checkExtension 检查被选中的文件后缀是否符合要求
 */
@Composable
fun rememberMultipleUriImportTaskBuilder(
    id: String,
    targetDir: File,
    errorTitle: String = stringResource(R.string.generic_error),
    errorMessage: String? = stringResource(R.string.error_import_file),
    checkExtension: List<String>? = null,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit = {},
    onFileCopied: suspend (Task, File) -> Unit = { _, _ -> },
    onImported: () -> Unit = {}
): (List<Uri>) -> Task {
    val context = LocalContext.current
    val cErrorTitle by rememberUpdatedState(errorTitle)
    val cErrorMessage by rememberUpdatedState(errorMessage)
    val cSubmitError by rememberUpdatedState(submitError)
    val cOnFileCopied by rememberUpdatedState(onFileCopied)
    val cOnImported by rememberUpdatedState(onImported)

    return remember(id) {
        object : (List<Uri>) -> Task {
            override fun invoke(uris: List<Uri>): Task {
                return Task.runTask(
                    id = id,
                    dispatcher = Dispatchers.IO,
                    task = { task ->
                        task.updateProgress(-1f)
                        task.updateMessage(null)
                        uris.forEach { uri ->
                            try {
                                val fileName = context.getFileName(uri) ?: throw IOException("Failed to get file name")
                                task.updateProgress(-1f)
                                task.updateMessage(androidText(fileName))
                                val outputFile = File(targetDir, fileName)
                                if (checkExtension != null) {
                                    outputFile.checkExtensionOrThrow(checkExtension)
                                }
                                context.copyLocalFile(uri, outputFile)
                                //成功复制，如调用者有额外操作，可使用回调运行
                                cOnFileCopied(task, outputFile)
                            } catch (e: Exception) {
                                val eString = e.getMessageOrToString()
                                val messageString = if (cErrorMessage != null) {
                                    cErrorMessage + "\n" + eString
                                } else {
                                    eString
                                }

                                cSubmitError(
                                    ErrorViewModel.ThrowableMessage(
                                        title = androidText(cErrorTitle),
                                        message = androidText(messageString)
                                    )
                                )
                            }
                        }
                        cOnImported()
                    }
                )
            }
        }
    }
}

@Composable
fun ImportMultipleFileButton(
    extension: String,
    progressUris: (uris: List<Uri>) -> Unit,
    modifier: Modifier = Modifier,
    painter: Painter = painterResource(R.drawable.ic_add),
    text: String = stringResource(R.string.generic_import)
) {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        uris.takeIf { it.isNotEmpty() }?.let { uris1 ->
            progressUris(uris1)
        }
    }

    IconTextButton(
        modifier = modifier,
        onClick = {
            launcher.launch(extension.extensionToMimeType())
        },
        painter = painter,
        text = text
    )
}

@Composable
fun ImportSingleFileButton(
    extension: String,
    progressUris: (uris: List<Uri>) -> Unit,
    modifier: Modifier = Modifier,
    painter: Painter = painterResource(R.drawable.ic_add),
    text: String = stringResource(R.string.generic_import),
    onClick: () -> Unit = {},
    onLongClick: ((launch: () -> Unit) -> Unit)? = null
) {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { uri1 ->
            progressUris(listOf(uri1))
        }
    }

    IconTextButton(
        modifier = modifier,
        onClick = {
            onClick()
            launcher.launch(extension.extensionToMimeType())
        },
        painter = painter,
        text = text,
        onLongClick = {
            if (onLongClick != null) {
                onLongClick { launcher.launch(extension.extensionToMimeType()) }
            } else {
                launcher.launch(extension.extensionToMimeType())
            }
        }
    )
}

@Composable
fun <I, O> ImportFileButton(
    contract: ActivityResultContract<I, O>,
    onLaunch: (launcher: ManagedActivityResultLauncher<I, O>) -> Unit,
    progressOutput: (output: O) -> Unit,
    modifier: Modifier = Modifier,
    painter: Painter = painterResource(R.drawable.ic_add),
    text: String = stringResource(R.string.generic_import)
) {
    val launcher = rememberLauncherForActivityResult(
        contract = contract,
        onResult = progressOutput
    )

    IconTextButton(
        modifier = modifier,
        onClick = {
            onLaunch(launcher)
        },
        painter = painter,
        text = text
    )
}

@Composable
fun TitleTaskFlowDialog(
    title: String,
    tasks: List<TitledTask>,
    onCancel: () -> Unit = {},
    logOutput: TaskLogOutput? = null
) {
    if (com.movtery.zalithlauncher.ui.theme.isBoxy()) {
        HeroTaskFlowDialog(title, tasks, onCancel, logOutput)
        return
    }
    if (com.movtery.zalithlauncher.ui.theme.isModern()) {
        CyberTaskFlowDialog(title, tasks, onCancel, logOutput)
        return
    }
    if (com.movtery.zalithlauncher.ui.theme.LocalNevStyle.current.futuristic) {
        FuturisticTaskFlowDialog(title, tasks, onCancel, logOutput)
        return
    }

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = logOutput == null
        )
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .heightIn(max = rememberDialogMaxHeight())
                .fillMaxHeight(),
            contentAlignment = Alignment.Center
        ) {
            NevGradientSurface(
                modifier = Modifier
                    .padding(all = 6.dp)
                    .heightIn(max = (maxHeight - 12.dp).coerceAtMost(rememberDialogMaxHeight()))
                    .wrapContentHeight()
                    .then(
                        if (logOutput != null) {
                            Modifier.fillMaxWidth(0.8f)
                        } else Modifier
                    ),
                shape = MaterialTheme.shapes.extraLarge,
                border = com.movtery.zalithlauncher.ui.theme.boxyBorder(),
                color = cardColor(false),
                contentColor = onCardColor(),
                shadowElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (logOutput == null) {
                        TaskFlowListColumn(
                            title = title,
                            tasks = tasks,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    } else {
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            TaskFlowListColumn(
                                title = title,
                                tasks = tasks,
                                modifier = Modifier.weight(1f)
                            )
                            TaskLogCard(
                                logOutput = logOutput,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                    }

                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onCancel
                    ) {
                        MarqueeText(text = stringResource(R.string.generic_cancel))
                    }
                }
            }
        }
    }
}

/** Jendela proses gaya Hero: panel dari bawah, persen besar, semua langkah di kiri. */
@Composable
private fun HeroTaskFlowDialog(
    title: String,
    tasks: List<TitledTask>,
    onCancel: () -> Unit,
    logOutput: TaskLogOutput?
) {
    val stages = tasks.map { key(it.task.id) { it.task.stage.collectAsStateWithLifecycle() } }
    val progresses = tasks.map { key(it.task.id) { it.task.progress.collectAsStateWithLifecycle() } }

    val total = tasks.size.coerceAtLeast(1)
    val overall = (tasks.indices.sumOf { i ->
        when (stages[i].value) {
            TaskStage.COMPLETED -> 1.0
            TaskStage.RUNNING -> progresses[i].value.coerceAtLeast(0f).toDouble()
            TaskStage.PREPARING -> 0.0
        }
    }.toFloat() / total).coerceIn(0f, 1f)
    val allDone = tasks.isNotEmpty() && stages.all { it.value == TaskStage.COMPLETED }
    val activeIndex = stages.indexOfFirst { it.value == TaskStage.RUNNING }.takeIf { it >= 0 }
        ?: stages.indexOfFirst { it.value == TaskStage.PREPARING }.takeIf { it >= 0 }
        ?: tasks.lastIndex
    val active = tasks.getOrNull(activeIndex)
    val animated by animateFloatAsState(targetValue = overall, label = "HeroTaskProgress")

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false
        )
    ) {
        com.movtery.zalithlauncher.ui.components.DesignCanvas(modifier = Modifier.fillMaxSize()) {
            val strong = MaterialTheme.colorScheme.primary
            val onStrong = MaterialTheme.colorScheme.onPrimary
            Row(modifier = Modifier.fillMaxSize().background(NevRed.PanelDeep)) {
                //kolom persen: terisi dari bawah mengikuti progres
                androidx.compose.foundation.layout.BoxWithConstraints(
                    modifier = Modifier.width(500.dp).fillMaxHeight().background(NevRed.SurfaceHigh)
                ) {
                    val full = maxHeight
                    val column: @Composable (Color) -> Unit = { color ->
                        Column(
                            modifier = Modifier.fillMaxWidth().height(full).padding(40.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = stringResource(R.string.download_task_flow_label),
                                    fontSize = 14.sp,
                                    letterSpacing = 4.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = color.copy(alpha = 0.7f)
                                )
                                Text(
                                    text = title.uppercase(),
                                    fontSize = 34.sp,
                                    lineHeight = 40.sp,
                                    fontWeight = FontWeight.Black,
                                    color = color,
                                    maxLines = 2
                                )
                            }
                            Text(
                                text = "${(animated * 100).toInt()}%",
                                fontSize = 150.sp,
                                lineHeight = 160.sp,
                                fontWeight = FontWeight.Black,
                                color = color,
                                maxLines = 1
                            )
                            Text(
                                text = stringResource(R.string.task_step_of, (activeIndex + 1).coerceAtLeast(1), tasks.size),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = color
                            )
                        }
                    }
                    column(NevRed.OnPanel)
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(full * animated.coerceIn(0f, 1f))
                            .clipToBounds()
                            .background(strong)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentHeight(align = Alignment.Bottom, unbounded = true)
                        ) {
                            column(onStrong)
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f).fillMaxHeight().padding(horizontal = 36.dp, vertical = 30.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.task_running_now),
                            fontSize = 17.sp,
                            color = NevRed.Muted
                        )
                        if (active != null) {
                            AndroidStringText(
                                text = active.title,
                                style = MaterialTheme.typography.headlineLarge.copy(fontSize = 38.sp, lineHeight = 44.sp),
                                fontWeight = FontWeight.Black,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().height(116.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (active != null) {
                            key(active.task.id) {
                                HeroTaskStats(task = active.task)
                            }
                        }
                    }

                    val gridState = rememberLazyGridState()
                    LaunchedEffect(activeIndex) {
                        if (activeIndex >= 0) gridState.animateScrollToItem(activeIndex)
                    }
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        state = gridState,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(count = tasks.size) { index ->
                            val stage = stages.getOrNull(index)?.value ?: TaskStage.PREPARING
                            val current = index == activeIndex && !allDone
                            val content = if (current) onStrong else NevRed.OnPanel
                            Column(
                                modifier = Modifier
                                    .height(128.dp)
                                    .background(
                                        when {
                                            current -> strong
                                            stage == TaskStage.COMPLETED -> NevRed.SurfaceHighest
                                            else -> NevRed.SurfaceHigh
                                        }
                                    )
                                    .padding(horizontal = 20.dp, vertical = 14.dp)
                                    .alpha(if (!current && stage == TaskStage.PREPARING) 0.6f else 1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (stage == TaskStage.COMPLETED) "✓" else (index + 1).toString().padStart(2, '0'),
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Black,
                                    color = content
                                )
                                AndroidStringText(
                                    text = tasks[index].title,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontSize = 16.sp,
                                        lineHeight = 20.sp,
                                        color = content
                                    ),
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    if (logOutput != null) {
                        TaskLogCard(
                            logOutput = logOutput,
                            modifier = Modifier.height(150.dp).fillMaxWidth()
                        )
                    }

                    com.movtery.zalithlauncher.ui.components.KitButton(
                        modifier = Modifier.fillMaxWidth().height(68.dp),
                        text = stringResource(R.string.generic_cancel).uppercase(),
                        background = strong,
                        content = onStrong,
                        size = 19.sp,
                        spacing = 4.sp,
                        onClick = onCancel
                    )
                }
            }
        }
    }
}

/** Ubin File, Ukuran, dan Kecepatan pada jendela proses Hero. */
@Composable
private fun RowScope.HeroTaskStats(task: Task) {
    val stage by task.stage.collectAsStateWithLifecycle()
    val message by task.message.collectAsStateWithLifecycle()
    val rate by task.rateBytesPerSec.collectAsStateWithLifecycle()
    if (stage != TaskStage.RUNNING) return

    @Composable
    fun Tile(label: String, weight: Float, content: @Composable () -> Unit) {
        Column(
            modifier = Modifier
                .weight(weight)
                .fillMaxHeight()
                .background(NevRed.SurfaceHigh)
                .border(1.dp, NevRed.Outline)
                .padding(horizontal = 22.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = label.uppercase(),
                fontSize = 13.sp,
                letterSpacing = 3.sp,
                fontWeight = FontWeight.Bold,
                color = NevRed.Muted
            )
            content()
        }
    }

    @Composable
    fun Value(text: String) {
        Text(text = text, fontSize = 28.sp, fontWeight = FontWeight.Black, maxLines = 1)
    }

    message?.let { current ->
        //pesan unduhan berisi: file selesai, total file, ukuran selesai, total ukuran
        val args = (current as? com.movtery.zalithlauncher.ui.AndroidStringText.StringRes)?.args
        if (args != null && args.size == 4) {
            Tile(stringResource(R.string.task_stat_files), 1f) { Value("${args[0]} / ${args[1]}") }
            Tile(stringResource(R.string.task_stat_size), 1.4f) { Value("${args[2]} / ${args[3]}") }
        } else {
            Tile(stringResource(R.string.task_stat_status), 2.4f) {
                AndroidStringText(
                    text = current,
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 19.sp),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
    rate?.let { bytes ->
        Tile(stringResource(R.string.task_stat_speed), 1f) { Value("${formatFileSize(bytes)}/s") }
    }
}

/** Jendela proses gaya Cyber: persen besar, daftar semua langkah, detail langkah berjalan. */
@Composable
private fun CyberTaskFlowDialog(
    title: String,
    tasks: List<TitledTask>,
    onCancel: () -> Unit,
    logOutput: TaskLogOutput?
) {
    val stages = tasks.map { key(it.task.id) { it.task.stage.collectAsStateWithLifecycle() } }
    val progresses = tasks.map { key(it.task.id) { it.task.progress.collectAsStateWithLifecycle() } }

    val total = tasks.size.coerceAtLeast(1)
    val overall = (tasks.indices.sumOf { i ->
        when (stages[i].value) {
            TaskStage.COMPLETED -> 1.0
            TaskStage.RUNNING -> progresses[i].value.coerceAtLeast(0f).toDouble()
            TaskStage.PREPARING -> 0.0
        }
    }.toFloat() / total).coerceIn(0f, 1f)
    val allDone = tasks.isNotEmpty() && stages.all { it.value == TaskStage.COMPLETED }
    val activeIndex = stages.indexOfFirst { it.value == TaskStage.RUNNING }.takeIf { it >= 0 }
        ?: stages.indexOfFirst { it.value == TaskStage.PREPARING }.takeIf { it >= 0 }
        ?: tasks.lastIndex
    val active = tasks.getOrNull(activeIndex)
    val animated by animateFloatAsState(targetValue = overall, label = "CyberTaskProgress")

    if (com.movtery.zalithlauncher.ui.theme.LocalNevStyle.current.cyber) {
        CyberHudTaskDialog(
            title = title,
            tasks = tasks,
            stages = stages.map { it.value },
            progress = animated,
            activeIndex = activeIndex,
            allDone = allDone,
            onCancel = onCancel,
            logOutput = logOutput
        )
        return
    }

    CyberDialog(onDismissRequest = {}, dismissOnClickOutside = false) {
        CyberHeader(
            kicker = stringResource(R.string.download_task_flow_label),
            title = title,
            trailing = {
                Text(
                    text = "${(animated * 100).toInt()}%",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = NevRed.AccentText
                )
            }
        )
        //bar bersegmen
        Row(
            modifier = Modifier.fillMaxWidth().height(10.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            val segments = 40
            repeat(segments) { i ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(
                            if (i < (animated * segments).toInt()) MaterialTheme.colorScheme.primary
                            else NevRed.SurfaceHigh
                        )
                )
            }
        }

        Row(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val listState = rememberLazyListState()
            LaunchedEffect(activeIndex) {
                if (activeIndex >= 0) listState.animateScrollToItem(activeIndex)
            }
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                state = listState,
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                itemsIndexed(tasks) { index, item ->
                    val stage = stages.getOrNull(index)?.value ?: TaskStage.PREPARING
                    CyberPanel(
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(if (stage == TaskStage.PREPARING && index != activeIndex) 0.55f else 1f),
                        selected = index == activeIndex && !allDone
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = when {
                                    stage == TaskStage.COMPLETED -> "✓"
                                    index == activeIndex -> "●"
                                    else -> "○"
                                },
                                style = MaterialTheme.typography.labelLarge
                            )
                            AndroidStringText(
                                modifier = Modifier.weight(1f),
                                text = item.title,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${index + 1} / ${tasks.size}",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CyberPanel(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.cyber_task_running),
                            style = MaterialTheme.typography.labelSmall,
                            color = NevRed.Muted,
                            letterSpacing = 2.sp
                        )
                        if (active != null) {
                            key(active.task.id) {
                                ActiveTaskStatus(task = active.task, allDone = allDone)
                            }
                        }
                    }
                }
                if (logOutput != null) {
                    TaskLogCard(
                        logOutput = logOutput,
                        modifier = Modifier.weight(1f).fillMaxWidth()
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
                CyberButton(
                    modifier = Modifier.fillMaxWidth(),
                    text = stringResource(R.string.generic_cancel),
                    icon = R.drawable.ic_close,
                    onClick = onCancel
                )
            }
        }
    }
}

/** Jendela proses gaya Futuristik: panel melebar di bawah layar, tiap langkah jadi satu segmen bar. */
@Composable
private fun FuturisticTaskFlowDialog(
    title: String,
    tasks: List<TitledTask>,
    onCancel: () -> Unit,
    logOutput: TaskLogOutput?
) {
    val stages = tasks.map { key(it.task.id) { it.task.stage.collectAsStateWithLifecycle() } }
    val progresses = tasks.map { key(it.task.id) { it.task.progress.collectAsStateWithLifecycle() } }

    val total = tasks.size.coerceAtLeast(1)
    val overall = (tasks.indices.sumOf { i ->
        when (stages[i].value) {
            TaskStage.COMPLETED -> 1.0
            TaskStage.RUNNING -> progresses[i].value.coerceAtLeast(0f).toDouble()
            TaskStage.PREPARING -> 0.0
        }
    }.toFloat() / total).coerceIn(0f, 1f)
    val allDone = tasks.isNotEmpty() && stages.all { it.value == TaskStage.COMPLETED }
    val activeIndex = stages.indexOfFirst { it.value == TaskStage.RUNNING }.takeIf { it >= 0 }
        ?: stages.indexOfFirst { it.value == TaskStage.PREPARING }.takeIf { it >= 0 }
        ?: tasks.lastIndex
    val active = tasks.getOrNull(activeIndex)
    val animated by animateFloatAsState(targetValue = overall, label = "FuturisticTaskProgress")

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.BottomCenter
        ) {
            val shape = RoundedCornerShape(32.dp)
            NevGradientSurface(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .fillMaxWidth()
                    .then(if (logOutput != null) Modifier.fillMaxHeight(0.9f) else Modifier),
                shape = shape,
                color = NevRed.PanelDeep,
                contentColor = NevRed.OnPanel,
                shadowElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .then(
                            if (com.movtery.zalithlauncher.ui.theme.isLayered()) {
                                Modifier.background(com.movtery.zalithlauncher.ui.theme.panelDepthBrush())
                            } else Modifier
                        )
                        .border(1.dp, NevRed.Outline, shape)
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title.uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = NevRed.AccentText,
                                letterSpacing = 3.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (active != null) {
                                AndroidStringText(
                                    text = active.title,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Text(
                            text = "${(animated * 100).toInt()}%",
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Black,
                            color = NevRed.AccentText
                        )
                    }

                    //satu segmen per langkah; nama langkah disembunyikan bila terlalu banyak
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        tasks.forEachIndexed { index, item ->
                            val stage = stages.getOrNull(index)?.value ?: TaskStage.PREPARING
                            val value = progresses.getOrNull(index)?.value ?: 0f
                            val current = index == activeIndex && !allDone
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                val barModifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(CircleShape)
                                if (stage == TaskStage.RUNNING && value < 0f) {
                                    LinearProgressIndicator(
                                        modifier = barModifier,
                                        trackColor = NevRed.SurfaceHigh
                                    )
                                } else {
                                    Box(modifier = barModifier.background(NevRed.SurfaceHigh)) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(
                                                    when (stage) {
                                                        TaskStage.COMPLETED -> 1f
                                                        TaskStage.RUNNING -> value.coerceIn(0f, 1f)
                                                        TaskStage.PREPARING -> 0f
                                                    }
                                                )
                                                .fillMaxHeight()
                                                .background(MaterialTheme.colorScheme.primary)
                                        )
                                    }
                                }
                                if (tasks.size <= 8) {
                                    AndroidStringText(
                                        modifier = Modifier.alpha(if (current) 1f else 0.55f),
                                        text = item.title,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (current) FontWeight.Bold else FontWeight.Normal,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    if (logOutput != null) {
                        TaskLogCard(
                            logOutput = logOutput,
                            modifier = Modifier.weight(1f).fillMaxWidth()
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (active != null) {
                                key(active.task.id) {
                                    TaskStatChips(task = active.task)
                                }
                            }
                        }
                        Button(
                            modifier = Modifier.width(220.dp),
                            onClick = onCancel
                        ) {
                            MarqueeText(text = stringResource(R.string.generic_cancel))
                        }
                    }
                }
            }
        }
    }
}

/** Kotak angka (file, ukuran, kecepatan) untuk langkah yang sedang berjalan. */
@Composable
private fun RowScope.TaskStatChips(task: Task) {
    val stage by task.stage.collectAsStateWithLifecycle()
    val message by task.message.collectAsStateWithLifecycle()
    val rate by task.rateBytesPerSec.collectAsStateWithLifecycle()
    if (stage != TaskStage.RUNNING) return

    message?.let { current ->
        //pesan unduhan berisi: file selesai, total file, ukuran selesai, total ukuran
        val args = (current as? com.movtery.zalithlauncher.ui.AndroidStringText.StringRes)?.args
        if (args != null && args.size == 4) {
            TaskStatChip(stringResource(R.string.task_stat_files)) {
                TaskStatValue("${args[0]} / ${args[1]}")
            }
            TaskStatChip(stringResource(R.string.task_stat_size)) {
                TaskStatValue("${args[2]} / ${args[3]}")
            }
        } else {
            TaskStatChip(stringResource(R.string.task_stat_status), Modifier.weight(1f, fill = false)) {
                AndroidStringText(
                    text = current,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
    rate?.let { bytes ->
        TaskStatChip(stringResource(R.string.task_stat_speed)) {
            TaskStatValue("${formatFileSize(bytes)}/s")
        }
    }
}

@Composable
private fun TaskStatChip(
    label: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(NevRed.SurfaceHigh)
            .border(1.dp, NevRed.Outline, shape)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = NevRed.Muted)
        content()
    }
}

@Composable
private fun TaskStatValue(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.ExtraBold,
        maxLines = 1
    )
}

/** Jendela proses khas Cyber: cincin persen di kiri, garis waktu langkah di kanan. */
@Composable
private fun CyberHudTaskDialog(
    title: String,
    tasks: List<TitledTask>,
    stages: List<TaskStage>,
    progress: Float,
    activeIndex: Int,
    allDone: Boolean,
    onCancel: () -> Unit,
    logOutput: TaskLogOutput?
) {
    val active = tasks.getOrNull(activeIndex)
    val accent = MaterialTheme.colorScheme.primary
    val dim = NevRed.SurfaceHigh
    val outline = NevRed.Outline

    CyberDialog(onDismissRequest = {}, dismissOnClickOutside = false) {
        Text(
            text = stringResource(R.string.download_task_flow_label).uppercase() + " // " + title.uppercase(),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            letterSpacing = 3.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Row(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier.weight(0.75f).fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .drawBehind {
                            val outer = minOf(size.width, size.height) / 2f - 2.dp.toPx()
                            val inner = outer * 0.8f
                            val ticks = 60
                            repeat(ticks) { i ->
                                val angle = Math.toRadians(i * 360.0 / ticks - 90.0)
                                val dx = kotlin.math.cos(angle).toFloat()
                                val dy = kotlin.math.sin(angle).toFloat()
                                drawLine(
                                    color = if (i < (progress * ticks).toInt()) accent else dim,
                                    start = Offset(center.x + dx * inner, center.y + dy * inner),
                                    end = Offset(center.x + dx * outer, center.y + dy * outer),
                                    strokeWidth = outer * 0.055f
                                )
                            }
                            drawCircle(outline, radius = outer * 0.68f, style = Stroke(width = 1.dp.toPx()))
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${(progress * 100).toInt()}%",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (active != null) {
                    key(active.task.id) {
                        ActiveTaskStatus(task = active.task, allDone = allDone)
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1.25f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val listState = rememberLazyListState()
                LaunchedEffect(activeIndex) {
                    if (activeIndex >= 0) listState.animateScrollToItem(activeIndex)
                }
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    state = listState
                ) {
                    itemsIndexed(tasks) { index, item ->
                        val stage = stages.getOrNull(index) ?: TaskStage.PREPARING
                        val done = stage == TaskStage.COMPLETED
                        val current = index == activeIndex && !allDone
                        val reached = done || current
                        Row(
                            modifier = Modifier.fillMaxWidth().height(40.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(22.dp)
                                    .fillMaxHeight()
                                    .drawBehind {
                                        //garis waktu menyambung antar langkah
                                        val x = size.width / 2f
                                        val w = 2.dp.toPx()
                                        if (index > 0) drawLine(if (reached) accent else outline, Offset(x, 0f), Offset(x, size.height / 2f), w)
                                        if (index < tasks.lastIndex) drawLine(if (done) accent else outline, Offset(x, size.height / 2f), Offset(x, size.height), w)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 22.dp, height = 20.dp)
                                        .background(if (reached) accent else NevRed.PanelDeep, CyberHexShape)
                                        .border(1.dp, if (reached) accent else outline, CyberHexShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (done) Text(
                                        text = "✓",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .then(
                                        if (current) Modifier
                                            .background(NevRed.SurfaceHighest, CyberSlantShape)
                                            .border(1.dp, NevRed.OutlineBright, CyberSlantShape)
                                        else Modifier
                                    )
                                    .alpha(if (reached) 1f else 0.5f)
                                    .padding(horizontal = 14.dp, vertical = 7.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AndroidStringText(
                                    modifier = Modifier.weight(1f),
                                    text = item.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = stringResource(
                                        when {
                                            done -> R.string.cyber_task_done
                                            current -> R.string.cyber_task_now
                                            else -> R.string.cyber_task_queued
                                        }
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NevRed.AccentText,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
                if (logOutput != null) {
                    TaskLogCard(
                        logOutput = logOutput,
                        modifier = Modifier.weight(0.8f).fillMaxWidth()
                    )
                }
                CyberSlantButton(
                    modifier = Modifier.align(Alignment.End),
                    text = stringResource(R.string.generic_cancel),
                    onClick = onCancel
                )
            }
        }
    }
}

/**
 * 任务流程摘要卡片：标题 + 整体百分比 + 当前任务 + 整体进度条 + 当前状态
 */
@Composable
private fun TaskFlowListColumn(
    title: String,
    tasks: List<TitledTask>,
    modifier: Modifier = Modifier
) {
    //收集每个任务的状态，用于计算整体进度
    val stages = tasks.map { key(it.task.id) { it.task.stage.collectAsStateWithLifecycle() } }
    val progresses = tasks.map { key(it.task.id) { it.task.progress.collectAsStateWithLifecycle() } }

    val total = tasks.size.coerceAtLeast(1)
    val completedCount = stages.count { it.value == TaskStage.COMPLETED }
    val overall = tasks.indices.sumOf { i ->
        when (stages[i].value) {
            TaskStage.COMPLETED -> 1.0
            TaskStage.RUNNING -> progresses[i].value.coerceAtLeast(0f).toDouble()
            TaskStage.PREPARING -> 0.0
        }
    }.toFloat() / total

    val allDone = tasks.isNotEmpty() && completedCount == tasks.size
    val activeIndex = stages.indexOfFirst { it.value == TaskStage.RUNNING }.takeIf { it >= 0 }
        ?: stages.indexOfFirst { it.value == TaskStage.PREPARING }.takeIf { it >= 0 }
        ?: tasks.lastIndex
    val active = tasks.getOrNull(activeIndex)
    val stepNumber = if (allDone) tasks.size else (activeIndex + 1).coerceAtLeast(1)

    val animatedOverall by animateFloatAsState(
        targetValue = overall.coerceIn(0f, 1f),
        label = "TaskFlowOverallProgress"
    )

    val colorScheme = MaterialTheme.colorScheme
    val accent = colorScheme.primary
    val accentEnd = colorScheme.tertiary

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        //头部：图标 + 标签/标题 + 百分比徽章
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.14f))
                    .border(1.dp, accent.copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    modifier = Modifier.size(24.dp),
                    painter = painterResource(if (allDone) R.drawable.ic_check else R.drawable.ic_download),
                    contentDescription = null,
                    tint = accent
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.download_task_flow_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = colorScheme.onSurfaceVariant,
                    letterSpacing = 1.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    modifier = Modifier.padding(top = 2.dp),
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.14f))
                    .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${(animatedOverall * 100).toInt()}%",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                    maxLines = 1
                )
            }
        }

        //当前任务胶囊
        if (active != null) {
            val pillShape = RoundedCornerShape(18.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(pillShape)
                    .background(colorScheme.surfaceVariant.copy(alpha = if (isSolidTone()) 1f else 0.45f))
                    .border(1.dp, colorScheme.outlineVariant, pillShape)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
                AndroidStringText(
                    modifier = Modifier.weight(1f),
                    text = active.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$stepNumber / ${tasks.size}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colorScheme.onSurfaceVariant,
                    letterSpacing = 1.sp,
                    maxLines = 1
                )
            }
        }

        //整体进度条（渐变）
        val barShape = RoundedCornerShape(50)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(barShape)
                .background(colorScheme.surfaceVariant.copy(alpha = if (isSolidTone()) 1f else 0.45f))
                .border(1.dp, colorScheme.outlineVariant, barShape)
        ) {
            if (animatedOverall > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(animatedOverall)
                        .clip(barShape)
                        .background(Brush.horizontalGradient(listOf(accent, accentEnd)))
                )
            }
        }

        //当前任务的状态信息
        if (active != null) {
            key(active.task.id) {
                ActiveTaskStatus(
                    task = active.task,
                    allDone = allDone
                )
            }
        }
    }
}

@Composable
private fun ActiveTaskStatus(
    task: Task,
    allDone: Boolean,
    modifier: Modifier = Modifier
) {
    val taskStage by task.stage.collectAsStateWithLifecycle()
    val taskMessage by task.message.collectAsStateWithLifecycle()
    val rateBytesPerSec by task.rateBytesPerSec.collectAsStateWithLifecycle()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (allDone) {
            Icon(
                modifier = Modifier.size(16.dp),
                painter = painterResource(R.drawable.ic_check),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        } else {
            CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                strokeWidth = 2.dp
            )
        }

        val message = taskMessage?.takeIf { taskStage == TaskStage.RUNNING }
        if (message != null) {
            AndroidStringText(
                modifier = Modifier.weight(1f),
                text = message,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        } else {
            Spacer(modifier = Modifier.weight(1f))
        }

        if (taskStage == TaskStage.RUNNING) {
            rateBytesPerSec?.let { bytes ->
                val text = remember(bytes) { "${formatFileSize(bytes)}/s" }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * 内存显示（已使用、内存预览、总内存）
 * 可以直观的展示当前设备的运行内存可用情况
 * @param delay 计算内存信息频率间隔时间
 * @param preview 需要预览的内存，将展示在所有可用内存中的占用情况（单位:MB）
 */
@Composable
fun MemoryPreview(
    modifier: Modifier = Modifier,
    delay: Long = 1000,
    preview: Double? = null,
    mainColor: Color = MaterialTheme.colorScheme.primary,
    backgroundColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    textStyle: TextStyle = MaterialTheme.typography.labelMedium,
    textColorOnMemory: Color = MaterialTheme.colorScheme.onPrimary,
    textColorOnBackground: Color = MaterialTheme.colorScheme.onSurface,
    usedText: @Composable (usedMemory: Double, totalMemory: Double) -> String,
    previewText: (@Composable (preview: Double) -> String)? = null
) {
    val context = LocalContext.current

    //总内存、已使用内存（单位：MB）
    var totalMemory by remember { mutableDoubleStateOf(0.0) }
    var usedMemory by remember { mutableDoubleStateOf(0.0) }

    LaunchedEffect(Unit) {
        infinityCancellableBlock(delay = delay) {
            //总内存
            totalMemory = getTotalMemory(context).bytesToMB()
            //已使用内存
            usedMemory = getUsedMemory(context).bytesToMB()
        }
    }

    //计算已使用内存比例（基于总内存计算）
    val usedRatio by animateFloatAsState(
        targetValue = if (totalMemory > 0) usedMemory.toFloat() / totalMemory.toFloat() else 0f
    )
    //预览内存比例（基于可用内存计算）
    val previewRatio = remember(preview, totalMemory, usedMemory) {
        if (preview != null && totalMemory > 0) {
            //可用内存，这里不使用getFreeMemory函数
            val availableMemory = totalMemory.toFloat() - usedMemory.toFloat()
            if (availableMemory > 0) preview.toFloat() / availableMemory else 0f
        } else 0f
    }

    //内存进度条直观展示
    Box(
        modifier = modifier
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
    ) {
        val usedText = usedText(usedMemory, totalMemory)

        @Composable
        fun UsedMemoryText(
            modifier: Modifier = Modifier,
            textColor: Color = textColorOnMemory,
            marquee: Boolean = true
        ) {
            if (marquee) {
                MarqueeText(
                    modifier = modifier,
                    text = usedText,
                    style = textStyle,
                    color = textColor
                )
            } else {
                Text(
                    modifier = modifier,
                    text = usedText,
                    style = textStyle,
                    color = textColor,
                    softWrap = false,
                    maxLines = 1
                )
            }
        }

        if (preview == null) {
            UsedMemoryText(
                modifier = Modifier.padding(horizontal = 8.dp),
                textColor = textColorOnBackground,
                marquee = false,
            )
        }

        Row(modifier = Modifier.fillMaxWidth()) {
            //已使用内存部分
            if (usedRatio > 0) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(usedRatio)
                        .clip(
                            RoundedCornerShape(
                                topStart = 12.dp,
                                bottomStart = 12.dp,
                                topEnd = if (usedRatio == 1f) 12.dp else 0.dp,
                                bottomEnd = if (usedRatio == 1f) 12.dp else 0.dp
                            )
                        )
                        .background(mainColor),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (preview != null) {
                        UsedMemoryText(
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                    } else {
                        UsedMemoryText(
                            modifier = Modifier
                                .width(IntrinsicSize.Max)
                                .padding(start = 8.dp),
                            textColor = textColorOnMemory,
                            marquee = false,
                        )
                    }
                }
            }

            Row(modifier = Modifier.weight(1f)) {
                //预览内存部分
                if (preview != null && previewRatio > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(previewRatio)
                            .clip(
                                RoundedCornerShape(
                                    topStart = if (usedRatio == 0f) 12.dp else 0.dp,
                                    bottomStart = if (usedRatio == 0f) 12.dp else 0.dp,
                                    topEnd = if (previewRatio == 1f) 12.dp else 0.dp,
                                    bottomEnd = if (previewRatio == 1f) 12.dp else 0.dp
                                )
                            )
                            .background(mainColor.copy(alpha = 0.5f)),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        previewText?.invoke(preview)?.let { text ->
                            MarqueeText(
                                modifier = Modifier.padding(horizontal = 8.dp),
                                text = text,
                                style = textStyle,
                                color = textColorOnMemory
                            )
                        }
                    }
                }
            }
        }
    }
}

private suspend fun infinityCancellableBlock(
    delay: Long = 1000,
    block: suspend () -> Unit
) = withContext(Dispatchers.Default) {
    while (true) {
        try {
            block()
            ensureActive()
            delay(delay.milliseconds)
        } catch (_: CancellationException) {
            break
        }
    }
}
