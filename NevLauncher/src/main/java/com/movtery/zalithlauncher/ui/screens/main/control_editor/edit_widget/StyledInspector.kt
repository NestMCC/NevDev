/*
 * Nev Launcher
 * Jendela "Mengedit tombol" dengan tata letak sendiri untuk tiap gaya desain.
 */

package com.movtery.zalithlauncher.ui.screens.main.control_editor.edit_widget

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import com.movtery.zalithlauncher.ui.theme.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.ui.components.DesignCanvas
import com.movtery.zalithlauncher.ui.components.KitBar
import com.movtery.zalithlauncher.ui.components.KitButton
import com.movtery.zalithlauncher.ui.components.KitSegments
import com.movtery.zalithlauncher.ui.components.SliderValueEditDialog
import com.movtery.zalithlauncher.ui.components.UiLook
import com.movtery.zalithlauncher.ui.components.kitPanelBrush
import com.movtery.zalithlauncher.ui.screens.TitledNavKey
import com.movtery.zalithlauncher.ui.screens.content.elements.CategoryItem
import com.movtery.zalithlauncher.ui.theme.NevRed
import java.text.DecimalFormat

/** Kepadatan layar asli; di dalam kanvas rancangan [LocalDensity] sudah diganti. */
internal val LocalInspectorDensity = staticCompositionLocalOf<Density?> { null }

/** Kepadatan kanvas rancangan, dipakai isi tab Informasi. */
internal val LocalCanvasDensity = staticCompositionLocalOf<Density?> { null }

/** Satu baris isian pada tab Informasi. [sizeGroup] = termasuk kelompok ukuran. */
internal sealed interface InfoField {
    val title: String
    val sizeGroup: Boolean

    class Choice(
        override val title: String,
        override val sizeGroup: Boolean,
        val options: List<String>,
        val selected: Int,
        val onSelect: (Int) -> Unit
    ) : InfoField

    class Slide(
        override val title: String,
        override val sizeGroup: Boolean,
        val value: Float,
        val range: ClosedFloatingPointRange<Float>,
        val suffix: String,
        val onChange: (Float) -> Unit,
        val onFinished: () -> Unit
    ) : InfoField
}

/** Letak tombol pada layar dalam pecahan 0..1, untuk peta posisi Cyber. */
internal class PreviewRect(
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val screenRatio: Float
)

private class Actions(
    val previewText: String?,
    val onPreview: () -> Unit,
    val onDelete: () -> Unit,
    val onClone: () -> Unit,
    val onClose: () -> Unit
)

@Composable
internal fun StyledInspector(
    look: UiLook,
    categories: List<CategoryItem>,
    currentKey: TitledNavKey?,
    navigateTo: (TitledNavKey) -> Unit,
    previewText: String?,
    onPreview: () -> Unit,
    onDelete: () -> Unit,
    onClone: () -> Unit,
    onClose: () -> Unit,
    content: @Composable (Modifier) -> Unit
) {
    val density = LocalDensity.current
    val actions = Actions(previewText, onPreview, onDelete, onClone, onClose)

    DesignCanvas(modifier = Modifier.fillMaxSize()) {
        //isi tab memakai ukuran asli; tab Informasi beralih sendiri ke ukuran kanvas rancangan.
        //Susunan ini harus sama untuk semua tab agar NavDisplay tidak dibuat ulang.
        val canvas = LocalDensity.current
        val body: @Composable (Modifier) -> Unit = { modifier ->
            Box(modifier = modifier) {
                CompositionLocalProvider(
                    LocalDensity provides density,
                    LocalInspectorDensity provides density,
                    LocalCanvasDensity provides canvas
                ) {
                    content(Modifier.fillMaxSize())
                }
            }
        }
        when (look) {
            UiLook.DEFAULT -> DefaultFrame(categories, currentKey, navigateTo, actions, body, Modifier.align(Alignment.CenterEnd))
            UiLook.FUTURISTIC -> FuturisticFrame(categories, currentKey, navigateTo, actions, body)
            UiLook.CYBER -> CyberFrame(categories, currentKey, navigateTo, actions, body)
            else -> HeroFrame(categories, currentKey, navigateTo, actions, body)
        }
    }
}

