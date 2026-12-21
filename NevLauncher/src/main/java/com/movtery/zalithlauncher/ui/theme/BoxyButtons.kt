package com.movtery.zalithlauncher.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonElevation
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/**
 * Pengganti tombol Material3 (dipakai lewat import): bentuk bawaan tombol adalah pil penuh
 * dan tidak mengikuti tema. Di gaya kotak, bentuknya diganti kotak berlengkung tipis.
 */
@Composable
private fun resolveButtonShape(shape: Shape?): Shape =
    shape ?: if (isBoxy()) RoundedCornerShape(12.dp) else ButtonDefaults.shape

/** Liquid Glass: tombol berisi kaca bening (bukan warna solid) dengan teks terang */
@Composable
private fun glassButtonColors(colors: ButtonColors): ButtonColors =
    if (LocalNevStyle.current.liquid) colors.copy(
        containerColor = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.14f),
        contentColor = androidx.compose.ui.graphics.Color.White
    ) else colors

/**
 * Gaya Hero (kotak murni): tepi timbul ala Minecraft di tombol isi/tonal/garis:
 * sisi atas-kiri terang, bawah-kanan gelap. Hanya saat bentuk Full kotak (agar tidak keluar dari sudut bulat).
 */
@Composable
private fun Modifier.heroBevel(): Modifier {
    val on = isBoxy() && !LocalNevStyle.current.liquid &&
        com.movtery.zalithlauncher.setting.AllSettings.launcherShape.state == LauncherShape.Square
    if (!on) return this
    return drawWithContent {
        drawContent()
        val t = 2.dp.toPx()
        val light = Color.White.copy(alpha = 0.16f)
        val dark = Color.Black.copy(alpha = 0.38f)
        drawRect(light, Offset.Zero, Size(size.width, t))
        drawRect(light, Offset.Zero, Size(t, size.height))
        drawRect(dark, Offset(0f, size.height - t), Size(size.width, t))
        drawRect(dark, Offset(size.width - t, 0f), Size(t, size.height))
    }
}

@Composable
fun Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape? = null,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    elevation: ButtonElevation? = ButtonDefaults.buttonElevation(),
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit
) {
    val src = rememberButtonSource(interactionSource)
    androidx.compose.material3.Button(
    onClick = onClick,
    modifier = modifier.heroBevel().liquidButton(src, shape),
    enabled = enabled,
    shape = resolveButtonShape(shape),
    colors = glassButtonColors(colors),
    elevation = elevation,
    border = border,
    contentPadding = contentPadding,
    interactionSource = src,
    content = content
    )
}

@Composable
fun FilledTonalButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape? = null,
    colors: ButtonColors = ButtonDefaults.filledTonalButtonColors(),
    elevation: ButtonElevation? = ButtonDefaults.filledTonalButtonElevation(),
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit
) {
    val src = rememberButtonSource(interactionSource)
    androidx.compose.material3.FilledTonalButton(
    onClick = onClick,
    modifier = modifier.heroBevel().liquidButton(src, shape),
    enabled = enabled,
    shape = resolveButtonShape(shape),
    colors = glassButtonColors(colors),
    elevation = elevation,
    border = border,
    contentPadding = contentPadding,
    interactionSource = src,
    content = content
    )
}

@Composable
fun OutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape? = null,
    colors: ButtonColors = ButtonDefaults.outlinedButtonColors(),
    elevation: ButtonElevation? = null,
    border: BorderStroke? = ButtonDefaults.outlinedButtonBorder(enabled),
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit
) {
    val src = rememberButtonSource(interactionSource)
    androidx.compose.material3.OutlinedButton(
    onClick = onClick,
    modifier = modifier.heroBevel().liquidButton(src, shape),
    enabled = enabled,
    shape = resolveButtonShape(shape),
    colors = colors,
    elevation = elevation,
    border = border,
    contentPadding = contentPadding,
    interactionSource = src,
    content = content
    )
}

@Composable
fun TextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape? = null,
    colors: ButtonColors = ButtonDefaults.textButtonColors(),
    elevation: ButtonElevation? = null,
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.TextButtonContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit
) {
    val src = rememberButtonSource(interactionSource)
    androidx.compose.material3.TextButton(
    onClick = onClick,
    modifier = modifier.heroBevel().liquidButton(src, shape),
    enabled = enabled,
    shape = resolveButtonShape(shape),
    colors = colors,
    elevation = elevation,
    border = border,
    contentPadding = contentPadding,
    interactionSource = src,
    content = content
    )
}

@Composable
private fun rememberButtonSource(source: MutableInteractionSource?): MutableInteractionSource =
    source ?: androidx.compose.runtime.remember { MutableInteractionSource() }

/** Pada gaya Liquid, tombol mendapat efek gelombang cairan saat ditekan. */
@Composable
private fun Modifier.liquidButton(source: MutableInteractionSource, shape: Shape?): Modifier {
    if (!LocalNevStyle.current.liquid) return this
    return this.liquidPress(source, resolveButtonShape(shape), androidx.compose.material3.MaterialTheme.colorScheme.primary)
}
