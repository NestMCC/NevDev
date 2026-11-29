package com.movtery.zalithlauncher.game.storage

import com.movtery.zalithlauncher.path.PathManager
import com.movtery.zalithlauncher.utils.logging.Logger
import java.io.File

private const val TAG = "StorageCleaner"

/**
 * Pembersih penyimpanan: menghapus sisa berkas sementara (unduhan, ekspor, pembaruan mod yang
 * terputus) agar launcher tidak memakai ruang lebih dari yang perlu. Berjalan di latar belakang.
 */
object StorageCleaner {
    private val DAY_MS = 24L * 60 * 60 * 1000

    fun cleanTemp() {
        runCatching {
            val tempDirs = listOf(
                PathManager.DIR_CACHE_GAME_DOWNLOADER,
                PathManager.DIR_CACHE_MODPACK_DOWNLOADER,
                PathManager.DIR_CACHE_MODPACK_EXPORTER,
                PathManager.DIR_CACHE_SAVE_EXPORTER,
                PathManager.DIR_CACHE_MOD_UPDATER
            )
            var freed = 0L
            tempDirs.forEach { dir -> freed += dir.sizeOf().also { dir.deleteRecursively() } }

            //cache gambar: dibatasi 64 MB, berkas paling lama dihapus lebih dulu
            freed += trimDir(PathManager.DIR_IMAGE_CACHE, 64L * 1024 * 1024)

            if (freed > 0) Logger.info(TAG, "Freed ${freed / 1024} KB of temporary files")
        }.onFailure { Logger.warning(TAG, "Failed to clean temporary files", it) }
    }

    private fun File.sizeOf(): Long =
        if (!exists()) 0L else walkTopDown().filter { it.isFile }.sumOf { it.length() }

    private fun trimDir(dir: File, maxBytes: Long): Long {
        if (!dir.isDirectory) return 0L
        val files = dir.walkTopDown().filter { it.isFile }.sortedBy { it.lastModified() }.toList()
        var total = files.sumOf { it.length() }
        var freed = 0L
        for (f in files) {
            if (total <= maxBytes) break
            val len = f.length()
            if (f.delete()) { total -= len; freed += len }
        }
        return freed
    }
}
