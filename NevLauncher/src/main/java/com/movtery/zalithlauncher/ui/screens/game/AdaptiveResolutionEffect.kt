package com.movtery.zalithlauncher.ui.screens.game

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.setting.enums.ResolutionRule
import com.movtery.zalithlauncher.viewmodel.EventViewModel
import kotlinx.coroutines.delay
import org.lwjgl.glfw.CallbackBridge

/**
 * Resolusi adaptif: bila FPS terus di bawah target, resolusi render diturunkan bertahap
 * (10% per langkah, tidak di bawah batas minimum); bila FPS stabil jauh di atas target,
 * dinaikkan kembali sampai resolusi pilihan pemain.
 *
 * Perubahan hanya di memori (tidak disimpan), jadi resolusi pilihan pemain tidak berubah.
 * Langkah dibuat jarang (butuh lag berkelanjutan + jeda antar-langkah) karena mengubah
 * resolusi membuat framebuffer dibuat ulang.
 */
@Composable
fun AdaptiveResolutionEffect(eventViewModel: EventViewModel) {
    val enabled = AllSettings.adaptiveResolution.state
    LaunchedEffect(enabled) {
        if (!enabled) return@LaunchedEffect
        var low = 0
        var high = 0
        var cooldown = 15 //beri waktu game selesai memuat
        try {
            while (true) {
                delay(1000L)
                if (AllSettings.resolutionRule.getValue() != ResolutionRule.PERCENTAGE) continue
                val fps = CallbackBridge.getCurrentFps()
                if (fps <= 0) continue
                if (cooldown > 0) {
                    cooldown--
                    continue
                }
                val target = AllSettings.adaptiveTargetFps.getValue()
                val base = if (AllSettings.optRenderScale.getValue()) AllSettings.optRenderScalePercent.getValue()
                    else AllSettings.resolutionRatio.getValue()
                val min = AllSettings.adaptiveMinRatio.getValue().coerceAtMost(base)
                val current = AllSettings.resolutionRatio.state
                when {
                    fps < target -> { low++; high = 0 }
                    fps >= target * 1.35f -> { high++; low = 0 }
                    else -> { low = 0; high = 0 }
                }
                if (low >= 5 && current > min) {
                    AllSettings.resolutionRatio.updateState((current - 10).coerceAtLeast(min))
                    eventViewModel.sendEvent(EventViewModel.Event.Game.RefreshSize)
                    low = 0
                    cooldown = 8
                } else if (high >= 20 && current < base && AllSettings.adaptiveAutoRestore.getValue()) {
                    AllSettings.resolutionRatio.updateState((current + 10).coerceAtMost(base))
                    eventViewModel.sendEvent(EventViewModel.Event.Game.RefreshSize)
                    high = 0
                    cooldown = 8
                }
            }
        } finally {
            //dimatikan atau keluar dari game: kembali ke resolusi pilihan pemain
            val base = AllSettings.resolutionRatio.getValue()
            if (AllSettings.resolutionRatio.state != base) {
                AllSettings.resolutionRatio.updateState(base)
                eventViewModel.sendEvent(EventViewModel.Event.Game.RefreshSize)
            }
        }
    }
}

/**
 * Render Scale: bila dinyalakan, dunia digambar pada resolusi [AllSettings.optRenderScalePercent] persen.
 * Memakai pengaturan resolusi launcher (hanya di memori), jadi HUD ikut mengecil.
 */
@Composable
fun RenderScaleEffect(eventViewModel: EventViewModel) {
    val enabled = AllSettings.optRenderScale.state
    val percent = AllSettings.optRenderScalePercent.state
    LaunchedEffect(enabled, percent) {
        if (!enabled) return@LaunchedEffect
        if (AllSettings.resolutionRule.getValue() != ResolutionRule.PERCENTAGE) return@LaunchedEffect
        try {
            delay(300L)
            AllSettings.resolutionRatio.updateState(percent)
            eventViewModel.sendEvent(EventViewModel.Event.Game.RefreshSize)
            kotlinx.coroutines.awaitCancellation()
        } finally {
            val base = AllSettings.resolutionRatio.getValue()
            if (AllSettings.resolutionRatio.state != base && !AllSettings.optRenderScale.getValue()) {
                AllSettings.resolutionRatio.updateState(base)
                eventViewModel.sendEvent(EventViewModel.Event.Game.RefreshSize)
            }
        }
    }
}
