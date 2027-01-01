package com.movtery.zalithlauncher.ui.screens.game.content

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.bridge.ZLNativeInvoker
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformSearchData
import com.movtery.zalithlauncher.game.launch.InGameSession
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.terracotta.Terracotta
import com.movtery.zalithlauncher.ui.AndroidStringText
import com.movtery.zalithlauncher.ui.activities.RestartGameActivity
import com.movtery.zalithlauncher.ui.components.launcherSizeFactor
import com.movtery.zalithlauncher.ui.theme.AlertDialog
import com.movtery.zalithlauncher.ui.theme.LocalNevStyle
import com.movtery.zalithlauncher.ui.theme.ScaledDensity
import com.movtery.zalithlauncher.ui.theme.isBoxy
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

private enum class Look { DEFAULT, FUTURISTIC, CYBER, HERO }

@Composable
private fun currentContentLook(): Look = when {
    LocalNevStyle.current.cyber -> Look.CYBER
    LocalNevStyle.current.futuristic -> Look.FUTURISTIC
    isBoxy() -> Look.HERO
    else -> Look.DEFAULT
}

private fun Look.shape(size: Dp): Shape = when (this) {
    Look.DEFAULT -> RoundedCornerShape(size)
    Look.FUTURISTIC -> RoundedCornerShape(size * 1.6f)
    Look.CYBER -> CutCornerShape(topStart = size, bottomEnd = size)
    Look.HERO -> RoundedCornerShape(0.dp)
}

@Composable
fun InGameContentOverlay(
    state: InGameContentViewModel,
    onMessage: (AndroidStringText) -> Unit
) {
    if (!state.visible) return
    val look = currentContentLook()
    val sizeFactor = launcherSizeFactor(AllSettings.launcherUiScale.state).coerceIn(0.7f, 1f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.35f))
            .blockTouches()
    ) {
        ScaledDensity {
            when (look) {
                Look.DEFAULT -> DefaultLayout(state, sizeFactor, onMessage) { state.requestRestart = true }
                Look.FUTURISTIC -> FuturisticLayout(state, sizeFactor, onMessage) { state.requestRestart = true }
                Look.CYBER -> CyberLayout(state, sizeFactor, onMessage) { state.requestRestart = true }
                Look.HERO -> HeroLayout(state, onMessage) { state.requestRestart = true }
            }
        }
    }

    if (state.requestRestart) {
        val context = LocalContext.current
        AlertDialog(
            onDismissRequest = { state.requestRestart = false },
            title = { Text(stringResource(R.string.ingame_content_restart)) },
            text = { Text(stringResource(R.string.ingame_content_restart_warning)) },
            confirmButton = {
                Chip(look, stringResource(R.string.ingame_content_restart), true) {
                    val account = InGameSession.launchAccount
                    if (account != null) {
                        RestartGameActivity.start(context, state.version, account)
                        Terracotta.setWaiting(false)
                        ZLNativeInvoker.jvmExit(0, false)
                    }
                }
            },
            dismissButton = {
                Chip(look, stringResource(R.string.generic_cancel), false) { state.requestRestart = false }
            }
        )
    }
}

@Composable
private fun Modifier.blockTouches(): Modifier = clickable(
    indication = null,
    interactionSource = remember { MutableInteractionSource() },
    onClick = {}
)

// ---------------- susunan per gaya ----------------

/** Default: laci kanan, empat ubin tab, daftar. */
@Composable
private fun DefaultLayout(
    state: InGameContentViewModel,
    sizeFactor: Float,
    onMessage: (AndroidStringText) -> Unit,
    onRestart: () -> Unit
) {
    val look = Look.DEFAULT
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(10.dp)
                .fillMaxWidth(0.52f * sizeFactor)
                .fillMaxHeight()
                .clip(look.shape(22.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Title(stringResource(R.string.ingame_content_title), Modifier.weight(1f))
                Chip(look, "X", false) { state.visible = false }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ContentTab.entries.forEach { tab ->
                    Chip(look, stringResource(tab.labelRes), state.tab == tab, Modifier.weight(1f)) {
                        state.select(tab)
                    }
                }
            }
            Body(look, state, onMessage, Modifier.weight(1f))
            RestartBar(look, state, onRestart)
        }
    }
}

