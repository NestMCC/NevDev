package com.movtery.zalithlauncher.ui.screens.content

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.serverhub.HubServer
import com.movtery.zalithlauncher.ui.components.BackgroundCard
import com.movtery.zalithlauncher.ui.components.UiLook
import com.movtery.zalithlauncher.ui.theme.CircleShape
import com.movtery.zalithlauncher.ui.theme.NevCardBorder
import com.movtery.zalithlauncher.ui.theme.NevRed
import com.movtery.zalithlauncher.ui.theme.RoundedCornerShape
import com.movtery.zalithlauncher.ui.theme.isSolidTone

private val GreenOnline = Color(0xFF3DDC84)
private val RedOffline = Color(0xFFE5484D)
private val GreyUnknown = Color(0xFF8A8A8A)

/**
 * Satu server di Server Hub, dengan susunan sendiri per gaya desain.
 * Ketuk kartu/banner untuk bergabung; alamat untuk menyalin; hati untuk favorit.
 */
@Composable
fun ServerHubItem(
    look: UiLook,
    index: Int,
    server: HubServer,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onJoin: () -> Unit,
    onRemove: (() -> Unit)?
) {
    val shape: Shape = when (look) {
        UiLook.CYBER -> CutCornerShape(topStart = 16.dp, bottomEnd = 16.dp)
        UiLook.HERO -> RoundedCornerShape(0.dp)
        UiLook.FUTURISTIC -> RoundedCornerShape(com.movtery.zalithlauncher.ui.theme.nevRectRadius(26.dp, 24.dp))
        else -> RoundedCornerShape(com.movtery.zalithlauncher.ui.theme.nevRectRadius(22.dp, 20.dp))
    }
    val actions: @Composable () -> Unit = { CardActions(isFavorite, onToggleFavorite, onRemove) }

    BackgroundCard(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onJoin),
        influencedByBackground = false,
        shape = shape,
        border = NevCardBorder
    ) {
        when (look) {
            UiLook.HERO -> Row(
                modifier = Modifier.fillMaxWidth().height(80.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Banner(server, onJoin, Modifier.weight(1.1f).fillMaxHeight())
                Spacer(modifier = Modifier.width(10.dp))
                ServerIcon(server, Modifier.size(40.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    NameRow(server)
                    Address(server)
                    Chips(server)
                }
                actions()
            }

            UiLook.FUTURISTIC -> Box(modifier = Modifier.fillMaxWidth().height(124.dp)) {
                Banner(server, onJoin, Modifier.matchParentSize(), bottomInset = 56)
                val panel = RoundedCornerShape(18.dp)
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(6.dp)
                        .fillMaxWidth()
                        .clip(panel)
                        .background(NevRed.PanelDeep.copy(alpha = if (isSolidTone()) 1f else 0.92f))
                        .border(1.dp, NevRed.Outline, panel)
                        .padding(start = 8.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ServerIcon(server, Modifier.size(34.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        NameRow(server)
                        Address(server)
                        Chips(server)
                    }
                    actions()
                }
            }

            UiLook.CYBER -> Column(modifier = Modifier.padding(6.dp)) {
                Banner(
                    server, onJoin,
                    Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .clip(CutCornerShape(topStart = 12.dp, bottomEnd = 12.dp))
                )
                Row(
                    modifier = Modifier.padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = (index + 1).toString().padStart(2, '0'),
                        color = NevRed.AccentText,
                        style = MaterialTheme.typography.titleLarge,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    ServerIcon(server, Modifier.size(34.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        NameRow(server, uppercase = true)
                        Address(server)
                        Chips(server)
                    }
                    actions()
                }
            }

            else -> Column {
                Banner(server, onJoin, Modifier.fillMaxWidth().height(68.dp))
                Row(
                    modifier = Modifier.padding(start = 10.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ServerIcon(server, Modifier.size(40.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        NameRow(server)
                        Address(server)
                        Chips(server)
                    }
                    actions()
                }
            }
        }
    }
}

/** Banner dengan lapisan sentuh di atasnya (tampilan video tidak boleh menelan ketukan) */
@Composable
private fun Banner(
    server: HubServer,
    onJoin: () -> Unit,
    modifier: Modifier,
    bottomInset: Int = 0
) {
    Box(modifier = modifier) {
        ServerBanner(server, Modifier.matchParentSize(), bottomInset)
        Box(modifier = Modifier.matchParentSize().clickable(onClick = onJoin))
    }
}

@Composable
private fun NameRow(server: HubServer, uppercase: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            modifier = Modifier.weight(1f, fill = false),
            text = if (uppercase) server.name.uppercase() else server.name,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(
                    when (server.online) {
                        true -> GreenOnline
                        false -> RedOffline
                        null -> GreyUnknown
                    }
                )
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = when {
                server.online == true && server.maxPlayers > 0 -> "${server.players}/${server.maxPlayers}"
                server.online == true -> stringResource(R.string.server_hub_status_online)
                server.online == false -> stringResource(R.string.server_hub_status_offline)
                else -> stringResource(R.string.server_hub_status_unknown)
            },
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1
        )
    }
}

/** Ketuk alamat server untuk menyalinnya ke clipboard */
@Composable
private fun Address(server: HubServer) {
    val context = LocalContext.current
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .clickable {
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("server", server.address))
                Toast.makeText(context, R.string.generic_copied, Toast.LENGTH_SHORT).show()
            }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            modifier = Modifier.weight(1f, fill = false),
            text = server.address,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Icon(
            modifier = Modifier.padding(start = 6.dp).size(13.dp),
            painter = painterResource(R.drawable.ic_content_copy_filled),
            contentDescription = stringResource(R.string.generic_copy),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun Chips(server: HubServer) {
    val chips = buildList {
        server.edition?.let { add(it) }
        server.version?.takeIf { it.isNotBlank() }?.let { add(it.take(16)) }
        addAll(server.tags.take(3))
    }
    if (chips.isEmpty()) return
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        chips.take(4).forEach { Chip(it) }
    }
}

@Composable
private fun Chip(text: String) {
    Text(
        modifier = Modifier
            .clip(CircleShape)
            .background(NevRed.SurfaceHigh)
            .border(1.dp, NevRed.Outline, CircleShape)
            .padding(horizontal = 8.dp, vertical = 1.dp),
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = NevRed.Muted,
        maxLines = 1
    )
}

@Composable
private fun CardActions(
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onRemove: (() -> Unit)?
) {
    if (onRemove != null) {
        IconButton(onClick = onRemove) {
            Icon(
                painter = painterResource(R.drawable.ic_delete_outlined),
                contentDescription = stringResource(R.string.generic_delete)
            )
        }
    }
    IconButton(onClick = onToggleFavorite) {
        Icon(
            painter = painterResource(
                if (isFavorite) R.drawable.ic_favorite_filled else R.drawable.ic_favorite_outlined
            ),
            contentDescription = stringResource(R.string.server_hub_filter_favorite),
            tint = if (isFavorite) RedOffline else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** Logo server: ikon dari ping atau dari website sumber */
@Composable
internal fun ServerIcon(server: HubServer, size: Modifier) {
    val modifier = size.clip(RoundedCornerShape(8.dp))
    val fallback = painterResource(R.drawable.ic_unknown_icon)
    val model: Any? = server.iconBytes ?: server.iconUrl
    if (model != null) {
        val context = LocalContext.current
        //Ikon dari ping berupa byte: beri kunci cache agar tidak di-decode ulang tiap digulir
        val request = remember(server.id, model) {
            ImageRequest.Builder(context)
                .data(model)
                .apply { if (server.iconBytes != null) memoryCacheKey("server-icon:${server.id}:${server.iconBytes.size}") }
                .build()
        }
        AsyncImage(
            model = request,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            placeholder = fallback,
            error = fallback,
            modifier = modifier
        )
    } else {
        Image(
            painter = fallback,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    }
}
