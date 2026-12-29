package com.movtery.zalithlauncher.ui.screens.content

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import coil3.decode.BitmapFactoryDecoder
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.view.LayoutInflater
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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

/** Batas banner yang bergerak bersamaan */
private const val MAX_PLAYERS = 2
private var activePlayers by mutableIntStateOf(0)

private const val MAX_VIDEO_BYTES = 8 * 1024 * 1024
private const val MAX_CACHE_BYTES = 80L * 1024 * 1024

private fun isVideo(url: String): Boolean =
    url.substringBefore('?').let { it.endsWith(".mp4", true) || it.endsWith(".webm", true) }

private fun isAnimated(url: String): Boolean =
    isVideo(url) || url.substringBefore('?').let { it.endsWith(".gif", true) || it.endsWith(".webp", true) }

/** Bernilai true selama daftar server sedang digulir */
internal val LocalBannerScrolling = staticCompositionLocalOf<() -> Boolean> { { false } }

/**
 * Banner server: video/gambar dari sumbernya, atau banner otomatis bila tidak ada.
 * Hanya [MAX_PLAYERS] banner yang bergerak sekaligus; sisanya gambar diam agar ringan.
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
    var boxRatio by remember { mutableFloatStateOf(0f) }
    val insetPx = with(LocalDensity.current) { bottomInset.dp.toPx() }

    Box(
        modifier = modifier
            .clipToBounds()
            .onSizeChanged { boxRatio = it.width / (it.height - insetPx).coerceAtLeast(1f) }
    ) {
        //Banner yang jauh lebih lebar dari kotaknya ditampilkan utuh, tidak dipotong
        val fit = boxRatio > 0f && mediaRatio > boxRatio * 1.35f
        AutoBanner(server, showName = mediaRatio == 0f, bottomInset = bottomInset)

        val mediaModifier = if (fit) Modifier.fillMaxSize().padding(bottom = bottomInset.dp)
        else Modifier.fillMaxSize()
        when {
            url == null -> Unit
            isVideo(url) -> VideoBanner(url, fit, mediaModifier) { mediaRatio = it }
            else -> ImageBanner(url, fit, mediaModifier) { mediaRatio = it }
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

/**
 * Jatah bergerak: diberikan saat daftar diam, dilepas saat kartunya keluar layar
 */
@Composable
private fun rememberPlaySlot(key: String): Boolean {
    val scrolling = LocalBannerScrolling.current()
    var granted by remember(key) { mutableStateOf(false) }
    LaunchedEffect(key, scrolling) {
        if (!scrolling && !granted) {
            delay(400)
            snapshotFlow { activePlayers }.first { it < MAX_PLAYERS }
            activePlayers++
            granted = true
        }
    }
    DisposableEffect(key) {
        onDispose { if (granted) activePlayers-- }
    }
    return granted
}

/** Gambar: bergerak bila mendapat jatah, selain itu hanya bingkai pertamanya */
@Composable
private fun ImageBanner(
    url: String,
    fit: Boolean,
    modifier: Modifier,
    onRatio: (Float) -> Unit
) {
    val playing = isAnimated(url) && rememberPlaySlot(url)
    val context = LocalContext.current
    val request = remember(url, playing) {
        ImageRequest.Builder(context)
            .data(url)
            .memoryCacheKey(if (playing) "$url#anim" else "$url#still")
            .apply {
                when {
                    !playing -> decoderFactory(BitmapFactoryDecoder.Factory())
                    //WebP bergerak butuh decoder Android 9+
                    Build.VERSION.SDK_INT >= 28 -> decoderFactory(AnimatedImageDecoder.Factory())
                }
            }
            .build()
    }
    AsyncImage(
        model = request,
        contentDescription = null,
        contentScale = if (fit) ContentScale.Fit else ContentScale.Crop,
        modifier = modifier,
        onSuccess = { state ->
            val image = state.result.image
            if (image.width > 0 && image.height > 0) {
                onRatio(image.width.toFloat() / image.height)
            }
        }
    )
}

private val bannerColors = HashMap<String, Color>()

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
    val base = remember(server.id) { bannerColors.getOrPut(server.id) { bannerColor(server) } }
    val dark = remember(base) { Color(base.red * 0.45f, base.green * 0.45f, base.blue * 0.45f) }
    val brush = remember(base, dark) { Brush.linearGradient(listOf(dark, base, dark)) }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brush)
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

private val posters = LruCache<String, ImageBitmap>(48)
private val posterGate = Semaphore(2)

/** Bingkai pertama video (dikecilkan), untuk kartu yang tidak sedang diputar */
private suspend fun videoPoster(context: Context, url: String): ImageBitmap? = posterGate.withPermit {
    posters.get(url) ?: withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "server_banners").apply { mkdirs() }
        val name = url.hashCode().toUInt().toString(16)
        val still = File(dir, "$name.jpg")
        runCatching {
            BitmapFactory.decodeFile(still.absolutePath) ?: MediaMetadataRetriever().run {
                try {
                    val video = File(dir, "$name.mp4")
                    if (video.length() > 0) setDataSource(video.absolutePath)
                    else setDataSource(url, emptyMap<String, String>())
                    getFrameAtTime(0)?.let { frame ->
                        val width = minOf(frame.width, 480)
                        val small = Bitmap.createScaledBitmap(frame, width, (frame.height * width / frame.width).coerceAtLeast(1), true)
                        still.outputStream().use { small.compress(Bitmap.CompressFormat.JPEG, 80, it) }
                        small
                    }
                } finally {
                    release()
                }
            }
        }.getOrNull()?.asImageBitmap()
    }?.also { posters.put(url, it) }
}

/** Video tanpa suara yang berulang; kartu tanpa jatah hanya menampilkan bingkai pertamanya */
@Composable
private fun VideoBanner(
    url: String,
    fit: Boolean,
    modifier: Modifier,
    onRatio: (Float) -> Unit
) {
    val context = LocalContext.current
    val scrolling = LocalBannerScrolling.current()
    var poster by remember(url) { mutableStateOf(posters.get(url)) }
    var failed by remember(url) { mutableStateOf(false) }

    LaunchedEffect(url, scrolling) {
        if (poster == null && !scrolling) {
            delay(250)
            poster = videoPoster(context, url)
        }
    }
    poster?.let { image ->
        LaunchedEffect(image) { onRatio(image.width.toFloat() / image.height) }
        Image(
            bitmap = image,
            contentDescription = null,
            contentScale = if (fit) ContentScale.Fit else ContentScale.Crop,
            modifier = modifier
        )
    }

    if (!failed && rememberPlaySlot(url)) {
        VideoBannerPlayer(url, fit, modifier, onRatio) { failed = true }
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

    //Jeda selama daftar digulir
    val scrolling = LocalBannerScrolling.current()
    LaunchedEffect(player, scrolling) { player.playWhenReady = !scrolling }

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
