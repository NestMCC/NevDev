/*
 * Nev Launcher — komponen bersama gaya Cyber (panel sudut terpotong, tombol, dialog penuh).
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.movtery.zalithlauncher.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.movtery.zalithlauncher.ui.theme.Dialog
import androidx.compose.ui.window.DialogProperties
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.ui.theme.NevRed
import com.movtery.zalithlauncher.ui.theme.accentDepthBrush
import com.movtery.zalithlauncher.ui.theme.isLayered
import com.movtery.zalithlauncher.ui.theme.panelDepthBrush
import com.movtery.zalithlauncher.ui.theme.tileDepthBrush
import com.movtery.zalithlauncher.ui.theme.topHighlight
import com.movtery.zalithlauncher.ui.theme.isNevDesign
import com.movtery.zalithlauncher.ui.theme.nevPillShape
import com.movtery.zalithlauncher.ui.theme.nevShape

/** Tombol sudut terpotong. [primary] = berisi warna utama. */
@Composable
fun CyberButton(
    text: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: Int? = null,
    primary: Boolean = false,
    enabled: Boolean = true,
    description: String? = text
) {
    Surface(
        modifier = modifier.alpha(if (enabled) 1f else 0.4f),
        onClick = onClick,
        enabled = enabled,
        shape = if (isNevDesign()) nevPillShape() else nevShape(16.dp),
        color = if (primary) MaterialTheme.colorScheme.primary else NevRed.SurfaceHigh,
        contentColor = if (primary) MaterialTheme.colorScheme.onPrimary else NevRed.OnPanel,
        shadowElevation = if (isLayered()) 4.dp else 0.dp,
        border = if (isNevDesign()) BorderStroke(1.dp, topHighlight()) else BorderStroke(1.dp, if (primary) NevRed.OutlineBright else NevRed.Outline)
    ) {
        Row(
            modifier = Modifier
                .then(if (isLayered()) Modifier.background(if (primary) accentDepthBrush() else tileDepthBrush()) else Modifier)
                .padding(horizontal = 12.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    modifier = Modifier.size(18.dp),
                    painter = painterResource(icon),
                    contentDescription = description
                )
            }
            if (text != null) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/** Panel sudut terpotong; bisa diketuk bila [onClick] diisi, [selected] mengisinya dengan warna utama. */
@Composable
fun CyberPanel(
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val shape = nevShape(24.dp)
    val layered = isLayered()
    val color = if (selected) MaterialTheme.colorScheme.primary else NevRed.PanelDeep
    val contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else NevRed.OnPanel
    val border = if (isNevDesign()) BorderStroke(1.dp, topHighlight())
    else BorderStroke(1.dp, if (selected) NevRed.OutlineBright else NevRed.Outline)
    val brush = if (!layered) null else if (selected) accentDepthBrush() else panelDepthBrush()
    val body: @Composable () -> Unit = {
        if (brush == null) content()
        else Box(modifier = Modifier.background(brush), propagateMinConstraints = true) { content() }
    }
    if (onClick != null) {
        Surface(
            modifier = modifier,
            onClick = onClick,
            shape = shape,
            color = color,
            contentColor = contentColor,
            shadowElevation = if (layered) 6.dp else 0.dp,
            border = border,
            content = body
        )
    } else {
        Surface(
            modifier = modifier,
            shape = shape,
            color = color,
            contentColor = contentColor,
            shadowElevation = if (layered) 6.dp else 0.dp,
            border = border,
            content = body
        )
    }
}

/** Judul halaman/dialog: label kecil, judul berjarak, lalu isi tambahan di kanan. */
@Composable
fun CyberHeader(
    kicker: String,
    title: String,
    modifier: Modifier = Modifier,
    onClose: (() -> Unit)? = null,
    trailing: @Composable () -> Unit = {}
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val modern = isNevDesign()
        Column(modifier = Modifier.weight(1f)) {
            if (!modern) Text(
                text = kicker,
                style = MaterialTheme.typography.labelSmall,
                color = NevRed.Muted,
                letterSpacing = 2.sp,
                maxLines = 1
            )
            Text(
                text = if (modern) title else title.uppercase(),
                style = if (modern) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                letterSpacing = if (modern) 0.sp else 3.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        trailing()
        if (onClose != null) {
            CyberButton(
                text = null,
                icon = R.drawable.ic_close,
                description = stringResource(R.string.generic_close),
                onClick = onClose
            )
        }
    }
}

/** Dialog lebar hampir selayar bergaya Cyber. */
@Composable
fun CyberDialog(
    onDismissRequest: () -> Unit,
    dismissOnClickOutside: Boolean = true,
    fillHeight: Boolean = true,
    widthFraction: Float = 0.92f,
    content: @Composable ColumnScope.() -> Unit
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = dismissOnClickOutside
        )
    ) {
        Surface(
            modifier = Modifier
                .padding(10.dp)
                .fillMaxWidth(widthFraction)
                .then(if (fillHeight) Modifier.fillMaxHeight(0.94f) else Modifier.heightIn(max = rememberDialogMaxHeight())),
            shape = nevShape(32.dp),
            color = NevRed.PanelDeep,
            contentColor = NevRed.OnPanel,
            border = if (isNevDesign()) null else BorderStroke(1.dp, NevRed.OutlineBright),
            shadowElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .then(if (isLayered()) Modifier.background(panelDepthBrush()) else Modifier)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                content = content
            )
        }
    }
}
