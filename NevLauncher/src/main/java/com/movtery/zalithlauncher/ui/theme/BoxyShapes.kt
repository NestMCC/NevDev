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

import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.setting.AllSettings
import androidx.compose.foundation.shape.RoundedCornerShape as BaseRoundedCornerShape

/*
 * Gaya Hero: KOTAK MURNI tanpa lengkungan sedikit pun (radius 0) di semua aspek; Nev, Futuristik, Liquid tetap bulat.
 * File-file UI meng-import RoundedCornerShape dari sini, jadi semua sudut membulat berubah
 * serentak (Unduh, Modpack/Mod/Snapshot, Kelola Versi, Pengaturan, dialog, dst.).
 * Membaca state Compose, sehingga ikut berubah saat saklar diubah.
 */

/** true bila tema desain aktif adalah Nev (klasik): bukan Cryogenic/Futuristik, Cyber, Liquid, maupun Hero. */
@Composable
fun isNevDesign(): Boolean = AllSettings.launcherDesignStyle.state == DesignStyleType.NEV

/** Radius kartu daftar: persegi panjang (kecil) pada tema Nev, [default] pada tema lain. */
@Composable
fun nevRectRadius(default: androidx.compose.ui.unit.Dp, rect: androidx.compose.ui.unit.Dp = 8.dp): androidx.compose.ui.unit.Dp =
    default

/** Apakah bentuk kotak berlengkung tipis sedang aktif. */
fun isBoxy(): Boolean = AllSettings.launcherDesignStyle.state == DesignStyleType.HERO

/** Radius mengikuti bentuk yang dipilih: bundar = ukuran asli, agak bundar = sebagian, full kotak = 0. */
fun boxyRadius(size: Dp): Dp {
    if (!isBoxy() || size <= 0.dp) return size
    return when (AllSettings.launcherShape.state) {
        LauncherShape.Round -> size
        LauncherShape.Semi -> (size * 0.45f).coerceAtMost(10.dp)
        LauncherShape.Square -> 0.dp
    }
}

private fun percentOf(percent: Int): Int = if (!isBoxy()) percent else when (AllSettings.launcherShape.state) {
    LauncherShape.Round -> percent
    LauncherShape.Semi -> (percent * 0.35f).toInt()
    LauncherShape.Square -> 0
}

fun RoundedCornerShape(size: Dp): BaseRoundedCornerShape = BaseRoundedCornerShape(boxyRadius(size))

fun RoundedCornerShape(percent: Int): BaseRoundedCornerShape = BaseRoundedCornerShape(percentOf(percent))

fun RoundedCornerShape(
    topStart: Dp,
    topEnd: Dp,
    bottomEnd: Dp,
    bottomStart: Dp
): BaseRoundedCornerShape = BaseRoundedCornerShape(
    topStart = boxyRadius(topStart),
    topEnd = boxyRadius(topEnd),
    bottomEnd = boxyRadius(bottomEnd),
    bottomStart = boxyRadius(bottomStart)
)

/** Bentuk Material (Surface, tombol, dialog) mengikuti bentuk yang dipilih. */
@androidx.compose.runtime.Composable
fun boxyShapes(): Shapes = if (isNevDesign()) Shapes(
    //Default: semua panel bulat besar
    extraSmall = BaseRoundedCornerShape(8.dp),
    small = BaseRoundedCornerShape(12.dp),
    medium = BaseRoundedCornerShape(18.dp),
    large = BaseRoundedCornerShape(22.dp),
    extraLarge = BaseRoundedCornerShape(26.dp)
) else if (!isBoxy()) Shapes() else when (AllSettings.launcherShape.state) {
    LauncherShape.Round -> Shapes()
    LauncherShape.Semi -> Shapes(
        extraSmall = BaseRoundedCornerShape(3.dp),
        small = BaseRoundedCornerShape(5.dp),
        medium = BaseRoundedCornerShape(7.dp),
        large = BaseRoundedCornerShape(9.dp),
        extraLarge = BaseRoundedCornerShape(10.dp)
    )
    LauncherShape.Square -> Shapes(
        extraSmall = BaseRoundedCornerShape(0.dp),
        small = BaseRoundedCornerShape(0.dp),
        medium = BaseRoundedCornerShape(0.dp),
        large = BaseRoundedCornerShape(0.dp),
        extraLarge = BaseRoundedCornerShape(0.dp)
    )
}

/** Pengganti CircleShape: bulat penuh, agak bundar, atau kotak sesuai bentuk yang dipilih. */
val CircleShape: BaseRoundedCornerShape
    get() = if (!isBoxy()) androidx.compose.foundation.shape.CircleShape else when (AllSettings.launcherShape.state) {
        LauncherShape.Round -> androidx.compose.foundation.shape.CircleShape
        LauncherShape.Semi -> BaseRoundedCornerShape(28)
        LauncherShape.Square -> BaseRoundedCornerShape(0.dp)
    }

/** Garis tepi untuk permukaan (Surface) di gaya kotak; null di gaya lain. */
@androidx.compose.runtime.Composable
fun boxyBorder(): androidx.compose.foundation.BorderStroke? = if (isBoxy()) NevCardBorder else null

/** Tata letak "modern" (kartu besar, panel menyambung): dipakai gaya Cyber dan Default. */
@androidx.compose.runtime.Composable
fun isModern(): Boolean = LocalNevStyle.current.cyber || isNevDesign()