private val Block = Modifier.pointerInput(Unit) {}

@Composable
private fun TabButton(
    item: CategoryItem,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier,
    shape: Shape,
    border: Color? = null,
    number: Int? = null,
    upper: Boolean = false,
    idle: Color = Color.Transparent
) {
    val content = if (selected) MaterialTheme.colorScheme.onPrimary else NevRed.OnPanel
    Row(
        modifier = modifier
            .background(if (selected) MaterialTheme.colorScheme.primary else idle, shape)
            .then(if (border != null) Modifier.border(1.5.dp, border, shape) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
    ) {
        if (number != null) {
            Text(
                text = number.toString().padStart(2, '0'),
                fontSize = 17.sp,
                fontWeight = FontWeight.Black,
                color = if (selected) content else NevRed.AccentText
            )
        } else {
            CompositionLocalProvider(androidx.compose.material3.LocalContentColor provides content) {
                item.icon()
            }
        }
        val label = stringResource(item.textRes)
        Text(
            text = if (upper) label.uppercase() else label,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = content,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DeleteCloneClose(
    actions: Actions,
    shape: Shape,
    height: Dp,
    upper: Boolean = false,
    closeBackground: Color = MaterialTheme.colorScheme.primary,
    closeContent: Color = MaterialTheme.colorScheme.onPrimary,
    border: Color? = null
) {
    fun String.cased() = if (upper) uppercase() else this
    KitButton(
        modifier = Modifier.width(150.dp).height(height),
        text = stringResource(R.string.generic_delete).cased(),
        icon = R.drawable.ic_delete_filled,
        onClick = actions.onDelete,
        shape = shape,
        background = NevRed.DangerTile,
        content = NevRed.DangerContent,
        border = border
    )
    KitButton(
        modifier = Modifier.width(210.dp).height(height),
        text = stringResource(R.string.control_editor_edit_dialog_clone_widget).cased(),
        icon = R.drawable.ic_file_copy_filled,
        onClick = actions.onClone,
        shape = shape,
        background = NevRed.SurfaceHigh,
        border = border
    )
    KitButton(
        modifier = Modifier.width(150.dp).height(height),
        text = stringResource(R.string.generic_close).cased(),
        onClick = actions.onClose,
        shape = shape,
        background = closeBackground,
        content = closeContent,
        border = border
    )
}

@Composable
private fun PreviewButton(actions: Actions, shape: Shape, modifier: Modifier, border: Color) {
    val text = actions.previewText ?: return
    KitButton(
        modifier = modifier,
        text = text,
        icon = R.drawable.ic_image_filled,
        onClick = actions.onPreview,
        shape = shape,
        border = border
    )
}

@Composable
private fun InspectorTitle(size: Int, upper: Boolean = false) {
    val title = stringResource(R.string.control_editor_inspector_subtitle)
    Column {
        Text(
            text = stringResource(R.string.control_editor_inspector_tag),
            fontSize = 13.sp,
            letterSpacing = 4.sp,
            fontWeight = FontWeight.Bold,
            color = NevRed.AccentText,
            maxLines = 1
        )
        Text(
            text = if (upper) title.uppercase() else title,
            fontSize = size.sp,
            fontWeight = FontWeight.Black,
            color = NevRed.OnPanel,
            maxLines = 1
        )
    }
}

/** Default: laci di kanan, game tetap terlihat di kiri. */
@Composable
private fun DefaultFrame(
    categories: List<CategoryItem>,
    currentKey: TitledNavKey?,
    navigateTo: (TitledNavKey) -> Unit,
    actions: Actions,
    body: @Composable (Modifier) -> Unit,
    modifier: Modifier
) {
    val shape = RoundedCornerShape(32.dp)
    Column(
        modifier = modifier
            .padding(10.dp)
            .width(1030.dp)
            .fillMaxHeight()
            .then(Block)
            .background(kitPanelBrush(), shape)
            .border(1.5.dp, NevRed.Outline, shape)
            .padding(horizontal = 24.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.weight(1f)) { InspectorTitle(28) }
            KitButton(
                modifier = Modifier.size(48.dp),
                text = null,
                icon = R.drawable.ic_close,
                onClick = actions.onClose,
                shape = CircleShape,
                background = NevRed.SurfaceHigh
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(NevRed.SurfaceHigh, CircleShape)
                .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            categories.forEach { item ->
                TabButton(item, currentKey == item.key, { navigateTo(item.key) }, Modifier.weight(1f).height(46.dp), CircleShape)
            }
        }
        body(Modifier.weight(1f).fillMaxWidth())
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PreviewButton(actions, CircleShape, Modifier.width(240.dp).height(58.dp), NevRed.OutlineBright)
            Box(modifier = Modifier.weight(1f))
            DeleteCloneClose(actions, CircleShape, 58.dp)
        }
    }
}

/** Futuristik: kapsul judul, isi, lalu dok tab dan aksi di bawah. */
@Composable
private fun FuturisticFrame(
    categories: List<CategoryItem>,
    currentKey: TitledNavKey?,
    navigateTo: (TitledNavKey) -> Unit,
    actions: Actions,
    body: @Composable (Modifier) -> Unit
) {
    @Composable
    fun Modifier.capsule(): Modifier = this
        .then(Block)
        .background(kitPanelBrush(), CircleShape)
        .border(1.5.dp, NevRed.OutlineBright, CircleShape)

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(62.dp).capsule().padding(start = 26.dp, end = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.control_editor_inspector_subtitle),
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                color = NevRed.OnPanel
            )
            Text(
                modifier = Modifier.weight(1f),
                text = stringResource(R.string.control_editor_inspector_tag),
                fontSize = 13.sp,
                letterSpacing = 4.sp,
                color = NevRed.AccentText,
                maxLines = 1
            )
            PreviewButton(actions, CircleShape, Modifier.width(240.dp).height(44.dp), NevRed.OutlineBright)
            KitButton(
                modifier = Modifier.size(44.dp),
                text = null,
                icon = R.drawable.ic_close,
                onClick = actions.onClose,
                shape = CircleShape,
                background = MaterialTheme.colorScheme.primary,
                content = MaterialTheme.colorScheme.onPrimary
            )
        }
        body(Modifier.weight(1f).fillMaxWidth().then(Block))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                modifier = Modifier.weight(1f).height(78.dp).capsule().padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { item ->
                    TabButton(item, currentKey == item.key, { navigateTo(item.key) }, Modifier.weight(1f).fillMaxHeight(), CircleShape)
                }
            }
            Row(
                modifier = Modifier.height(78.dp).capsule().padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DeleteCloneClose(
                    actions, CircleShape, 58.dp,
                    closeBackground = NevRed.SurfaceHigh, closeContent = NevRed.OnPanel
                )
            }
        }
    }
}

