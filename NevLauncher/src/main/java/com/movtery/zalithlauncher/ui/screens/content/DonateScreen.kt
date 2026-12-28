/*
 * Nev Launcher
 */

package com.movtery.zalithlauncher.ui.screens.content

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.path.URL_DONATE
import com.movtery.zalithlauncher.path.URL_DONATE_SAWERIA
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.ui.components.UiLook
import com.movtery.zalithlauncher.ui.components.currentLook
import com.movtery.zalithlauncher.ui.components.kitPanelBrush
import com.movtery.zalithlauncher.ui.components.launcherSizeFactor
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.theme.NevRed
import com.movtery.zalithlauncher.utils.copyText
import com.movtery.zalithlauncher.viewmodel.EventViewModel
import com.movtery.zalithlauncher.viewmodel.ScreenBackStackViewModel

private class DonatePlace(val name: String, val url: String, val main: Boolean)

private val places = listOf(
    DonatePlace("Saweria", URL_DONATE_SAWERIA, true),
    DonatePlace("Sociabuzz", URL_DONATE, false)
)

/**
 * Layar "Dukung Nev Launcher": pilihan donasi + daftar pendukung, susunan sendiri per gaya.
 */
@Composable
fun DonateScreen(
    backScreenViewModel: ScreenBackStackViewModel,
    eventViewModel: EventViewModel
) {
    BaseScreen(
        screenKey = NormalNavKey.Donate,
        currentKey = backScreenViewModel.mainScreen.currentKey
    ) { isVisible ->
        val supporters by produceState<List<String>?>(null, isVisible) {
            if (isVisible) value = fetchSupporters() ?: emptyList()
        }
        val open: (String) -> Unit = { eventViewModel.sendEvent(EventViewModel.Event.OpenLink(it)) }
        val look = currentLook()
        //ukuran rancangan tiap gaya
        val (width, height) = when (look) {
            UiLook.FUTURISTIC -> 1420f to 570f
            UiLook.CYBER -> 1420f to 540f
            UiLook.HERO -> 1460f to 544f
            else -> 1430f to 460f
        }

        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            //mengecil mengikuti "Ukuran launcher", tidak pernah melebihi layar
            val scale = (launcherSizeFactor(AllSettings.launcherUiScale.state) / 0.88f).coerceIn(0.55f, 1f)
            val k = minOf(constraints.maxWidth / (width + 40f), constraints.maxHeight / (height + 30f)) * scale
            CompositionLocalProvider(LocalDensity provides Density(k.coerceAtLeast(0.3f), 1f)) {
                Box(modifier = Modifier.size(width.dp, height.dp)) {
                    when (look) {
                        UiLook.FUTURISTIC -> FuturisticDonate(supporters, open)
                        UiLook.CYBER -> CyberDonate(supporters, open)
                        UiLook.HERO -> HeroDonate(supporters, open)
                        else -> DefaultDonate(supporters, open)
                    }
                }
            }
        }
    }
}

/** Default: tiga panel bulat sejajar. */
@Composable
private fun DefaultDonate(supporters: List<String>?, open: (String) -> Unit) {
    val panel = RoundedCornerShape(28.dp)
    Row(horizontalArrangement = Arrangement.spacedBy(25.dp)) {
        Column(
            modifier = Modifier.width(420.dp).fillMaxHeight()
                .background(kitPanelBrush(), panel).padding(40.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically)
        ) {
            Heart(96.dp, RoundedCornerShape(30.dp), NevRed.GradientStart, NevRed.OnGradient)
            Label(stringResource(R.string.donate_title), 40.sp, weight = FontWeight.ExtraBold, lines = 2)
            Label(stringResource(R.string.donate_message), 19.sp, lines = 4)
        }
        Column(
            modifier = Modifier.width(500.dp).fillMaxHeight()
                .background(kitPanelBrush(), panel).padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            places.forEach { place ->
                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth()
                        .background(NevRed.Panel, RoundedCornerShape(22.dp)).padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)
                ) {
                    Label(place.name, 28.sp)
                    Label(shortUrl(place.url), 17.sp, weight = FontWeight.Normal)
                    Actions(place, open, RoundedCornerShape(26.dp), 52.dp)
                }
            }
        }
        Supporters(supporters, Modifier.width(460.dp).fillMaxHeight(), panel, RoundedCornerShape(18.dp))
    }
}

