/*
 * Nev Launcher — kotak berlapis dan ikon berwarna untuk gaya Default.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.movtery.zalithlauncher.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.ui.theme.NevRed
import com.movtery.zalithlauncher.ui.theme.RoundedCornerShape
import com.movtery.zalithlauncher.ui.theme.accentDepthBrush
import com.movtery.zalithlauncher.ui.theme.tileDepthBrush
import com.movtery.zalithlauncher.ui.theme.topHighlight

/** Warna ikon penanda jenis (tetap, di semua warna tema). */
object IconTint {
    val Blue = Color(0xFF4FC3F7)
    val Green = Color(0xFF66D98A)
    val Gold = Color(0xFFFFB938)
    val Purple = Color(0xFFB794FF)
    val Pink = Color(0xFFFF8AC4)
    val Teal = Color(0xFF4FD1C5)
    val Red = Color(0xFFFF6B7A)
}

/** Ikon dalam kotak kecil berwarna. */
@Composable
fun TintIcon(icon: Int, tint: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(32.dp)
            .background(tint.copy(alpha = 0.22f), RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            modifier = Modifier.size(20.dp),
            painter = painterResource(icon),
            contentDescription = null,
            tint = tint
        )
    }
}

/** Kotak timbul: ikon berwarna di samping judul (dan keterangan). */
@Composable
fun DepthTile(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    selected: Boolean = false,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Surface(
        modifier = modifier,
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        color = NevRed.SurfaceHigh,
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else NevRed.OnPanel,
        shadowElevation = 4.dp,
        border = BorderStroke(1.dp, topHighlight())
    ) {
        Row(
            modifier = Modifier
                .background(if (selected) accentDepthBrush() else tileDepthBrush())
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            leading?.invoke()
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) MaterialTheme.colorScheme.onPrimary else NevRed.Muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            trailing?.invoke()
        }
    }
}
