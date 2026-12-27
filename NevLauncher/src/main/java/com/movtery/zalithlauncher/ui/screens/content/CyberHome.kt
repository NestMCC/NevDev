package com.movtery.zalithlauncher.ui.screens.content

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import com.movtery.zalithlauncher.ui.theme.NevRed
import com.movtery.zalithlauncher.ui.theme.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.BuildConfig
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.account.AccountsManager
import com.movtery.zalithlauncher.game.account.getAccountTypeName
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.ui.components.animated
import com.movtery.zalithlauncher.ui.components.rememberAnimatedContext
import com.movtery.zalithlauncher.ui.screens.content.elements.CommonVersionInfoLayout
import com.movtery.zalithlauncher.ui.screens.content.elements.PlayerFace

/** Satu menu di karusel beranda Cyber. */
private class CyberMenuItem(val iconRes: Int, val label: String, val onClick: () -> Unit)

/**
 * Beranda tema Cyber ala menu utama klien game: logo + nama di kiri atas, karusel menu berpil
 * (panah kiri/kanan) di bawah tengah, baris ikon kecil + pilihan versi, pratinjau pemain di kanan,
 * dan bingkai sudut HUD. Menu karusel menggantikan dock bawah di beranda.
 */
@Composable
fun CyberHome(
    isVisible: Boolean,
    onLaunchGame: (Version?) -> Unit,
    onOpenFileManager: () -> Unit,
    toAccountManageScreen: () -> Unit,
    toVersionManageScreen: () -> Unit,
    toServerHubScreen: () -> Unit = {},
    toMultiplayerScreen: () -> Unit = {},
    toDonateScreen: () -> Unit = {},
    toDownloadScreen: () -> Unit = {},
    toSettingsScreen: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val ctx = rememberAnimatedContext(isVisible = isVisible)
    val account by AccountsManager.currentAccountFlow.collectAsStateWithLifecycle()
    val refreshWardrobe by AccountsManager.refreshWardrobe.collectAsStateWithLifecycle()
    val version by VersionsManager.currentVersion.collectAsStateWithLifecycle()
    var showVersions by remember { mutableStateOf(false) }
    val versions by VersionsManager.versions.collectAsStateWithLifecycle()
    val primary = MaterialTheme.colorScheme.primary
    val chipShape = CutCornerShape(topStart = 10.dp, bottomEnd = 10.dp)
    //solid agar semua tombol menu sewarna, tidak ikut gambar di belakangnya
    val glass = NevRed.PanelDeep.copy(alpha = 1f)
    val neon = BorderStroke(1.dp, primary.copy(alpha = 0.75f))

    val items = listOfNotNull(
        CyberMenuItem(R.drawable.ic_play_arrow_filled, stringResource(R.string.main_play)) { onLaunchGame(null) },
        CyberMenuItem(R.drawable.ic_folder_filled, "File", onOpenFileManager),
        if (com.movtery.zalithlauncher.LiteMode.enabled) null
        else CyberMenuItem(R.drawable.ic_dns_outlined, stringResource(R.string.server_hub_title), toServerHubScreen),
        CyberMenuItem(R.drawable.ic_group_filled, stringResource(R.string.terracotta), toMultiplayerScreen),
        CyberMenuItem(R.drawable.ic_favorite_filled, stringResource(R.string.donate_menu), toDonateScreen),
        CyberMenuItem(R.drawable.ic_download_2_filled, stringResource(R.string.generic_download), toDownloadScreen),
        CyberMenuItem(R.drawable.ic_settings_filled, stringResource(R.string.generic_setting), toSettingsScreen),
    )
    var index by rememberSaveable { mutableStateOf(0) }
    val safeIndex = index.coerceIn(0, items.lastIndex)
    var direction by remember { mutableStateOf(1) }
    //usap ke atas = semua menu terbuka sejajar; usap ke bawah = kembali ke karusel
    var expanded by rememberSaveable { mutableStateOf(false) }
    val step: (Int) -> Unit = { d ->
        direction = d
        index = (safeIndex + d + items.size) % items.size
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .animated(ctx)
    ) {
        //peredam gelap di bawah agar menu dan teks tetap terbaca di atas gambar apa pun
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(190.dp)
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f))))
        )

        //kiri atas: logo + nama di sampingnya
        Row(
            modifier = Modifier.align(Alignment.TopStart).padding(start = 26.dp, top = 22.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Image(
                modifier = Modifier.size(48.dp),
                painter = painterResource(R.drawable.img_nev_logo),
                contentDescription = null,
                contentScale = ContentScale.Fit
            )
            Text(
                text = "NEV LAUNCHER",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                letterSpacing = 4.sp,
                color = Color.White
            )
        }

        //kanan atas: "Bermain sebagai ..." + chip versi tidak dipakai di sini; label kecil saja
        account?.let {
            Text(
                modifier = Modifier.align(Alignment.TopEnd).padding(end = 22.dp, top = 46.dp).alpha(0.85f),
                text = stringResource(R.string.cyber_home_playing_as, it.username),
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        //bawah tengah: karusel menu + titik + baris ikon/versi
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 18.dp)
                .pointerInput(items.size) {
                    var dx = 0f
                    var dy = 0f
                    detectDragGestures(
                        onDragStart = { dx = 0f; dy = 0f },
                        onDragEnd = {
                            val t = 48f
                            if (kotlin.math.abs(dy) > kotlin.math.abs(dx)) {
                                if (dy < -t) expanded = true else if (dy > t) expanded = false
                            } else if (!expanded) {
                                if (dx < -t) step(1) else if (dx > t) step(-1)
                            }
                        },
                        onDrag = { change, drag ->
                            change.consume()
                            dx += drag.x
                            dy += drag.y
                        }
                    )
                }
                .animateContentSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (expanded) {
                //semua menu sejajar dalam satu baris (bisa digeser bila layar sempit)
                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items.forEach { item ->
                        Row(
                            modifier = Modifier
                                .height(42.dp)
                                .clip(CircleShape)
                                .background(glass)
                                .border(neon, CircleShape)
                                .clickable(onClick = item.onClick)
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                modifier = Modifier.size(18.dp),
                                painter = painterResource(item.iconRes),
                                contentDescription = null,
                                tint = primary
                            )
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    }
                }
            } else Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                CyberRoundButton(R.drawable.ic_keyboard_arrow_left, glass, primary) { step(-1) }
                AnimatedContent(
                    targetState = safeIndex,
                    transitionSpec = {
                        (slideInHorizontally { it * direction / 3 } + fadeIn()) togetherWith
                            (slideOutHorizontally { -it * direction / 3 } + fadeOut())
                    },
                    label = "cyberMenu"
                ) { i ->
                    val item = items[i]
                    Row(
                        modifier = Modifier
                            .width(210.dp)
                            .height(42.dp)
                            .clip(CircleShape)
                            .background(glass)
                            .border(neon, CircleShape)
                            .clickable(onClick = item.onClick),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            modifier = Modifier.size(18.dp),
                            painter = painterResource(item.iconRes),
                            contentDescription = null,
                            tint = primary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    }
                }
                CyberRoundButton(R.drawable.ic_keyboard_arrow_right, glass, primary) { step(1) }
            }
            //titik penunjuk posisi menu
            if (!expanded) Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                items.indices.forEach { i ->
                    Box(
                        modifier = Modifier
                            .size(if (i == safeIndex) 6.dp else 4.dp)
                            .clip(CircleShape)
                            .background(if (i == safeIndex) primary else Color.White.copy(alpha = 0.35f))
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CyberRoundButton(R.drawable.ic_person_filled, glass, primary, size = 32.dp, onClick = toAccountManageScreen)
                Box {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(glass)
                            .border(neon, CircleShape)
                            .clickable { showVersions = true }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            modifier = Modifier.width(150.dp),
                            text = version?.getVersionName() ?: stringResource(R.string.hero_empty_title),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
                            modifier = Modifier.size(16.dp),
                            painter = painterResource(R.drawable.ic_keyboard_arrow_up),
                            contentDescription = stringResource(R.string.hero_switch_version),
                            tint = Color.White
                        )
                    }
                    DropdownMenu(
                        expanded = showVersions,
                        onDismissRequest = { showVersions = false },
                        modifier = Modifier.width(280.dp),
                        shape = chipShape
                    ) {
                        versions.forEach { v ->
                            DropdownMenuItem(
                                text = {
                                    CommonVersionInfoLayout(
                                        modifier = Modifier.fillMaxWidth(),
                                        version = v,
                                        iconSize = 28.dp
                                    )
                                },
                                onClick = {
                                    if (version != v) VersionsManager.saveVersion(v)
                                    showVersions = false
                                }
                            )
                        }
                        HorizontalDivider()
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = stringResource(R.string.hero_manage_versions),
                                    fontWeight = FontWeight.SemiBold,
                                    color = primary
                                )
                            },
                            onClick = {
                                showVersions = false
                                toVersionManageScreen()
                            }
                        )
                    }
                }
            }
        }

        //kanan bawah: penafian + nomor versi launcher
        Text(
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 22.dp, bottom = 16.dp).alpha(0.6f),
            text = stringResource(R.string.cyber_home_disclaimer) + "  v${BuildConfig.VERSION_NAME}",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White
        )
    }
}

@Composable
internal fun CyberRoundButton(
    iconRes: Int,
    glass: Color,
    tint: Color,
    size: androidx.compose.ui.unit.Dp = 36.dp,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(glass)
            .border(1.dp, tint.copy(alpha = 0.6f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            modifier = Modifier.size(size * 0.55f),
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = tint
        )
    }
}
