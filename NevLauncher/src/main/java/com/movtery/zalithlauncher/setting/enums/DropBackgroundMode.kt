package com.movtery.zalithlauncher.setting.enums

import com.movtery.zalithlauncher.R

/**
 * Cara gambar latar game drop disesuaikan dengan ukuran layar.
 */
enum class DropBackgroundMode(val textRes: Int) {
    /** Diregang sedikit (maks. 12%) dan sisanya dipotong sedikit, logo di atas tetap aman */
    Smart(R.string.settings_launcher_drop_mode_smart),

    /** Memenuhi layar persis, tidak ada yang terpotong (gambar bisa melar) */
    Stretch(R.string.settings_launcher_drop_mode_stretch),

    /** Memenuhi layar dengan rasio asli (tepi gambar terpotong) */
    Crop(R.string.settings_launcher_drop_mode_crop)
}
