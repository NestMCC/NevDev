package com.movtery.zalithlauncher.ui.screens.game.elements

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.ui.theme.LocalNevStyle
import com.movtery.zalithlauncher.ui.theme.NevRed
import com.movtery.zalithlauncher.ui.theme.isBoxy
import com.movtery.zalithlauncher.ui.theme.isSolidTone
import kotlin.math.cos
import kotlin.math.sin

private val CyberCyan = Color(0xFF22E5FF)

/** Ukuran launcher -> pembesaran layar loading: 20=0.45, 65=0.88, 100=1.04, 150=1.17. */
private fun loadingSizeFactor(uiScale: Int): Float {
    val points = listOf(20 to 0.45f, 65 to 0.88f, 100 to 1.04f, 150 to 1.17f)
    val value = uiScale.coerceIn(points.first().first, points.last().first)
    val i = points.indexOfFirst { value <= it.first }.coerceAtLeast(1)
    val (x0, y0) = points[i - 1]
    val (x1, y1) = points[i]
    return y0 + (y1 - y0) * (value - x0) / (x1 - x0)
}

private class LoadingInfo(
    val name: String,
    val info: String?,
    val version: String?,
    val loader: String?,
    val onClose: () -> Unit
)

/**
 * Layar loading "Menunggu logo Mojang" satu layar penuh, susunannya berbeda per gaya desain.
 * Ukuran digambar di kanvas 1600x720 lalu diskalakan agar pas di layar apa pun.
 * Hanya tombol tutup yang menerima sentuhan.
 */
@Composable
fun GameLoadingScreen(
    versionName: String,
    versionInfo: String?,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    //format info: "1.20.6, Fabric - 0.20.1"
    val parts = versionInfo?.split(", ").orEmpty()
    val data = LoadingInfo(
        name = versionName,
        info = versionInfo,
        version = parts.firstOrNull(),
        loader = parts.drop(1).joinToString(", ") { it.replace(" - ", " ") }.ifEmpty { null },
        onClose = onClose
    )
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        //ikut "Ukuran launcher" di seluruh rentang 20..150 (1.17 = terbesar yang masih muat)
        val sizeFactor = loadingSizeFactor(AllSettings.launcherUiScale.state)
        val unit = minOf(constraints.maxWidth / 1600f, constraints.maxHeight / 720f) * sizeFactor
        CompositionLocalProvider(LocalDensity provides Density(unit, 1f)) {
            Box(modifier = Modifier.fillMaxSize()) {
                val style = LocalNevStyle.current
                when {
                    style.futuristic -> FuturisticLayout(data)
                    style.cyber -> CyberLayout(data)
                    isBoxy() -> HeroLayout(data)
                    else -> DefaultLayout(data)
                }
            }
        }
    }
}

@Composable
private fun panelColor(normal: Color): Color = if (isSolidTone()) NevRed.PanelDeep else normal

@Composable
private fun Label(
    text: String,
    size: Int,
    modifier: Modifier = Modifier,
    color: Color = Color.White,
    bold: Boolean = true
) {
    Text(
        text = text,
        modifier = modifier,
        color = color,
        fontSize = size.sp,
        lineHeight = (size * 1.25f).sp,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun Logo(size: Dp) {
    Image(
        modifier = Modifier.size(size),
        painter = painterResource(R.drawable.img_nev_logo),
        contentDescription = null
    )
}

@Composable
private fun CloseButton(
    onClose: () -> Unit,
    size: Dp,
    shape: Shape,
    background: Color,
    border: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(background)
            .border(2.dp, border, shape)
            .clickable(onClick = onClose),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            modifier = Modifier.size(size * 0.5f),
            painter = painterResource(R.drawable.ic_close),
            tint = Color.White,
            contentDescription = stringResource(R.string.generic_close)
        )
    }
}

