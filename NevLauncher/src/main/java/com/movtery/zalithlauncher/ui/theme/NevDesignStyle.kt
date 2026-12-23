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

package com.movtery.zalithlauncher.ui.theme

import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.movtery.zalithlauncher.R
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Gaya desain launcher. Terpisah dari tema warna: yang berbeda di sini adalah
 * bentuk sudut, tebal garis tepi, cahaya, dan transparansi panel.
 */
enum class DesignStyleType {
    /** Sudut bulat, panel solid (tampilan asli Nev Launcher). */
    NEV,

    /** Futuristik (nama internal Cryogenic): kaca gelap bulat, bingkai emas, rail kiri berisi pil. */
    CRYOGENIC,

    /** Gaya Cyber: sudut terpotong diagonal terbalik, bingkai neon tipis, dock navigasi di bawah. */
    CYBER,

    /** Gaya Liquid: kaca bening, sudut sangat bulat, latar cairan bergerak, efek gelombang saat ditekan. */
    LIQUID,

    /** Gaya Hero: layar penuh dengan judul versi besar dan tombol Main besar; bentuk dan warna seperti Nev. */
    HERO
}

/** Bentuk sudut seluruh launcher. */
enum class LauncherShape(val textRes: Int) {
    Round(R.string.settings_display_shape_round),
    Semi(R.string.settings_display_shape_semi),
    Square(R.string.settings_display_shape_square)
}

/** Sisi layar tempat menu navigasi utama diletakkan. */
enum class NavRailSide {
    START,
    END
}

/** Token gaya yang dibaca komponen bersama lewat [LocalNevStyle]. */
@Immutable
data class NevStyle(
    /** Pengali radius sudut luar kartu pengaturan. */
    val cardOuterScale: Float,
    /** Pengali radius sudut dalam kartu pengaturan (antar kartu dalam satu grup). */
    val cardInnerScale: Float,
    val cardBorderWidth: Dp,
    val glowRadiusScale: Float,
    val glowIntensityScale: Float,
    /** Pengali opasitas latar kartu (1 = solid). */
    val cardAlpha: Float,
    /** true: tab, tombol, dan panel memakai sudut terpotong, bukan bulat. */
    val cutCorners: Boolean,
    /** true: menu navigasi utama berupa kapsul kaca melayang di tengah, bukan kolom penuh. */
    val floatingRail: Boolean,
    /** true: gaya Cyber (bentuk, label, dan tata letak sendiri). */
    val cyber: Boolean = false,
    /** true: gaya Futuristik (nama kode Cryogenic): panel kaca bulat berbingkai emas, rail kiri berisi pil. */
    val futuristic: Boolean = false,
    /** true: gaya Liquid (kaca bening + animasi cairan). */
    val liquid: Boolean = false,
    /** true: menu navigasi utama berupa dock horizontal di bawah layar (tata letak Cyber). */
    val bottomDock: Boolean = false
)

val NevClassicStyle = NevStyle(
    cardOuterScale = 1f,
    cardInnerScale = 1f,
    cardBorderWidth = 1.5.dp,
    glowRadiusScale = 1f,
    glowIntensityScale = 1f,
    cardAlpha = 1f,
    cutCorners = false,
    floatingRail = false
)

val NevCryogenicStyle = NevStyle(
    cardOuterScale = 1.15f,
    cardInnerScale = 0.8f,
    cardBorderWidth = 1.dp,
    glowRadiusScale = 1.1f,
    glowIntensityScale = 0.9f,
    cardAlpha = 0.62f,
    cutCorners = false,
    floatingRail = false,
    futuristic = true
)

val NevCyberStyle = NevStyle(
    cardOuterScale = 0.35f,
    cardInnerScale = 0.2f,
    cardBorderWidth = 1.dp,
    glowRadiusScale = 1.8f,
    glowIntensityScale = 1.4f,
    cardAlpha = 0.88f,
    cutCorners = true,
    floatingRail = false,
    cyber = true,
    bottomDock = true
)

val NevLiquidStyle = NevStyle(
    cardOuterScale = 1.3f,
    cardInnerScale = 0.8f,
    cardBorderWidth = 1.dp,
    glowRadiusScale = 1.2f,
    glowIntensityScale = 0.8f,
    cardAlpha = 0.5f,
    cutCorners = false,
    floatingRail = true,
    liquid = true
)

fun nevStyleFor(type: DesignStyleType): NevStyle = when (type) {
    DesignStyleType.LIQUID -> NevClassicStyle
    DesignStyleType.NEV -> NevClassicStyle
    DesignStyleType.HERO -> NevClassicStyle
    DesignStyleType.CRYOGENIC -> NevCryogenicStyle
    DesignStyleType.CYBER -> NevCyberStyle
}

val LocalNevStyle = compositionLocalOf { NevClassicStyle }

