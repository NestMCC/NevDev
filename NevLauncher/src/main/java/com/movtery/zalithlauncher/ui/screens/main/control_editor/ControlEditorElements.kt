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

package com.movtery.zalithlauncher.ui.screens.main.control_editor

import com.movtery.zalithlauncher.ui.components.FutBar
import com.movtery.zalithlauncher.ui.components.UiLook
import com.movtery.zalithlauncher.ui.components.currentLook
import com.movtery.zalithlauncher.ui.components.FutButton
import com.movtery.zalithlauncher.ui.components.TintIcon
import com.movtery.zalithlauncher.ui.components.IconTint
import com.movtery.zalithlauncher.ui.components.DepthTile
import androidx.compose.runtime.mutableStateOf
import com.movtery.zalithlauncher.ui.components.HeroBlock
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.ui.text.style.TextOverflow
import com.movtery.zalithlauncher.ui.theme.NevGradientSurface
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import com.movtery.zalithlauncher.ui.theme.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.movtery.guide.guideLazyList
import com.movtery.guide.guideNode
import com.movtery.layer_controller.data.HideLayerWhen
import com.movtery.layer_controller.data.JoystickTriggerMode
import com.movtery.layer_controller.data.VisibilityType
import com.movtery.layer_controller.observable.ObservableControlLayer
import com.movtery.layer_controller.utils.snap.SnapMode
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.bridge.CURSOR_DISABLED
import com.movtery.zalithlauncher.bridge.CURSOR_ENABLED
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.ui.components.CenterMenuSubscreen
import com.movtery.zalithlauncher.ui.components.FloatingBall
import com.movtery.zalithlauncher.ui.components.MarqueeText
import com.movtery.zalithlauncher.ui.components.MenuListLayout
import com.movtery.zalithlauncher.ui.components.MenuState
import com.movtery.zalithlauncher.ui.components.MenuSwitchButton
import com.movtery.zalithlauncher.ui.components.MenuTextButton
import com.movtery.zalithlauncher.ui.components.ScalingActionButton
import com.movtery.zalithlauncher.ui.components.lazyScrollWithBar
import com.movtery.zalithlauncher.ui.guide.GuideKeys
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.width
import com.movtery.zalithlauncher.ui.theme.RoundedCornerShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import com.movtery.zalithlauncher.ui.screens.game.elements.BallBackground
import com.movtery.zalithlauncher.ui.screens.game.elements.BallShape
import com.movtery.zalithlauncher.ui.theme.NevRed
import com.movtery.zalithlauncher.ui.theme.cardColor
import com.movtery.zalithlauncher.ui.theme.onCardColor
import com.movtery.zalithlauncher.utils.string.isNotEmptyOrBlank
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

/**
 * 预览控制布局的场景
 */
enum class PreviewScenario(
    val textRes: Int,
    val cursorMode: Int,
    val isCursorGrabbing: Boolean = cursorMode == CURSOR_DISABLED
) {
    InGame(R.string.control_editor_menu_preview_mode_in_game, cursorMode = CURSOR_DISABLED),
    InMenu(R.string.control_editor_menu_preview_mode_in_menu, cursorMode = CURSOR_ENABLED)
}

@Composable
fun VisibilityType.getVisibilityText(): String {
    val textRes = when (this) {
        VisibilityType.ALWAYS -> R.string.control_editor_edit_visibility_always
        VisibilityType.IN_GAME -> R.string.control_editor_edit_visibility_in_game
        VisibilityType.IN_MENU -> R.string.control_editor_edit_visibility_in_menu
    }
    return stringResource(textRes)
}

@Composable
fun JoystickTriggerMode.getTriggerModeText(): String {
    val textRes = when (this) {
        JoystickTriggerMode.DRAG -> R.string.control_editor_edit_joystick_trigger_mode_drag
        JoystickTriggerMode.TOUCH -> R.string.control_editor_edit_joystick_trigger_mode_touch
    }
    return stringResource(textRes)
}

/**
 * 文本为空或全空白时，回退显示为“未指定”
 */
@Composable
fun String.orUnspecified(): String {
    return takeIf { it.isNotEmptyOrBlank() } ?: stringResource(R.string.generic_unspecified)
}

