/*
 * Nev Launcher
 * Menu Tugas dengan tata letak sendiri untuk gaya Default, Futuristik, Cyber, dan Hero.
 */

package com.movtery.zalithlauncher.ui.screens.main

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.coroutine.Task
import com.movtery.zalithlauncher.coroutine.TaskSystem
import com.movtery.zalithlauncher.ui.AndroidStringText
import com.movtery.zalithlauncher.ui.components.DesignCanvas
import com.movtery.zalithlauncher.ui.components.KitBar
import com.movtery.zalithlauncher.ui.components.KitButton
import com.movtery.zalithlauncher.ui.components.KitSegments
import com.movtery.zalithlauncher.ui.components.UiLook
import com.movtery.zalithlauncher.ui.components.kitPanelBrush
import com.movtery.zalithlauncher.ui.theme.NevRed
import com.movtery.zalithlauncher.utils.file.formatFileSize

/** Keadaan satu tugas yang siap ditampilkan. */
private class TaskView(
    val progress: Float,
    val message: AndroidStringText?,
    val rate: String?,
    val percent: String
)

@Composable
private fun rememberTaskView(task: Task): TaskView {
    val progress by task.progress.collectAsStateWithLifecycle()
    val message by task.message.collectAsStateWithLifecycle()
    val bytes by task.rateBytesPerSec.collectAsStateWithLifecycle()
    val rate = remember(bytes) { bytes?.let { "${formatFileSize(it)}/s" } }
    return TaskView(progress, message, rate, if (progress < 0f) "…" else "${(progress * 100).toInt()}%")
}

@Composable
private fun TaskMessage(view: TaskView, size: Int, color: Color = NevRed.OnPanel, maxLines: Int = 3) {
    view.message?.let { message ->
        AndroidStringText(
            text = message,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = size.sp,
                lineHeight = (size * 1.3f).sp,
                color = color
            ),
            fontWeight = FontWeight.Bold,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
internal fun StyledTaskMenu(
    look: UiLook,
    tasks: List<Task>,
    onCollapse: () -> Unit
) {
    DesignCanvas(modifier = Modifier.fillMaxSize()) {
        when (look) {
            UiLook.DEFAULT -> DefaultTasks(tasks, onCollapse, Modifier.align(Alignment.CenterEnd))
            UiLook.FUTURISTIC -> FuturisticTasks(tasks, onCollapse, Modifier.align(Alignment.BottomCenter))
            UiLook.CYBER -> CyberTasks(tasks, onCollapse, Modifier.align(Alignment.Center))
            else -> HeroTasks(tasks, onCollapse, Modifier.align(Alignment.BottomCenter))
        }
    }
}

/** Default: laci di kanan, tiap tugas kartu dengan cincin persen. */
@Composable
private fun DefaultTasks(tasks: List<Task>, onCollapse: () -> Unit, modifier: Modifier) {
    val shape = RoundedCornerShape(32.dp)
    Column(
        modifier = modifier
            .padding(12.dp)
            .width(688.dp)
            .fillMaxHeight()
            .pointerInput(Unit) {}
            .background(kitPanelBrush(), shape)
            .border(1.5.dp, NevRed.Outline, shape)
            .padding(horizontal = 26.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.main_task_menu),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    color = NevRed.OnPanel
                )
                Text(text = stringResource(R.string.task_count_running, tasks.size), fontSize = 17.sp, color = NevRed.Muted)
            }
            KitButton(
                modifier = Modifier.size(48.dp),
                text = null,
                icon = R.drawable.ic_close,
                onClick = onCollapse,
                shape = CircleShape,
                background = NevRed.SurfaceHigh
            )
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(tasks, key = { it.id }) { task ->
                val view = rememberTaskView(task)
                val card = RoundedCornerShape(24.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NevRed.SurfaceHigh, card)
                        .border(1.dp, NevRed.Outline, card)
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(modifier = Modifier.size(62.dp), contentAlignment = Alignment.Center) {
                            if (view.progress < 0f) {
                                CircularProgressIndicator(modifier = Modifier.fillMaxSize(), strokeWidth = 6.dp)
                            } else {
                                CircularProgressIndicator(
                                    progress = { view.progress },
                                    modifier = Modifier.fillMaxSize(),
                                    strokeWidth = 6.dp,
                                    trackColor = NevRed.SurfaceHighest
                                )
                            }
                            Text(text = view.percent, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = NevRed.OnPanel)
                        }
                        Box(modifier = Modifier.weight(1f)) { TaskMessage(view, 18) }
                        KitButton(
                            modifier = Modifier.size(44.dp),
                            text = null,
                            icon = R.drawable.ic_close,
                            onClick = { TaskSystem.cancelTask(task.id) },
                            shape = CircleShape,
                            background = NevRed.SurfaceHighest
                        )
                    }
                    KitBar(
                        fraction = view.progress,
                        modifier = Modifier.fillMaxWidth().height(10.dp),
                        track = NevRed.SurfaceHighest,
                        shape = CircleShape
                    )
                    view.rate?.let { Text(text = it, fontSize = 15.sp, color = NevRed.Muted) }
                }
            }
        }
    }
}