/** Futuristik: panel di tengah, dok tab di bawah. */
@Composable
private fun FuturisticLayout(
    state: InGameContentViewModel,
    sizeFactor: Float,
    onMessage: (AndroidStringText) -> Unit,
    onRestart: () -> Unit
) {
    val look = Look.FUTURISTIC
    Column(
        modifier = Modifier.fillMaxSize().padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(0.86f * sizeFactor)
                .clip(look.shape(20.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.primary, look.shape(20.dp))
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Title(
                    stringResource(state.tab.labelRes).uppercase(),
                    Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.primary,
                    align = TextAlign.Center
                )
                Chip(look, "X", false) { state.visible = false }
            }
            Body(look, state, onMessage, Modifier.weight(1f))
            RestartBar(look, state, onRestart)
        }
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.primary, CircleShape)
                .padding(5.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ContentTab.entries.forEach { tab ->
                Chip(look, stringResource(tab.labelRes), state.tab == tab, Modifier.width(96.dp)) {
                    state.select(tab)
                }
            }
        }
    }
}

/** Cyber: HUD layar penuh, rail bernomor, inti heksagon di kanan. */
@Composable
private fun CyberLayout(
    state: InGameContentViewModel,
    sizeFactor: Float,
    onMessage: (AndroidStringText) -> Unit,
    onRestart: () -> Unit
) {
    val look = Look.CYBER
    val accent = MaterialTheme.colorScheme.primary
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp)
            .clip(look.shape(28.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(2.dp, accent, look.shape(28.dp))
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                modifier = Modifier.weight(1f),
                text = "NEV " + stringResource(R.string.ingame_content_title).uppercase(),
                color = accent,
                fontSize = 18.sp,
                letterSpacing = 6.sp,
                fontWeight = FontWeight.Bold
            )
            Chip(look, "X", false) { state.visible = false }
        }
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.width(140.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ContentTab.entries.forEachIndexed { index, tab ->
                    Chip(
                        look,
                        "0${index + 1}  " + stringResource(tab.labelRes).uppercase(),
                        state.tab == tab,
                        Modifier.fillMaxWidth().height(44.dp)
                    ) { state.select(tab) }
                }
            }
            Body(look, state, onMessage, Modifier.weight(1f))
            if (sizeFactor > 0.75f) Column(
                modifier = Modifier.width(170.dp).fillMaxHeight().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .border(3.dp, accent, CutCornerShape(30.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(state.pendingMods.toString(), color = accent, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                        Text(stringResource(R.string.ingame_content_waiting), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
                Hint(stringResource(R.string.ingame_content_mod_hint))
                Chip(look, stringResource(R.string.ingame_content_restart), true, Modifier.fillMaxWidth(), onClick = onRestart)
            }
        }
        if (sizeFactor <= 0.75f) RestartBar(look, state, onRestart)
    }
}

/** Hero: layar penuh kotak, rail kiri dengan tombol Kembali. */
@Composable
private fun HeroLayout(
    state: InGameContentViewModel,
    onMessage: (AndroidStringText) -> Unit,
    onRestart: () -> Unit
) {
    val look = Look.HERO
    Row(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .width(150.dp)
                .fillMaxHeight()
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Title(stringResource(R.string.ingame_content_title).uppercase(), Modifier.padding(horizontal = 14.dp))
            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ContentTab.entries.forEach { tab ->
                    Chip(
                        look,
                        stringResource(tab.labelRes).uppercase(),
                        state.tab == tab,
                        Modifier.fillMaxWidth().height(42.dp)
                    ) { state.select(tab) }
                }
            }
            Chip(
                look,
                stringResource(R.string.ingame_content_back).uppercase(),
                false,
                Modifier.fillMaxWidth().padding(horizontal = 12.dp)
            ) { state.visible = false }
        }
        Column(
            modifier = Modifier.weight(1f).fillMaxHeight().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Title(stringResource(state.tab.labelRes).uppercase())
            Body(look, state, onMessage, Modifier.weight(1f))
            RestartBar(look, state, onRestart)
        }
    }
}

// ---------------- isi bersama ----------------