@Composable
fun MenuBox(
    modifier: Modifier = Modifier,
    position: Offset,
    onPositionChanged: (Offset) -> Unit,
    opened: Boolean,
    onClick: () -> Unit
) {
    //gaya sama dengan bola menu di dalam game: latar gelap, sudut 16dp, garis tepi aksen
    val accent = MaterialTheme.colorScheme.primary
    val borderColor by animateColorAsState(
        targetValue = if (opened) accent else accent.copy(alpha = 0.45f),
        label = "editorBallBorder"
    )

    FloatingBall(
        modifier = modifier,
        position = position,
        onPositionChanged = onPositionChanged,
        onClick = onClick,
        color = BallBackground,
        shape = BallShape
    ) {
        Box(
            modifier = Modifier
                .border(width = 1.dp, color = borderColor, shape = BallShape)
                .padding(horizontal = 8.dp, vertical = 2.dp)
        ) {
            Box(
                modifier = Modifier.size(28.dp),
                contentAlignment = Alignment.Center
            ) {
                //logo Nev Launcher sebagai tombol menu editor (sedikit redup saat menu terbuka)
                androidx.compose.foundation.Image(
                    modifier = Modifier.size(26.dp).alpha(if (opened) 0.6f else 1f),
                    painter = painterResource(R.drawable.img_nev_logo),
                    contentDescription = null
                )
            }
        }
    }
}

