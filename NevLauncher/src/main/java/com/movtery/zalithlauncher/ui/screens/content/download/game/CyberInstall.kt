/*
 * Nev Launcher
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

package com.movtery.zalithlauncher.ui.screens.content.download.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.ui.theme.Dialog
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.addons.modloader.ModLoader
import com.movtery.zalithlauncher.ui.AndroidStringText
import com.movtery.zalithlauncher.ui.theme.NevRed
import com.movtery.zalithlauncher.ui.theme.nevShape

/** Bila true, [AddonListLayout] digambar sebagai kartu tegak (pasang versi gaya Cyber). */
val LocalAddonCardMode = staticCompositionLocalOf { false }

/** Kartu tegak satu mod loader; daftar versinya dibuka dalam dialog. Logika sama dengan daftar biasa. */
@Composable
fun <E> CyberAddonCard(
    modifier: Modifier = Modifier,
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
    var open by remember { mutableStateOf(false) }

    LaunchedEffect(state, selectedItem, *triggerCheckIncompatible) {
        checkIncompatible()
    }
    LaunchedEffect(state, items, current) {
        selectedItem = items?.firstOrNull { it == current }
    }

    fun clear() {
        onValueChange(null)
        selectedItem = null
        open = false
    }

    LaunchedEffect(incompatibleSet) {
        if (incompatibleSet.isNotEmpty()) clear()
    }

    val usable = state == AddonState.None && !items.isNullOrEmpty() && incompatibleSet.isEmpty() && error == null
    val selected = selectedItem
    val shape = nevShape(28.dp)

    Surface(
        modifier = modifier.alpha(if (state == AddonState.None && !usable) 0.5f else 1f),
        onClick = { if (state is AddonState.Error) onReload() else open = true },
        enabled = usable || state is AddonState.Error,
        shape = shape,
        color = NevRed.PanelDeep,
        contentColor = NevRed.OnPanel,
        border = BorderStroke(
            if (selected != null) 2.dp else 1.dp,
            if (selected != null) NevRed.GradientStart else NevRed.Outline
        )
    ) {
        Box(
            modifier = if (selected != null) Modifier.background(
                Brush.verticalGradient(listOf(NevRed.GradientStart.copy(alpha = 0.7f), NevRed.GradientStart.copy(alpha = 0.15f)))
            ) else Modifier
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Spacer(modifier = Modifier.height(8.dp))
                Image(modifier = Modifier.size(48.dp), painter = iconPainter, contentDescription = null)
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )
                Box(modifier = Modifier.weight(1f)) {
                    if (state is AddonState.Error) {
                        AndroidStringText(
                            text = state.message,
                            style = MaterialTheme.typography.labelSmall
                        )
                    } else {
                        Text(
                            text = when {
                                state == AddonState.Loading -> stringResource(R.string.generic_loading)
                                error != null -> error
                                incompatibleSet.isNotEmpty() -> stringResource(
                                    R.string.download_game_addon_incompatible_with,
                                    incompatibleSet.joinToString(", ") { it.displayName }
                                )
                                items.isNullOrEmpty() -> stringResource(R.string.download_game_addon_unavailable)
                                else -> stringResource(R.string.download_game_addon_available)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            textAlign = TextAlign.Center,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.3f), nevShape(16.dp))
                        .padding(horizontal = 6.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = when {
                            state is AddonState.Error -> stringResource(R.string.generic_refresh)
                            selected != null -> getItemText(selected) + " ▾"
                            usable -> stringResource(R.string.download_game_addon_choose).uppercase() + " ▾"
                            else -> "—"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (selected != null) {
                IconButton(
                    modifier = Modifier.align(Alignment.TopEnd).size(32.dp),
                    onClick = { clear() }
                ) {
                    Icon(
                        modifier = Modifier.size(18.dp),
                        painter = painterResource(R.drawable.ic_deselect),
                        contentDescription = stringResource(R.string.generic_clear)
                    )
                }
            }
        }
    }

    if (open && usable) {
        Dialog(onDismissRequest = { open = false }) {
            Surface(
                modifier = Modifier.widthIn(max = 480.dp),
                shape = nevShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                contentColor = NevRed.OnPanel,
                border = BorderStroke(1.dp, NevRed.Outline)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        modifier = Modifier.padding(start = 8.dp, bottom = 8.dp),
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp)) {
                        itemsIndexed(items.orEmpty()) { index, item ->
                            AddonListItem(
                                modifier = Modifier.fillMaxWidth().padding(all = 4.dp),
                                number = index + 1,
                                index = index,
                                selected = selectedItem == item,
                                itemName = getItemText(item),
                                summary = summary?.let { { it.invoke(item) } },
                                onClick = {
                                    if (selectedItem != item) {
                                        onValueChange(item)
                                        selectedItem = item
                                    }
                                    open = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
