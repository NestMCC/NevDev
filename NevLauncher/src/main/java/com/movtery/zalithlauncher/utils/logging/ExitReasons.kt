package com.movtery.zalithlauncher.utils.logging

import android.app.ActivityManager
import android.app.Application
import android.content.Context
import android.os.Build
import com.movtery.zalithlauncher.path.PathManager
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val TAG = "ExitReasons"

/**
 * Catat alasan Android mematikan proses sebelumnya (ANR, memori habis, sinyal, dll.),
 * yang tidak tertangkap oleh penangkap crash launcher. Hanya dari proses utama, Android 11+.
 */
fun logProcessExitReasons(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return
    if (Application.getProcessName() != context.packageName) return
    val app = context.applicationContext
    Thread {
        runCatching {
            val manager = app.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val format = SimpleDateFormat("yyyy-MM-dd'T'HH-mm-ss", Locale.US)
            manager.getHistoricalProcessExitReasons(app.packageName, 0, 8).forEach { info ->
                val time = format.format(Date(info.timestamp))
                Logger.info(
                    TAG,
                    "$time process=${info.processName} reason=${info.reason} status=${info.status} " +
                            "importance=${info.importance} pss=${info.pss}KB rss=${info.rss}KB desc=${info.description}"
                )
                //jejak ANR / crash native, bila Android masih menyimpannya
                info.traceInputStream?.use { input ->
                    val file = File(PathManager.DIR_LAUNCHER_LOGS, "exit_${time}_${info.pid}.trace")
                    if (!file.exists()) file.outputStream().use { input.copyTo(it) }
                }
            }
        }.onFailure { Logger.warning(TAG, "Unable to read process exit reasons", it) }
    }.start()
}