@Composable
fun EditorMenu(
    state: MenuState,
    closeScreen: () -> Unit,
    layers: List<ObservableControlLayer>,
    onReorder: (from: Int, to: Int) -> Unit,
    selectedLayer: ObservableControlLayer?,
    onLayerSelected: (ObservableControlLayer?) -> Unit,
    createLayer: () -> Unit,
    onAttribute: (ObservableControlLayer) -> Unit,
    onHideSwitch: (ObservableControlLayer) -> Unit,
    addNewButton: () -> Unit,
    addNewText: () -> Unit,
    addNewJoystick: () -> Unit,
    openStyleList: () -> Unit,
    openJoystickStyleList: () -> Unit,
    openStyleCabinet: () -> Unit,
    isLayerFocus: Boolean,
    onLayerFocusChanged: (Boolean) -> Unit,
    isPreviewMode: Boolean,
    onPreviewChanged: (Boolean) -> Unit,
    previewScenario: PreviewScenario,
    onPreviewScenarioChanged: (PreviewScenario) -> Unit,
    previewHideLayerWhen: HideLayerWhen,
    onPreviewHideLayerChanged: (HideLayerWhen) -> Unit,
    onSave: () -> Unit,
    saveAndExit: () -> Unit,
    onExit: () -> Unit
) {
    val cyber = com.movtery.zalithlauncher.ui.theme.LocalNevStyle.current.cyber
    val pills = com.movtery.zalithlauncher.ui.theme.isModern()
    val futuristic = com.movtery.zalithlauncher.ui.theme.LocalNevStyle.current.futuristic
    CenterMenuSubscreen(
        state = state,
        closeScreen = closeScreen,
        shape = if (cyber) androidx.compose.foundation.shape.CutCornerShape(topStart = 20.dp, bottomEnd = 20.dp)
        else com.movtery.zalithlauncher.ui.theme.RoundedCornerShape(21.dp),
        widthFraction = 0.92f,
        maxWidth = 960.dp
    ) {
        val look = currentLook()
        if (look != UiLook.OTHER) {
            //empat gaya utama: susunan sendiri-sendiri (EditorLayouts.kt)
            StyledEditorBody(
                look,
                EditorActions(
                    addNewButton = addNewButton,
                    addNewText = addNewText,
                    addNewJoystick = addNewJoystick,
                    openStyleList = { openStyleList(); closeScreen() },
                    openJoystickStyleList = { openJoystickStyleList(); closeScreen() },
                    openStyleCabinet = { openStyleCabinet(); closeScreen() },
                    isPreviewMode = isPreviewMode,
                    onPreviewChanged = onPreviewChanged,
                    previewScenario = previewScenario,
                    onPreviewScenarioChanged = onPreviewScenarioChanged,
                    previewHideLayerWhen = previewHideLayerWhen,
                    onPreviewHideLayerChanged = onPreviewHideLayerChanged,
                    onSave = onSave,
                    saveAndExit = saveAndExit,
                    onExit = onExit
                ),
                layersTitle = {
                    IconButton(
                        modifier = Modifier.size(28.dp),
                        onClick = { onLayerFocusChanged(isLayerFocus.not()) },
                        enabled = isPreviewMode.not() && selectedLayer != null
                    ) {
                        Icon(
                            painter = painterResource(
                                if (isLayerFocus) R.drawable.ic_center_focus_strong_filled
                                else R.drawable.ic_center_focus_strong_outlined
                            ),
                            contentDescription = null
                        )
                    }
                },
                layerList = {
                    ControlLayerMenu(
                        layers = layers,
                        onReorder = onReorder,
                        selectedLayer = selectedLayer,
                        onLayerSelected = onLayerSelected,
                        createLayer = createLayer,
                        onAttribute = onAttribute,
                        onHideSwitch = onHideSwitch,
                        enabled = isPreviewMode.not(),
                        stagger = look == UiLook.CYBER
                    )
                }
            )
            return@CenterMenuSubscreen
        }
        if (com.movtery.zalithlauncher.ui.theme.isBoxy()) Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .background(MaterialTheme.colorScheme.primary)
        )
        //Header: logo N + judul, sama seperti menu dalam game
        if (pills) Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(NevRed.PanelDeep)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Image(
                modifier = Modifier.size(32.dp),
                painter = painterResource(R.drawable.img_nev_logo),
                contentDescription = null,
                contentScale = ContentScale.Fit
            )
            Column {
                Text(
                    text = "NEV CONTROL EDITOR",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = androidx.compose.ui.unit.TextUnit(if (cyber) 4f else 0f, androidx.compose.ui.unit.TextUnitType.Sp),
                    color = NevRed.OnPanel,
                    maxLines = 1
                )
                Box(
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .width(64.dp)
                        .height(2.dp)
                        .background(MaterialTheme.colorScheme.primary)
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            EditorHeaderPill(
                text = stringResource(R.string.generic_save),
                onClick = onSave,
                modifier = Modifier.guideNode(key = GuideKeys.Editor.Step.Save, holeRadius = 16.dp)
            )
            EditorHeaderPill(
                text = stringResource(R.string.control_editor_menu_save_and_exit),
                onClick = saveAndExit,
                filled = true,
                modifier = Modifier.guideNode(key = GuideKeys.Editor.Step.Save, holeRadius = 16.dp)
            )
            EditorHeaderPill(
                text = stringResource(R.string.control_editor_exit_confirm),
                onClick = onExit,
                danger = true
            )
        } else Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(NevRed.PanelBrush)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Image(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, NevRed.OutlineBright, RoundedCornerShape(8.dp)),
                painter = painterResource(R.drawable.img_nev_logo),
                contentDescription = null,
                contentScale = ContentScale.Fit
            )
            Text(
                text = "NEV CONTROL EDITOR",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = NevRed.OnPanel,
                maxLines = 1
            )
        }

        //Default: dua panel terpisah berlapis
        val nevPanels = com.movtery.zalithlauncher.ui.theme.isNevDesign()
        val panelModifier = if (nevPanels || futuristic) {
            Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(com.movtery.zalithlauncher.ui.theme.panelDepthBrush())
        } else Modifier

        //Dua bagian dalam satu panel: menu editor di kiri, lapisan kontrol di kanan
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .then(if (nevPanels || futuristic) Modifier.padding(8.dp) else Modifier),
            horizontalArrangement = Arrangement.spacedBy(if (nevPanels || futuristic) 8.dp else 0.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(if (com.movtery.zalithlauncher.ui.theme.isBoxy() || nevPanels) 1.4f else 1f)
                    .fillMaxHeight()
                    .then(panelModifier)
            ) {
                EditorSectionTitle(
                    iconRes = R.drawable.ic_edit_filled,
                    text = stringResource(R.string.control_editor_menu_title)
                )
                EditorMenuContent(
                    modifier = Modifier.weight(1f),
                    closeScreen = closeScreen,
                    addNewButton = addNewButton,
                    addNewText = addNewText,
                    addNewJoystick = addNewJoystick,
                    openStyleList = openStyleList,
                    openJoystickStyleList = openJoystickStyleList,
                    openStyleCabinet = openStyleCabinet,
                    isPreviewMode = isPreviewMode,
                    onPreviewChanged = onPreviewChanged,
                    previewScenario = previewScenario,
                    onPreviewScenarioChanged = onPreviewScenarioChanged,
                    previewHideLayerWhen = previewHideLayerWhen,
                    onPreviewHideLayerChanged = onPreviewHideLayerChanged,
                    onSave = onSave,
                    saveAndExit = saveAndExit,
                    onExit = onExit,
                    showSaveActions = !pills && !futuristic
                )
            }

            //garis pemisah bergradasi antara dua bagian
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(1.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, NevRed.Outline, Color.Transparent)
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .then(panelModifier)
            ) {
                EditorSectionTitle(
                    iconRes = R.drawable.ic_dashboard_filled,
                    text = stringResource(R.string.control_editor_layers_title)
                ) {
                    //切换控件层聚焦
                    IconButton(
                        onClick = {
                            onLayerFocusChanged(isLayerFocus.not())
                        },
                        enabled = isPreviewMode.not() && selectedLayer != null
                    ) {
                        Crossfade(
                            targetState = isLayerFocus
                        ) { isFocus ->
                            Icon(
                                painter = painterResource(
                                    if (isFocus) {
                                        R.drawable.ic_center_focus_strong_filled
                                    } else {
                                        R.drawable.ic_center_focus_strong_outlined
                                    }
                                ),
                                contentDescription = null
                            )
                        }
                    }
                }
                ControlLayerMenu(
                    layers = layers,
                    onReorder = onReorder,
                    selectedLayer = selectedLayer,
                    onLayerSelected = onLayerSelected,
                    createLayer = createLayer,
                    onAttribute = onAttribute,
                    onHideSwitch = onHideSwitch,
                    enabled = isPreviewMode.not()
                )
            }
        }

        if (futuristic) {
            //Futuristik: simpan / keluar di bilah bawah
            FutBar(modifier = Modifier.padding(start = 8.dp, end = 8.dp, bottom = 8.dp)) {
                FutButton(
                    modifier = Modifier
                        .weight(1f)
                        .guideNode(key = GuideKeys.Editor.Step.Save, holeRadius = 16.dp),
                    text = stringResource(R.string.generic_save),
                    onClick = onSave
                )
                FutButton(
                    modifier = Modifier
                        .weight(1.4f)
                        .guideNode(key = GuideKeys.Editor.Step.Save, holeRadius = 16.dp),
                    text = stringResource(R.string.control_editor_menu_save_and_exit),
                    primary = true,
                    onClick = saveAndExit
                )
                FutButton(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.control_editor_exit_confirm),
                    danger = true,
                    onClick = onExit
                )
            }
        }
    }
}

