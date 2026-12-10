package com.movtery.zalithlauncher.game.playtime

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import java.io.RandomAccessFile

/**
 * Menghitung waktu bermain per dunia. Masuk dan keluar dunia dibaca dari log game
 * (jalan di proses game, sama seperti pemantau backup dunia).
 * Timer mulai dari 0 tiap masuk dunia/server, dan berhenti (nilai terakhir tetap tampil) saat keluar.
 */
object WorldTimeTracker {
    @Volatile private var startMs = 0L
    @Volatile private var endMs = 0L

    /** Detik di dunia saat ini; 0 bila belum pernah masuk dunia. */
    fun worldSeconds(): Long {
        val s = startMs
        if (s == 0L) return 0L
        val e = if (endMs != 0L) endMs else android.os.SystemClock.elapsedRealtime()
        return ((e - s) / 1000L).coerceAtLeast(0L)
    }

    private fun joined() {
        startMs = android.os.SystemClock.elapsedRealtime()
        endMs = 0L
    }

    private fun left() {
        if (startMs != 0L && endMs == 0L) endMs = android.os.SystemClock.elapsedRealtime()
    }

    private fun handleLine(line: String) {
        when {
            line.contains("Starting integrated minecraft server") ||
                (line.contains("INFO") && line.contains("Connecting to ")) -> joined()
            line.contains("Stopping singleplayer server") ||
                line.contains("Stopping server") ||
                line.contains("Client disconnected with reason") ||
                line.contains("Disconnected from server") -> left()
        }
    }

    fun startWatching(scope: CoroutineScope, logFile: File): Job = scope.launch(Dispatchers.IO) {
        var pos = if (logFile.exists()) logFile.length() else 0L
        while (currentCoroutineContext().isActive) {
            delay(1_000L)
            if (!logFile.exists()) continue
            val len = logFile.length()
            if (len < pos) pos = 0L //log dirotasi
            if (len == pos) continue
            val text = runCatching {
                RandomAccessFile(logFile, "r").use { raf ->
                    raf.seek(pos)
                    val buf = ByteArray((len - pos).coerceAtMost(512_000L).toInt())
                    raf.readFully(buf)
                    pos += buf.size
                    String(buf, Charsets.UTF_8)
                }
            }.getOrNull() ?: continue
            text.lineSequence().forEach { handleLine(it) }
        }
    }
}