/** Default: logo dalam cincin berputar di tengah, nama versi besar, panel status di bawah. */
@Composable
private fun BoxScope.DefaultLayout(data: LoadingInfo) {
    val accent = MaterialTheme.colorScheme.primary
    CloseButton(
        data.onClose, 60.dp, RoundedCornerShape(50), Color.White.copy(alpha = 0.12f),
        Color.White.copy(alpha = 0.55f),
        Modifier.align(Alignment.TopEnd).padding(top = 32.dp, end = 40.dp)
    )
    Column(
        modifier = Modifier.align(Alignment.Center),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val spin by rememberInfiniteTransition(label = "loadRing").animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(1600, easing = LinearEasing)),
            label = "loadRingAngle"
        )
        val back = panelColor(Color(0xBE0A0E16))
        Box(modifier = Modifier.size(250.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = Stroke(7.dp.toPx())
                val inset = 4.dp.toPx()
                val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                drawCircle(back)
                drawCircle(Color(0xFF464F5F), radius = arcSize.width / 2f, style = stroke)
                drawArc(accent, spin - 90f, 125f, false, Offset(inset, inset), arcSize, style = stroke)
            }
            Logo(170.dp)
        }
        Spacer(Modifier.height(24.dp))
        Label(stringResource(R.string.game_loading_title), 18, color = Color(0xFFBEC8D7))
        Label(data.name, 46, Modifier.padding(horizontal = 60.dp))
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOfNotNull(data.version, data.loader).forEach { chip ->
                val shape = RoundedCornerShape(50)
                Label(
                    chip, 17,
                    Modifier
                        .background(panelColor(Color.White.copy(alpha = 0.11f)), shape)
                        .border(1.dp, Color.White.copy(alpha = 0.43f), shape)
                        .padding(horizontal = 28.dp, vertical = 8.dp)
                )
            }
        }
        Spacer(Modifier.height(48.dp))
        val panel = RoundedCornerShape(26.dp)
        Column(
            modifier = Modifier
                .width(720.dp)
                .background(panelColor(Color(0xD20C1018)), panel)
                .border(1.dp, Color.White.copy(alpha = 0.31f), panel)
                .padding(horizontal = 40.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Label(stringResource(R.string.game_loading), 19, color = Color(0xFFE1E6EE), bold = false)
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                color = accent,
                trackColor = Color.White.copy(alpha = 0.16f)
            )
        }
    }
}

/** Futuristik: logo berorbit di kiri, panel info di kanan, bar kapsul di bawah. */
@Composable
private fun BoxScope.FuturisticLayout(data: LoadingInfo) {
    val accent = MaterialTheme.colorScheme.primary
    val navy = panelColor(Color(0xE1081228))
    Column(
        modifier = Modifier.align(Alignment.Center).width(1300.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val spin by rememberInfiniteTransition(label = "orbit").animateFloat(
                initialValue = 0f,
                targetValue = 6.2832f,
                animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing)),
                label = "orbitAngle"
            )
            Box(modifier = Modifier.size(500.dp, 250.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val c = center
                    listOf(250f to 82f, 210f to 120f).forEachIndexed { i, (rx, ry) ->
                        val w = rx.dp.toPx()
                        val h = ry.dp.toPx()
                        drawOval(
                            accent.copy(alpha = if (i == 0) 0.66f else 0.35f),
                            Offset(c.x - w, c.y - h), Size(w * 2, h * 2), style = Stroke(2.dp.toPx())
                        )
                    }
                    for (i in 0..2) {
                        val a = spin + i * 2.0944f
                        drawCircle(
                            Color(0xFF96CDFF), 10.dp.toPx(),
                            Offset(c.x + 250.dp.toPx() * cos(a), c.y + 82.dp.toPx() * sin(a))
                        )
                    }
                    drawCircle(navy, 110.dp.toPx())
                    drawCircle(accent, 110.dp.toPx(), style = Stroke(3.dp.toPx()))
                }
                Logo(150.dp)
            }
            Spacer(Modifier.width(50.dp))
            val panel = RoundedCornerShape(60.dp)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(220.dp)
                    .background(navy, panel)
                    .border(2.dp, accent.copy(alpha = 0.8f), panel)
            ) {
                Column(
                    modifier = Modifier.align(Alignment.CenterStart).padding(start = 50.dp, end = 110.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Label(stringResource(R.string.game_loading_title), 19, color = NevRed.AccentText)
                    Label(data.name, 46)
                    data.info?.let { Label(it, 20, color = Color(0xFFB4C3DC), bold = false) }
                }
                CloseButton(
                    data.onClose, 56.dp, RoundedCornerShape(50), Color.White.copy(alpha = 0.1f),
                    accent.copy(alpha = 0.86f),
                    Modifier.align(Alignment.TopEnd).padding(top = 25.dp, end = 34.dp)
                )
            }
        }
        Spacer(Modifier.height(90.dp))
        GameLoadingBar(accent = accent, modifier = Modifier.height(52.dp))
        Spacer(Modifier.height(30.dp))
        Label(stringResource(R.string.game_loading), 20, color = Color(0xFFE1E8F5), bold = false)
    }
}

