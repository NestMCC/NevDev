/*
 * Nev Launcher
 * Editor Kontrol: susunan sendiri untuk Default, Futuristik, Cyber, dan Hero.
 */

package com.movtery.zalithlauncher.ui.screens.main.control_editor

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.movtery.guide.GuideKey
import com.movtery.guide.guideNode
import com.movtery.layer_controller.data.HideLayerWhen
import com.movtery.layer_controller.utils.snap.SnapMode
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.ui.components.UiLook
import com.movtery.zalithlauncher.ui.components.kitPanelBrush
import com.movtery.zalithlauncher.ui.guide.GuideKeys
import com.movtery.zalithlauncher.ui.theme.DropdownMenu
import com.movtery.zalithlauncher.ui.theme.NevRed

/** Semua aksi dan keadaan menu editor. */
internal class EditorActions(
    val addNewButton: () -> Unit,
    val addNewText: () -> Unit,
    val addNewJoystick: () -> Unit,
    val openStyleList: () -> Unit,
    val openJoystickStyleList: () -> Unit,
    val openStyleCabinet: () -> Unit,
    val isPreviewMode: Boolean,
    val onPreviewChanged: (Boolean) -> Unit,
    val previewScenario: PreviewScenario,
    val onPreviewScenarioChanged: (PreviewScenario) -> Unit,
    val previewHideLayerWhen: HideLayerWhen,
    val onPreviewHideLayerChanged: (HideLayerWhen) -> Unit,
    val onSave: () -> Unit,
    val saveAndExit: () -> Unit,
    val onExit: () -> Unit
)

private class Tool(val textRes: Int, val icon: Int, val guide: GuideKey, val onClick: () -> Unit)

private fun tools(a: EditorActions) = listOf(
    Tool(R.string.control_editor_menu_new_widget_button, R.drawable.ic_add, GuideKeys.Editor.Step.AddButtons, a.addNewButton),
    Tool(R.string.control_editor_menu_new_widget_text, R.drawable.ic_text_snippet_filled, GuideKeys.Editor.Step.AddButtons, a.addNewText),
    Tool(R.string.control_editor_menu_new_widget_joystick, R.drawable.ic_add, GuideKeys.Editor.Step.AddButtons, a.addNewJoystick),
    Tool(R.string.control_editor_edit_style_config, R.drawable.ic_styler, GuideKeys.Editor.Step.AddStyles, a.openStyleList),
    Tool(R.string.control_editor_edit_joystick_style_list, R.drawable.ic_styler, GuideKeys.Editor.Step.AddStyles, a.openJoystickStyleList),
    Tool(R.string.control_editor_style_cabinet, R.drawable.ic_dashboard_filled, GuideKeys.Editor.Step.StyleCabinet, a.openStyleCabinet)
)

@Composable
internal fun ColumnScope.StyledEditorBody(
    look: UiLook,
    a: EditorActions,
    layersTitle: @Composable () -> Unit,
    layerList: @Composable ColumnScope.() -> Unit
) {
    EditorHeader(look, a)
    val body = Modifier.fillMaxWidth().weight(1f).padding(start = 8.dp, end = 8.dp, bottom = 8.dp)
    val gap = Arrangement.spacedBy(8.dp)
    val layers: @Composable (Modifier, Shape) -> Unit = { m, shape ->
        Section(stringResource(R.string.control_editor_layers_title), m, shape, layersTitle, layerList)
    }
    val settings: @Composable (Modifier, Shape, Shape, Int) -> Unit = { m, panel, row, columns ->
        Section(
            stringResource(if (look == UiLook.CYBER) R.string.editor_group_system else R.string.editor_group_settings),
            m, panel
        ) {
            SettingsList(a, row, columns, Modifier.weight(1f))
        }
    }

    when (look) {
        UiLook.FUTURISTIC -> {
            val panel = RoundedCornerShape(24.dp)
            Column(modifier = body, verticalArrangement = gap) {
                Row(modifier = Modifier.weight(1f), horizontalArrangement = gap) {
                    layers(Modifier.weight(1f).fillMaxHeight(), panel)
                    settings(Modifier.weight(1.9f).fillMaxHeight(), panel, CircleShape, 2)
                }
                //dok kapsul di bawah
                Row(
                    modifier = Modifier.fillMaxWidth().height(70.dp)
                        .background(NevRed.PanelDeep, CircleShape).padding(horizontal = 16.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    tools(a).forEach {
                        ToolTile(it, a.isPreviewMode, CircleShape, Modifier.weight(1f).fillMaxHeight())
                    }
                }
            }
        }
        UiLook.CYBER -> {
            val cut = CutCornerShape(topStart = 12.dp, bottomEnd = 12.dp)
            Row(modifier = body, horizontalArrangement = gap) {
                //perintah bernomor
                Section(stringResource(R.string.editor_group_commands), Modifier.weight(1f).fillMaxHeight(), cut) {
                    tools(a).forEachIndexed { index, tool ->
                        NumberedCommand(index + 1, tool, a.isPreviewMode, cut, Modifier.fillMaxWidth().weight(1f))
                    }
                }
                layers(Modifier.weight(1.2f).fillMaxHeight(), cut)
                settings(Modifier.weight(1.05f).fillMaxHeight(), cut, cut, 1)
            }
        }
        UiLook.HERO -> {
            Column(modifier = body, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().height(68.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    tools(a).forEach {
                        ToolTile(it, a.isPreviewMode, RectangleShape, Modifier.weight(1f).fillMaxHeight())
                    }
                }
                Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    settings(Modifier.weight(1.8f).fillMaxHeight(), RectangleShape, RectangleShape, 2)
                    layers(Modifier.weight(1f).fillMaxHeight(), RectangleShape)
                }
                //bilah simpan di bawah
                Row(
                    modifier = Modifier.fillMaxWidth().height(36.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BarButton(R.string.generic_save, a.onSave, Modifier.weight(1f).saveGuide())
                    BarButton(R.string.control_editor_menu_save_and_exit, a.saveAndExit, Modifier.weight(2f).saveGuide(), filled = true)
                    BarButton(R.string.control_editor_exit_confirm, a.onExit, Modifier.weight(1f), danger = true)
                }
            }
        }
        else -> {
            val panel = RoundedCornerShape(20.dp)
            val row = RoundedCornerShape(14.dp)
            Row(modifier = body, horizontalArrangement = gap) {
                Section(stringResource(R.string.editor_group_tools), Modifier.weight(1.1f).fillMaxHeight(), panel) {
                    tools(a).chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            pair.forEach {
                                ToolTile(it, a.isPreviewMode, row, Modifier.weight(1f).fillMaxHeight())
                            }
                        }
                    }
                }
                settings(Modifier.weight(1.3f).fillMaxHeight(), panel, row, 1)
                layers(Modifier.weight(1f).fillMaxHeight(), panel)
            }
        }
    }
}