/** Futuristik: panel bawah, tugas pertama besar, sisanya berbentuk kapsul. */
@Composable
private fun FuturisticTasks(tasks: List<Task>, onCollapse: () -> Unit, modifier: Modifier) {
    val shape = RoundedCornerShape(44.dp)
    Column(
        modifier = modifier
            .padding(horizontal = 40.dp, vertical = 16.dp)
            .fillMaxWidth()
            .pointerInput(Unit) {}
            .background(kitPanelBrush(), shape)
            .border(2.dp, NevRed.OutlineBright, shape)
            .padding(horizontal = 40.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        val first = tasks.firstOrNull() ?: return@Column
        val view = rememberTaskView(first)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.main_task_menu).uppercase(),
                    fontSize = 14.sp,
                    letterSpacing = 4.sp,
                    fontWeight = FontWeight.Bold,
                    color = NevRed.AccentText
                )
                TaskMessage(view, 24)
                view.rate?.let { Text(text = it, fontSize = 16.sp, color = NevRed.Muted) }
            }
            Text(text = view.percent, fontSize = 76.sp, fontWeight = FontWeight.Black, color = NevRed.AccentText)
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            KitBar(fraction = view.progress, modifier = Modifier.weight(1f).height(18.dp), shape = CircleShape)
            KitButton(
                modifier = Modifier.width(150.dp).height(50.dp),
                text = stringResource(R.string.generic_cancel),
                icon = R.drawable.ic_close,
                onClick = { TaskSystem.cancelTask(first.id) },
                shape = CircleShape,
                border = NevRed.OutlineBright
            )
        }
        if (tasks.size > 1) {
            LazyColumn(
                modifier = Modifier.heightIn(max = 164.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(tasks.drop(1), key = { it.id }) { task ->
                    val item = rememberTaskView(task)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 68.dp)
                            .border(1.5.dp, NevRed.Outline, CircleShape)
                            .padding(start = 26.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(modifier = Modifier.width(520.dp)) { TaskMessage(item, 16, maxLines = 2) }
                        KitBar(fraction = item.progress, modifier = Modifier.weight(1f).height(10.dp), shape = CircleShape)
                        Text(text = item.percent, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = NevRed.AccentText)
                        KitButton(
                            modifier = Modifier.size(46.dp),
                            text = null,
                            icon = R.drawable.ic_close,
                            onClick = { TaskSystem.cancelTask(task.id) },
                            shape = CircleShape,
                            border = NevRed.OutlineBright
                        )
                    }
                }
            }
        }
        KitButton(
            modifier = Modifier.align(Alignment.CenterHorizontally).width(260.dp).height(52.dp),
            text = stringResource(R.string.task_hide),
            onClick = onCollapse,
            shape = CircleShape,
            background = MaterialTheme.colorScheme.primary,
            content = MaterialTheme.colorScheme.onPrimary
        )
    }
}