/** Gaya Hero: satu baris berisi tiga ubin. */
@Composable
private fun EditorTileRow(content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        content = content
    )
}

@Composable
private fun EditorTile(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    HeroBlock(
        modifier = modifier.fillMaxHeight(),
        enabled = enabled,
        color = NevRed.SurfaceHigh,
        onClick = onClick
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** Judul satu bagian di dalam panel editor: ikon + teks, dan slot opsional di ujung kanan. */
@Composable
private fun EditorSectionTitle(
    iconRes: Int,
    text: String,
    trailing: @Composable RowScope.() -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .background(if (com.movtery.zalithlauncher.ui.theme.isNevDesign()) Color.Transparent else NevRed.PanelDeep)
            .padding(start = 14.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            modifier = Modifier.size(18.dp),
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = NevRed.Muted
        )
        Text(
            modifier = Modifier.weight(1f),
            text = text,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = NevRed.OnPanel,
            maxLines = 1
        )
        trailing()
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(
                Brush.horizontalGradient(listOf(Color.Transparent, NevRed.Outline, Color.Transparent))
            )
    )
}

@Composable
private fun EditorMenuContent(
    closeScreen: () -> Unit,
    addNewButton: () -> Unit,
    addNewText: () -> Unit,
    addNewJoystick: () -> Unit,
    openStyleList: () -> Unit,
    openJoystickStyleList: () -> Unit,
    openStyleCabinet: () -> Unit,
    isPreviewMode: Boolean,
    onPreviewChanged: (Boolean) -> Unit,
    previewScenario: PreviewScenario,
    onPreviewScenarioChanged: (PreviewScenario) -> Unit,
    previewHideLayerWhen: HideLayerWhen,
    onPreviewHideLayerChanged: (HideLayerWhen) -> Unit,
    onSave: () -> Unit,
    saveAndExit: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
    showSaveActions: Boolean = true,
    color: Color = cardColor(false),
    contentColor: Color = onCardColor()
) {
    val listState = rememberLazyListState()
    val hero = com.movtery.zalithlauncher.ui.theme.isBoxy()
    val nev = com.movtery.zalithlauncher.ui.theme.isNevDesign()
    //Default: opsi pratinjau (mouse, gamepad, skenario) diringkas jadi satu baris yang bisa dibuka
    var previewOptions by remember { mutableStateOf(false) }
    val showPreviewOptions = !nev || previewOptions || isPreviewMode
    LazyColumn(
        modifier = modifier
            .guideLazyList(listState) { key ->
                when (key) {
                    GuideKeys.Editor.Step.CreateLayer -> "add_button"
                    GuideKeys.Editor.Step.AddStyles -> if (hero || nev) "style_cabinet" else "joystick_style_list"
                    GuideKeys.Editor.Step.StyleCabinet -> "style_cabinet"
                    GuideKeys.Editor.Step.Preview -> if (showPreviewOptions) "using_gamepad" else "preview_control_layout"
                    GuideKeys.Editor.Step.Save -> "save_and_exit"
                    else -> null
                }
            }
            .lazyScrollWithBar(listState),
        state = listState,
        contentPadding = PaddingValues(all = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (nev) {
            item(key = "add_button") {
                NevEditorTiles(
                    listOf(
                        NevEditorAction(R.string.control_editor_menu_new_widget_button, R.drawable.ic_add, IconTint.Blue, GuideKeys.Editor.Step.AddButtons, addNewButton),
                        NevEditorAction(R.string.control_editor_menu_new_widget_text, R.drawable.ic_text_snippet_filled, IconTint.Green, GuideKeys.Editor.Step.AddButtons, addNewText),
                        NevEditorAction(R.string.control_editor_menu_new_widget_joystick, R.drawable.ic_add, IconTint.Gold, GuideKeys.Editor.Step.AddButtons, addNewJoystick)
                    ),
                    enabled = isPreviewMode.not()
                )
            }
            item(key = "style_cabinet") {
                NevEditorTiles(
                    listOf(
                        NevEditorAction(R.string.control_editor_edit_style_config, R.drawable.ic_styler, IconTint.Purple, GuideKeys.Editor.Step.AddStyles) {
                            openStyleList()
                            closeScreen()
                        },
                        NevEditorAction(R.string.control_editor_edit_joystick_style_list, R.drawable.ic_styler, IconTint.Pink, GuideKeys.Editor.Step.AddStyles) {
                            openJoystickStyleList()
                            closeScreen()
                        },
                        NevEditorAction(R.string.control_editor_style_cabinet, R.drawable.ic_dashboard_filled, IconTint.Teal, GuideKeys.Editor.Step.StyleCabinet) {
                            openStyleCabinet()
                            closeScreen()
                        }
                    ),
                    enabled = isPreviewMode.not()
                )
            }
        } else if (hero) {
            item(key = "add_button") {
                EditorTileRow {
                    listOf(
                        R.string.control_editor_menu_new_widget_button to addNewButton,
                        R.string.control_editor_menu_new_widget_text to addNewText,
                        R.string.control_editor_menu_new_widget_joystick to addNewJoystick
                    ).forEach { (textRes, action) ->
                        EditorTile(
                            modifier = Modifier
                                .guideNode(key = GuideKeys.Editor.Step.AddButtons, holeRadius = 16.dp)
                                .weight(1f),
                            text = stringResource(textRes),
                            enabled = isPreviewMode.not(),
                            onClick = action
                        )
                    }
                }
            }
            item(key = "style_cabinet") {
                EditorTileRow {
                    listOf(
                        Triple(R.string.control_editor_edit_style_config, GuideKeys.Editor.Step.AddStyles, openStyleList),
                        Triple(R.string.control_editor_edit_joystick_style_list, GuideKeys.Editor.Step.AddStyles, openJoystickStyleList),
                        Triple(R.string.control_editor_style_cabinet, GuideKeys.Editor.Step.StyleCabinet, openStyleCabinet)
                    ).forEach { (textRes, guideKey, action) ->
                        EditorTile(
                            modifier = Modifier
                                .guideNode(key = guideKey, holeRadius = 16.dp)
                                .weight(1f),
                            text = stringResource(textRes),
                            enabled = isPreviewMode.not(),
                            onClick = {
                                action()
                                closeScreen()
                            }
                        )
                    }
                }
            }
        } else {
            //添加按钮
            item(key = "add_button") {
                MenuTextButton(
                    modifier = Modifier
                        .guideNode(
                            key = GuideKeys.Editor.Step.AddButtons,
                            holeRadius = 16.dp
                        )
                        .fillMaxWidth(),
                    enabled = isPreviewMode.not(),
                    text = stringResource(R.string.control_editor_menu_new_widget_button),
                    onClick = addNewButton,
                    color = color,
                    contentColor = contentColor,
                )
            }

            //添加文本框
            item(key = "add_textbox") {
                MenuTextButton(
                    modifier = Modifier
                        .guideNode(
                            key = GuideKeys.Editor.Step.AddButtons,
                            holeRadius = 16.dp
                        )
                        .fillMaxWidth(),
                    enabled = isPreviewMode.not(),
                    text = stringResource(R.string.control_editor_menu_new_widget_text),
                    onClick = addNewText,
                    color = color,
                    contentColor = contentColor,
                )
            }

            //添加摇杆
            item(key = "add_joystick") {
                MenuTextButton(
                    modifier = Modifier
                        .guideNode(
                            key = GuideKeys.Editor.Step.AddButtons,
                            holeRadius = 16.dp
                        )
                        .fillMaxWidth(),
                    enabled = isPreviewMode.not(),
                    text = stringResource(R.string.control_editor_menu_new_widget_joystick),
                    onClick = addNewJoystick,
                    color = color,
                    contentColor = contentColor,
                )
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
            }

            //控件外观列表
            item(key = "control_appearance_list") {
                MenuTextButton(
                    modifier = Modifier
                        .guideNode(
                            key = GuideKeys.Editor.Step.AddStyles,
                            holeRadius = 16.dp
                        )
                        .fillMaxWidth(),
                    text = stringResource(R.string.control_editor_edit_style_config),
                    enabled = isPreviewMode.not(),
                    onClick = {
                        openStyleList()
                        closeScreen()
                    },
                    color = color,
                    contentColor = contentColor,
                )
            }

            //摇杆样式列表
            item(key = "joystick_style_list") {
                MenuTextButton(
                    modifier = Modifier
                        .guideNode(
                            key = GuideKeys.Editor.Step.AddStyles,
                            holeRadius = 16.dp
                        )
                        .fillMaxWidth(),
                    text = stringResource(R.string.control_editor_edit_joystick_style_list),
                    enabled = isPreviewMode.not(),
                    onClick = {
                        openJoystickStyleList()
                        closeScreen()
                    },
                    color = color,
                    contentColor = contentColor,
                )
            }

            // 样式收藏柜
            item(key = "style_cabinet") {
                MenuTextButton(
                    modifier = Modifier
                        .guideNode(
                            key = GuideKeys.Editor.Step.StyleCabinet,
                            holeRadius = 16.dp
                        )
                        .fillMaxWidth(),
                    text = stringResource(R.string.control_editor_style_cabinet),
                    enabled = isPreviewMode.not(),
                    onClick = {
                        openStyleCabinet()
                        closeScreen()
                    },
                    color = color,
                    contentColor = contentColor,
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
        }

        //预览控制布局
        item(key = "preview_control_layout") {
            MenuSwitchButton(
                modifier = Modifier
                    .guideNode(
                        key = GuideKeys.Editor.Step.Preview,
                        holeRadius = 16.dp
                    )
                    .fillMaxWidth(),
                text = stringResource(R.string.control_editor_menu_preview_mode),
                switch = isPreviewMode,
                onSwitch = { onPreviewChanged(it) },
                color = color,
                contentColor = contentColor,
            )
        }

        if (nev) item(key = "preview_options") {
            MenuTextButton(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(R.string.editor_more_preview) + if (showPreviewOptions) "  ▴" else "  ▾",
                onClick = { previewOptions = !previewOptions },
                color = color,
                contentColor = contentColor,
            )
        }

        //预览场景
        if (showPreviewOptions) item(key = "preview_scenario") {
            MenuListLayout(
                modifier = Modifier
                    .guideNode(
                        key = GuideKeys.Editor.Step.Preview,
                        holeRadius = 16.dp
                    )
                    .fillMaxWidth(),
                title = stringResource(R.string.control_editor_menu_preview_mode_scenario),
                items = PreviewScenario.entries,
                currentItem = previewScenario,
                onItemChange = onPreviewScenarioChanged,
                getItemText = { scenario ->
                    stringResource(scenario.textRes)
                },
                color = color,
                contentColor = contentColor,
                enabled = isPreviewMode
            )
        }

        //正在使用实体鼠标
        if (showPreviewOptions) item(key = "using_physical_mouse") {
            MenuSwitchButton(
                modifier = Modifier
                    .guideNode(
                        key = GuideKeys.Editor.Step.Preview,
                        holeRadius = 16.dp
                    )
                    .fillMaxWidth(),
                text = stringResource(R.string.control_editor_menu_preview_is_mouse),
                switch = previewHideLayerWhen == HideLayerWhen.WhenMouse,
                onSwitch = { value ->
                    onPreviewHideLayerChanged(
                        if (value) HideLayerWhen.WhenMouse
                        else HideLayerWhen.None
                    )
                },
                color = color,
                contentColor = contentColor,
                enabled = isPreviewMode
            )
        }

        //正在使用手柄
        if (showPreviewOptions) item(key = "using_gamepad") {
            MenuSwitchButton(
                modifier = Modifier
                    .guideNode(
                        key = GuideKeys.Editor.Step.Preview,
                        holeRadius = 16.dp
                    )
                    .fillMaxWidth(),
                text = stringResource(R.string.control_editor_menu_preview_is_gamepad),
                switch = previewHideLayerWhen == HideLayerWhen.WhenGamepad,
                onSwitch = { value ->
                    onPreviewHideLayerChanged(
                        if (value) HideLayerWhen.WhenGamepad
                        else HideLayerWhen.None
                    )
                },
                color = color,
                contentColor = contentColor,
                enabled = isPreviewMode
            )
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
        }

        //控件吸附
        item {
            MenuSwitchButton(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(R.string.control_editor_menu_widget_snap),
                switch = AllSettings.editorEnableWidgetSnap.state,
                onSwitch = { AllSettings.editorEnableWidgetSnap.save(it) },
                color = color,
                contentColor = contentColor,
            )
        }

        //所有控制层范围吸附
        item {
            MenuSwitchButton(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(R.string.control_editor_menu_widget_snap_all_layers),
                switch = AllSettings.editorSnapInAllLayers.state,
                onSwitch = { AllSettings.editorSnapInAllLayers.save(it) },
                color = color,
                contentColor = contentColor,
            )
        }

        //控件吸附模式
        item {
            MenuListLayout(
                modifier = Modifier.fillMaxWidth(),
                title = stringResource(R.string.control_editor_menu_widget_snap_mode),
                items = SnapMode.entries,
                currentItem = AllSettings.editorWidgetSnapMode.state,
                onItemChange = { AllSettings.editorWidgetSnapMode.save(it) },
                getItemText = { mode ->
                    val textRes = when (mode) {
                        SnapMode.FullScreen -> R.string.control_editor_menu_widget_snap_mode_fullscreen
                        SnapMode.Local -> R.string.control_editor_menu_widget_snap_mode_local
                    }
                    stringResource(textRes)
                },
                color = color,
                contentColor = contentColor,
            )
        }

        if (showSaveActions) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
            }

            //保存
            item(key = "save") {
                MenuTextButton(
                    modifier = Modifier
                        .guideNode(
                            key = GuideKeys.Editor.Step.Save,
                            holeRadius = 16.dp
                        )
                        .fillMaxWidth(),
                    text = stringResource(R.string.generic_save),
                    onClick = onSave,
                    color = color,
                    contentColor = contentColor,
                )
            }

            //保存并退出
            item(key = "save_and_exit") {
                MenuTextButton(
                    modifier = Modifier
                        .guideNode(
                            key = GuideKeys.Editor.Step.Save,
                            holeRadius = 16.dp
                        )
                        .fillMaxWidth(),
                    text = stringResource(R.string.control_editor_menu_save_and_exit),
                    onClick = saveAndExit,
                    color = color,
                    contentColor = contentColor,
                )
            }

            //直接退出
            item(key = "exit_directly") {
                MenuTextButton(
                    modifier = Modifier.fillMaxWidth(),
                    text = stringResource(R.string.control_editor_exit_confirm),
                    onClick = onExit,
                    color = color,
                    contentColor = contentColor,
                )
            }

        }
    }
}

@Composable
internal fun ColumnScope.ControlLayerMenu(
    layers: List<ObservableControlLayer>,
    onReorder: (from: Int, to: Int) -> Unit,
    selectedLayer: ObservableControlLayer?,
    onLayerSelected: (ObservableControlLayer?) -> Unit,
    createLayer: () -> Unit,
    onAttribute: (ObservableControlLayer) -> Unit,
    onHideSwitch: (ObservableControlLayer) -> Unit,
    color: Color = cardColor(false),
    contentColor: Color = onCardColor(),
    enabled: Boolean = true,
    //Cyber: lapisan bertingkat dan bernomor
    stagger: Boolean = false
) {
    val lazyListState = rememberLazyListState()
    val reorderableLazyListState = rememberReorderableLazyListState(
        lazyListState = lazyListState,
        onMove = { from, to ->
            onReorder(from.index, to.index)
        }
    )

    LaunchedEffect(Unit) {
        runCatching {
            val index = layers.indexOfFirst { it == selectedLayer }
            if (index >= 0 && index < layers.size) {
                lazyListState.animateScrollToItem(index)
            }
        }
    }

    //检查列表新增情况，自动滚动到顶部
    var previousSize by remember { mutableIntStateOf(0) }
    val currentSize = layers.size
    LaunchedEffect(currentSize) {
        if (currentSize != previousSize) {
            if (currentSize - previousSize > 0) {
                runCatching {
                    lazyListState.animateScrollToItem(0)
                }
            }
            previousSize = currentSize
        }
    }

    LazyColumn(
        modifier = Modifier
            .guideNode(GuideKeys.Editor.Step.LayerList)
            .weight(1f)
            .lazyScrollWithBar(lazyListState),
        state = lazyListState,
        contentPadding = PaddingValues(all = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(layers, { it.uuid }) { layer ->
            ReorderableItem(
                state = reorderableLazyListState,
                key = layer.uuid,
                enabled = enabled,
            ) { isDragging ->
                val shadowElevation by animateDpAsState(if (isDragging) 4.dp else 0.dp)
                val index = layers.indexOf(layer)
                val step = if (stagger) index.coerceIn(0, 2) * 14 else 0
                ControlLayerItem(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = step.dp, end = if (stagger) (28 - step).dp else 0.dp),
                    prefix = if (stagger) "L${index + 1} · " else "",
                    layer = layer,
                    dragButtonModifier = Modifier.draggableHandle(),
                    selected = selectedLayer == layer,
                    shadowElevation = shadowElevation,
                    onSelected = {
                        onLayerSelected(layer)
                    },
                    onUnSelected = {
                        onLayerSelected(null)
                    },
                    onAttribute = {
                        onAttribute(layer)
                    },
                    onHideSwitch = {
                        onHideSwitch(layer)
                    },
                    color = color,
                    contentColor = contentColor,
                    enabled = enabled
                )
            }
        }
    }
    ScalingActionButton(
        modifier = Modifier
            .guideNode(
                key = GuideKeys.Editor.Step.CreateLayer,
                holeRadius = 50.dp
            )
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .fillMaxWidth(),
        onClick = createLayer
    ) {
        MarqueeText(text = stringResource(R.string.control_editor_layers_create))
    }
}

@Composable
private fun ControlLayerItem(
    modifier: Modifier = Modifier,
    layer: ObservableControlLayer,
    dragButtonModifier: Modifier,
    selected: Boolean,
    onSelected: () -> Unit,
    onUnSelected: () -> Unit,
    onAttribute: () -> Unit,
    onHideSwitch: () -> Unit,
    color: Color,
    contentColor: Color,
    borderColor: Color = MaterialTheme.colorScheme.primary,
    shape: Shape = MaterialTheme.shapes.large,
    shadowElevation: Dp = 0.dp,
    enabled: Boolean = true,
    prefix: String = ""
) {
    val borderWidth by animateDpAsState(
        if (selected && enabled) 4.dp
        else (-1).dp
    )

    NevGradientSurface(
        modifier = modifier.border(
            width = borderWidth,
            color = borderColor,
            shape = shape
        ),
        color = color,
        contentColor = contentColor,
        shape = shape,
        shadowElevation = shadowElevation,
        onClick = {
            if (selected) onUnSelected()
            else onSelected()
        },
        enabled = enabled
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape = MaterialTheme.shapes.large)
                .padding(all = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onHideSwitch,
                enabled = enabled
            ) {
                Crossfade(
                    targetState = layer.editorHide
                ) { isHide ->
                    Icon(
                        painter = painterResource(
                            if (isHide) {
                                R.drawable.ic_visibility_off_outlined
                            } else {
                                R.drawable.ic_visibility_outlined
                            }
                        ),
                        contentDescription = null
                    )
                }
            }
            MarqueeText(
                modifier = Modifier.weight(1f),
                text = prefix + layer.name.orUnspecified(),
                style = MaterialTheme.typography.bodyMedium
            )
            IconButton(
                onClick = onAttribute,
                enabled = enabled
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_more_horiz),
                    contentDescription = stringResource(R.string.control_editor_layers_attribute)
                )
            }
            Row(
                modifier = dragButtonModifier
                    .fillMaxHeight()
                    .clip(CircleShape),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    modifier = Modifier.padding(all = 4.dp),
                    painter = painterResource(R.drawable.ic_drag_handle),
                    contentDescription = null
                )
            }
        }
    }
}


