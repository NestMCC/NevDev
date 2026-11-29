package com.movtery.zalithlauncher.game.launch

import com.movtery.zalithlauncher.setting.AllSettings
import java.io.File

/**
 * Penopang performa: menjaga game tetap ringan di HP yang terbatas.
 *
 * - Heap JVM dibatasi sebagian RAM perangkat agar Android tidak mematikan game (LMK) dan sistem tidak tersendat.
 * - Memori heap yang tidak terpakai dikembalikan ke sistem.
 * - FPS dibatasi (hanya menurunkan, tidak pernah menaikkan) agar CPU/GPU tidak bekerja berlebihan dan HP tidak panas lalu throttle.
 *
 * Seluruh argumen JVM yang dipakai adalah opsi produk (bukan diagnostik/eksperimental).
 */
object PerformanceGuard {
    /** Bagian maksimum RAM perangkat yang boleh jadi heap Java. */
    private const val MAX_HEAP_FRACTION = 0.55

    /** Heap awal; heap tumbuh sendiri sampai batas Xmx. */
    private const val INITIAL_HEAP_MB = 1024

    private const val MIN_HEAP_MB = 512

    val enabled: Boolean get() = AllSettings.performanceGuard.getValue()

    /** Total RAM perangkat dalam MB, atau null bila tidak terbaca. */
    private fun totalRamMb(): Int? = runCatching {
        File("/proc/meminfo").useLines { lines ->
            lines.firstOrNull { it.startsWith("MemTotal:") }
                ?.filter { it.isDigit() }
                ?.toLongOrNull()
                ?.let { (it / 1024L).toInt() }
        }
    }.getOrNull()

    /** Batasi alokasi heap yang diminta agar tetap aman bagi perangkat. */
    fun cappedHeapMb(requestedMb: Int): Int {
        if (!enabled) return requestedMb
        val total = totalRamMb() ?: return requestedMb
        val cap = (total * MAX_HEAP_FRACTION).toInt().coerceAtLeast(MIN_HEAP_MB)
        return requestedMb.coerceAtMost(cap)
    }

    /** Heap awal: tidak perlu sebesar Xmx sejak awal. */
    fun initialHeapMb(maxMb: Int): Int =
        if (enabled) maxMb.coerceAtMost(INITIAL_HEAP_MB) else maxMb

    fun MutableList<String>.addPerformanceGuardJvmArgs() {
        if (!enabled) return
        if (none { it == "-XX:+IgnoreUnrecognizedVMOptions" }) add("-XX:+IgnoreUnrecognizedVMOptions")
        if (none { it.startsWith("-XX:MinHeapFreeRatio") }) add("-XX:MinHeapFreeRatio=15")
        if (none { it.startsWith("-XX:MaxHeapFreeRatio") }) add("-XX:MaxHeapFreeRatio=35")
    }

    /** Terapkan opsi game yang meringankan beban. Hanya menurunkan nilai pilihan pemain. */
    fun MCOptions.applyPerformanceGuard() {
        if (!enabled) return
        val cap = AllSettings.performanceFpsCap.getValue()
        val maxFps = get("maxFps")?.toIntOrNull()
        if (maxFps == null || maxFps > cap) set("maxFps", cap.toString())
        // Bayangan entity mahal di GPU mobile dan hampir tak terlihat
        set("entityShadows", "false")
    }
}
