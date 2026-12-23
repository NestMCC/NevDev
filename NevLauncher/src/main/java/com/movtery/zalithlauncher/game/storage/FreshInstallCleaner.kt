package com.movtery.zalithlauncher.game.storage

import android.content.Context
import java.io.File

/**
 * Folder data di beranda (NevLauncher/.minecraft) tidak ikut terhapus saat aplikasi di-uninstall
 * atau datanya dihapus. Kalau terdeteksi pemasangan baru / data dihapus, folder versi (instance)
 * di folder itu ikut dihapus begitu folder tersebut bisa diakses.
 * Update biasa tidak terpengaruh: pengaturan lama (MMKV) masih ada.
 */
object FreshInstallCleaner {
    private const val MARKER = ".nev_install_marker"
    private const val PENDING = ".nev_fresh_pending"

    /** Panggil paling awal di Application.onCreate, sebelum MMKV diinisialisasi. */
    fun detect(context: Context) {
        runCatching {
            val marker = File(context.filesDir, MARKER)
            if (marker.exists()) return
            val hasOldSettings = File(context.filesDir, "mmkv").exists()
            if (!hasOldSettings) File(context.filesDir, PENDING).createNewFile()
            marker.createNewFile()
        }
    }

    /** Dipanggil saat folder data beranda ([publicDir]) mulai dipakai; menghapus folder versi bila pemasangan baru. */
    fun cleanIfPending(context: Context, publicDir: File) {
        runCatching {
            val pending = File(context.filesDir, PENDING)
            if (!pending.exists()) return
            File(publicDir, ".minecraft/versions").takeIf { it.exists() }?.deleteRecursively()
            pending.delete()
        }
    }
}
