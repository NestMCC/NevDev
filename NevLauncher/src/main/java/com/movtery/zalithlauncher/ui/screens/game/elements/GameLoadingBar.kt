package com.movtery.zalithlauncher.ui.screens.game.elements

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.ui.theme.CircleShape
import com.movtery.zalithlauncher.ui.theme.LocalNevStyle
import com.movtery.zalithlauncher.ui.theme.isBoxy

/**
 * Bar progres loading game yang mengikuti gaya desain:
 * Futuristik = kapsul bergradasi warna aksen launcher dengan bola bercahaya,
 * Cyber = bar bersegmen berbingkai sudut terpotong,
 * Hero = bar kotak berbingkai tipis dengan isi gradasi warna aksen launcher,
 * lainnya = bar linear bawaan.
 */
@Composable
fun GameLoadingBar(accent: Color, modifier: Modifier = Modifier) {
    val style = LocalNevStyle.current
    when {
        style.futuristic -> FuturisticLoadingBar(accent, modifier)
        style.cyber -> CyberLoadingBar(modifier)
        isBoxy() -> HeroLoadingBar(accent, modifier)
        else -> LinearProgressIndicator(
            modifier = modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
            color = accent,
            trackColor = Color.White.copy(alpha = 0.08f)
        )
    }
}

@Composable
private fun FuturisticLoadingBar(accent: Color, modifier: Modifier) {
    val t = rememberInfiniteTransition(label = "futBar")
    val p by t.animateFloat(
        initialValue = 0.08f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart),
        label = "futP"
    )
    Canvas(modifier = modifier.fillMaxWidth().height(30.dp)) {
        val h = size.height
        val pad = 3.dp.toPx()
        val barH = h - pad * 2
        val r = CornerRadius(barH / 2f)
        //trek hitam + bingkai tipis
        drawRoundRect(Color.Black.copy(alpha = 0.85f), Offset(pad, pad), Size(size.width - pad * 2, barH), r)
        drawRoundRect(
            accent.copy(alpha = 0.7f), Offset(pad, pad), Size(size.width - pad * 2, barH), r,
            style = Stroke(1.5.dp.toPx())
        )
        //isi gradasi teal
        val inner = 4.dp.toPx()
        val maxW = size.width - (pad + inner) * 2
        val fillW = (maxW * p).coerceAtLeast(barH)
        drawRoundRect(
            Brush.horizontalGradient(
                listOf(lerp(Color.Black, accent, 0.18f), lerp(Color.Black, accent, 0.62f), lerp(accent, Color.White, 0.15f)),
                startX = pad + inner, endX = pad + inner + fillW
            ),
            Offset(pad + inner, pad + inner), Size(fillW, barH - inner * 2), CornerRadius((barH - inner * 2) / 2f)
        )
        //bola berwarna aksen bercahaya di ujung isi
        val cx = pad + inner + fillW - (barH - inner * 2) / 2f
        val cy = h / 2f
        val kr = (barH - inner * 2) / 2f + 3.dp.toPx()
        drawCircle(accent.copy(alpha = 0.28f), kr * 1.9f, Offset(cx, cy))
        drawCircle(accent.copy(alpha = 0.55f), kr * 1.35f, Offset(cx, cy))
        drawCircle(lerp(accent, Color.White, 0.25f), kr, Offset(cx, cy))
    }
}

@Composable
private fun CyberLoadingBar(modifier: Modifier) {
    val segments = 30
    val t = rememberInfiniteTransition(label = "cybBar")
    val p by t.animateFloat(
        initialValue = 0f, targetValue = segments + 1f,
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Restart),
        label = "cybP"
    )
    //deretan balok miring
    Canvas(modifier = modifier.fillMaxWidth().height(28.dp)) {
        val step = size.width / segments
        val segW = step * 0.68f
        val skew = step * 0.22f
        val lit = p.toInt().coerceAtMost(segments)
        for (i in 0 until segments) {
            val x = i * step
            val block = Path().apply {
                moveTo(x + skew, 0f); lineTo(x + skew + segW, 0f)
                lineTo(x + segW, size.height); lineTo(x, size.height); close()
            }
            drawPath(block, if (i < lit) Color(0xFF22E5FF) else Color.White.copy(alpha = 0.14f))
        }
    }
}

@Composable
private fun HeroLoadingBar(accent: Color, modifier: Modifier) {
    val t = rememberInfiniteTransition(label = "heroBar")
    val p by t.animateFloat(
        initialValue = 0.05f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart),
        label = "heroP"
    )
    Canvas(modifier = modifier.fillMaxWidth().height(24.dp)) {
        val line = accent
        val sw = 1.5.dp.toPx()
        //trek gelap + bingkai tipis (kotak)
        drawRect(Color(0xFF05050F), Offset.Zero, size)
        drawRect(line, Offset(sw / 2, sw / 2), Size(size.width - sw, size.height - sw), style = Stroke(sw))
        //isi gradasi cyan
        val inset = 3.dp.toPx()
        val maxW = size.width - inset * 2
        val fillW = maxW * p
        drawRect(
            Brush.horizontalGradient(
                listOf(lerp(Color.Black, accent, 0.65f), lerp(accent, Color.White, 0.15f)),
                startX = inset, endX = inset + maxW
            ),
            Offset(inset, inset), Size(fillW, size.height - inset * 2)
        )
    }
}
