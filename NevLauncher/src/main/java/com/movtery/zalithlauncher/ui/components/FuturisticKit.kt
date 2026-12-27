/*
 * Nev Launcher — komponen khas gaya Futuristik: kapsul, panel, dan cincin cahaya.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.movtery.zalithlauncher.ui.components

import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/** Tombol kapsul: berisi warna tema bila [primary], selain itu hanya bergaris tepi. */
@Composable
fun FutButton(
    text: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: Int? = null,
    description: String? = null,
    primary: Boolean = false,
    enabled: Boolean = true,
    danger: Boolean = false,
    flat: Boolean = false
) {
    val accent = MaterialTheme.colorScheme.primary
    Surface(
        modifier = modifier.alpha(if (enabled) 1f else 0.4f),
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(50),
        color = if (primary) accent else Color.Transparent,
        contentColor = when {
            primary -> MaterialTheme.colorScheme.onPrimary
            danger -> MaterialTheme.colorScheme.error
            else -> MaterialTheme.colorScheme.onSurface
        },
        border = if (flat && !primary) null else BorderStroke(1.dp, accent.copy(alpha = if (primary) 1f else 0.7f))
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = 40.dp)
                .padding(horizontal = if (text == null) 10.dp else 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            icon?.let {
                Icon(
                    modifier = Modifier.size(20.dp),
                    painter = painterResource(it),
                    contentDescription = description
                )
            }
            text?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/** Bilah kapsul melayang untuk aksi dan tab. */
@Composable
fun FutBar(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    BackgroundCard(modifier = modifier, shape = RoundedCornerShape(50)) {
        Row(
            modifier = Modifier.padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

/** Dua cincin cahaya (panggung hologram). Ukur lewat [modifier]. */
@Composable
fun FutRings(modifier: Modifier = Modifier) {
    val glow = MaterialTheme.colorScheme.primary
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        listOf(1f to 0.45f, 0.74f to 1f).forEach { (scale, alpha) ->
            val rx = size.width * 0.48f * scale
            val ry = minOf(rx * 0.24f, size.height * 0.46f)
            val topLeft = Offset(cx - rx, cy - ry)
            val oval = Size(rx * 2, ry * 2)
            drawOval(glow.copy(alpha = alpha * 0.22f), topLeft, oval, style = Stroke(10.dp.toPx()))
            drawOval(glow.copy(alpha = alpha), topLeft, oval, style = Stroke(2.dp.toPx()))
        }
    }
}

/** Dok tab di bawah layar: satu bilah kapsul yang bisa digeser. */
@Composable
fun FutTabDock(
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    BackgroundCard(
        modifier = modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
        shape = RoundedCornerShape(50)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth().padding(6.dp)) {
            val full = maxWidth
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .widthIn(min = full),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                labels.forEachIndexed { index, label ->
                    FutButton(
                        modifier = Modifier.padding(horizontal = 2.dp),
                        text = label,
                        primary = index == selectedIndex,
                        flat = true,
                        onClick = { onSelect(index) }
                    )
                }
            }
        }
    }
}
