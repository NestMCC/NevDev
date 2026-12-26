/*
 * Nev Launcher — pasang game tanpa pindah halaman (pilihan mod loader di panel versi).
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.movtery.zalithlauncher.ui.screens.content.download.game

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import com.movtery.zalithlauncher.game.versioninfo.MinecraftVersion

/** Susunan milik pemanggil: [header] = nama versi + tombol Pasang, [list] = pilihan mod loader. */
typealias AddonSlots = @Composable (
    header: @Composable (Modifier) -> Unit,
    list: @Composable (Modifier) -> Unit
) -> Unit

/** Menyiapkan isi halaman Pasang untuk satu versi, disusun lewat [AddonSlots]. */
typealias InlineInstall = @Composable (MinecraftVersion, AddonSlots) -> Unit

/** null = tidak tersedia (mis. Ubah Versi), buka halaman Pasang seperti biasa. */
val LocalInlineInstall = compositionLocalOf<InlineInstall?> { null }