/** Futuristik: medali di tengah, dua kartu kapsul, panel pendukung di kanan. */
@Composable
private fun FuturisticDonate(supporters: List<String>?, open: (String) -> Unit) {
    val gold = NevRed.GradientStart
    Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
        Column(
            modifier = Modifier.width(900.dp).fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically)
        ) {
            Box(
                modifier = Modifier.size(150.dp).border(8.dp, gold.copy(alpha = 0.3f), CircleShape).padding(8.dp)
                    .background(NevRed.PanelDeep, CircleShape).border(4.dp, gold, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                HeartIcon(72.dp, gold)
            }
            Column(
                modifier = Modifier.background(NevRed.PanelDeep, RoundedCornerShape(30.dp))
                    .padding(horizontal = 30.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Label(stringResource(R.string.donate_title), 34.sp, weight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                Label(stringResource(R.string.donate_message), 17.sp, weight = FontWeight.Normal, lines = 2, textAlign = TextAlign.Center)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                places.forEach { place ->
                    val shape = RoundedCornerShape(40.dp)
                    Column(
                        modifier = Modifier.size(430.dp, 250.dp).background(kitPanelBrush(), shape)
                            .border(if (place.main) 3.dp else 1.dp, gold, shape).padding(horizontal = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically)
                    ) {
                        Label(place.name, 30.sp, color = NevRed.AccentText, weight = FontWeight.ExtraBold)
                        Label(shortUrl(place.url), 16.sp, weight = FontWeight.Normal)
                        Press(
                            text = stringResource(R.string.donate_via, place.name),
                            modifier = Modifier.fillMaxWidth().height(54.dp),
                            shape = RoundedCornerShape(27.dp),
                            background = if (place.main) gold else Color.Transparent,
                            content = if (place.main) NevRed.OnGradient else NevRed.OnPanel,
                            border = gold
                        ) { open(place.url) }
                        CopyButton(place, Modifier.size(170.dp, 40.dp), RoundedCornerShape(20.dp))
                    }
                }
            }
        }
        Supporters(supporters, Modifier.width(500.dp).fillMaxHeight(), RoundedCornerShape(40.dp), RoundedCornerShape(28.dp))
    }
}

private val hexagon = GenericShape { size, _ ->
    moveTo(size.width * 0.25f, 0f)
    lineTo(size.width * 0.75f, 0f)
    lineTo(size.width, size.height * 0.5f)
    lineTo(size.width * 0.75f, size.height)
    lineTo(size.width * 0.25f, size.height)
    lineTo(0f, size.height * 0.5f)
    close()
}

/** Cyber: inti heksagon, daftar jalur bernomor, daftar pendukung bernomor. */
@Composable
private fun CyberDonate(supporters: List<String>?, open: (String) -> Unit) {
    val neon = NevRed.GradientStart
    val cut = CutCornerShape(topStart = 24.dp, bottomEnd = 24.dp)
    val small = CutCornerShape(topStart = 12.dp, bottomEnd = 12.dp)
    Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
        Column(
            modifier = Modifier.width(320.dp).fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
        ) {
            Box(
                modifier = Modifier.size(300.dp, 264.dp).background(NevRed.PanelDeep, hexagon)
                    .border(3.dp, neon, hexagon),
                contentAlignment = Alignment.Center
            ) {
                HeartIcon(100.dp, neon)
            }
            Column(
                modifier = Modifier.fillMaxWidth().background(NevRed.PanelDeep, small).padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Label(stringResource(R.string.donate_title).uppercase(), 21.sp, spacing = 2.sp, lines = 2, textAlign = TextAlign.Center)
                Label(stringResource(R.string.donate_message), 15.sp, weight = FontWeight.Normal, lines = 4, textAlign = TextAlign.Center)
            }
        }
        Column(
            modifier = Modifier.width(620.dp).fillMaxHeight()
                .background(NevRed.PanelDeep, cut).padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Label(stringResource(R.string.donate_choose), 18.sp, color = NevRed.AccentText, spacing = 4.sp)
            places.forEachIndexed { index, place ->
                Row(
                    modifier = Modifier.weight(1f).fillMaxWidth().clip(cut).background(NevRed.Panel)
                ) {
                    Box(Modifier.width(6.dp).fillMaxHeight().background(if (place.main) neon else neon.copy(alpha = 0.4f)))
                    Label("0${index + 1}", 40.sp, modifier = Modifier.padding(start = 20.dp, top = 22.dp), color = NevRed.AccentText)
                    Column(
                        modifier = Modifier.padding(start = 24.dp, end = 20.dp).fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically)
                    ) {
                        Label(place.name.uppercase(), 29.sp, spacing = 4.sp)
                        Label(shortUrl(place.url), 16.sp, weight = FontWeight.Normal)
                        Actions(place, open, small, 46.dp)
                    }
                }
            }
        }
        Supporters(supporters, Modifier.width(440.dp).fillMaxHeight(), cut, RectangleShape, numbered = true)
    }
}

