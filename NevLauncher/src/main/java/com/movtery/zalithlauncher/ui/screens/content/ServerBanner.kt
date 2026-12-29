package com.movtery.zalithlauncher.ui.screens.content

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.view.LayoutInflater
import androidx.annotation.OptIn
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil3.compose.AsyncImage
import coil3.gif.AnimatedImageDecoder
import coil3.request.ImageRequest
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.serverhub.HubServer
import com.movtery.zalithlauncher.path.GLOBAL_CLIENT
import com.movtery.zalithlauncher.utils.logging.Logger
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.abs

private const val TAG = "ServerBanner"

/** Batas video banner yang diputar bersamaan: decoder HP terbatas */
private const val MAX_PLAYERS = 6
private var activePlayers by mutableIntStateOf(0)

private const val MAX_VIDEO_BYTES = 8 * 1024 * 1024
private const val MAX_CACHE_BYTES = 80L * 1024 * 1024

private fun isVideo(url: String): Boolean =
    url.substringBefore('?').let { it.endsWith(".mp4", true) || it.endsWith(".webm", true) }

private fun isAnimated(url: String): Boolean =
    isVideo(url) || url.substringBefore('?').let { it.endsWith(".gif", true) || it.endsWith(".webp", true) }

/**
 * Banner server: video/gambar dari sumbernya, atau banner otomatis bergerak bila tidak ada.
 *
 * @param bottomInset ruang di bawah yang tertutup panel info (gaya Futuristik)
 */