private fun Modifier.saveGuide(): Modifier =
    this.guideNode(key = GuideKeys.Editor.Step.Save, holeRadius = 16.dp)

/** Logo + judul; tombol simpan di kanan (Hero memakai bilah bawah). */
@Composable
private fun EditorHeader(look: UiLook, a: EditorActions) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Image(
            modifier = Modifier.size(30.dp),
            painter = painterResource(R.drawable.img_nev_logo),
            contentDescription = null
        )
        Text(
            modifier = Modifier.weight(1f),
            text = "NEV CONTROL EDITOR",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            letterSpacing = if (look == UiLook.CYBER) 3.sp else 0.sp,
            color = NevRed.OnPanel,
            maxLines = 1
        )
        if (look != UiLook.HERO) {
            EditorHeaderPill(stringResource(R.string.generic_save), a.onSave, Modifier.saveGuide())
            EditorHeaderPill(
                stringResource(R.string.control_editor_menu_save_and_exit), a.saveAndExit,
                Modifier.saveGuide(), filled = true
            )
            EditorHeaderPill(stringResource(R.string.control_editor_exit_confirm), a.onExit, danger = true)
        }
    }
}

@Composable
private fun Section(
    title: String,
    modifier: Modifier,
    shape: Shape,
    trailing: @Composable () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier.clip(shape).background(kitPanelBrush()).padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(28.dp).padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                modifier = Modifier.weight(1f),
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = NevRed.AccentText,
                maxLines = 1
            )
            trailing()
        }
        content()
    }
}