/** Hero: blok kotak besar, dua ubin, kolom pendukung. */
@Composable
private fun HeroDonate(supporters: List<String>?, open: (String) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(
            modifier = Modifier.width(984.dp).fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().height(230.dp).background(kitPanelBrush())
                    .padding(horizontal = 36.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Heart(130.dp, RectangleShape, NevRed.GradientStart, NevRed.OnGradient)
                Column(
                    modifier = Modifier.padding(start = 34.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Label(stringResource(R.string.donate_title).uppercase(), 42.sp, weight = FontWeight.Black, lines = 2)
                    Label(stringResource(R.string.donate_message), 19.sp, weight = FontWeight.Normal, lines = 3)
                }
            }
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                places.forEach { place ->
                    Column(
                        modifier = Modifier.weight(1f).fillMaxHeight().background(kitPanelBrush()).padding(32.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Label(place.name.uppercase(), 40.sp, weight = FontWeight.Black)
                        Label(shortUrl(place.url), 18.sp, weight = FontWeight.Normal)
                        Spacer(Modifier.weight(1f))
                        Actions(place, open, RectangleShape, 72.dp)
                    }
                }
            }
        }
        Supporters(supporters, Modifier.width(460.dp).fillMaxHeight(), RectangleShape, RectangleShape)
    }
}

/** Kolom "Sudah Mendukung"; bisa digulir bila namanya banyak. */
@Composable
private fun Supporters(
    names: List<String>?,
    modifier: Modifier,
    shape: Shape,
    rowShape: Shape,
    numbered: Boolean = false
) {
    Column(
        modifier = modifier.background(kitPanelBrush(), shape).padding(26.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            HeartIcon(26.dp, NevRed.AccentText)
            Label(stringResource(R.string.donate_supporters), 26.sp, modifier = Modifier.padding(start = 10.dp))
        }
        SupporterList(names, rowShape, numbered)
    }
}

@Composable
private fun ColumnScope.SupporterList(names: List<String>?, rowShape: Shape, numbered: Boolean) {
    Column(
        modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (names.isNullOrEmpty()) {
            val text = if (names == null) R.string.donate_supporters_loading else R.string.donate_supporters_empty
            Label(stringResource(text), 19.sp, weight = FontWeight.Normal, lines = 2)
        }
        //yang terbaru (paling bawah di berkas) tampil paling atas
        names?.asReversed()?.forEachIndexed { index, name ->
            Row(
                modifier = Modifier.fillMaxWidth().height(58.dp)
                    .background(NevRed.Panel, rowShape).padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (numbered) {
                    Label((index + 1).toString().padStart(2, '0'), 18.sp, color = NevRed.AccentText)
                } else {
                    HeartIcon(18.dp, NevRed.AccentText)
                }
                Label(name, 19.sp, modifier = Modifier.padding(start = 18.dp), weight = FontWeight.Medium)
            }
        }
    }
}

/** Tombol donasi + salin link sejajar. */
@Composable
private fun Actions(place: DonatePlace, open: (String) -> Unit, shape: Shape, height: Dp) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Press(
            text = stringResource(R.string.donate_via, place.name),
            modifier = Modifier.weight(1f).height(height),
            shape = shape,
            background = if (place.main) NevRed.GradientStart else Color.Transparent,
            content = if (place.main) NevRed.OnGradient else NevRed.OnPanel,
            border = NevRed.GradientStart
        ) { open(place.url) }
        CopyButton(place, Modifier.size(140.dp, height), shape)
    }
}

@Composable
private fun CopyButton(place: DonatePlace, modifier: Modifier, shape: Shape) {
    val context = LocalContext.current
    Press(
        text = stringResource(R.string.donate_copy),
        modifier = modifier,
        shape = shape,
        background = NevRed.PanelDeep,
        content = NevRed.OnPanel,
        border = NevRed.Outline
    ) { copyText(place.name, place.url, context) }
}

@Composable
private fun Press(
    text: String,
    modifier: Modifier,
    shape: Shape,
    background: Color,
    content: Color,
    border: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier.clip(shape).background(background).border(2.dp, border, shape).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Label(text, 17.sp, color = content)
    }
}

@Composable
private fun Label(
    text: String,
    size: TextUnit,
    modifier: Modifier = Modifier,
    color: Color = NevRed.OnPanel,
    weight: FontWeight = FontWeight.Bold,
    spacing: TextUnit = 0.sp,
    lines: Int = 1,
    textAlign: TextAlign = TextAlign.Start
) {
    Text(
        text = text,
        modifier = modifier,
        color = color,
        style = MaterialTheme.typography.bodyLarge.copy(
            fontSize = size,
            lineHeight = size * 1.25f,
            letterSpacing = spacing
        ),
        fontWeight = weight,
        maxLines = lines,
        overflow = TextOverflow.Ellipsis,
        textAlign = textAlign
    )
}

@Composable
private fun Heart(box: Dp, shape: Shape, background: Color, tint: Color) {
    Box(
        modifier = Modifier.size(box).background(background, shape),
        contentAlignment = Alignment.Center
    ) {
        HeartIcon(box / 2, tint)
    }
}

@Composable
private fun HeartIcon(size: Dp, tint: Color) {
    Icon(
        modifier = Modifier.size(size),
        painter = painterResource(R.drawable.ic_favorite_filled),
        contentDescription = null,
        tint = tint
    )
}

private fun shortUrl(url: String): String = url.removePrefix("https://")