/** Cyber: bingkai sudut HUD, logo dalam heksagon, daftar bernomor, bar segmen miring. */
@Composable
private fun BoxScope.CyberLayout(data: LoadingInfo) {
    val dark = panelColor(Color(0xEB060A10))
    Canvas(modifier = Modifier.fillMaxSize().padding(40.dp)) {
        val len = 70.dp.toPx()
        val w = 4.dp.toPx()
        listOf(
            Triple(Offset.Zero, 1f, 1f),
            Triple(Offset(size.width, 0f), -1f, 1f),
            Triple(Offset(0f, size.height), 1f, -1f),
            Triple(Offset(size.width, size.height), -1f, -1f)
        ).forEach { (p, dx, dy) ->
            drawLine(CyberCyan, p, Offset(p.x + len * dx, p.y), w)
            drawLine(CyberCyan, p, Offset(p.x, p.y + len * dy), w)
        }
    }
    Column(
        modifier = Modifier.align(Alignment.Center).width(1340.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val hexagon = GenericShape { size, _ ->
                moveTo(size.width * 0.5f, 0f)
                lineTo(size.width, size.height * 0.25f)
                lineTo(size.width, size.height * 0.75f)
                lineTo(size.width * 0.5f, size.height)
                lineTo(0f, size.height * 0.75f)
                lineTo(0f, size.height * 0.25f)
                close()
            }
            Box(
                modifier = Modifier
                    .size(260.dp, 300.dp)
                    .background(dark, hexagon)
                    .border(3.dp, CyberCyan, hexagon),
                contentAlignment = Alignment.Center
            ) { Logo(160.dp) }
            Spacer(Modifier.width(90.dp))
            val panel = CutCornerShape(topEnd = 40.dp, bottomStart = 40.dp)
            Column(
                modifier = Modifier
                    .width(880.dp)
                    .background(dark, panel)
                    .border(2.dp, CyberCyan.copy(alpha = 0.7f), panel)
                    .padding(start = 40.dp, end = 30.dp, top = 20.dp, bottom = 22.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Label(
                        "NEV // " + stringResource(R.string.game_loading_title), 20,
                        Modifier.weight(1f), color = CyberCyan
                    )
                    CloseButton(
                        data.onClose, 60.dp, CutCornerShape(topEnd = 16.dp, bottomStart = 16.dp),
                        Color(0xFF141E28), CyberCyan
                    )
                }
                listOf(
                    stringResource(R.string.game_loading_row_version) to (data.version ?: data.name),
                    stringResource(R.string.game_loading_row_loader) to (data.loader ?: "Vanilla"),
                    stringResource(R.string.game_loading_row_status) to stringResource(R.string.game_loading_waiting)
                ).forEachIndexed { i, (key, value) ->
                    Row(
                        modifier = Modifier.fillMaxWidth().height(61.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Label("0${i + 1}", 20, Modifier.width(60.dp), color = CyberCyan)
                        Label(key, 20, Modifier.width(150.dp), color = Color(0xFF8CA0AF))
                        Label(value, 28)
                    }
                    Box(Modifier.fillMaxWidth().height(1.dp).background(CyberCyan.copy(alpha = 0.5f)))
                }
            }
        }
        Spacer(Modifier.height(70.dp))
        GameLoadingBar(accent = CyberCyan, modifier = Modifier.height(46.dp))
        Spacer(Modifier.height(32.dp))
        Label(stringResource(R.string.game_loading), 20, color = Color(0xFFC8E6F0), bold = false)
    }
}

/** Hero: serba kotak, panel menempel di bawah, nama versi besar rata kiri. */
@Composable
private fun BoxScope.HeroLayout(data: LoadingInfo) {
    val accent = MaterialTheme.colorScheme.primary
    val dark = panelColor(Color(0xEB080A0F))
    CloseButton(
        data.onClose, 70.dp, RectangleShape, dark, Color.White.copy(alpha = 0.35f),
        Modifier.align(Alignment.TopEnd).padding(top = 40.dp, end = 56.dp)
    )
    Box(modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(380.dp)) {
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(290.dp)
                .background(dark)
        ) {
            Box(Modifier.fillMaxWidth().height(6.dp).background(accent))
        }
        Box(
            modifier = Modifier
                .offset(x = 70.dp)
                .size(200.dp)
                .background(panelColor(Color(0xFF080A0F)))
                .border(2.dp, Color.White.copy(alpha = 0.23f)),
            contentAlignment = Alignment.Center
        ) { Logo(160.dp) }
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(start = 70.dp, end = 70.dp, bottom = 52.dp)
        ) {
            Column(modifier = Modifier.padding(start = 240.dp)) {
                Label(stringResource(R.string.game_loading_title), 20, color = NevRed.AccentText)
                Label(data.name, 56)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Label(data.info.orEmpty(), 20, Modifier.weight(1f), color = Color(0xFFAAB2C0), bold = false)
                    Label(stringResource(R.string.game_loading), 20, color = Color(0xFFC8CEDA), bold = false)
                }
            }
            Spacer(Modifier.height(34.dp))
            GameLoadingBar(accent = accent, modifier = Modifier.height(28.dp))
        }
    }
}