/** Cyber: bingkai sudut terpotong dan tab bernomor. */
@Composable
private fun CyberFrame(
    categories: List<CategoryItem>,
    currentKey: TitledNavKey?,
    navigateTo: (TitledNavKey) -> Unit,
    actions: Actions,
    body: @Composable (Modifier) -> Unit
) {
    val cut = CutCornerShape(topStart = 16.dp, bottomEnd = 16.dp)
    val accent = MaterialTheme.colorScheme.primary
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .then(Block)
            .background(NevRed.PanelDeep, cut)
            .border(2.dp, accent.copy(alpha = 0.7f), cut)
            .padding(horizontal = 28.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = (stringResource(R.string.control_editor_inspector_tag) + " // " +
                    stringResource(R.string.control_editor_inspector_subtitle)).uppercase(),
            fontSize = 24.sp,
            letterSpacing = 5.sp,
            fontWeight = FontWeight.Black,
            color = NevRed.OnPanel,
            maxLines = 1
        )
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            categories.forEachIndexed { index, item ->
                TabButton(
                    item, currentKey == item.key, { navigateTo(item.key) },
                    Modifier.height(52.dp), cut,
                    border = accent.copy(alpha = 0.6f), number = index + 1, upper = true
                )
            }
        }
        body(Modifier.weight(1f).fillMaxWidth())
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            PreviewButton(actions, cut, Modifier.width(260.dp).height(48.dp), accent)
            Box(modifier = Modifier.weight(1f))
            DeleteCloneClose(actions, cut, 52.dp, upper = true, border = accent.copy(alpha = 0.6f))
        }
    }
}