/** Bentuk "pil": kapsul penuh pada gaya klasik, potongan diagonal pada gaya Cryogenic. */
@Composable
fun nevPillShape(): Shape {
    val style = LocalNevStyle.current
    return if (style.cyber) {
        //Cyber: potongan pada sisi diagonal yang berlawanan dengan Cryogenic
        CutCornerShape(topStart = 0.dp, topEnd = 12.dp, bottomEnd = 0.dp, bottomStart = 12.dp)
    } else if (style.cutCorners) {
        CutCornerShape(topStart = 16.dp, topEnd = 0.dp, bottomEnd = 16.dp, bottomStart = 0.dp)
    } else if (isBoxy()) {
        RoundedCornerShape(0.dp)
    } else {
        RoundedCornerShape(50)
    }
}

/** Bentuk panel/tombol/tab dengan radius dasar [radius], menyesuaikan gaya aktif. */
@Composable
fun nevShape(radius: Dp): Shape {
    val style = LocalNevStyle.current
    return if (style.cyber) {
        val cut = radius * 0.5f
        CutCornerShape(topStart = 0.dp, topEnd = cut, bottomEnd = 0.dp, bottomStart = cut)
    } else if (style.cutCorners) {
        val cut = radius * 0.6f
        CutCornerShape(topStart = cut, topEnd = 0.dp, bottomEnd = cut, bottomStart = 0.dp)
    } else {
        RoundedCornerShape(boxyRadius(radius))
    }
}

/**
 * Latar Cyber: garis grid tipis, scanline CRT, dan cahaya neon di dua sudut layar.
 * Digambar di belakang seluruh isi layar.
 */
fun Modifier.cyberBackdrop(grid: Boolean = true): Modifier = composed {
    val c = MaterialTheme.colorScheme.primary
    val c2 = MaterialTheme.colorScheme.tertiary
    drawBehind {
        if (grid) {
            val gridColor = c.copy(alpha = 0.07f)
            val step = 36.dp.toPx()
            var x = 0f
            while (x < size.width) {
                drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), 1f)
                x += step
            }
            var y = 0f
            while (y < size.height) {
                drawLine(gridColor, Offset(0f, y), Offset(size.width, y), 1f)
                y += step
            }
            val scan = Color.Black.copy(alpha = 0.10f)
            val scanStep = 6.dp.toPx()
            var sy = 0f
            while (sy < size.height) {
                drawLine(scan, Offset(0f, sy), Offset(size.width, sy), 1f)
                sy += scanStep
            }
        }
        drawRect(
            Brush.radialGradient(
                listOf(c.copy(alpha = 0.18f), Color.Transparent),
                center = Offset(size.width, 0f),
                radius = size.maxDimension * 0.6f
            )
        )
        drawRect(
            Brush.radialGradient(
                listOf(c2.copy(alpha = 0.14f), Color.Transparent),
                center = Offset(0f, size.height),
                radius = size.maxDimension * 0.5f
            )
        )
    }
}

/** Bingkai HUD Cyber: penanda sudut neon di keempat sudut (cyan dan ungu bergantian). */
fun Modifier.cyberFrame(): Modifier = composed {
    val a = MaterialTheme.colorScheme.primary
    val b = MaterialTheme.colorScheme.tertiary
    drawWithContent {
        drawContent()
        val len = 14.dp.toPx()
        val sw = 2.dp.toPx()
        val w = size.width
        val h = size.height
        drawLine(a, Offset(0f, 0f), Offset(len, 0f), sw)
        drawLine(a, Offset(0f, 0f), Offset(0f, len), sw)
        drawLine(b, Offset(w, 0f), Offset(w - len, 0f), sw)
        drawLine(b, Offset(w, 0f), Offset(w, len), sw)
        drawLine(b, Offset(0f, h), Offset(len, h), sw)
        drawLine(b, Offset(0f, h), Offset(0f, h - len), sw)
        drawLine(a, Offset(w, h), Offset(w - len, h), sw)
        drawLine(a, Offset(w, h), Offset(w, h - len), sw)
    }
}

/** Bingkai HUD satu layar penuh Cyber: garis tipis atas/bawah + penanda sudut neon (mentok tepi layar). */
fun Modifier.cyberScreenFrame(): Modifier = composed {
    val primary = MaterialTheme.colorScheme.primary
    drawBehind {
        val inset = 8.dp.toPx()
        val len = 22.dp.toPx()
        val w = 2.dp.toPx()
        val line = primary.copy(alpha = 0.45f)
        drawLine(line, Offset(inset, inset), Offset(size.width - inset, inset), 1.dp.toPx())
        drawLine(line, Offset(inset, size.height - inset), Offset(size.width - inset, size.height - inset), 1.dp.toPx())
        fun corner(x: Float, y: Float, dx: Float, dy: Float) {
            drawLine(primary, Offset(x, y), Offset(x + dx * len, y), w)
            drawLine(primary, Offset(x, y), Offset(x, y + dy * len), w)
        }
        corner(inset, inset, 1f, 1f)
        corner(size.width - inset, inset, -1f, 1f)
        corner(inset, size.height - inset, 1f, -1f)
        corner(size.width - inset, size.height - inset, -1f, -1f)
    }
}
