/*
 * Nev Launcher
 * Pasang versi gaya Hero: nama + Pasang di atas, ubin mod loader, daftar versi di kanan.
 */

package com.movtery.zalithlauncher.ui.screens.content.download.game

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.addons.modloader.ModLoader
import com.movtery.zalithlauncher.game.version.installed.VersionsManager.isVersionExists
import com.movtery.zalithlauncher.ui.screens.content.elements.isFilenameInvalid
import com.movtery.zalithlauncher.ui.components.HeroButton
import com.movtery.zalithlauncher.ui.components.SimpleTextInputField
import com.movtery.zalithlauncher.ui.components.kitPanelBrush
import com.movtery.zalithlauncher.ui.theme.NevRed

/** Panel kanan: loader yang sedang dibuka dan isi daftarnya. */
class HeroPane {
    var active by mutableStateOf<String?>(null)
    var body by mutableStateOf<(@Composable () -> Unit)?>(null)
}

/** Bila tidak null, [AddonListLayout] digambar sebagai ubin Hero. */
val LocalHeroPane = staticCompositionLocalOf<HeroPane?> { null }

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun HeroInstallLayout(
    gameVersion: String,
    currentAddon: CurrentAddon,
    refreshErrorCheck: Any?,
    missingApis: List<String>,
    tileCount: Int,
    onInstall: (String) -> Unit,
    cards: @Composable (Modifier) -> Unit
) {
    var nameValue by remember { mutableStateOf(gameVersion) }
    var editedByUser by remember { mutableStateOf(false) }
    val pane = remember(gameVersion) { HeroPane() }

    AutoChangeVersionName(
        gameVersion = gameVersion,
        currentAddon = currentAddon,
        editedByUser = editedByUser,
        changeValue = { nameValue = it }
    )

    val emptyError = stringResource(R.string.generic_cannot_empty)
    val existsError = stringResource(R.string.versions_manage_install_exists)
    val filenameInvalidMessage = key(nameValue) { isFilenameInvalid(nameValue) }
    val isVersionExists = remember(nameValue, refreshErrorCheck) { isVersionExists(nameValue, true) }
    val isError = nameValue.isEmpty() || filenameInvalidMessage != null || isVersionExists

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(78.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(
                modifier = Modifier.weight(0.8f).fillMaxHeight().background(kitPanelBrush()).padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(R.string.download_game_install_label).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1
                )
                Text(
                    text = gameVersion,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Black,
                    maxLines = 1
                )
            }
            Column(
                modifier = Modifier.weight(1.8f).fillMaxHeight().background(kitPanelBrush()).padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.Center
            ) {
                SimpleTextInputField(
                    modifier = Modifier.fillMaxWidth(),
                    value = nameValue,
                    onValueChange = {
                        nameValue = it
                        editedByUser = true
                    },
                    color = NevRed.SurfaceHigh,
                    contentColor = NevRed.OnPanel,
                    contextPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    singleLine = true,
                    hint = { Text(text = stringResource(R.string.download_game_version_name)) }
                )
                if (isError) {
                    Text(
                        text = filenameInvalidMessage ?: (if (isVersionExists) existsError else emptyError),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1
                    )
                }
            }
            HeroButton(
                modifier = Modifier.width(180.dp).fillMaxHeight(),
                text = stringResource(R.string.download_game_install_button),
                icon = R.drawable.ic_download_2_filled,
                primary = true,
                enabled = !isError,
                onClick = { if (!isError) onInstall(nameValue) }
            )
        }

        missingApis.forEach {
            AddonWarningItem(text = stringResource(R.string.download_game_addon_warning_api, it))
        }

        Row(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BoxWithConstraints(modifier = Modifier.weight(1.6f).fillMaxHeight()) {
                val gap = 6.dp
                val rows = ((tileCount + 2) / 3).coerceAtLeast(1)
                val tileWidth = (maxWidth - gap * 2) / 3 - 1.dp
                val tileHeight = ((maxHeight - gap * (rows - 1)) / rows).coerceAtLeast(96.dp)
                FlowRow(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(gap),
                    verticalArrangement = Arrangement.spacedBy(gap),
                    maxItemsInEachRow = 3
                ) {
                    CompositionLocalProvider(LocalHeroPane provides pane) {
                        cards(Modifier.width(tileWidth).height(tileHeight))
                    }
                }
            }
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight().background(kitPanelBrush()).padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val active = pane.active
                Text(
                    text = if (active == null) stringResource(R.string.download_game_pane_hint)
                    else stringResource(R.string.download_game_pane_versions, active),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    pane.body?.invoke()
                }
            }
        }
    }
}