@Composable
private fun Title(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurface,
    align: TextAlign = TextAlign.Start
) {
    Text(text = text, modifier = modifier, color = color, fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = align)
}

@Composable
private fun Hint(text: String) {
    Text(text = text, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun Chip(
    look: Look,
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .clip(look.shape(12.dp))
            .background(if (selected) scheme.primary else scheme.surfaceContainerHigh)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) scheme.onPrimary else if (enabled) scheme.onSurface else scheme.onSurfaceVariant
        )
    }
}

@Composable
private fun RestartBar(look: Look, state: InGameContentViewModel, onRestart: () -> Unit) {
    if (state.tab != ContentTab.MOD && state.pendingMods == 0) return
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(modifier = Modifier.weight(1f)) { Hint(stringResource(R.string.ingame_content_mod_hint)) }
        Chip(look, stringResource(R.string.ingame_content_restart), state.pendingMods > 0, onClick = onRestart)
    }
}

@Composable
private fun Body(
    look: Look,
    state: InGameContentViewModel,
    onMessage: (AndroidStringText) -> Unit,
    modifier: Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (state.tab == ContentTab.SKIN) {
            SkinPanel(look, state, onMessage)
        } else {
            SearchPanel(look, state, onMessage)
        }
    }
}

@Composable
private fun ColumnScope.SearchPanel(
    look: Look,
    state: InGameContentViewModel,
    onMessage: (AndroidStringText) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    BasicTextField(
        value = state.query,
        onValueChange = { state.query = it },
        singleLine = true,
        textStyle = TextStyle(color = scheme.onSurface, fontSize = 14.sp),
        cursorBrush = SolidColor(scheme.primary),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { state.search() }),
        modifier = Modifier
            .fillMaxWidth()
            .clip(look.shape(14.dp))
            .background(scheme.surfaceContainerHigh)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        decorationBox = { field ->
            Box {
                if (state.query.isEmpty()) {
                    Text(
                        stringResource(R.string.ingame_content_search, stringResource(state.tab.labelRes)),
                        color = scheme.onSurfaceVariant,
                        fontSize = 14.sp
                    )
                }
                field()
            }
        }
    )
    val error = state.searchError
    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
        when {
            state.searching -> CircularProgressIndicator()
            error != null -> Text(errorText(error), color = scheme.onSurface, textAlign = TextAlign.Center)
            state.results.isEmpty() -> Text(stringResource(R.string.ingame_content_empty), color = scheme.onSurfaceVariant)
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                itemsIndexed(state.results, key = { _, it -> it.platformId() }) { index, data ->
                    ResultRow(look, index, data, state, onMessage)
                }
            }
        }
    }
    if (state.tab == ContentTab.SHADER) Hint(stringResource(R.string.ingame_content_shader_hint))
    if (state.tab == ContentTab.TEXTURE) Hint(stringResource(R.string.ingame_content_texture_hint))
}

@Composable
private fun errorText(text: AndroidStringText): String = when (text) {
    is AndroidStringText.Text -> text.value
    is AndroidStringText.StringRes -> stringResource(text.key, *(text.args ?: emptyArray()))
    else -> stringResource(R.string.ingame_content_search_failed)
}

