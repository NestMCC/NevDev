/*
 * Nev Launcher — bentuk khas gaya Cyber (HUD): heksagon, jajar genjang, strip tab bernomor, baris perintah.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.movtery.zalithlauncher.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.GenericShape
import com.movtery.zalithlauncher.ui.theme.NevRed

/** Jajar genjang miring. */
val CyberSlantShape: Shape = GenericShape { size, _ ->
    val s = minOf(size.height * 0.34f, size.width / 4f)
    moveTo(s, 0f)
    lineTo(size.width, 0f)
    lineTo(size.width - s, size.height)
    lineTo(0f, size.height)
    close()
}

/** Heksagon dengan sisi atas dan bawah rata. */
val CyberHexShape: Shape = GenericShape { size, _ ->
    val q = size.width / 4f
    moveTo(q, 0f)
    lineTo(size.width - q, 0f)
    lineTo(size.width, size.height / 2f)
    lineTo(size.width - q, size.height)
    lineTo(q, size.height)
    lineTo(0f, size.height / 2f)
    close()
}

/** Dua cincin HUD (luar putus-putus) di belakang isi. */
fun Modifier.cyberRings(color: androidx.compose.ui.graphics.Color): Modifier = drawBehind {
    val r = minOf(size.width, size.height) / 2f - 1.dp.toPx()
    val dash = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 8.dp.toPx()))
    drawCircle(color, radius = r, style = Stroke(width = 1.5.dp.toPx(), pathEffect = dash))
    drawCircle(color, radius = r * 0.82f, style = Stroke(width = 1.5.dp.toPx()))
}

/** Garis putus-putus mendatar di tengah. */
fun Modifier.cyberDashLine(color: androidx.compose.ui.graphics.Color): Modifier = drawBehind {
    drawLine(
        color = color,
        start = Offset(0f, size.height / 2f),
        end = Offset(size.width, size.height / 2f),
        strokeWidth = 1.dp.toPx(),
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx()))
    )
}

/** Tombol jajar genjang. */
@Composable
fun CyberSlantButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
    enabled: Boolean = true
) {
    Surface(
        modifier = modifier.alpha(if (enabled) 1f else 0.4f),
        onClick = onClick,
        enabled = enabled,
        shape = CyberSlantShape,
        color = if (primary) MaterialTheme.colorScheme.primary else NevRed.SurfaceHigh,
        contentColor = if (primary) MaterialTheme.colorScheme.onPrimary else NevRed.OnPanel,
        border = BorderStroke(1.dp, NevRed.OutlineBright)
    ) {
        Box(
            modifier = Modifier.heightIn(min = 34.dp).padding(horizontal = 22.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text.uppercase(),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                maxLines = 1
            )
        }
    }
}

/** Satu tab pada strip bernomor: nomor, nama, dan garis bawah. */
@Composable
fun CyberNumberTab(
    number: Int,
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val line = if (selected) MaterialTheme.colorScheme.primary else NevRed.Outline
    Column(
        modifier = Modifier
            .clickable(onClick = onClick)
            .drawBehind {
                val w = (if (selected) 3.dp else 1.dp).toPx()
                drawLine(line, Offset(0f, size.height - w / 2f), Offset(size.width, size.height - w / 2f), w)
            }
            .padding(start = 4.dp, end = 12.dp, top = 2.dp, bottom = 6.dp)
    ) {
        Text(
            text = number.toString().padStart(2, '0'),
            style = MaterialTheme.typography.labelSmall,
            color = NevRed.AccentText
        )
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = if (selected) NevRed.OnPanel else NevRed.Muted,
            maxLines = 1
        )
    }
}

/** Baris perintah bernomor: [01] Nama ... › */
@Composable
fun CyberCommand(
    number: Int,
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    danger: Boolean = false
) {
    val line = NevRed.Outline
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.35f)
            .clickable(enabled = enabled, onClick = onClick)
            .drawBehind {
                drawLine(
                    line, Offset(0f, size.height), Offset(size.width, size.height), 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 4.dp.toPx()))
                )
            }
            .heightIn(min = 30.dp)
            .padding(horizontal = 6.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "[" + number.toString().padStart(2, '0') + "]",
            style = MaterialTheme.typography.labelMedium,
            color = NevRed.AccentText
        )
        Text(
            modifier = Modifier.weight(1f),
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = if (danger) MaterialTheme.colorScheme.error else NevRed.OnPanel,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(text = "›", style = MaterialTheme.typography.titleMedium, color = NevRed.AccentText)
    }
}

/** Judul kelompok perintah. */
@Composable
fun CyberCommandTitle(text: String) {
    Text(
        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
        text = "▸ " + text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = NevRed.AccentText,
        letterSpacing = 3.sp,
        maxLines = 1
    )
}