@Composable
fun ServerBanner(
    server: HubServer,
    modifier: Modifier = Modifier,
    bottomInset: Int = 0
) {
    val url = server.bannerUrl
    //0 = media belum tampil, selain itu lebar / tinggi media
    var mediaRatio by remember(url) { mutableFloatStateOf(0f) }

    BoxWithConstraints(modifier = modifier.clipToBounds()) {
        val boxRatio = maxWidth / (maxHeight - bottomInset.dp).coerceAtLeast(1.dp)
        //Banner yang jauh lebih lebar dari kotaknya ditampilkan utuh, tidak dipotong
        val fit = mediaRatio > boxRatio * 1.35f
        AutoBanner(server, showName = mediaRatio == 0f, bottomInset = bottomInset)

        val mediaModifier = if (fit) Modifier.fillMaxSize().padding(bottom = bottomInset.dp)
        else Modifier.fillMaxSize()
        when {
            url == null -> Unit
            isVideo(url) -> VideoBanner(url, fit, mediaModifier) { mediaRatio = it }
            else -> {
                val context = LocalContext.current
                val request = remember(url) {
                    ImageRequest.Builder(context)
                        .data(url)
                        .apply {
                            //WebP bergerak butuh decoder Android 9+
                            if (Build.VERSION.SDK_INT >= 28) decoderFactory(AnimatedImageDecoder.Factory())
                        }
                        .build()
                }
                AsyncImage(
                    model = request,
                    contentDescription = null,
                    contentScale = if (fit) ContentScale.Fit else ContentScale.Crop,
                    modifier = mediaModifier,
                    onSuccess = { state ->
                        val image = state.result.image
                        if (image.width > 0 && image.height > 0) {
                            mediaRatio = image.width.toFloat() / image.height
                        }
                    }
                )
            }
        }

        val label = when {
            url == null -> stringResource(R.string.server_hub_banner_auto)
            isAnimated(url) -> "▶ " + stringResource(R.string.server_hub_banner_animated)
            else -> null
        }
        label?.let {
            Text(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(5.dp)
                    .background(Color.Black.copy(alpha = 0.65f))
                    .padding(horizontal = 5.dp, vertical = 1.dp),
                text = it,
                color = Color.White,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/** Warna banner otomatis: rata-rata warna ikon server, bila tidak ada dari nama server */
private fun bannerColor(server: HubServer): Color {
    server.iconBytes?.let { bytes ->
        runCatching {
            val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            val pixel = android.graphics.Bitmap.createScaledBitmap(bitmap, 1, 1, true).getPixel(0, 0)
            val hsv = FloatArray(3)
            android.graphics.Color.colorToHSV(pixel, hsv)
            return Color.hsv(hsv[0], hsv[1].coerceIn(0.35f, 0.8f), 0.55f)
        }
    }
    return Color.hsv(abs(server.name.hashCode() % 360).toFloat(), 0.6f, 0.55f)
}

@Composable
private fun AutoBanner(server: HubServer, showName: Boolean, bottomInset: Int) {
    val base = remember(server.id) { bannerColor(server) }
    val dark = remember(base) { Color(base.red * 0.45f, base.green * 0.45f, base.blue * 0.45f) }
    val shift by rememberInfiniteTransition(label = "banner").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4500, easing = LinearEasing), RepeatMode.Reverse),
        label = "shift"
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                val start = -size.width + size.width * 2f * shift
                drawRect(
                    Brush.linearGradient(
                        colors = listOf(dark, base, dark),
                        start = Offset(start, 0f),
                        end = Offset(start + size.width, size.height)
                    )
                )
            }
    ) {
        if (showName) {
            Row(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(start = 8.dp, end = 8.dp, bottom = bottomInset.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ServerIcon(server, Modifier.size(26.dp))
                Text(
                    text = server.name,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/** Unduh video sekali ke cache, agar pengulangan tidak memakai kuota lagi */
private suspend fun cachedVideo(context: Context, url: String): Uri = withContext(Dispatchers.IO) {
    val dir = File(context.cacheDir, "server_banners").apply { mkdirs() }
    val file = File(dir, url.hashCode().toUInt().toString(16) + ".mp4")
    if (file.length() > 0) return@withContext Uri.fromFile(file)
    try {
        val response = GLOBAL_CLIENT.get(url)
        val size = response.headers["Content-Length"]?.toLongOrNull()
        if (!response.status.isSuccess() || size == null || size > MAX_VIDEO_BYTES) return@withContext Uri.parse(url)
        val bytes: ByteArray = response.body()
        //Buang banner terlama bila cache sudah terlalu besar
        val old = dir.listFiles().orEmpty().sortedByDescending { it.lastModified() }
        var total = 0L
        old.forEach { total += it.length(); if (total > MAX_CACHE_BYTES) it.delete() }
        val temp = File(dir, file.name + ".tmp")
        temp.writeBytes(bytes)
        temp.renameTo(file)
        Uri.fromFile(file)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Throwable) {
        Logger.warning(TAG, "Failed to cache $url", e)
        Uri.parse(url)
    }
}

/** Video tanpa suara yang berulang; hanya dibuat untuk kartu yang sedang terlihat */
@Composable
private fun VideoBanner(
    url: String,
    fit: Boolean,
    modifier: Modifier,
    onRatio: (Float) -> Unit
) {
    var granted by remember(url) { mutableStateOf(false) }
    var failed by remember(url) { mutableStateOf(false) }

    LaunchedEffect(url) {
        snapshotFlow { activePlayers }.first { it < MAX_PLAYERS }
        activePlayers++
        granted = true
    }
    DisposableEffect(url) {
        onDispose { if (granted) activePlayers-- }
    }

    if (granted && !failed) {
        VideoBannerPlayer(url, fit, modifier, onRatio) {
            failed = true
            onRatio(0f)
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
private fun VideoBannerPlayer(
    url: String,
    fit: Boolean,
    modifier: Modifier,
    onRatio: (Float) -> Unit,
    onError: () -> Unit
) {
    val context = LocalContext.current
    val player = remember(url) {
        ExoPlayer.Builder(context, DefaultRenderersFactory(context).setEnableDecoderFallback(true))
            .build()
            .apply {
                //Jangan decode suara: tidak mengganggu musik launcher
                trackSelectionParameters = trackSelectionParameters.buildUpon()
                    .setTrackTypeDisabled(C.TRACK_TYPE_AUDIO, true)
                    .build()
                repeatMode = Player.REPEAT_MODE_ONE
                volume = 0f
                playWhenReady = true
            }
    }
    val view = remember(player) {
        (LayoutInflater.from(context).inflate(R.layout.player_texture_view, null) as PlayerView).also {
            it.player = player
            //Lapisan penutup bawaan PlayerView hitam; biarkan banner otomatis terlihat selama memuat
            it.setShutterBackgroundColor(android.graphics.Color.TRANSPARENT)
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(player, lifecycleOwner) {
        val listener = object : Player.Listener {
            override fun onVideoSizeChanged(videoSize: VideoSize) {
                if (videoSize.width > 0 && videoSize.height > 0) {
                    onRatio(videoSize.width * videoSize.pixelWidthHeightRatio / videoSize.height)
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                Logger.warning(TAG, "Failed to play $url", error)
                onError()
            }
        }
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> player.playWhenReady = true
                Lifecycle.Event.ON_STOP -> player.playWhenReady = false
                else -> {}
            }
        }
        player.addListener(listener)
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            player.removeListener(listener)
            player.release()
        }
    }

    LaunchedEffect(player) {
        player.setMediaItem(MediaItem.fromUri(cachedVideo(context, url)))
        player.prepare()
    }

    AndroidView(
        modifier = modifier,
        factory = { view },
        update = {
            it.resizeMode = if (fit) AspectRatioFrameLayout.RESIZE_MODE_FIT
            else AspectRatioFrameLayout.RESIZE_MODE_ZOOM
        }
    )
}