/** Ubin satu mod loader. Logika pilih/bentrok sama dengan daftar biasa. */
@Composable
internal fun <E> HeroAddonTile(
    pane: HeroPane,
    modifier: Modifier,
    state: AddonState,
    items: List<E>?,
    current: E?,
    incompatibleSet: Set<ModLoader>,
    checkIncompatible: () -> Unit,
    triggerCheckIncompatible: Array<Any>,
    error: String?,
    iconPainter: Painter,
    title: String,
    getItemText: @Composable (E) -> String,
    summary: (@Composable (E) -> Unit)?,
    onValueChange: (E?) -> Unit,
    onReload: () -> Unit
) {
    var selectedItem by remember { mutableStateOf<E?>(null) }

    LaunchedEffect(state, selectedItem, *triggerCheckIncompatible) {
        checkIncompatible()
    }
    LaunchedEffect(state, items, current) {
        selectedItem = items?.firstOrNull { it == current }
        if (selectedItem != null && pane.active == null) pane.active = title
    }

    fun clear() {
        onValueChange(null)
        selectedItem = null
    }

    LaunchedEffect(incompatibleSet) {
        if (incompatibleSet.isNotEmpty()) clear()
    }

    val usable = state == AddonState.None && !items.isNullOrEmpty() && incompatibleSet.isEmpty() && error == null
    val selected = selectedItem
    val content = if (selected != null) NevRed.OnGradient else NevRed.OnPanel

    Box(
        modifier = modifier
            .alpha(if (state == AddonState.None && !usable) 0.45f else 1f)
            .then(
                if (selected != null) Modifier.background(NevRed.GradientStart)
                else Modifier.background(kitPanelBrush())
            )
            .clickable(enabled = usable || state is AddonState.Error) {
                if (state is AddonState.Error) onReload() else pane.active = title
            }
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically)
        ) {
            Image(modifier = Modifier.size(32.dp), painter = iconPainter, contentDescription = null)
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Black,
                color = content,
                maxLines = 1
            )
            Text(
                text = when {
                    state == AddonState.Loading -> stringResource(R.string.generic_loading)
                    state is AddonState.Error -> stringResource(R.string.generic_refresh)
                    error != null -> error
                    incompatibleSet.isNotEmpty() -> stringResource(
                        R.string.download_game_addon_incompatible_with,
                        incompatibleSet.joinToString(", ") { it.displayName }
                    )
                    items.isNullOrEmpty() -> stringResource(R.string.download_game_addon_unavailable)
                    selected != null -> stringResource(R.string.settings_element_selected, getItemText(selected))
                    else -> stringResource(R.string.download_game_addon_available)
                },
                style = MaterialTheme.typography.labelSmall,
                color = content,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (selected != null) {
            IconButton(
                modifier = Modifier.align(Alignment.TopEnd).size(32.dp),
                onClick = { clear() }
            ) {
                Icon(
                    modifier = Modifier.size(18.dp),
                    painter = painterResource(R.drawable.ic_deselect),
                    contentDescription = stringResource(R.string.generic_clear),
                    tint = content
                )
            }
        }
    }

    //kirim daftar versi ke panel kanan bila ubin ini yang dibuka
    val isActive = pane.active == title
    val list: @Composable () -> Unit = {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                itemsIndexed(items.orEmpty()) { index, item ->
                    AddonListItem(
                        modifier = Modifier.fillMaxWidth(),
                        number = index + 1,
                        index = index,
                        selected = selected == item,
                        itemName = getItemText(item),
                        summary = summary?.let { { it.invoke(item) } },
                        onClick = {
                            if (selected != item) {
                                onValueChange(item)
                                selectedItem = item
                            }
                        }
                    )
                }
            }
    }
    SideEffect {
        if (isActive) pane.body = if (usable) list else null
    }
}