/** Tombol pil kecil di header Editor Kontrol bergaya Cyber (Simpan / Simpan & Keluar / Keluar). */
@Composable
internal fun EditorHeaderPill(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    filled: Boolean = false,
    danger: Boolean = false
) {
    val accent = if (danger) Color(0xFFE05050) else MaterialTheme.colorScheme.primary
    val shape = androidx.compose.foundation.shape.CircleShape
    Text(
        modifier = modifier
            .clip(shape)
            .background(if (filled) accent else accent.copy(alpha = 0.15f))
            .border(1.dp, accent.copy(alpha = 0.8f), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp),
        text = text,
        maxLines = 1,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = if (filled) FontWeight.Bold else FontWeight.Medium,
        color = if (filled) Color.White else if (danger) Color(0xFFFF9090) else NevRed.OnPanel
    )
}

private class NevEditorAction(
    val textRes: Int,
    val icon: Int,
    val tint: Color,
    val guideKey: com.movtery.guide.GuideKey,
    val action: () -> Unit
)

/** Default: tiga ubin sebaris dengan ikon berwarna di samping judul. */
@Composable
private fun NevEditorTiles(actions: List<NevEditorAction>, enabled: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        actions.forEach { item ->
            DepthTile(
                modifier = Modifier
                    .guideNode(key = item.guideKey, holeRadius = 16.dp)
                    .weight(1f)
                    .fillMaxHeight(),
                title = stringResource(item.textRes),
                enabled = enabled,
                leading = { TintIcon(item.icon, item.tint) },
                onClick = item.action
            )
        }
    }
}
