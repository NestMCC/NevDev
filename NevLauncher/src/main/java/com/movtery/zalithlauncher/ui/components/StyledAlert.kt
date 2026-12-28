/*
 * Nev Launcher
 * Jendela pemberitahuan khas gaya Futuristik (medali bercincin) dan Hero (kotak terbelah).
 */

package com.movtery.zalithlauncher.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.ui.theme.Dialog
import com.movtery.zalithlauncher.ui.theme.NevRed

/**
 * @param hero true = kotak terbelah (Hero), false = medali bercincin (Futuristik)
 */
@Composable
internal fun StyledAlertDialog(
    hero: Boolean,
    title: String,
    onDismissRequest: () -> Unit,
    confirmText: String,
    onConfirm: () -> Unit,
    dismissText: String?,
    onDismiss: (() -> Unit)?,
    content: @Composable () -> Unit
) {
    val success = title == stringResource(R.string.download_install_success_title)
    val icon = if (success) R.drawable.ic_check else R.drawable.ic_info_filled

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        DesignCanvas(modifier = Modifier.fillMaxSize()) {
            //latar di belakang panel: ketuk untuk menutup
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() },
                        onClick = onDismissRequest
                    )
            )
            val body: @Composable () -> Unit = {
                val scroll = rememberScrollState()
                CompositionLocalProvider(
                    LocalContentColor provides NevRed.Muted,
                    LocalTextStyle provides MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 19.sp,
                        textAlign = if (hero) TextAlign.Start else TextAlign.Center
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 220.dp)
                            .verticalScrollWithBar(state = scroll),
                        horizontalAlignment = if (hero) Alignment.Start else Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        content()
                    }
                }
            }
            val buttons: @Composable () -> Unit = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val shape = if (hero) androidx.compose.ui.graphics.RectangleShape else RoundedCornerShape(50)
                    if (dismissText != null && onDismiss != null) {
                        KitButton(
                            modifier = Modifier.weight(1f).height(if (hero) 64.dp else 74.dp),
                            text = dismissText,
                            onClick = onDismiss,
                            shape = shape,
                            border = NevRed.OutlineBright
                        )
                    }
                    KitButton(
                        modifier = Modifier.weight(1f).height(if (hero) 64.dp else 74.dp),
                        text = if (hero) confirmText.uppercase() else confirmText,
                        onClick = onConfirm,
                        shape = shape,
                        background = if (hero) Color.White else MaterialTheme.colorScheme.primary,
                        content = if (hero) Color.Black else MaterialTheme.colorScheme.onPrimary,
                        size = 20.sp,
                        spacing = if (hero) 4.sp else 0.sp
                    )
                }
            }
            //sentuhan pada panel tidak menutup jendela
            val block = Modifier.pointerInput(Unit) {}
            val primary = MaterialTheme.colorScheme.primary
            val onPrimary = MaterialTheme.colorScheme.onPrimary
            val outline = NevRed.Outline

            if (hero) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .width(1100.dp)
                        .heightIn(min = 320.dp)
                        .then(block)
                        .background(NevRed.PanelDeep)
                        .drawBehind { drawRect(primary, size = Size(316.dp.toPx(), size.height)) }
                        .border(2.dp, outline)
                ) {
                    Box(
                        modifier = Modifier.align(Alignment.CenterStart).size(316.dp, 320.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            modifier = Modifier.size(180.dp),
                            painter = painterResource(icon),
                            contentDescription = null,
                            tint = onPrimary
                        )
                    }
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(start = 356.dp, end = 30.dp, top = 30.dp, bottom = 26.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = stringResource(if (success) R.string.styled_alert_done else R.string.styled_alert_info).uppercase(),
                            fontSize = 14.sp,
                            letterSpacing = 5.sp,
                            fontWeight = FontWeight.Bold,
                            color = NevRed.AccentText
                        )
                        Text(
                            text = title.uppercase(),
                            fontSize = 46.sp,
                            lineHeight = 50.sp,
                            fontWeight = FontWeight.Black,
                            color = NevRed.OnPanel
                        )
                        body()
                        buttons()
                    }
                }
            } else {
                Box(modifier = Modifier.align(Alignment.Center).width(660.dp)) {
                    Column(
                        modifier = Modifier
                            .padding(top = 108.dp)
                            .fillMaxWidth()
                            .then(block)
                            .background(kitPanelBrush(), RoundedCornerShape(56.dp))
                            .border(2.dp, NevRed.OutlineBright, RoundedCornerShape(56.dp))
                            .padding(start = 60.dp, end = 60.dp, top = 130.dp, bottom = 36.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = title,
                            fontSize = 36.sp,
                            lineHeight = 42.sp,
                            fontWeight = FontWeight.Black,
                            color = NevRed.OnPanel,
                            textAlign = TextAlign.Center
                        )
                        body()
                        buttons()
                    }
                    //medali dengan dua cincin, menumpang di tepi atas panel
                    val deep = NevRed.PanelDeep
                    Box(
                        modifier = Modifier.align(Alignment.TopCenter).size(216.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCircle(
                                color = outline,
                                style = Stroke(
                                    width = 2.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10.dp.toPx(), 8.dp.toPx()))
                                )
                            )
                            drawCircle(deep, radius = 86.dp.toPx())
                            drawCircle(primary, radius = 86.dp.toPx(), style = Stroke(3.dp.toPx()))
                        }
                        Box(
                            modifier = Modifier.size(120.dp).background(primary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                modifier = Modifier.size(64.dp),
                                painter = painterResource(icon),
                                contentDescription = null,
                                tint = onPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}
