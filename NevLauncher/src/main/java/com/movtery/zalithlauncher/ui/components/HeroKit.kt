/*
 * Nev Launcher — komponen bersama gaya Hero: blok solid tanpa garis tepi, judul besar,
 * dan blok warna utama untuk yang dipilih.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.movtery.zalithlauncher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.ui.theme.HeroAccentBrush
import com.movtery.zalithlauncher.ui.theme.HeroLayerBorder
import com.movtery.zalithlauncher.ui.theme.HeroPanelBrush
import com.movtery.zalithlauncher.ui.theme.HeroTileBrush
import com.movtery.zalithlauncher.ui.theme.NevRed
import com.movtery.zalithlauncher.ui.theme.isHeroLayered
import com.movtery.zalithlauncher.ui.theme.RoundedCornerShape
import com.movtery.zalithlauncher.ui.theme.isNevDesign

/** Blok solid gaya Hero; [selected] mengisinya dengan warna utama. */
@Composable
fun HeroBlock(
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    enabled: Boolean = true,
    color: Color = NevRed.PanelDeep,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(if (isNevDesign()) 18.dp else 10.dp)
    val container = if (selected) MaterialTheme.colorScheme.primary else color
    val contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else NevRed.OnPanel
    //Hero: isi bergradasi halus dan kilau di tepi atas
    val layered = isHeroLayered() && (selected || color != Color.Transparent)
    val brush = when {
        selected -> HeroAccentBrush
        color == NevRed.SurfaceHigh -> HeroTileBrush
        else -> HeroPanelBrush
    }
    val surfaceColor = if (layered) Color.Transparent else container
    //gradasi + garis tepi digambar di dalam blok agar pas dengan ukurannya (bukan area sentuhnya)
    val edge = HeroLayerBorder
    val body: @Composable () -> Unit = if (layered) {
        {
            Box(
                modifier = Modifier.background(brush, shape).border(edge, shape),
                propagateMinConstraints = true
            ) { content() }
        }
    } else content
    if (onClick != null) {
        Surface(
            modifier = modifier.alpha(if (enabled) 1f else 0.4f),
            onClick = onClick,
            enabled = enabled,
            shape = shape,
            color = surfaceColor,
            contentColor = contentColor,
            content = body
        )
    } else {
        Surface(
            modifier = modifier.alpha(if (enabled) 1f else 0.4f),
            shape = shape,
            color = surfaceColor,
            contentColor = contentColor,
            content = body
        )
    }
}

/** Tombol Hero: huruf besar tebal. [primary] = berisi warna utama, [danger] = teks merah. */
@Composable
fun HeroButton(
    text: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: Int? = null,
    primary: Boolean = false,
    enabled: Boolean = true,
    danger: Boolean = false,
    description: String? = text
) {
    HeroBlock(
        modifier = modifier,
        selected = primary,
        enabled = enabled,
        color = NevRed.SurfaceHigh,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = 36.dp)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val tint = if (danger) NevRed.DangerContent else androidx.compose.material3.LocalContentColor.current
            if (icon != null) {
                Icon(
                    modifier = Modifier.size(18.dp),
                    painter = painterResource(icon),
                    contentDescription = description,
                    tint = tint
                )
            }
            if (text != null) {
                Text(
                    text = text.uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = tint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/** Judul halaman besar di atas bilah solid. */
@Composable
fun HeroHeading(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailing: @Composable () -> Unit = {}
) {
    val modern = isNevDesign()
    HeroBlock(modifier = modifier.fillMaxWidth(), color = if (modern) Color.Transparent else NevRed.PanelDeep) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (modern) title else title.uppercase(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = NevRed.Muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            trailing()
        }
    }
}

/** Label kelompok: garis pendek di kiri + huruf besar. */
@Composable
fun HeroSectionLabel(text: String, modifier: Modifier = Modifier) {
    HeroBlock(modifier = modifier) {
        Row(
            modifier = Modifier.padding(end = 10.dp, top = 4.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(14.dp)
                    .background(MaterialTheme.colorScheme.primary)
            )
            Text(
                text = text.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Black
            )
        }
    }
}

/** Rail tab vertikal di kiri (bisa digulir). */
@Composable
fun HeroRail(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val modern = isNevDesign()
    Surface(
        modifier = modifier
            .then(if (modern) Modifier.padding(start = 12.dp, top = 8.dp, bottom = 8.dp) else Modifier)
            //setinggi isinya (tidak memanjang kosong sampai bawah); tetap bisa digulir
            .width(if (modern) 148.dp else 132.dp),
        shape = if (modern) RoundedCornerShape(22.dp) else androidx.compose.ui.graphics.RectangleShape,
        color = NevRed.PanelDeep,
        contentColor = NevRed.OnPanel
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(if (modern) 8.dp else 0.dp),
            content = content
        )
    }
}

@Composable
fun HeroRailItem(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: Int? = null
) {
    HeroBlock(
        modifier = modifier.fillMaxWidth(),
        selected = selected,
        color = if (isNevDesign()) Color.Transparent else NevRed.PanelDeep,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = 40.dp)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    modifier = Modifier.size(16.dp),
                    painter = painterResource(icon),
                    contentDescription = null
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