@Composable
private fun ResultRow(
    look: Look,
    index: Int,
    data: PlatformSearchData,
    state: InGameContentViewModel,
    onMessage: (AndroidStringText) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val id = data.platformId()
    val install = state.states[id] ?: InstallState.NONE
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(look.shape(14.dp))
            .background(scheme.surfaceContainer)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (look == Look.CYBER) {
            Text("%02d".format(index + 1), color = scheme.primary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        AsyncImage(
            model = data.platformIconUrl(),
            contentDescription = null,
            modifier = Modifier.size(36.dp).clip(look.shape(8.dp))
        )
        Text(
            text = data.platformTitle(),
            modifier = Modifier.weight(1f),
            color = scheme.onSurface,
            fontSize = 14.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        val label = when (install) {
            InstallState.NONE -> R.string.ingame_content_install
            InstallState.BUSY -> R.string.ingame_content_installing
            InstallState.INSTALLED ->
                if (state.tab == ContentTab.MOD) R.string.ingame_content_active else R.string.ingame_content_installed
            InstallState.PENDING -> R.string.ingame_content_waiting
        }
        Chip(
            look,
            stringResource(label),
            install == InstallState.NONE,
            enabled = install == InstallState.NONE
        ) { state.install(id, onMessage) }
    }
}

@Composable
private fun ColumnScope.SkinPanel(
    look: Look,
    state: InGameContentViewModel,
    onMessage: (AndroidStringText) -> Unit
) {
    val context = LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) state.importSkin(context.applicationContext, uri, onMessage)
    }
    Row(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        //lemari: kisi skin
        Box(modifier = Modifier.weight(1.2f).fillMaxHeight(), contentAlignment = Alignment.Center) {
            if (state.skins.isEmpty()) {
                Text(
                    stringResource(R.string.ingame_content_no_skin),
                    color = scheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(64.dp),
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(state.skins, key = { it.name }) { file ->
                        val selected = state.selectedSkin == file
                        SkinFigure(
                            file = file,
                            slim = false,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(0.7f)
                                .clip(look.shape(10.dp))
                                .background(scheme.surfaceContainer)
                                .border(2.dp, if (selected) scheme.primary else Color.Transparent, look.shape(10.dp))
                                .clickable { state.selectedSkin = file }
                                .padding(6.dp)
                        )
                    }
                }
            }
        }
        //pratinjau
        state.selectedSkin?.let {
            SkinFigure(it, state.slim, Modifier.weight(0.8f).fillMaxHeight().padding(8.dp))
        }
        //aksi
        Column(
            modifier = Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Hint(stringResource(R.string.ingame_content_arm_model))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Chip(look, stringResource(R.string.ingame_content_arm_classic), !state.slim, Modifier.weight(1f)) { state.slim = false }
                Chip(look, stringResource(R.string.ingame_content_arm_slim), state.slim, Modifier.weight(1f)) { state.slim = true }
            }
            Chip(look, stringResource(R.string.ingame_content_import_png), false, Modifier.fillMaxWidth()) {
                picker.launch("image/png")
            }
            Chip(
                look,
                stringResource(R.string.ingame_content_apply_skin),
                state.selectedSkin != null,
                Modifier.fillMaxWidth(),
                enabled = state.selectedSkin != null && !state.applying
            ) { state.applySkin(onMessage) }
            Hint(stringResource(R.string.ingame_content_skin_hint))
            Chip(look, stringResource(R.string.ingame_content_restart), false, Modifier.fillMaxWidth()) {
                state.requestRestart = true
            }
        }
    }
}

/** Tampak depan skin, digambar langsung dari PNG. */
@Composable
private fun SkinFigure(file: File, slim: Boolean, modifier: Modifier) {
    val image by produceState<ImageBitmap?>(null, file) {
        value = withContext(Dispatchers.IO) {
            BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
        }
    }
    Canvas(modifier = modifier) {
        val img = image ?: return@Canvas
        val unit = minOf(size.width / 16f, size.height / 32f)
        val left = (size.width - unit * 16f) / 2f
        val top = (size.height - unit * 32f) / 2f
        val scale = img.width / 64f
        val modern = img.height >= img.width

        fun part(sx: Int, sy: Int, w: Int, h: Int, x: Float, y: Float) {
            drawImage(
                image = img,
                srcOffset = IntOffset((sx * scale).toInt(), (sy * scale).toInt()),
                srcSize = IntSize((w * scale).toInt(), (h * scale).toInt()),
                dstOffset = IntOffset((left + x * unit).toInt(), (top + y * unit).toInt()),
                dstSize = IntSize((w * unit).toInt(), (h * unit).toInt()),
                filterQuality = FilterQuality.None
            )
        }

        val arm = if (slim) 3 else 4
        part(8, 8, 8, 8, 4f, 0f)
        part(40, 8, 8, 8, 4f, 0f)
        part(20, 20, 8, 12, 4f, 8f)
        part(44, 20, arm, 12, 4f - arm, 8f)
        if (modern) part(36, 52, arm, 12, 12f, 8f) else part(44, 20, arm, 12, 12f, 8f)
        part(4, 20, 4, 12, 4f, 20f)
        if (modern) part(20, 52, 4, 12, 8f, 20f) else part(4, 20, 4, 12, 8f, 20f)
    }
}
