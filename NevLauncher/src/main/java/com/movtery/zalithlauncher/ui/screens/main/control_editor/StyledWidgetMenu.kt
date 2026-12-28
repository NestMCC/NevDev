/*
 * Nev Launcher
 * Menu Pengaturan / Klon / Hapus di atas tombol yang dipilih, satu bentuk per gaya desain.
 */

package com.movtery.zalithlauncher.ui.screens.main.control_editor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.ui.components.KitButton
import com.movtery.zalithlauncher.ui.components.UiLook
import com.movtery.zalithlauncher.ui.components.kitPanelBrush
import com.movtery.zalithlauncher.ui.theme.NevRed

private class MenuEntry(val icon: Int, val text: String, val danger: Boolean, val onClick: () -> Unit)

@Composable
internal fun StyledWidgetMenu(
    look: UiLook,
    onSettings: () -> Unit,
    onClone: () -> Unit,
    onDelete: () -> Unit
) {
    val entries = listOf(
        MenuEntry(R.drawable.ic_settings_filled, stringResource(R.string.generic_setting), false, onSettings),
        MenuEntry(R.drawable.ic_file_copy_filled, stringResource(R.string.control_editor_popup_clone), false, onClone),
        MenuEntry(R.drawable.ic_delete_filled, stringResource(R.string.generic_delete), true, onDelete)
    )
    val accent = MaterialTheme.colorScheme.primary
    val onAccent = MaterialTheme.colorScheme.onPrimary

    when (look) {
        UiLook.DEFAULT -> {
            val shape = RoundedCornerShape(30.dp)
            Row(
                modifier = Modifier
                    .background(kitPanelBrush(), shape)
                    .border(1.dp, NevRed.Outline, shape)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                entries.forEach { entry ->
                    Column(
                        modifier = Modifier.width(74.dp).clickable(onClick = entry.onClick),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .background(if (entry.danger) NevRed.DangerTile else NevRed.SurfaceHigh, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                modifier = Modifier.size(24.dp),
                                painter = painterResource(entry.icon),
                                contentDescription = entry.text,
                                tint = if (entry.danger) NevRed.DangerContent else NevRed.OnPanel
                            )
                        }
                        Text(text = entry.text, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = NevRed.OnPanel, maxLines = 1)
                    }
                }
            }
        }
        UiLook.FUTURISTIC -> Row(
            modifier = Modifier
                .background(kitPanelBrush(), CircleShape)
                .border(1.5.dp, NevRed.OutlineBright, CircleShape)
                .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            entries.forEachIndexed { index, entry ->
                KitButton(
                    modifier = Modifier.width(if (index == 0) 140.dp else 100.dp).height(42.dp),
                    text = entry.text,
                    icon = entry.icon,
                    onClick = entry.onClick,
                    shape = CircleShape,
                    size = 13.sp,
                    background = when {
                        entry.danger -> NevRed.DangerTile
                        index == 0 -> accent
                        else -> NevRed.SurfaceHigh
                    },
                    content = when {
                        entry.danger -> NevRed.DangerContent
                        index == 0 -> onAccent
                        else -> NevRed.OnPanel
                    }
                )
            }
        }
        UiLook.CYBER -> Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            val cut = CutCornerShape(topStart = 10.dp, bottomEnd = 10.dp)
            entries.forEachIndexed { index, entry ->
                Row(
                    modifier = Modifier
                        .width(180.dp)
                        .height(40.dp)
                        .background(if (entry.danger) NevRed.DangerTile else NevRed.PanelDeep, cut)
                        .border(1.5.dp, accent.copy(alpha = if (entry.danger) 1f else 0.6f), cut)
                        .clickable(onClick = entry.onClick)
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(text = "0${index + 1}", fontSize = 13.sp, fontWeight = FontWeight.Black, color = NevRed.AccentText)
                    Text(
                        modifier = Modifier.weight(1f),
                        text = entry.text.uppercase(),
                        fontSize = 13.sp,
                        letterSpacing = 2.sp,
                        fontWeight = FontWeight.Bold,
                        color = NevRed.OnPanel,
                        maxLines = 1
                    )
                    Icon(
                        modifier = Modifier.size(18.dp),
                        painter = painterResource(entry.icon),
                        contentDescription = null,
                        tint = NevRed.OnPanel
                    )
                }
            }
        }
        else -> Row(
            modifier = Modifier.background(NevRed.Outline).padding(1.dp),
            horizontalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            entries.forEachIndexed { index, entry ->
                val content = when {
                    entry.danger -> NevRed.DangerContent
                    index == 0 -> onAccent
                    else -> NevRed.OnPanel
                }
                Column(
                    modifier = Modifier
                        .size(width = 86.dp, height = 78.dp)
                        .background(
                            when {
                                entry.danger -> NevRed.DangerTile
                                index == 0 -> accent
                                else -> NevRed.PanelDeep
                            }
                        )
                        .clickable(onClick = entry.onClick),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically)
                ) {
                    Icon(
                        modifier = Modifier.size(26.dp),
                        painter = painterResource(entry.icon),
                        contentDescription = entry.text,
                        tint = content
                    )
                    Text(text = entry.text, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = content, maxLines = 1)
                }
            }
        }
    }
}