@Composable
private fun ToolTile(tool: Tool, preview: Boolean, shape: Shape, modifier: Modifier) {
    Column(
        modifier = modifier
            .guideNode(key = tool.guide, holeRadius = 16.dp)
            .alpha(if (preview) 0.4f else 1f)
            .clip(shape)
            .background(NevRed.Panel)
            .border(1.dp, NevRed.Outline, shape)
            .clickable(enabled = !preview, onClick = tool.onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            modifier = Modifier.size(20.dp),
            painter = painterResource(tool.icon),
            contentDescription = null,
            tint = NevRed.AccentText
        )
        Text(
            text = stringResource(tool.textRes),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = NevRed.OnPanel,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun NumberedCommand(number: Int, tool: Tool, preview: Boolean, shape: Shape, modifier: Modifier) {
    Row(
        modifier = modifier
            .guideNode(key = tool.guide, holeRadius = 16.dp)
            .alpha(if (preview) 0.4f else 1f)
            .clip(shape)
            .background(NevRed.Panel)
            .border(1.dp, NevRed.Outline, shape)
            .clickable(enabled = !preview, onClick = tool.onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "0$number",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = NevRed.AccentText
        )
        Text(
            text = stringResource(tool.textRes),
            style = MaterialTheme.typography.labelMedium,
            color = NevRed.OnPanel,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Opsi pratinjau dan snapping; satu atau dua lajur, bisa digulir. */
@Composable
private fun SettingsList(a: EditorActions, shape: Shape, columns: Int, modifier: Modifier) {
    val preview = a.isPreviewMode
    val previewGuide = Modifier.guideNode(key = GuideKeys.Editor.Step.Preview, holeRadius = 16.dp)
    val items: List<@Composable (Modifier) -> Unit> = listOf(
        { m ->
            SwitchRow(stringResource(R.string.control_editor_menu_preview_mode), preview, true, shape, m.then(previewGuide), a.onPreviewChanged)
        },
        { m ->
            ChoiceRow(
                title = stringResource(R.string.control_editor_menu_preview_mode_scenario),
                options = PreviewScenario.entries,
                current = a.previewScenario,
                text = { stringResource(it.textRes) },
                enabled = preview,
                shape = shape,
                modifier = m.then(previewGuide),
                onChange = a.onPreviewScenarioChanged
            )
        },
        { m ->
            SwitchRow(
                stringResource(R.string.control_editor_menu_preview_is_mouse),
                a.previewHideLayerWhen == HideLayerWhen.WhenMouse, preview, shape, m.then(previewGuide)
            ) { a.onPreviewHideLayerChanged(if (it) HideLayerWhen.WhenMouse else HideLayerWhen.None) }
        },
        { m ->
            SwitchRow(
                stringResource(R.string.control_editor_menu_preview_is_gamepad),
                a.previewHideLayerWhen == HideLayerWhen.WhenGamepad, preview, shape, m.then(previewGuide)
            ) { a.onPreviewHideLayerChanged(if (it) HideLayerWhen.WhenGamepad else HideLayerWhen.None) }
        },
        { m ->
            SwitchRow(
                stringResource(R.string.control_editor_menu_widget_snap),
                AllSettings.editorEnableWidgetSnap.state, true, shape, m
            ) { AllSettings.editorEnableWidgetSnap.save(it) }
        },
        { m ->
            SwitchRow(
                stringResource(R.string.control_editor_menu_widget_snap_all_layers),
                AllSettings.editorSnapInAllLayers.state, true, shape, m
            ) { AllSettings.editorSnapInAllLayers.save(it) }
        },
        { m ->
            ChoiceRow(
                title = stringResource(R.string.control_editor_menu_widget_snap_mode),
                options = SnapMode.entries,
                current = AllSettings.editorWidgetSnapMode.state,
                text = {
                    stringResource(
                        when (it) {
                            SnapMode.FullScreen -> R.string.control_editor_menu_widget_snap_mode_fullscreen
                            SnapMode.Local -> R.string.control_editor_menu_widget_snap_mode_local
                        }
                    )
                },
                enabled = true,
                shape = shape,
                modifier = m,
                onChange = { AllSettings.editorWidgetSnapMode.save(it) }
            )
        }
    )
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        items.chunked(columns).forEach { line ->
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                line.forEach { item -> item(Modifier.weight(1f)) }
                if (line.size < columns) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun SettingLine(
    title: String,
    enabled: Boolean,
    shape: Shape,
    modifier: Modifier,
    onClick: () -> Unit,
    end: @Composable () -> Unit
) {
    Row(
        modifier = modifier
            .height(42.dp)
            .alpha(if (enabled) 1f else 0.4f)
            .clip(shape)
            .background(NevRed.Panel)
            .border(1.dp, NevRed.Outline, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            modifier = Modifier.weight(1f),
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = NevRed.OnPanel,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        end()
    }
}

@Composable
private fun SwitchRow(
    title: String,
    checked: Boolean,
    enabled: Boolean,
    shape: Shape,
    modifier: Modifier,
    onChange: (Boolean) -> Unit
) {
    SettingLine(title, enabled, shape, modifier, { onChange(!checked) }) {
        //saklar kecil: kotak di Hero, bulat di gaya lain
        val knob: Shape = if (shape == RectangleShape) RectangleShape else CircleShape
        Box(
            modifier = Modifier
                .size(width = 36.dp, height = 20.dp)
                .background(if (checked) NevRed.GradientStart else NevRed.Outline, knob)
                .padding(3.dp),
            contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart
        ) {
            Box(Modifier.size(14.dp).background(if (checked) NevRed.OnGradient else NevRed.OnPanel, knob))
        }
    }
}

@Composable
private fun <E> ChoiceRow(
    title: String,
    options: List<E>,
    current: E,
    text: @Composable (E) -> String,
    enabled: Boolean,
    shape: Shape,
    modifier: Modifier,
    onChange: (E) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        SettingLine(title, enabled, shape, Modifier.fillMaxWidth(), { expanded = true }) {
            Text(
                text = text(current) + " ▾",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = NevRed.AccentText,
                maxLines = 1
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                Text(
                    modifier = Modifier
                        .width(180.dp)
                        .clickable {
                            onChange(option)
                            expanded = false
                        }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    text = text(option),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun BarButton(
    textRes: Int,
    onClick: () -> Unit,
    modifier: Modifier,
    filled: Boolean = false,
    danger: Boolean = false,
    height: Dp = 36.dp
) {
    val accent = if (danger) MaterialTheme.colorScheme.error else NevRed.GradientStart
    Box(
        modifier = modifier
            .height(height)
            .background(if (filled) accent else NevRed.PanelDeep)
            .border(1.5.dp, accent, RectangleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(textRes).uppercase(),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = if (filled) NevRed.OnGradient else if (danger) accent else NevRed.OnPanel,
            maxLines = 1
        )
    }
}
