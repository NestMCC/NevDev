/*
 * Nev Launcher
 * Kanvas rancangan 1600x720 dan komponen kecil bersama untuk tampilan per gaya desain.
 */

package com.movtery.zalithlauncher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.ui.theme.LocalNevStyle
import com.movtery.zalithlauncher.ui.theme.NevRed
import com.movtery.zalithlauncher.ui.theme.isBoxy
import com.movtery.zalithlauncher.ui.theme.isLayered
import com.movtery.zalithlauncher.ui.theme.isNevDesign
import com.movtery.zalithlauncher.ui.theme.panelDepthBrush

/** Faktor ukuran pop up dan loading screen menurut "Ukuran launcher" (20..150). */
internal fun launcherSizeFactor(uiScale: Int): Float {
    val points = listOf(20 to 0.45f, 65 to 0.88f, 100 to 1.04f, 150 to 1.17f)
    val value = uiScale.coerceIn(points.first().first, points.last().first)
    val i = points.indexOfFirst { value <= it.first }.coerceAtLeast(1)
    val (x0, y0) = points[i - 1]
    val (x1, y1) = points[i]
    return y0 + (y1 - y0) * (value - x0) / (x1 - x0)
}

/** Empat gaya desain yang punya tata letak sendiri; [OTHER] memakai tampilan lama. */
enum class UiLook { DEFAULT, FUTURISTIC, CYBER, HERO, OTHER }

@Composable
fun currentLook(): UiLook = when {
    isBoxy() -> UiLook.HERO
    LocalNevStyle.current.cyber -> UiLook.CYBER
    LocalNevStyle.current.futuristic -> UiLook.FUTURISTIC
    isNevDesign() -> UiLook.DEFAULT
    else -> UiLook.OTHER
}

/**
 * Di dalamnya 1 dp = 1 piksel rancangan (1600x720), sehingga proporsinya sama di semua layar.
 * Ukuran launcher tetap ikut berpengaruh (dibatasi agar tidak keluar layar).
 */
@Composable
fun DesignCanvas(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    BoxWithConstraints(modifier = modifier) {
        //65 (bawaan) = ukuran rancangan
        val scale = (launcherSizeFactor(AllSettings.launcherUiScale.state) / 0.88f).coerceIn(0.55f, 1.33f)
        val k = minOf(constraints.maxWidth / 1600f, constraints.maxHeight / 720f) * scale
        CompositionLocalProvider(LocalDensity provides Density(k.coerceAtLeast(0.5f), 1f)) {
            Box(modifier = Modifier.fillMaxSize(), content = content)
        }
    }
}

/** Isi panel: bergradasi halus di gaya berlapis, rata di gaya lain. */
@Composable
fun kitPanelBrush(): Brush = if (isLayered()) panelDepthBrush() else SolidColor(NevRed.PanelDeep)

/** Tombol sederhana: satu bentuk, satu warna, teks (dan ikon) di tengah. */
@Composable
fun KitButton(
    text: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    background: Color = Color.Transparent,
    content: Color = NevRed.OnPanel,
    shape: Shape = RectangleShape,
    border: Color? = null,
    icon: Int? = null,
    size: TextUnit = 18.sp,
    spacing: TextUnit = 0.sp
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(background)
            .then(if (border != null) Modifier.border(1.5.dp, border, shape) else Modifier)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(
                    modifier = Modifier.kitIcon(text != null),
                    painter = painterResource(icon),
                    contentDescription = text,
                    tint = content
                )
            }
            if (text != null) {
                Text(
                    text = text,
                    color = content,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = size,
                        lineHeight = size * 1.2f,
                        letterSpacing = spacing
                    ),
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private fun Modifier.kitIcon(withText: Boolean): Modifier =
    this.then(
        if (withText) Modifier.padding(end = 8.dp).size(22.dp) else Modifier.size(26.dp)
    )

/** Bar progres; [fraction] negatif berarti belum diketahui. */
@Composable
fun KitBar(
    fraction: Float,
    modifier: Modifier,
    fill: Color = MaterialTheme.colorScheme.primary,
    track: Color = NevRed.SurfaceHigh,
    shape: Shape = RectangleShape
) {
    if (fraction < 0f) {
        LinearProgressIndicator(modifier = modifier.clip(shape), color = fill, trackColor = track)
        return
    }
    Box(modifier = modifier.clip(shape).background(track)) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .fillMaxHeight()
                .clip(shape)
                .background(fill)
        )
    }
}

/** Bar bersegmen ala Cyber. */
@Composable
fun KitSegments(
    fraction: Float,
    modifier: Modifier,
    count: Int = 40,
    on: Color = MaterialTheme.colorScheme.primary,
    off: Color = NevRed.SurfaceHigh
) {
    if (fraction < 0f) {
        LinearProgressIndicator(modifier = modifier, color = on, trackColor = off)
        return
    }
    Row(modifier = modifier) {
        val filled = (fraction * count).toInt()
        repeat(count) { index ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(end = 3.dp)
                    .background(if (index < filled) on else off)
            )
        }
    }
}