/** Hero: rail tab di kiri, blok kotak solid. */
@Composable
private fun HeroFrame(
    categories: List<CategoryItem>,
    currentKey: TitledNavKey?,
    navigateTo: (TitledNavKey) -> Unit,
    actions: Actions,
    body: @Composable (Modifier) -> Unit
) {
    val strong = MaterialTheme.colorScheme.primary
    val onStrong = MaterialTheme.colorScheme.onPrimary
    Column(modifier = Modifier.fillMaxSize().then(Block).background(NevRed.PanelDeep)) {
        Box(modifier = Modifier.fillMaxWidth().height(4.dp).background(strong))
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.weight(1f)) { InspectorTitle(30, upper = true) }
                KitButton(
                    modifier = Modifier.size(56.dp),
                    text = null,
                    icon = R.drawable.ic_close,
                    onClick = actions.onClose,
                    background = strong,
                    content = onStrong
                )
            }
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(
                    modifier = Modifier.width(220.dp).fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categories.forEach { item ->
                            TabButton(
                                item, currentKey == item.key, { navigateTo(item.key) },
                                Modifier.fillMaxWidth().height(86.dp), RectangleShape,
                                idle = NevRed.SurfaceHigh
                            )
                        }
                    }
                    PreviewButton(actions, RectangleShape, Modifier.fillMaxWidth().height(58.dp), NevRed.Outline)
                }
                Column(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    body(Modifier.weight(1f).fillMaxWidth())
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End)
                    ) {
                        DeleteCloneClose(actions, RectangleShape, 58.dp, upper = true)
                    }
                }
            }
        }
    }
}

// ---------------- isi tab Informasi ----------------

@Composable
internal fun StyledInfoContent(look: UiLook, fields: List<InfoField>, preview: PreviewRect) {
    val choices = fields.filterIsInstance<InfoField.Choice>()
    val slides = fields.filterIsInstance<InfoField.Slide>()

    when (look) {
        UiLook.DEFAULT -> Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ChoiceRows(look, choices, perRow = 3)
            slides.forEach { SlideCard(look, it, Modifier.fillMaxWidth()) }
        }
        UiLook.FUTURISTIC -> Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            listOf(false, true).forEach { size ->
                val shape = RoundedCornerShape(30.dp)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(kitPanelBrush(), shape)
                        .border(1.5.dp, NevRed.Outline, shape)
                        .padding(horizontal = 22.dp, vertical = 16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(if (size) R.string.inspector_size else R.string.inspector_position).uppercase(),
                        fontSize = 13.sp,
                        letterSpacing = 4.sp,
                        fontWeight = FontWeight.Bold,
                        color = NevRed.AccentText
                    )
                    fields.filter { it.sizeGroup == size }.forEach { field ->
                        when (field) {
                            is InfoField.Choice -> ChoiceItem(look, field, Modifier.fillMaxWidth())
                            is InfoField.Slide -> SlideCard(look, field, Modifier.fillMaxWidth())
                        }
                    }
                }
            }
        }
        UiLook.CYBER -> Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier.width(470.dp).fillMaxHeight().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PositionMap(preview)
                choices.forEach { ChoiceItem(look, it, Modifier.fillMaxWidth()) }
            }
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                slides.forEach { SlideCard(look, it, Modifier.fillMaxWidth()) }
            }
        }
        else -> Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ChoiceRows(look, choices, perRow = 3)
            slides.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pair.forEach { SlideCard(look, it, Modifier.weight(1f)) }
                    if (pair.size == 1) Box(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ChoiceRows(look: UiLook, choices: List<InfoField.Choice>, perRow: Int) {
    choices.chunked(perRow).forEach { row ->
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            row.forEach { ChoiceItem(look, it, Modifier.weight(1f)) }
            repeat(perRow - row.size) { Box(modifier = Modifier.weight(1f)) }
        }
    }
}

