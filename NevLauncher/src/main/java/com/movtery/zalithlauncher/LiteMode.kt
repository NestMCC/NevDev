package com.movtery.zalithlauncher

/** Nev Launcher Lite: aplikasi terpisah yang lebih kecil dan ringan (dibangun dengan -Dlite=true). */
object LiteMode {
    val enabled: Boolean get() = BuildConfig.LITE
}