/** Cyber: daftar bernomor dengan bar bersegmen. */
@Composable
private fun CyberTasks(tasks: List<Task>, onCollapse: () -> Unit, modifier: Modifier) {
    val cut = CutCornerShape(topStart = 16.dp, bottomEnd = 16.dp)
    val accent = MaterialTheme.colorScheme.primary
    Column(
        modifier = modifier
            .width(1300.dp)
            .fillMaxHeight(0.9f)
            .pointerInput(Unit) {}
            .background(NevRed.PanelDeep, cut)
            .border(2.dp, accent.copy(alpha = 0.7f), cut)
            .padding(horizontal = 34.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                modifier = Modifier.weight(1f),
                text = stringResource(R.string.main_task_menu).uppercase() + " // " + tasks.size.toString().padStart(2, '0'),
                fontSize = 24.sp,
                letterSpacing = 5.sp,
                fontWeight = FontWeight.Black,
                color = NevRed.OnPanel
            )
            KitButton(
                modifier = Modifier.width(190.dp).height(46.dp),
                text = stringResource(R.string.task_hide).uppercase(),
                icon = R.drawable.ic_arrow_left_rounded,
                onClick = onCollapse,
                content = NevRed.AccentText,
                spacing = 2.sp
            )
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            itemsIndexed(tasks, key = { _, task -> task.id }) { index, task ->
                val view = rememberTaskView(task)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NevRed.SurfaceHigh, cut)
                        .border(2.dp, if (index == 0) accent else accent.copy(alpha = 0.45f), cut)
                        .padding(horizontal = 22.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Text(
                            text = (index + 1).toString().padStart(2, '0'),
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Black,
                            color = NevRed.AccentText
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            TaskMessage(view, 17)
                            view.rate?.let { Text(text = it, fontSize = 15.sp, color = NevRed.Muted) }
                        }
                        Text(text = view.percent, fontSize = 32.sp, fontWeight = FontWeight.Black, color = NevRed.AccentText)
                        KitButton(
                            modifier = Modifier.width(120.dp).height(46.dp),
                            text = stringResource(R.string.generic_cancel).uppercase(),
                            onClick = { TaskSystem.cancelTask(task.id) },
                            shape = CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp),
                            border = accent,
                            spacing = 2.sp,
                            size = 16.sp
                        )
                    }
                    KitSegments(fraction = view.progress, modifier = Modifier.fillMaxWidth().height(18.dp))
                }
            }
        }
    }
}

/** Hero: panel bawah berisi ubin kotak dengan persen besar. */
@Composable
private fun HeroTasks(tasks: List<Task>, onCollapse: () -> Unit, modifier: Modifier) {
    val strong = MaterialTheme.colorScheme.primary
    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(530.dp)
            .pointerInput(Unit) {}
            .background(NevRed.PanelDeep)
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(4.dp).background(strong))
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.main_task_menu).uppercase(),
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Black,
                    color = NevRed.OnPanel
                )
                KitButton(
                    modifier = Modifier.size(52.dp),
                    text = null,
                    icon = R.drawable.ic_close,
                    onClick = onCollapse,
                    background = strong,
                    content = MaterialTheme.colorScheme.onPrimary
                )
            }
            LazyRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(tasks, key = { it.id }) { task ->
                    val view = rememberTaskView(task)
                    Column(
                        modifier = Modifier
                            .width(504.dp)
                            .fillMaxHeight()
                            .background(NevRed.SurfaceHigh)
                            .border(1.dp, NevRed.Outline)
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = view.percent,
                            fontSize = 88.sp,
                            lineHeight = 92.sp,
                            fontWeight = FontWeight.Black,
                            color = NevRed.OnPanel
                        )
                        KitBar(
                            fraction = view.progress,
                            modifier = Modifier.fillMaxWidth().height(16.dp),
                            track = NevRed.SurfaceHighest
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            TaskMessage(view, 19)
                            view.rate?.let { Text(text = it, fontSize = 16.sp, color = NevRed.Muted) }
                        }
                        KitButton(
                            modifier = Modifier.fillMaxWidth().height(58.dp),
                            text = stringResource(R.string.generic_cancel).uppercase(),
                            icon = R.drawable.ic_close,
                            onClick = { TaskSystem.cancelTask(task.id) },
                            background = NevRed.SurfaceHighest
                        )
                    }
                }
            }
        }
    }
}