@Composable
private fun ChoiceItem(look: UiLook, field: InfoField.Choice, modifier: Modifier) {
    var expanded by remember { mutableStateOf(false) }
    val shape: Shape = when (look) {
        UiLook.DEFAULT -> RoundedCornerShape(20.dp)
        UiLook.FUTURISTIC -> CircleShape
        UiLook.CYBER -> CutCornerShape(topStart = 10.dp, bottomEnd = 10.dp)
        else -> RectangleShape
    }
    val selected = field.options.getOrElse(field.selected) { "" }
    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = if (look == UiLook.CYBER) 48.dp else 68.dp)
                .background(NevRed.SurfaceHigh, shape)
                .border(1.dp, NevRed.Outline, shape)
                .clickable { expanded = true }
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                modifier = Modifier.weight(1f),
                text = if (look == UiLook.CYBER) field.title.uppercase() else field.title,
                fontSize = 15.sp,
                color = NevRed.Muted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "$selected  ▾",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = if (look == UiLook.CYBER) NevRed.AccentText else NevRed.OnPanel,
                maxLines = 1
            )
        }
        val density = LocalInspectorDensity.current ?: LocalDensity.current
        CompositionLocalProvider(LocalDensity provides density) {
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                field.options.forEachIndexed { index, option ->
                    DropdownMenuItem(
                        text = { Text(text = if (index == field.selected) "✓ $option" else option) },
                        onClick = {
                            expanded = false
                            if (index != field.selected) field.onSelect(index)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SlideCard(look: UiLook, field: InfoField.Slide, modifier: Modifier) {
    var editing by remember { mutableStateOf(false) }
    val current by rememberUpdatedState(field)
    val format = remember { DecimalFormat("#0.00") }
    val value = format.format(field.value) + field.suffix
    val span = (field.range.endInclusive - field.range.start).takeIf { it > 0f } ?: 1f
    val fraction = ((field.value - field.range.start) / span).coerceIn(0f, 1f)

    fun change(target: Float) {
        current.onChange(target.coerceIn(current.range.start, current.range.endInclusive))
    }
    val step: (Float) -> Unit = { delta ->
        change(current.value + delta)
        current.onFinished()
    }

    //geser atau ketuk pada bar
    val drag = Modifier
        .pointerInput(Unit) {
            detectTapGestures { offset ->
                change(current.range.start + (current.range.endInclusive - current.range.start) * offset.x / size.width)
                current.onFinished()
            }
        }
        .pointerInput(Unit) {
            detectHorizontalDragGestures(
                onDragEnd = { current.onFinished() },
                onDragCancel = { current.onFinished() }
            ) { event, _ ->
                event.consume()
                change(current.range.start + (current.range.endInclusive - current.range.start) * event.position.x / size.width)
            }
        }

    val shape: Shape = when (look) {
        UiLook.DEFAULT -> RoundedCornerShape(24.dp)
        UiLook.FUTURISTIC -> RoundedCornerShape(40.dp)
        UiLook.CYBER -> CutCornerShape(topStart = 16.dp, bottomEnd = 16.dp)
        else -> RectangleShape
    }
    val stepShape: Shape = if (look == UiLook.HERO || look == UiLook.CYBER) RectangleShape else CircleShape
    val minus: @Composable (Dp) -> Unit = { dimension ->
        KitButton(
            modifier = Modifier.size(dimension),
            text = "−",
            size = (dimension.value * 0.55f).sp,
            onClick = { step(-0.5f) },
            shape = stepShape,
            background = NevRed.SurfaceHighest
        )
    }
    val plus: @Composable (Dp) -> Unit = { dimension ->
        KitButton(
            modifier = Modifier.size(dimension),
            text = "+",
            size = (dimension.value * 0.55f).sp,
            onClick = { step(0.5f) },
            shape = stepShape,
            background = NevRed.SurfaceHighest
        )
    }

    Column(
        modifier = modifier
            .background(NevRed.SurfaceHigh, shape)
            .border(
                BorderStroke(1.dp, if (look == UiLook.CYBER) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f) else NevRed.Outline),
                shape
            )
            .padding(horizontal = 22.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (look == UiLook.HERO) {
            Text(
                text = field.title.uppercase(),
                fontSize = 13.sp,
                letterSpacing = 4.sp,
                fontWeight = FontWeight.Bold,
                color = NevRed.Muted
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                minus(62.dp)
                Text(
                    modifier = Modifier.weight(1f).clickable { editing = true },
                    text = value,
                    fontSize = 46.sp,
                    fontWeight = FontWeight.Black,
                    color = NevRed.OnPanel,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    maxLines = 1
                )
                plus(62.dp)
            }
            Box(modifier = Modifier.fillMaxWidth().height(26.dp).then(drag), contentAlignment = Alignment.Center) {
                KitBar(fraction = fraction, modifier = Modifier.fillMaxWidth().height(12.dp), track = NevRed.SurfaceHighest)
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    modifier = Modifier.weight(1f),
                    text = if (look == UiLook.CYBER) field.title.uppercase() else field.title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = NevRed.OnPanel
                )
                Text(
                    modifier = Modifier.clickable { editing = true }.padding(horizontal = 8.dp),
                    text = value,
                    fontSize = if (look == UiLook.CYBER) 24.sp else 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = NevRed.AccentText
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                minus(36.dp)
                Box(modifier = Modifier.weight(1f).height(34.dp).then(drag), contentAlignment = Alignment.Center) {
                    if (look == UiLook.CYBER) {
                        KitSegments(
                            fraction = fraction,
                            modifier = Modifier.fillMaxWidth().height(22.dp),
                            off = NevRed.SurfaceHighest
                        )
                    } else {
                        KitBar(
                            fraction = fraction,
                            modifier = Modifier.fillMaxWidth().height(12.dp),
                            track = NevRed.SurfaceHighest,
                            shape = CircleShape
                        )
                    }
                }
                plus(36.dp)
            }
        }
    }

    if (editing) {
        val density = LocalInspectorDensity.current ?: LocalDensity.current
        CompositionLocalProvider(LocalDensity provides density) {
            SliderValueEditDialog(
                onDismissRequest = { editing = false },
                title = field.title,
                valueRange = field.range,
                value = field.value,
                onValueChange = field.onChange,
                onValueChangeFinished = { field.onFinished() }
            )
        }
    }
}

/** Peta posisi (hanya untuk dilihat). */
@Composable
private fun PositionMap(preview: PreviewRect) {
    val accent = MaterialTheme.colorScheme.primary
    val cut = CutCornerShape(topStart = 16.dp, bottomEnd = 16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(NevRed.SurfaceHigh, cut)
            .border(1.dp, accent.copy(alpha = 0.55f), cut)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(R.string.inspector_map).uppercase(),
            fontSize = 13.sp,
            letterSpacing = 4.sp,
            fontWeight = FontWeight.Bold,
            color = NevRed.AccentText
        )
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(preview.screenRatio.coerceIn(1.4f, 2.6f))
                .border(1.dp, accent.copy(alpha = 0.4f))
        ) {
            val width = maxWidth * preview.width.coerceIn(0.02f, 1f)
            val height = maxHeight * preview.height.coerceIn(0.02f, 1f)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val gap = 40.dp.toPx()
                var x = gap
                while (x < size.width) {
                    drawLine(accent.copy(alpha = 0.12f), androidx.compose.ui.geometry.Offset(x, 0f), androidx.compose.ui.geometry.Offset(x, size.height))
                    x += gap
                }
                var y = gap
                while (y < size.height) {
                    drawLine(accent.copy(alpha = 0.12f), androidx.compose.ui.geometry.Offset(0f, y), androidx.compose.ui.geometry.Offset(size.width, y))
                    y += gap
                }
            }
            Box(
                modifier = Modifier
                    .offset(x = (maxWidth - width) * preview.x, y = (maxHeight - height) * preview.y)
                    .size(width, height)
                    .background(accent.copy(alpha = 0.3f))
                    .border(2.dp, accent)
            )
        }
    }
}
