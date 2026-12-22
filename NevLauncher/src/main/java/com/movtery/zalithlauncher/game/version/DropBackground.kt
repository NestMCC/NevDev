package com.movtery.zalithlauncher.game.version

import android.content.Context

/**
 * Memetakan versi Minecraft ke "game drop" dan memilih gambar latar drop itu dari assets/dropbg.
 * Nama berkas gambar = kunci drop (lihat README.txt di folder itu).
 */
object DropBackground {
    private const val DIR = "dropbg"
    private val EXT = listOf("jpg", "jpeg", "png", "webp")

    /** kunci -> versi pertama drop itu (skor = major*10000 + minor*100 + patch). */
    private val DROPS = mapOf(
        "classic" to 0, //gambar umum untuk versi di bawah 1.13
        "update_aquatic" to 11300,
        "village_pillage" to 11400,
        "buzzy_bees" to 11500,
        "nether_update" to 11600,
        "caves_cliffs_1" to 11700,
        "caves_cliffs_2" to 11800,
        "wild_update" to 11900,
        "trails_tales" to 12000,
        "armored_paws" to 12005,
        "tricky_trials" to 12100,
        "bundles_of_bravery" to 12102,
        "garden_awakens" to 12104,
        "spring_to_life" to 12105,
        "chase_the_skies" to 12106,
        "copper_age" to 12109,
        "mounts_of_mayhem" to 12111,
    )

    private val VERSION = Regex("""^(\d+)\.(\d+)(?:\.(\d+))?""")

    private fun score(version: String?): Int? {
        val m = version?.let { VERSION.find(it) } ?: return null
        val major = m.groupValues[1].toIntOrNull() ?: return null
        val minor = m.groupValues[2].toIntOrNull() ?: return null
        val patch = m.groupValues[3].toIntOrNull() ?: 0
        return major * 10000 + minor * 100 + patch
    }

    private fun keyScore(key: String): Int? {
        DROPS[key]?.let { return it }
        val m = Regex("""^v(\d+)_(\d+)$""").find(key) ?: return null
        return m.groupValues[1].toInt() * 10000 + m.groupValues[2].toInt() * 100
    }

    /**
     * Jalur asset gambar untuk versi ini, atau null bila belum ada gambar sama sekali.
     * Pilih drop versi itu; bila gambarnya belum ada, ambil yang terdekat (lebih lama dulu).
     * Versi tak dikenal (snapshot dsb.) memakai drop terbaru yang punya gambar.
     */
    fun assetFor(context: Context, minecraftVersion: String?): String? {
        //belum ada versi yang dipilih (belum membuat versi): tanpa gambar, latar hitam
        if (minecraftVersion.isNullOrBlank()) return null
        val files = runCatching { context.assets.list(DIR) }.getOrNull().orEmpty()
        val available = files.mapNotNull { f ->
            val ext = f.substringAfterLast('.', "").lowercase()
            val key = f.substringBeforeLast('.')
            if (ext in EXT) keyScore(key)?.let { Triple(key, it, f) } else null
        }
        if (available.isEmpty()) return null
        val s = score(minecraftVersion)
        val pick = if (s == null) {
            available.maxBy { it.second }
        } else {
            available.filter { it.second <= s }.maxByOrNull { it.second }
                ?: available.minBy { it.second }
        }
        return "$DIR/${pick.third}"
    }
}
