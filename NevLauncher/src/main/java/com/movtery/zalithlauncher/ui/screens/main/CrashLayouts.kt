/*
 * Nev Launcher — tata letak layar crash (landscape) untuk tiap gaya desain.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.movtery.zalithlauncher.ui.screens.main

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.movtery.zalithlauncher.BuildKeys
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.ui.activities.CrashType
import com.movtery.zalithlauncher.ui.components.BackgroundCard
import com.movtery.zalithlauncher.ui.components.FutButton
import com.movtery.zalithlauncher.ui.components.FutRings
import com.movtery.zalithlauncher.ui.components.HeroBlock
import com.movtery.zalithlauncher.ui.components.verticalScrollWithBar
import com.movtery.zalithlauncher.ui.theme.LocalNevStyle
import com.movtery.zalithlauncher.ui.theme.isBoxy

/** Satu aksi pada layar crash. */
internal data class CrashAction(
    val label: Int,
    val hint: Int,
    val icon: Int,
    val primary: Boolean = false,
    val onClick: () -> Unit
)

@Composable
internal fun CrashStyledContent(
    crashType: CrashType,
    exitCode: Int?,
    actions: List<CrashAction>,
    body: @Composable ColumnScope.() -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalNevStyle.current
    val content = modifier
        .fillMaxSize()
        .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
    val text: @Composable ColumnScope.() -> Unit = {
        if (crashType == CrashType.LAUNCHER_CRASH) {
            Text(text = stringResource(R.string.crash_launcher_title, BuildKeys.LAUNCHER_NAME))
        }
        body()
    }
    val title = stringResource(crashType.textRes)
    val code = exitCode?.toString() ?: "!"
    when {
        style.futuristic -> FuturisticCrash(content, title, code, actions, text)
        style.cyber -> CyberCrash(content, title, code, actions, text)
        isBoxy() -> HeroCrash(content, title, code, actions, text)
        else -> DefaultCrash(content, title, code, actions, text)
    }
}

@Composable
private fun ScrollBody(
    modifier: Modifier,
    body: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .verticalScrollWithBar(state = rememberScrollState())
            .padding(all = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = body
    )
}

/** Default: kartu di tengah, aksi berjajar di dok bawah. */
@Composable
private fun DefaultCrash(
    modifier: Modifier,
    title: String,
    code: String,
    actions: List<CrashAction>,
    body: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        BackgroundCard(
            modifier = Modifier.weight(1f).widthIn(max = 760.dp).fillMaxWidth(),
            influencedByBackground = false,
            shape = RoundedCornerShape(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, top = 14.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = code,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Black
                )
            }
            ScrollBody(Modifier.fillMaxWidth().weight(1f), body)
        }
        BackgroundCard(
            modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth(),
            influencedByBackground = false,
            shape = RoundedCornerShape(50)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                actions.forEach { action ->
                    FutButton(
                        modifier = Modifier.weight(1f),
                        text = stringResource(action.label),
                        primary = action.primary,
                        onClick = action.onClick
                    )
                }
            }
        }
    }
}

/** Futuristik: kode crash di atas cincin, penjelasan dan aksi di kanan. */
@Composable
private fun FuturisticCrash(
    modifier: Modifier,
    title: String,
    code: String,
    actions: List<CrashAction>,
    body: @Composable ColumnScope.() -> Unit
) {
    val accent = MaterialTheme.colorScheme.primary
    val main = actions.firstOrNull { it.primary }
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(
            modifier = Modifier.weight(0.8f).fillMaxHeight().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier.padding(top = 8.dp).size(130.dp).border(4.dp, accent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(text = code, style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Black)
            }
            FutRings(modifier = Modifier.fillMaxWidth().height(60.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
        Column(
            modifier = Modifier.weight(1.4f).fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BackgroundCard(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                influencedByBackground = false,
                shape = RoundedCornerShape(24.dp)
            ) {
                ScrollBody(Modifier.fillMaxWidth().weight(1f), body)
                main?.let {
                    FutButton(
                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                        text = stringResource(it.label),
                        icon = it.icon,
                        primary = true,
                        onClick = it.onClick
                    )
                }
            }
            BackgroundCard(
                modifier = Modifier.fillMaxWidth(),
                influencedByBackground = false,
                shape = RoundedCornerShape(50)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    actions.filterNot { it.primary }.forEach { action ->
                        FutButton(
                            modifier = Modifier.weight(1f),
                            text = stringResource(action.label),
                            onClick = action.onClick
                        )
                    }
                }
            }
        }
    }
}

/** Cyber: panel laporan bersudut terpotong + daftar perintah bernomor. */
@Composable
private fun CyberCrash(
    modifier: Modifier,
    title: String,
    code: String,
    actions: List<CrashAction>,
    body: @Composable ColumnScope.() -> Unit
) {
    val accent = MaterialTheme.colorScheme.primary
    val panel = MaterialTheme.colorScheme.surface
    val shape = CutCornerShape(topStart = 16.dp, bottomEnd = 16.dp)
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "NEV // " + title.uppercase(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            letterSpacing = 3.sp,
            maxLines = 1
        )
        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier.weight(1.6f).fillMaxHeight(),
                shape = shape,
                color = panel,
                border = BorderStroke(1.5.dp, accent)
            ) {
                Column {
                    Text(
                        modifier = Modifier.padding(start = 20.dp, top = 12.dp),
                        text = "EXIT $code",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                    ScrollBody(Modifier.fillMaxWidth().weight(1f), body)
                }
            }
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                actions.forEachIndexed { index, action ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = action.onClick,
                        shape = CutCornerShape(topStart = 12.dp, bottomEnd = 12.dp),
                        color = if (action.primary) accent else panel,
                        contentColor = if (action.primary) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurface,
                        border = BorderStroke(1.dp, accent)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = (index + 1).toString().padStart(2, '0'),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(action.label).uppercase(),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 2.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = stringResource(action.hint),
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Hero: spanduk kode di atas, penjelasan, lalu ubin aksi. */
@Composable
private fun HeroCrash(
    modifier: Modifier,
    title: String,
    code: String,
    actions: List<CrashAction>,
    body: @Composable ColumnScope.() -> Unit
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        HeroBlock(modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Box(
                    modifier = Modifier.size(72.dp).background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = code,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Black
                )
            }
        }
        HeroBlock(modifier = Modifier.fillMaxWidth().weight(1f)) {
            ScrollBody(Modifier.fillMaxSize(), body)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            actions.forEach { action ->
                HeroBlock(
                    modifier = Modifier.weight(1f).height(104.dp),
                    selected = action.primary,
                    onClick = action.onClick
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            modifier = Modifier.size(28.dp),
                            painter = painterResource(action.icon),
                            contentDescription = null
                        )
                        Text(
                            text = stringResource(action.label),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(action.hint),
                            style = MaterialTheme.typography.labelSmall,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
