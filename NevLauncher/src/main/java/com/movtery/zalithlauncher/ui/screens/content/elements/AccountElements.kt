/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.movtery.zalithlauncher.ui.screens.content.elements
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.drawBehind
import com.movtery.zalithlauncher.ui.components.cyberDashLine
import com.movtery.zalithlauncher.ui.components.CyberHexShape
import com.movtery.zalithlauncher.ui.components.CyberSlantShape
import com.movtery.zalithlauncher.ui.components.CyberSlantButton
import androidx.compose.foundation.horizontalScroll
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.style.TextAlign
import com.movtery.zalithlauncher.ui.components.TintIcon
import com.movtery.zalithlauncher.ui.components.IconTint
import com.movtery.zalithlauncher.ui.components.DepthTile
import com.movtery.zalithlauncher.ui.components.CyberButton
import com.movtery.zalithlauncher.ui.components.CyberPanel
import com.movtery.zalithlauncher.ui.components.CyberHeader
import com.movtery.zalithlauncher.ui.components.CyberDialog
import com.movtery.zalithlauncher.ui.theme.NevGradientSurface

import com.movtery.zalithlauncher.ui.theme.glassAlpha
import com.movtery.zalithlauncher.ui.theme.nevGlow
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.layout.aspectRatio
import com.movtery.zalithlauncher.ui.theme.CircleShape
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import com.movtery.zalithlauncher.ui.theme.NevCardBorder
import com.movtery.zalithlauncher.ui.theme.NevRed
import com.movtery.zalithlauncher.ui.theme.RoundedCornerShape
import androidx.compose.material3.MenuDefaults
import android.content.ClipData
import com.movtery.zalithlauncher.setting.AllSettings
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import com.movtery.zalithlauncher.ui.theme.Button
import androidx.compose.material3.CircularProgressIndicator
import com.movtery.zalithlauncher.ui.theme.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import com.movtery.zalithlauncher.ui.theme.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Transparent
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.movtery.zalithlauncher.ui.theme.nevShape
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.ui.theme.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.graphics.createBitmap
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.petlib.ArmModel
import com.movtery.petlib.PetAnimation
import com.movtery.zalithlauncher.BuildKeys
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.account.Account
import com.movtery.zalithlauncher.game.account.AccountType
import com.movtery.zalithlauncher.game.account.AccountsManager
import com.movtery.zalithlauncher.game.account.accountErrorText
import com.movtery.zalithlauncher.game.account.accountUUID
import com.movtery.zalithlauncher.game.account.auth_server.ElyBy
import com.movtery.zalithlauncher.game.account.auth_server.data.AuthServer
import com.movtery.zalithlauncher.game.account.auth_server.models.AuthResult
import com.movtery.zalithlauncher.game.account.getAccountTypeName
import com.movtery.zalithlauncher.game.account.getUUIDFromUserName
import com.movtery.zalithlauncher.game.account.isLocalAccount
import com.movtery.zalithlauncher.game.account.isMicrosoftAccount
import com.movtery.zalithlauncher.game.account.isSkinChangeAllowed
import com.movtery.zalithlauncher.game.account.wardrobe.CapeLibrary
import com.movtery.zalithlauncher.game.account.wardrobe.EmptyCape
import com.movtery.zalithlauncher.game.account.wardrobe.SkinModelType
import com.movtery.zalithlauncher.game.account.wardrobe.capeLocalRes
import com.movtery.zalithlauncher.game.account.wardrobe.toArmModel
import com.movtery.zalithlauncher.game.account.yggdrasil.PlayerProfile
import com.movtery.zalithlauncher.game.account.yggdrasil.findUsing
import com.movtery.zalithlauncher.game.account.yggdrasil.getFile
import com.movtery.zalithlauncher.path.PathManager
import com.movtery.zalithlauncher.path.URL_MINECRAFT_PURCHASE
import com.movtery.zalithlauncher.ui.AndroidStringText
import com.movtery.zalithlauncher.ui.androidText
import com.movtery.zalithlauncher.ui.components.BaseIconTextButton
import com.movtery.zalithlauncher.ui.components.ButtonPosition
import com.movtery.zalithlauncher.ui.components.IconTextButton
import com.movtery.zalithlauncher.ui.components.ImePanContainer
import com.movtery.zalithlauncher.ui.components.MarqueeText
import com.movtery.zalithlauncher.ui.components.OwnOutlinedTextField
import com.movtery.zalithlauncher.ui.components.PetModelView
import com.movtery.zalithlauncher.ui.components.FutRings
import com.movtery.zalithlauncher.ui.components.FutButton
import com.movtery.zalithlauncher.ui.components.BackgroundCard
import com.movtery.zalithlauncher.ui.components.PositionButton
import com.movtery.zalithlauncher.ui.components.PositionFilledTonalButton
import com.movtery.zalithlauncher.ui.components.RadioCard
import com.movtery.zalithlauncher.ui.components.SimpleAlertDialog
import com.movtery.zalithlauncher.ui.components.SimpleListDialog
import com.movtery.zalithlauncher.ui.components.SingleLineTextCheck
import com.movtery.zalithlauncher.ui.components.fadeEdge
import com.movtery.zalithlauncher.ui.components.rememberDialogMaxHeight
import com.movtery.zalithlauncher.ui.components.verticalScrollWithBar
import com.movtery.zalithlauncher.ui.screens.content.elements.ChangeSkin.SkinModel
import com.movtery.zalithlauncher.ui.screens.main.control_editor.InfoLayoutTextItem
import com.movtery.zalithlauncher.ui.theme.cardColor
import com.movtery.zalithlauncher.ui.theme.itemColor
import com.movtery.zalithlauncher.ui.theme.onCardColor
import com.movtery.zalithlauncher.ui.theme.onItemColor
import com.movtery.zalithlauncher.utils.animation.getAnimateTween
import com.movtery.zalithlauncher.utils.logging.Logger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.util.regex.Pattern
import kotlin.math.roundToInt

private const val TAG = "AccountElements"

/** 账号登录菜单操作状态 */
sealed interface LoginMenuOperation {
    data object None : LoginMenuOperation

    /** 呼出登陆账号菜单，将所有登录方式放到一个对话框中展示 */
    data object Login : LoginMenuOperation
}

/**
 * 微软登录的操作状态
 */
sealed interface MicrosoftLoginOperation {
    data object None : MicrosoftLoginOperation

    /** 微软账号相关提示Dialog流程 */
    data object Tip : MicrosoftLoginOperation

    /** 选择微软登录验证方式的Dialog流程 */
    data object SelectBrowser : MicrosoftLoginOperation
}

/**
 * 离线登陆的操作状态
 */
sealed interface LocalLoginOperation {
    data object None : LocalLoginOperation

    /** 编辑用户名流程 */
    data object Edit : LocalLoginOperation

    /** 创建账号流程 */
    data class Create(val userName: String, val userUUID: String?) : LocalLoginOperation

    /** 警告非法用户名流程 */
    data class Alert(val userName: String, val userUUID: String?) : LocalLoginOperation
}

/**
 * 添加认证服务器时的状态
 */
sealed interface ServerOperation {
    data object None : ServerOperation
    /** 添加认证服务器对话框 */
    data object AddNew : ServerOperation
    /** 删除认证服务器对话框 */
    data class Delete(val server: AuthServer) : ServerOperation
    data class OnThrowable(val throwable: Throwable) : ServerOperation
}

/**
 * 账号操作的状态
 */
sealed interface AccountOperation {
    data object None : AccountOperation
    data class Delete(val account: Account) : AccountOperation
    data class OnFailed(val th: Throwable) : AccountOperation

    /** 账号凭据已被服务端拒绝，需要重新登录 */
    data class OnRelogin(
        val account: Account,
        val logging: Boolean = false,
        val error: Throwable? = null
    ) : AccountOperation
}

/**
 * 更换账号皮肤的状态
 */
sealed interface AccountSkinOperation {
    data object None : AccountSkinOperation

    /** 修改皮肤主对话框 */
    data class ChangeSkin(val account: Account) : AccountSkinOperation
}

/**
 * 认证服务器登陆时的状态
 */
sealed interface OtherLoginOperation {
    data object None : OtherLoginOperation

    /** 账号登陆（输入账号密码Dialog）流程 */
    data class OnLogin(val server: AuthServer) : OtherLoginOperation

    /** 登陆失败流程 */
    data class OnFailed(val th: Throwable) : OtherLoginOperation

    /** 账号存在多角色的情况，多角色处理流程 */
    data class SelectRole(
        val profiles: List<AuthResult.AvailableProfiles>,
        val selected: (AuthResult.AvailableProfiles) -> Unit
    ) : OtherLoginOperation
}

@Composable
fun PlayerFace(
    modifier: Modifier = Modifier,
    account: Account,
    avatarSize: Dp = 64.dp,
    refreshKey: Any? = null
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val refreshWardrobe by AccountsManager.refreshWardrobe.collectAsStateWithLifecycle()
    val avatarBitmap by produceState<ImageBitmap?>(null, account, refreshKey, refreshWardrobe, density) {
        value = withContext(Dispatchers.IO) {
            getSkinAvatarFromAccount(
                context = context,
                account = account,
                size = avatarSize,
                density = density
            ).asImageBitmap()
        }
    }

    val avatar = avatarBitmap
    if (avatar != null) {
        Image(
            modifier = modifier.size(avatarSize),
            bitmap = avatar,
            contentDescription = null
        )
    } else {
        Spacer(modifier = modifier.size(avatarSize))
    }
}

@Composable
fun AccountItem(
    modifier: Modifier = Modifier,
    currentAccount: Account?,
    account: Account,
    avatarSize: Dp = 46.dp,
    color: Color = itemColor(),
    contentColor: Color = onItemColor(),
    enabled: Boolean = true,
    refreshKey: Any? = null,
    onSelected: (Account) -> Unit = {},
    openChangeSkinDialog: () -> Unit = {},
    onRefreshClick: () -> Unit = {},
    onCopyUUID: () -> Unit = {},
    onDeleteClick: () -> Unit = {}
) {
    val selected = currentAccount?.uniqueUUID == account.uniqueUUID
    val scale = remember { Animatable(initialValue = 0.95f) }
    LaunchedEffect(Unit) {
        scale.animateTo(targetValue = 1f, animationSpec = getAnimateTween())
    }
    NevGradientSurface(
        modifier = modifier.graphicsLayer(scaleY = scale.value, scaleX = scale.value),
        color = color,
        contentColor = contentColor,
        shape = MaterialTheme.shapes.large,
        border = com.movtery.zalithlauncher.ui.theme.boxyBorder(),
        onClick = {
            if (selected || !enabled) return@NevGradientSurface
            onSelected(account)
        },
        enabled = enabled
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape = MaterialTheme.shapes.large)
                .padding(all = 8.dp)
        ) {
            RadioButton(
                selected = selected,
                onClick = {
                    if (selected || !enabled) return@RadioButton
                    onSelected(account)
                },
                enabled = enabled
            )
            PlayerFace(
                modifier = Modifier.align(Alignment.CenterVertically),
                account = account,
                avatarSize = avatarSize,
                refreshKey = refreshKey
            )
            Spacer(modifier = Modifier.width(18.dp))
            Column(
                modifier = Modifier
                    .align(Alignment.CenterVertically)
                    .weight(1f)
            ) {
                Text(text = account.username)
                Text(
                    text = getAccountTypeName(account),
                    style = MaterialTheme.typography.labelMedium
                )
            }
            Row {
                //刷新
                IconButton(
                    onClick = onRefreshClick,
                    enabled = account.accountType != AccountType.LOCAL.tag
                ) {
                    Icon(
                        modifier = Modifier.size(24.dp),
                        painter = painterResource(R.drawable.ic_refresh),
                        contentDescription = stringResource(R.string.generic_refresh)
                    )
                }

                //更多操作
                var menuExpanded by remember { mutableStateOf(false) }
                Box {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(
                            modifier = Modifier.size(24.dp),
                            painter = painterResource(R.drawable.ic_more_vert),
                            contentDescription = stringResource(R.string.generic_more)
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        shape = RoundedCornerShape(22.dp),
                        containerColor = NevRed.PanelDeep,
                        tonalElevation = 0.dp,
                        shadowElevation = 14.dp,
                        border = NevCardBorder,
                    ) {
                        //warna menu: teks terang, ikon merah menyala, "Hapus" merah tegas
                        val itemColors = MenuDefaults.itemColors(
                            textColor = NevRed.OnPanel,
                            leadingIconColor = NevRed.GradientStart,
                            disabledTextColor = NevRed.Muted.copy(alpha = 0.5f),
                            disabledLeadingIconColor = NevRed.Muted.copy(alpha = 0.4f)
                        )
                        val deleteColors = MenuDefaults.itemColors(
                            textColor = NevRed.DangerContent,
                            leadingIconColor = NevRed.DangerContent
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.account_wardrobe)) },
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(R.drawable.ic_checkroom),
                                    contentDescription = null
                                )
                            },
                            enabled = account.isSkinChangeAllowed(),
                            colors = itemColors,
                            onClick = {
                                menuExpanded = false
                                openChangeSkinDialog()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.account_local_uuid_copy)) },
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(R.drawable.ic_copy_all_outlined),
                                    contentDescription = null
                                )
                            },
                            colors = itemColors,
                            onClick = {
                                menuExpanded = false
                                onCopyUUID()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.generic_delete)) },
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(R.drawable.ic_delete_outlined),
                                    contentDescription = null
                                )
                            },
                            colors = deleteColors,
                            onClick = {
                                menuExpanded = false
                                onDeleteClick()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LoginMenuDialog(
    onDismissRequest: () -> Unit,
    onMicrosoftLogin: () -> Unit,
    onLocalLogin: () -> Unit,
    authServers: List<AuthServer>,
    onAuthServerLogin: (server: AuthServer) -> Unit,
    onAddAuthServer: () -> Unit,
    onDeleteAuthServer: (server: AuthServer) -> Unit,
) {
    if (com.movtery.zalithlauncher.ui.theme.LocalNevStyle.current.futuristic) {
        FuturisticLoginMenu(
            onDismissRequest, onMicrosoftLogin, onLocalLogin, authServers,
            onAuthServerLogin, onAddAuthServer, onDeleteAuthServer
        )
        return
    }

    if (com.movtery.zalithlauncher.ui.theme.isModern()) {
        CyberLoginMenu(
            onDismissRequest, onMicrosoftLogin, onLocalLogin, authServers,
            onAuthServerLogin, onAddAuthServer, onDeleteAuthServer
        )
        return
    }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .padding(all = 16.dp)
                .heightIn(max = rememberDialogMaxHeight())
                .fillMaxHeight()
                .fillMaxWidth(0.6f),
            contentAlignment = Alignment.Center
        ) {
            NevGradientSurface(
                modifier = Modifier
                    .padding(all = 6.dp)
                    .fillMaxWidth()
                    .heightIn(max = (maxHeight - 12.dp).coerceAtMost(rememberDialogMaxHeight()))
                    .nevGlow(RoundedCornerShape(28.dp), 16.dp, 0.8f),
                shape = RoundedCornerShape(28.dp),
                color = NevRed.PanelDeep,
                contentColor = NevRed.OnPanel,
                border = NevCardBorder,
                shadowElevation = 0.dp
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState())
                                .padding(vertical = 12.dp)
                                .padding(start = 12.dp, end = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            //微软登录
                            LoginItem(
                                modifier = Modifier.fillMaxWidth(),
                                title = stringResource(R.string.account_type_microsoft),
                                onClick = {
                                    onMicrosoftLogin()
                                    onDismissRequest()
                                }
                            )
                            //离线登录
                            LoginItem(
                                modifier = Modifier.fillMaxWidth(),
                                title = stringResource(R.string.account_type_local),
                                onClick = {
                                    onLocalLogin()
                                    onDismissRequest()
                                }
                            )
                        }

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(
                                start = 6.dp,
                                top = 12.dp,
                                end = 12.dp,
                                bottom = 12.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                //Ely.by (bawaan), sejajar di kanan Microsoft
                                LoginItem(
                                    modifier = Modifier.fillMaxWidth(),
                                    title = ElyBy.NAME,
                                    onClick = {
                                        onAuthServerLogin(ElyBy.server)
                                        onDismissRequest()
                                    }
                                )
                            }

                            item {
                                //添加认证服务器
                                InfoLayoutTextItem(
                                    modifier = Modifier.fillMaxWidth(),
                                    title = stringResource(R.string.account_add_new_server_button),
                                    showArrow = true,
                                    onClick = {
                                        onAddAuthServer()
                                        onDismissRequest()
                                    }
                                )
                            }

                            items(authServers.filterNot { ElyBy.isElyBy(it) }) { server ->
                                LoginItem(
                                    title = server.serverName,
                                    icon = {
                                        IconButton(
                                            modifier = Modifier.size(22.dp),
                                            onClick = {
                                                onDeleteAuthServer(server)
                                            }
                                        ) {
                                            Icon(
                                                painter = painterResource(R.drawable.ic_delete_outlined),
                                                contentDescription = stringResource(R.string.generic_delete)
                                            )
                                        }
                                    },
                                    onClick = {
                                        onAuthServerLogin(server)
                                        onDismissRequest()
                                    }
                                )
                            }
                        }
                    }

                    Button(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .padding(bottom = 8.dp),
                        onClick = onDismissRequest
                    ) {
                        Text(stringResource(R.string.generic_close))
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 800, heightDp = 480)
@Composable
private fun PreviewLoginMenuDialog() {
    MaterialExpressiveTheme {
        LoginMenuDialog(
            onDismissRequest = {},
            onMicrosoftLogin = {},
            onLocalLogin = {},
            authServers = emptyList(),
            onAuthServerLogin = {},
            onAddAuthServer = {},
            onDeleteAuthServer = {}
        )
    }
}

@Composable
fun LoginItem(
    modifier: Modifier = Modifier,
    title: String,
    icon: @Composable () -> Unit = @Composable {
        Icon(
            modifier = Modifier.size(22.dp),
            painter = painterResource(R.drawable.ic_login),
            contentDescription = null
        )
    },
    onClick: () -> Unit
) {
    InfoLayoutTextItem(
        modifier = modifier,
        title = title,
        icon = icon,
        onClick = onClick
    )
}

@Preview(showBackground = true, widthDp = 400, heightDp = 120)
@Composable
private fun PreviewLoginItem() {
    MaterialExpressiveTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            LoginItem(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(all = 32.dp),
                title = stringResource(R.string.account_type_microsoft),
                onClick = {}
            )
        }
    }
}

@Composable
fun MicrosoftLoginTipDialog(
    onDismissRequest: () -> Unit = {},
    onConfirm: () -> Unit = {},
    openLink: (url: String) -> Unit = {}
) {
    SimpleAlertDialog(
        title = stringResource(R.string.account_supporting_microsoft_tip_title),
        text = {
            Text(
                text = stringResource(R.string.account_supporting_microsoft_tip_link_text),
                style = MaterialTheme.typography.bodyMedium
            )
            FlowRow {
                IconTextButton(
                    onClick = {
                        openLink(URL_MINECRAFT_PURCHASE)
                    },
                    painter = painterResource(R.drawable.ic_link),
                    contentDescription = null,
                    text = stringResource(R.string.account_supporting_microsoft_tip_link_purchase)
                )
                IconTextButton(
                    onClick = {
                        openLink("https://www.minecraft.net/msaprofile/mygames/editprofile")
                    },
                    painter = painterResource(R.drawable.ic_link),
                    contentDescription = null,
                    text = stringResource(R.string.account_supporting_microsoft_tip_link_make_gameid)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.account_supporting_microsoft_tip_hint_t1),
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = buildAnnotatedString {
                    append(stringResource(R.string.account_supporting_microsoft_tip_hint_t2))
                    append(
                        stringResource(
                            R.string.account_supporting_microsoft_tip_hint_t3,
                            BuildKeys.LAUNCHER_NAME
                        )
                    )
                    append(stringResource(R.string.account_supporting_microsoft_tip_hint_t4))
                    append(stringResource(R.string.account_supporting_microsoft_tip_hint_t5))
                    append(stringResource(R.string.account_supporting_microsoft_tip_hint_t6))
                },
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = buildAnnotatedString {
                    append(stringResource(R.string.account_supporting_microsoft_tip_hint_t7))
                    withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                        append(stringResource(R.string.account_supporting_microsoft_tip_hint_t8))
                    }
                },
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmText = stringResource(R.string.account_login),
        onConfirm = onConfirm,
        onCancel = onDismissRequest,
        onDismissRequest = onDismissRequest
    )
}

@Composable
fun MicrosoftLoginMethodDialog(
    onDismissRequest: () -> Unit,
    onSystemBrowser: () -> Unit,
    onInternalBrowser: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismissRequest,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .heightIn(max = rememberDialogMaxHeight())
                .fillMaxHeight(),
            contentAlignment = Alignment.Center
        ) {
            NevGradientSurface(
                modifier = Modifier
                    .padding(all = 6.dp)
                    .heightIn(max = (maxHeight - 12.dp).coerceAtMost(rememberDialogMaxHeight()))
                    .wrapContentHeight(),
                shape = MaterialTheme.shapes.extraLarge,
                border = com.movtery.zalithlauncher.ui.theme.boxyBorder(),
                color = cardColor(false),
                contentColor = onCardColor(),
                shadowElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier.padding(all = 16.dp)
                ) {
                    Text(
                        text = stringResource(R.string.account_supporting_microsoft_tip_title),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = stringResource(R.string.account_microsoft_login_method_summary),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        PositionButton(
                            modifier = Modifier.fillMaxWidth(),
                            position = ButtonPosition.Top,
                            onClick = onSystemBrowser
                        ) {
                            MarqueeText(text = stringResource(R.string.account_microsoft_login_method_system_browser))
                        }
                        PositionFilledTonalButton(
                            modifier = Modifier.fillMaxWidth(),
                            position = ButtonPosition.Middle,
                            onClick = onInternalBrowser
                        ) {
                            MarqueeText(text = stringResource(R.string.account_microsoft_login_method_internal_browser))
                        }
                        PositionFilledTonalButton(
                            modifier = Modifier.fillMaxWidth(),
                            position = ButtonPosition.Bottom,
                            onClick = onDismissRequest
                        ) {
                            MarqueeText(text = stringResource(R.string.generic_cancel))
                        }
                    }
                }
            }
        }
    }
}

private val localNamePattern = Pattern.compile("[^a-zA-Z0-9_]")

@Composable
fun LocalLoginDialog(
    onDismissRequest: () -> Unit,
    onConfirm: (isUserNameInvalid: Boolean, userName: String, userUUID: String?) -> Unit,
    openLink: (url: String) -> Unit
) {
    /** 用户输入的用户名 */
    var userName by rememberSaveable { mutableStateOf("") }

    /** 用户名是否无效 */
    var isUserNameInvalid by rememberSaveable { mutableStateOf(false) }

    /** 用户编辑了UUID */
    var userEditedUUID by rememberSaveable { mutableStateOf(false) }

    /** 用户输入的UUID */
    var userUUID by rememberSaveable { mutableStateOf("") }

    /** 根据用户名生成的待定UUID */
    val pendingUUID = remember(userName) {
        runCatching {
            getUUIDFromUserName(userName).toString()
        }.getOrElse {
            ""
        }.also { uuid ->
            if (!userEditedUUID) userUUID = uuid
        }
    }

    /** 用户UUID是否无效 */
    val isUserUUIDInvalid: Boolean = remember(userUUID) {
        userUUID.isNotEmpty() && runCatching {
            accountUUID(userUUID)
            false
        }.getOrElse {
            true
        }
    }

    var editUUID by rememberSaveable { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(decorFitsSystemWindows = false)
    ) {
        ImePanContainer(
            modifier = Modifier
                .heightIn(max = rememberDialogMaxHeight())
                .fillMaxHeight(),
            contentAlignment = Alignment.Center
        ) {
            NevGradientSurface(
                modifier = Modifier
                    .padding(all = 6.dp)
                    .heightIn(max = (maxHeight - 12.dp).coerceAtMost(rememberDialogMaxHeight()))
                    .wrapContentHeight(),
                shape = MaterialTheme.shapes.extraLarge,
                border = com.movtery.zalithlauncher.ui.theme.boxyBorder(),
                color = cardColor(false),
                contentColor = onCardColor(),
                shadowElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.account_local_create_account),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.size(16.dp))

                    val scrollState = rememberScrollState()
                    Column(
                        modifier = Modifier
                            .fadeEdge(state = scrollState)
                            .weight(1f, fill = false)
                            .verticalScrollWithBar(state = scrollState)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        SingleLineTextCheck(
                            text = userName,
                            onSingleLined = { userName = it }
                        )

                        OwnOutlinedTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = userName,
                            onValueChange = {
                                userName = it
                            },
                            isError = isUserNameInvalid,
                            label = { Text(text = stringResource(R.string.account_label_username)) },
                            supportingText = {
                                val errorText = when {
                                    userName.isEmpty() -> stringResource(R.string.account_supporting_username_invalid_empty)
                                    userName.length <= 2 -> stringResource(R.string.account_supporting_username_invalid_short)
                                    userName.length > 16 -> stringResource(R.string.account_supporting_username_invalid_long)
                                    localNamePattern.matcher(userName)
                                        .find() -> stringResource(R.string.account_supporting_username_invalid_illegal_characters)

                                    else -> ""
                                }.also {
                                    isUserNameInvalid = it.isNotEmpty()
                                }
                                if (isUserNameInvalid) {
                                    Text(text = errorText)
                                }
                            },
                            singleLine = true,
                            shape = MaterialTheme.shapes.large
                        )

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            IconTextButton(
                                onClick = {
                                    openLink(URL_MINECRAFT_PURCHASE)
                                },
                                painter = painterResource(R.drawable.ic_link),
                                contentDescription = null,
                                text = stringResource(R.string.account_supporting_microsoft_tip_link_purchase)
                            )

                            //打开高级设置
                            BaseIconTextButton(
                                onClick = {
                                    editUUID = !editUUID
                                },
                                icon = { iconModifier ->
                                    val rotate by animateFloatAsState(
                                        if (editUUID) 0f
                                        else 180f
                                    )

                                    Icon(
                                        modifier = iconModifier
                                            .size(24.dp)
                                            .rotate(rotate),
                                        painter = painterResource(R.drawable.ic_arrow_drop_up_rounded),
                                        contentDescription = null
                                    )
                                },
                                text = stringResource(R.string.account_advanced)
                            )
                        }

                        //编辑自定义 UUID
                        AnimatedVisibility(
                            visible = editUUID
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Spacer(modifier = Modifier.size(8.dp))

                                SingleLineTextCheck(
                                    text = userUUID,
                                    onSingleLined = { userUUID = it }
                                )

                                OwnOutlinedTextField(
                                    modifier = Modifier.fillMaxWidth(),
                                    value = userUUID,
                                    onValueChange = {
                                        userUUID = it
                                        userEditedUUID = true
                                    },
                                    isError = isUserUUIDInvalid,
                                    label = { Text(text = stringResource(R.string.account_local_uuid)) },
                                    supportingText = {
                                        if (isUserUUIDInvalid) {
                                            Text(text = stringResource(R.string.account_local_uuid_invalid))
                                        }
                                    },
                                    singleLine = true,
                                    shape = MaterialTheme.shapes.large
                                )

                                //关于 UUID 的提示
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = MaterialTheme.shapes.medium
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(all = 8.dp),
                                    ) {
                                        Text(
                                            text = stringResource(R.string.account_local_uuid_tip_1),
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                        Text(
                                            text = stringResource(R.string.account_local_uuid_tip_2),
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                        Text(
                                            text = stringResource(R.string.account_local_uuid_tip_3),
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                        Text(
                                            text = stringResource(R.string.account_local_uuid_tip_4),
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.size(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        com.movtery.zalithlauncher.ui.theme.OutlinedButton(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(50),
                            border = androidx.compose.foundation.BorderStroke(1.5.dp, NevRed.OutlineBright),
                            colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                                contentColor = NevRed.OnPanel
                            ),
                            onClick = onDismissRequest
                        ) {
                            MarqueeText(text = stringResource(R.string.generic_cancel))
                        }
                        Button(
                            modifier = Modifier.weight(1f),
                            onClick = {
                                if (userName.isNotEmpty()) {
                                    if (userUUID.isNotEmpty()) {
                                        runCatching {
                                            val uuid = accountUUID(userUUID)
                                            val uuidString = accountUUID(uuid)
                                            onConfirm(isUserNameInvalid, userName, uuidString)
                                        }
                                    } else {
                                        //如果未填写UUID，则默认使用待定UUID
                                        onConfirm(
                                            isUserNameInvalid,
                                            userName,
                                            pendingUUID.takeIf { it.isNotEmpty() })
                                    }
                                }
                            }
                        ) {
                            MarqueeText(text = stringResource(R.string.generic_confirm))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OtherServerLoginDialog(
    server: AuthServer,
    onRegisterClick: (url: String) -> Unit = {},
    onDismissRequest: () -> Unit = {},
    onConfirm: (email: String, password: String) -> Unit = { _, _ -> }
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    val confirmAction = { //确认操作
        if (email.isNotEmpty() && password.isNotEmpty()) {
            onConfirm(email, password)
        }
    }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(decorFitsSystemWindows = false)
    ) {
        ImePanContainer(
            modifier = Modifier
                .heightIn(max = rememberDialogMaxHeight())
                .fillMaxHeight(),
            contentAlignment = Alignment.Center
        ) {
            NevGradientSurface(
                modifier = Modifier
                    .padding(all = 6.dp)
                    .heightIn(max = (maxHeight - 12.dp).coerceAtMost(rememberDialogMaxHeight()))
                    .wrapContentHeight(),
                shape = MaterialTheme.shapes.extraLarge,
                border = com.movtery.zalithlauncher.ui.theme.boxyBorder(),
                color = cardColor(false),
                contentColor = onCardColor(),
                shadowElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = server.serverName,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.size(16.dp))

                    val scrollState = rememberScrollState()
                    Column(
                        modifier = Modifier
                            .fadeEdge(state = scrollState)
                            .weight(1f, fill = false)
                            .verticalScrollWithBar(state = scrollState)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val passwordFocus = remember { FocusRequester() }
                        val focusManager = LocalFocusManager.current

                        SingleLineTextCheck(
                            text = email,
                            onSingleLined = { email = it }
                        )

                        OwnOutlinedTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = email,
                            onValueChange = {
                                email = it
                            },
                            isError = email.isEmpty(),
                            label = { Text(text = stringResource(R.string.account_label_email)) },
                            supportingText = {
                                if (email.isEmpty()) {
                                    Text(text = stringResource(R.string.account_supporting_email_invalid_empty))
                                }
                            },
                            keyboardOptions = KeyboardOptions.Default.copy(
                                imeAction = ImeAction.Next
                            ),
                            keyboardActions = KeyboardActions(
                                onNext = {
                                    //自动跳到密码输入框，无缝衔接
                                    passwordFocus.requestFocus()
                                }
                            ),
                            singleLine = true,
                            shape = MaterialTheme.shapes.large
                        )

                        Spacer(modifier = Modifier.size(8.dp))
                        /** 是否显示密码 */
                        var showPassword by rememberSaveable { mutableStateOf(false) }

                        SingleLineTextCheck(
                            text = password,
                            onSingleLined = { password = it }
                        )

                        OwnOutlinedTextField(
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(passwordFocus),
                            value = password,
                            onValueChange = {
                                password = it
                            },
                            isError = password.isEmpty(),
                            label = { Text(text = stringResource(R.string.account_label_password)) },
                            visualTransformation = if (showPassword) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            colors = TextFieldDefaults.colors(
                                unfocusedContainerColor = Transparent,
                            ),
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        painter = painterResource(
                                            if (showPassword) {
                                                R.drawable.ic_visibility_outlined
                                            } else {
                                                R.drawable.ic_visibility_off_outlined
                                            }
                                        ),
                                        contentDescription = stringResource(R.string.account_label_password)
                                    )
                                }
                            },
                            supportingText = {
                                if (password.isEmpty()) {
                                    Text(text = stringResource(R.string.account_supporting_password_invalid_empty))
                                }
                            },
                            keyboardOptions = KeyboardOptions.Default.copy(
                                imeAction = ImeAction.Done,
                                keyboardType = KeyboardType.Password
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    //用户按下返回，甚至可以在这里直接进行登陆
                                    focusManager.clearFocus(true)
                                    confirmAction()
                                }
                            ),
                            singleLine = true,
                            shape = MaterialTheme.shapes.large
                        )
                        if (ElyBy.isElyBy(server)) {
                            Text(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp),
                                text = stringResource(R.string.account_elyby_login_hint),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        if (!server.register.isNullOrEmpty()) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.Start
                            ) {
                                IconTextButton(
                                    onClick = {
                                        onRegisterClick(server.register!!)
                                    },
                                    painter = painterResource(R.drawable.ic_link),
                                    contentDescription = null,
                                    text = stringResource(R.string.account_other_login_register)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.size(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        FilledTonalButton(
                            modifier = Modifier.weight(1f),
                            onClick = onDismissRequest
                        ) {
                            MarqueeText(text = stringResource(R.string.generic_cancel))
                        }
                        Button(
                            modifier = Modifier.weight(1f),
                            onClick = confirmAction
                        ) {
                            MarqueeText(text = stringResource(R.string.generic_confirm))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MicrosoftReloginDialog(
    onDismissRequest: () -> Unit,
    onConfirm: () -> Unit
) {
    SimpleAlertDialog(
        title = stringResource(R.string.account_relogin_title),
        text = {
            Text(text = stringResource(R.string.account_relogin_microsoft_message))
        },
        confirmText = stringResource(R.string.account_relogin),
        onConfirm = onConfirm,
        onCancel = onDismissRequest,
        onDismissRequest = onDismissRequest
    )
}

@Composable
fun OtherAccountReloginDialog(
    account: Account,
    logging: Boolean,
    error: Throwable?,
    onDismissRequest: () -> Unit,
    onConfirm: (password: String) -> Unit
) {
    var password by rememberSaveable { mutableStateOf("") }
    var showPassword by rememberSaveable { mutableStateOf(false) }

    Dialog(
        onDismissRequest = { if (!logging) onDismissRequest() },
        properties = DialogProperties(decorFitsSystemWindows = false)
    ) {
        ImePanContainer(
            modifier = Modifier
                .heightIn(max = rememberDialogMaxHeight())
                .fillMaxHeight(),
            contentAlignment = Alignment.Center
        ) {
            NevGradientSurface(
                modifier = Modifier
                    .padding(all = 6.dp)
                    .heightIn(max = (maxHeight - 12.dp).coerceAtMost(rememberDialogMaxHeight()))
                    .wrapContentHeight(),
                shape = MaterialTheme.shapes.extraLarge,
                border = com.movtery.zalithlauncher.ui.theme.boxyBorder(),
                color = cardColor(false),
                contentColor = onCardColor(),
                shadowElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = account.accountType ?: stringResource(R.string.account_relogin_title),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.size(16.dp))

                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        text = stringResource(R.string.account_relogin_password_message, account.username),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.size(12.dp))

                    OwnOutlinedTextField(
                        modifier = Modifier.fillMaxWidth(),
                        value = password,
                        onValueChange = { password = it },
                        enabled = !logging,
                        label = { Text(text = stringResource(R.string.account_label_password)) },
                        visualTransformation = if (showPassword) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        colors = TextFieldDefaults.colors(
                            unfocusedContainerColor = Transparent,
                        ),
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    painter = painterResource(
                                        if (showPassword) {
                                            R.drawable.ic_visibility_outlined
                                        } else {
                                            R.drawable.ic_visibility_off_outlined
                                        }
                                    ),
                                    contentDescription = stringResource(R.string.account_label_password)
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions.Default.copy(
                            imeAction = ImeAction.Done,
                            keyboardType = KeyboardType.Password
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (password.isNotEmpty() && !logging) onConfirm(password)
                            }
                        ),
                        singleLine = true,
                        shape = MaterialTheme.shapes.large
                    )

                    error?.let { th ->
                        Spacer(modifier = Modifier.size(8.dp))
                        AndroidStringText(
                            text = accountErrorText(th),
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.error
                            )
                        )
                    }

                    Spacer(modifier = Modifier.size(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        FilledTonalButton(
                            modifier = Modifier.weight(1f),
                            enabled = !logging,
                            onClick = onDismissRequest
                        ) {
                            MarqueeText(text = stringResource(R.string.generic_cancel))
                        }
                        Button(
                            modifier = Modifier.weight(1f),
                            enabled = !logging && password.isNotEmpty(),
                            onClick = { onConfirm(password) }
                        ) {
                            MarqueeText(text = stringResource(R.string.account_relogin))
                        }
                    }
                }
            }
        }
    }
}

/**
 * 更改皮肤流程需要让 uri 与皮肤模型深度绑定
 * 重置或者确认更改时，能更方便的处理数据
 */
sealed interface ChangeSkin {
    data object None : ChangeSkin

    data class ChangeSkinData(
        val cacheFile: File,
        val data: SkinModel
    ) : ChangeSkin

    /**
     * 重置离线皮肤
     */
    data object ResetSkin : ChangeSkin

    sealed interface SkinModel {
        /** 拒绝选择皮肤模型 */
        data object Rejected : SkinModel
        data class Model(val model: SkinModelType): SkinModel
        /** @return 获取模型类型 */
        fun getModelType(): SkinModelType = when (this) {
            is Rejected -> SkinModelType.STEVE
            is Model -> model
        }

        /** @return 获取模型类型 */
        fun getModelTypeNullable(): SkinModelType? = when (this) {
            is Rejected -> null
            is Model -> model
        }
    }
}

/**
 * 更改披风流程
 */
sealed interface ChangeCape {
    data object None : ChangeCape
    data class ChangeCapeData(
        val cape: PlayerProfile.Cape
    ) : ChangeCape
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun ChangeSkinDialog(
    account: Account,
    availableCapes: List<PlayerProfile.Cape>? = null,
    skinState: ChangeSkin,
    onSkinStateChange: (ChangeSkin) -> Unit,
    capeState: ChangeCape,
    onCapeStateChange: (ChangeCape) -> Unit,
    isImportingSkin: Boolean,
    onSkinPicked: (Uri) -> Unit,
    onDismissRequest: () -> Unit,
    onResetSkin: () -> Unit,
    onApplySkin: (File, SkinModelType) -> Unit,
    onApplyCape: (PlayerProfile.Cape) -> Unit,
    onFetchCapes: () -> Unit,
    onSkinFromSource: (directLink: String, textureUrl: String, skinValue: String, skinSignature: String) -> Unit = { _, _, _, _ -> }
) {
    var showCapeSelector by remember { mutableStateOf(false) }

    var isFetchingCapes by remember { mutableStateOf(false) }

    var currentCapeToLoad by remember { mutableStateOf(EmptyCape) }
    var currentUsingCape by remember { mutableStateOf(EmptyCape) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    //akun offline memakai perpustakaan cape lokal (impor file PNG atau cape bawaan)
    var libraryVersion by remember { mutableStateOf(0) }
    val localCapes by produceState<List<PlayerProfile.Cape>>(emptyList(), libraryVersion) {
        if (account.isLocalAccount()) {
            value = withContext(Dispatchers.IO) {
                CapeLibrary.seedFromAssets(context)
                CapeLibrary.list()
            }
        }
    }

    //tandai cape lokal yang sedang dipakai akun offline
    LaunchedEffect(account.uniqueUUID) {
        if (account.isLocalAccount()) {
            val matched = withContext(Dispatchers.IO) {
                CapeLibrary.findMatching(account.getCapeFile())
            } ?: EmptyCape
            currentUsingCape = matched
            currentCapeToLoad = matched
        }
    }

    val capePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris: List<Uri> ->
        if (uris.isEmpty()) return@rememberLauncherForActivityResult
        scope.launch {
            var imported = 0
            uris.forEach { uri ->
                if (CapeLibrary.importFromUri(context, uri).isSuccess) imported++
            }
            libraryVersion++
            val message = if (imported > 0) {
                context.getString(R.string.account_change_cape_import_success, imported)
            } else {
                context.getString(R.string.account_change_cape_import_invalid)
            }
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(availableCapes) {
        if (account.isMicrosoftAccount()) {
            if (availableCapes != null) {
                isFetchingCapes = false
                val currentUsingCape0 = availableCapes.findUsing() ?: EmptyCape
                currentUsingCape = currentUsingCape0
                currentCapeToLoad = currentUsingCape0
            } else {
                isFetchingCapes = true
                onFetchCapes()
            }
        }
    }

    // 加载披风
    val previewCape by produceState<ByteArray?>(null, currentCapeToLoad, availableCapes, capeState) {
        if (!account.isMicrosoftAccount() && !account.isLocalAccount()) return@produceState

        value = withContext(Dispatchers.IO) {
            if (currentCapeToLoad != EmptyCape) {
                // 列表已加载完成才会走到这里
                runCatching {
                    currentCapeToLoad
                        .getFile(PathManager.DIR_ACCOUNT_CAPE)
                        .inputStream()
                        .use { it.readBytes() }
                }.getOrNull()
            } else if (
                account.getCapeFile().exists() && (
                        (account.isMicrosoftAccount() && availableCapes == null) ||
                                //akun offline: tampilkan cape akun selama belum diganti/dihapus
                                (account.isLocalAccount() && capeState == ChangeCape.None)
                        )
            ) {
                // 列表就绪前若本地有缓存披风则优先显示，列表加载完或切换时更新 ↑
                runCatching {
                    account.getCapeFile()
                        .inputStream()
                        .use { it.readBytes() }
                }.getOrNull()
            } else {
                null
            }
        }
    }

    val skinPicker =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
            uri?.let(onSkinPicked)
        }

    // 皮肤状态变化时重载预览皮肤
    val previewSkin by produceState<ByteArray?>(null, skinState) {
        value = withContext(Dispatchers.IO) {
            when (skinState) {
                ChangeSkin.None -> account.getSkinFile()
                    .takeIf { it.exists() }
                    ?.inputStream()
                    ?.use { it.readBytes() }
                is ChangeSkin.ChangeSkinData -> runCatching {
                    skinState.cacheFile
                        .inputStream()
                        .use { it.readBytes() }
                }.getOrNull()
                ChangeSkin.ResetSkin -> null
            }
        }
    }
    val previewArm = when (skinState) {
        ChangeSkin.None -> account.skinModelType.toArmModel()
        is ChangeSkin.ChangeSkinData -> skinState.data.getModelType().toArmModel()
        ChangeSkin.ResetSkin -> ArmModel.Classic
    }

    val applyChanges: () -> Unit = {
        when (skinState) {
            is ChangeSkin.ChangeSkinData -> {
                onApplySkin(skinState.cacheFile, skinState.data.getModelType())
            }

            is ChangeSkin.ResetSkin -> {
                onResetSkin()
            }

            ChangeSkin.None -> {}
        }

        if (capeState is ChangeCape.ChangeCapeData) {
            onApplyCape(capeState.cape)
        }
    }

    val leftActions: @Composable () -> Unit = {
        //更换皮肤：选择皮肤图片文件
        when (skinState) {
            ChangeSkin.None, ChangeSkin.ResetSkin -> {
                SkinActionRow(
                    modifier = Modifier.fillMaxWidth(),
                    number = 1,
                title = stringResource(R.string.account_change_skin),
                    icon = {
                        if (isImportingSkin) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                modifier = Modifier.size(22.dp),
                                painter = painterResource(R.drawable.ic_upload),
                                contentDescription = null
                            )
                        }
                    },
                    onClick = {
                        skinPicker.launch(arrayOf("image/png"))
                    },
                    enabled = !isImportingSkin
                )
            }

            is ChangeSkin.ChangeSkinData -> {
                val model = skinState.data.getModelTypeNullable()

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.account_change_skin_arm_style),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    //选择样式
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        //粗臂
                        RadioCard(
                            selected = model == SkinModelType.STEVE,
                            enabled = skinState.data !is SkinModel.Rejected,
                            text = stringResource(R.string.account_change_skin_arm_wide),
                            onClick = {
                                onSkinStateChange(
                                    skinState.copy(
                                        data = SkinModel.Model(SkinModelType.STEVE)
                                    )
                                )
                            }
                        )
                        //细臂
                        RadioCard(
                            selected = model == SkinModelType.ALEX,
                            enabled = skinState.data !is SkinModel.Rejected,
                            text = stringResource(R.string.account_change_skin_arm_slim),
                            onClick = {
                                onSkinStateChange(
                                    skinState.copy(
                                        data = SkinModel.Model(SkinModelType.ALEX)
                                    )
                                )
                            }
                        )
                    }
                }
            }
        }

        //cari URL skin di situs MineSkin
        val skinUrlHandler = androidx.compose.ui.platform.LocalUriHandler.current
        SkinActionRow(
            modifier = Modifier.fillMaxWidth(),
            number = 2,
            title = stringResource(R.string.account_skin_get_url),
            icon = {
                Icon(
                    modifier = Modifier.size(22.dp),
                    painter = painterResource(R.drawable.ic_link),
                    contentDescription = null
                )
            },
            onClick = { skinUrlHandler.openUri("https://mineskin.org/id") }
        )
    }

    val rightActions: @Composable () -> Unit = {
        //akun Microsoft (cape yang dimiliki) dan akun offline (perpustakaan cape) bisa ganti cape
        if (account.isMicrosoftAccount() || account.isLocalAccount()) {
            SkinActionRow(
                modifier = Modifier.fillMaxWidth(),
                number = 3,
                title = if (isFetchingCapes) {
                    stringResource(R.string.account_change_cape_fetch_all)
                } else {
                    stringResource(R.string.account_change_cape)
                },
                icon = {
                    if (isFetchingCapes) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            modifier = Modifier.size(22.dp),
                            painter = painterResource(R.drawable.ic_styler),
                            contentDescription = null
                        )
                    }
                },
                onClick = {
                    showCapeSelector = true
                },
                enabled = !isFetchingCapes
            )
        }

        //离线账号重置皮肤
        if (account.isLocalAccount() && account.hasSkinFile && skinState != ChangeSkin.ResetSkin) {
            SkinActionRow(
                modifier = Modifier.fillMaxWidth(),
                number = 4,
                title = stringResource(R.string.generic_reset),
                icon = {
                    Icon(
                        modifier = Modifier.size(22.dp),
                        painter = painterResource(R.drawable.ic_restart_alt),
                        contentDescription = null
                    )
                },
                onClick = {
                    onSkinStateChange(ChangeSkin.ResetSkin)
                }
            )
        }
    }

    val skinActions: @Composable () -> Unit = {
        leftActions()
        rightActions()
    }

    if (com.movtery.zalithlauncher.ui.theme.LocalNevStyle.current.futuristic) {
        //Futuristik: skin di atas panggung, aksi berupa kapsul di kiri dan kanan
        FuturisticDialog(onDismissRequest = onDismissRequest, fillHeight = true) {
            Text(
                text = stringResource(R.string.account_wardrobe),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black
            )
            Row(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                androidx.compose.runtime.CompositionLocalProvider(LocalSkinCapsule provides true) {
                    Column(
                        modifier = Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
                    ) { leftActions() }
                }
                Box(modifier = Modifier.weight(0.9f).fillMaxHeight()) {
                    FutRings(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(70.dp)
                    )
                    PetModelView(
                        modifier = Modifier.fillMaxSize().padding(bottom = 20.dp),
                        skin = previewSkin,
                        cape = previewCape,
                        arm = previewArm,
                        animation = PetAnimation.Walking,
                        animationSpeed = 0.8f,
                        gazeEnabled = false
                    )
                }
                androidx.compose.runtime.CompositionLocalProvider(LocalSkinCapsule provides true) {
                    Column(
                        modifier = Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
                    ) { rightActions() }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FutButton(
                    modifier = Modifier.width(160.dp),
                    text = stringResource(R.string.generic_cancel),
                    onClick = onDismissRequest
                )
                FutButton(
                    modifier = Modifier.width(220.dp),
                    text = stringResource(R.string.generic_confirm),
                    icon = R.drawable.ic_check,
                    primary = true,
                    enabled = skinState != ChangeSkin.None || capeState != ChangeCape.None,
                    onClick = {
                        applyChanges()
                        onDismissRequest()
                    }
                )
            }
        }
    } else if (com.movtery.zalithlauncher.ui.theme.LocalNevStyle.current.cyber) {
        //Cyber: skin seperti hologram di tengah, aksi sebagai simpul di kiri dan kanan
        CyberDialog(onDismissRequest = onDismissRequest) {
            CyberHeader(
                kicker = "LEMARI // " + account.username.uppercase(),
                title = stringResource(R.string.account_wardrobe),
                onClose = onDismissRequest
            )
            Row(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                androidx.compose.runtime.CompositionLocalProvider(LocalSkinNodeSide provides SkinNodeSide.LEFT) {
                    Column(
                        modifier = Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically)
                    ) { leftActions() }
                }
                val ring = NevRed.GradientStart
                Box(
                    modifier = Modifier
                        .weight(0.9f)
                        .fillMaxHeight()
                        .drawBehind {
                            //cincin pijakan hologram
                            val cx = size.width / 2f
                            val cy = size.height - 22.dp.toPx()
                            listOf(1f to 0.9f, 0.72f to 0.6f, 0.45f to 0.4f).forEach { (scale, alpha) ->
                                val rx = size.width * 0.48f * scale
                                drawOval(
                                    color = ring.copy(alpha = alpha),
                                    topLeft = Offset(cx - rx, cy - rx * 0.2f),
                                    size = Size(rx * 2f, rx * 0.4f),
                                    style = Stroke(width = 1.5.dp.toPx())
                                )
                            }
                        }
                ) {
                    PetModelView(
                        modifier = Modifier.fillMaxSize(),
                        skin = previewSkin,
                        cape = previewCape,
                        arm = previewArm,
                        animation = PetAnimation.Walking,
                        animationSpeed = 0.8f,
                        gazeEnabled = false
                    )
                }
                androidx.compose.runtime.CompositionLocalProvider(LocalSkinNodeSide provides SkinNodeSide.RIGHT) {
                    Column(
                        modifier = Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically)
                    ) { rightActions() }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
            ) {
                CyberSlantButton(
                    text = stringResource(R.string.generic_cancel),
                    onClick = onDismissRequest
                )
                CyberSlantButton(
                    text = stringResource(R.string.generic_confirm),
                    primary = true,
                    enabled = skinState != ChangeSkin.None || capeState != ChangeCape.None,
                    onClick = {
                        applyChanges()
                        onDismissRequest()
                    }
                )
            }
        }
    } else if (com.movtery.zalithlauncher.ui.theme.isModern()) {
        val compact = com.movtery.zalithlauncher.ui.theme.isNevDesign()
        CyberDialog(onDismissRequest = onDismissRequest, widthFraction = if (compact) 0.8f else 0.92f) {
            CyberHeader(
                kicker = "LEMARI // " + account.username.uppercase(),
                title = stringResource(R.string.account_wardrobe),
                onClose = onDismissRequest
            )
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CyberPanel(modifier = Modifier.weight(0.8f).fillMaxHeight()) {
                    PetModelView(
                        modifier = Modifier.fillMaxSize(),
                        skin = previewSkin,
                        cape = previewCape,
                        arm = previewArm,
                        animation = PetAnimation.Walking,
                        animationSpeed = 0.8f,
                        gazeEnabled = false
                    )
                }
                Column(
                    modifier = Modifier.weight(1.2f).fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        val tileWidth = (maxWidth - 10.dp) / 2
                        androidx.compose.runtime.CompositionLocalProvider(
                            LocalSkinTileWidth provides tileWidth
                        ) {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                skinActions()
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CyberButton(
                            modifier = Modifier.weight(1f),
                            text = stringResource(R.string.generic_cancel),
                            onClick = onDismissRequest
                        )
                        CyberButton(
                            modifier = Modifier.weight(1f),
                            text = stringResource(R.string.generic_confirm),
                            icon = R.drawable.ic_check,
                            primary = true,
                            enabled = skinState != ChangeSkin.None || capeState != ChangeCape.None,
                            onClick = {
                                applyChanges()
                                onDismissRequest()
                            }
                        )
                    }
                }
            }
        }
    } else {
        Dialog(
            onDismissRequest = onDismissRequest,
            properties = DialogProperties(
                usePlatformDefaultWidth = false
            )
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .padding(all = 16.dp)
                    .heightIn(max = rememberDialogMaxHeight())
                    .fillMaxHeight()
                    .fillMaxWidth(0.6f),
                contentAlignment = Alignment.Center
            ) {
                NevGradientSurface(
                    modifier = Modifier
                        .padding(all = 6.dp)
                        .heightIn(min = (maxHeight * 0.85f).coerceAtMost(rememberDialogMaxHeight()))
                        .heightIn(max = (maxHeight - 12.dp).coerceAtMost(rememberDialogMaxHeight())),
                    shape = nevShape(22.dp),
                    color = NevRed.PanelDeep,
                    contentColor = NevRed.OnPanel,
                    border = NevCardBorder,
                    shadowElevation = 6.dp
                ) {
                    Column(
                        modifier = Modifier
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .weight(1f)
                                    .clip(MaterialTheme.shapes.large)
                                    .background(NevRed.Panel)
                                    .border(1.dp, NevRed.Outline, MaterialTheme.shapes.large),
                                contentAlignment = Alignment.Center
                            ) {
                                PetModelView(
                                    modifier = Modifier.fillMaxSize(),
                                    skin = previewSkin,
                                    cape = previewCape,
                                    arm = previewArm,
                                    animation = PetAnimation.Walking,
                                    animationSpeed = 0.8f,
                                    gazeEnabled = false
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                skinActions()
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            com.movtery.zalithlauncher.ui.theme.OutlinedButton(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(50),
                                border = androidx.compose.foundation.BorderStroke(1.dp, NevRed.GradientStart.copy(alpha = 0.7f)),
                                colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                                    contentColor = NevRed.GradientStart
                                ),
                                onClick = onDismissRequest
                            ) {
                                Text(text = stringResource(R.string.generic_cancel), fontWeight = FontWeight.SemiBold)
                            }

                            val canConfirm = skinState != ChangeSkin.None || capeState != ChangeCape.None
                            val pill = RoundedCornerShape(50)
                            Button(
                                modifier = Modifier
                                    .weight(1f)
                                    .then(
                                        if (canConfirm) Modifier.nevGlow(pill, 10.dp, 0.9f)
                                        else Modifier
                                    )
                                    .background(
                                        if (canConfirm) NevRed.Gradient else NevRed.solid(NevRed.SurfaceHigh),
                                        pill
                                    ),
                                shape = pill,
                                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                    containerColor = Color.Transparent,
                                    disabledContainerColor = Color.Transparent,
                                    contentColor = NevRed.OnGradient,
                                    disabledContentColor = NevRed.Muted.copy(alpha = 0.6f)
                                ),
                                enabled = canConfirm,
                                onClick = {
                                    applyChanges()
                                    onDismissRequest()
                                }
                            ) {
                                Text(text = stringResource(R.string.generic_confirm))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCapeSelector) {
        //若当前未更改披风，则使用使用中的披风
        val cape = if (capeState is ChangeCape.ChangeCapeData) {
            capeState.cape
        } else {
            currentUsingCape
        }

        SelectCapeDialog(
            capes = buildList {
                add(EmptyCape)
                if (account.isMicrosoftAccount()) {
                    addAll(availableCapes ?: emptyList())
                } else {
                    addAll(localCapes)
                }
            },
            selectedCape = cape,
            onSelected = { cape ->
                //检查是否已经为正在使用的披风
                val state = if (cape != currentUsingCape) {
                    ChangeCape.ChangeCapeData(cape)
                } else {
                    ChangeCape.None
                }
                onCapeStateChange(state)
                currentCapeToLoad = cape
                showCapeSelector = false
            },
            onDismiss = {
                showCapeSelector = false
            }
        )
    }
}

@Composable
private fun SkinSourceDialog(
    onDismiss: () -> Unit,
    onImport: (directLink: String, textureUrl: String, skinValue: String, skinSignature: String) -> Unit
) {
    var direct by remember { mutableStateOf("") }
    var texture by remember { mutableStateOf("") }
    var value by remember { mutableStateOf("") }
    var signature by remember { mutableStateOf("") }
    val canImport = direct.isNotBlank() || texture.isNotBlank() || value.isNotBlank()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        NevGradientSurface(
            modifier = Modifier
                .padding(all = 16.dp)
                .fillMaxWidth(0.7f)
                .heightIn(max = rememberDialogMaxHeight()),
            shape = nevShape(22.dp),
            color = NevRed.PanelDeep,
            contentColor = NevRed.OnPanel,
            border = NevCardBorder,
            shadowElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.account_skin_source_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.account_skin_source_summary),
                    style = MaterialTheme.typography.bodySmall,
                    color = NevRed.Muted
                )
                OwnOutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = direct,
                    onValueChange = { direct = it },
                    label = { Text(stringResource(R.string.account_skin_source_direct)) },
                    singleLine = true
                )
                OwnOutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = texture,
                    onValueChange = { texture = it },
                    label = { Text(stringResource(R.string.account_skin_source_texture)) },
                    singleLine = true
                )
                OwnOutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = value,
                    onValueChange = { value = it },
                    label = { Text(stringResource(R.string.account_skin_source_value)) },
                    maxLines = 4
                )
                OwnOutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = signature,
                    onValueChange = { signature = it },
                    label = { Text(stringResource(R.string.account_skin_source_signature)) },
                    supportingText = { Text(stringResource(R.string.account_skin_source_signature_hint)) },
                    maxLines = 4
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    com.movtery.zalithlauncher.ui.theme.OutlinedButton(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(50),
                        border = androidx.compose.foundation.BorderStroke(1.dp, NevRed.GradientStart.copy(alpha = 0.7f)),
                        colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                            contentColor = NevRed.GradientStart
                        ),
                        onClick = onDismiss
                    ) {
                        Text(text = stringResource(R.string.generic_cancel), fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(50),
                        enabled = canImport,
                        onClick = { onImport(direct, texture, value, signature) }
                    ) {
                        Text(text = stringResource(R.string.account_skin_source_import))
                    }
                }
            }
        }
    }
}

@Composable
fun SelectCapeDialog(
    capes: List<PlayerProfile.Cape>,
    selectedCape: PlayerProfile.Cape?,
    onSelected: (PlayerProfile.Cape) -> Unit,
    onDismiss: () -> Unit,
    capeSize: Dp = 32.dp,
) {
    val density = LocalDensity.current

    val capeLocals = remember(capes) {
        buildMap {
            capes.forEach { cape ->
                cape.capeLocalRes()?.let { local ->
                    put(cape, androidText(local))
                }
            }
        }
    }

    if (com.movtery.zalithlauncher.ui.theme.isModern()) {
        if (com.movtery.zalithlauncher.ui.theme.isNevDesign()) {
            NevCapeDialog(capes, selectedCape, capeLocals, density, onSelected, onDismiss)
        } else {
            CyberCapeDialog(capes, selectedCape, capeLocals, density, onSelected, onDismiss)
        }
        return
    }

    val panelShape = RoundedCornerShape(22.dp)
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .padding(all = 12.dp)
                .fillMaxWidth(0.8f)
                .widthIn(max = 560.dp)
                .heightIn(max = rememberDialogMaxHeight())
                .nevGlow(panelShape, 14.dp, 0.8f)
                .clip(panelShape)
                .background(NevRed.PanelBrush)
                .border(NevCardBorder, panelShape)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            //Header: ubin ikon gradasi + label kecil + judul + tombol tutup
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .nevGlow(RoundedCornerShape(12.dp), 8.dp, 0.9f)
                        .background(NevRed.GradientDiagonal, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        modifier = Modifier.size(22.dp),
                        painter = painterResource(R.drawable.ic_checkroom),
                        contentDescription = null,
                        tint = NevRed.OnGradient
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.account_cape_kicker),
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                        letterSpacing = 1.5.sp,
                        color = NevRed.GradientEnd
                    )
                    Text(
                        text = stringResource(R.string.account_change_cape_select_cape),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = NevRed.OnPanel
                    )
                }
                Surface(
                    onClick = onDismiss,
                    shape = CircleShape,
                    color = Color.Transparent,
                    border = BorderStroke(1.5.dp, NevRed.OutlineBright),
                    contentColor = NevRed.OnPanel
                ) {
                    Icon(
                        modifier = Modifier
                            .padding(8.dp)
                            .size(18.dp),
                        painter = painterResource(R.drawable.ic_close),
                        contentDescription = stringResource(R.string.generic_close)
                    )
                }
            }

            Text(
                text = stringResource(R.string.account_cape_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = NevRed.Muted
            )

            androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
                modifier = Modifier.weight(1f, fill = false),
                columns = androidx.compose.foundation.lazy.grid.GridCells.Adaptive(minSize = 100.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 6.dp, top = 2.dp)
            ) {
                items(capes.size) { index ->
                    val cape = capes[index]
                    val name = capeLocals[cape] ?: androidText(cape.alias)
                    CapeGridCard(
                        selected = cape == selectedCape,
                        cape = cape,
                        name = name,
                        density = density,
                        onClick = { onSelected(cape) }
                    )
                }
            }
        }
    }
}

/** Kartu jubah bergrid: ubin gelap berisi gambar jubah, nama di bawah, lencana centang bila terpilih. */
@Composable
private fun CapeGridCard(
    selected: Boolean,
    cape: PlayerProfile.Cape,
    name: AndroidStringText,
    density: Density,
    onClick: () -> Unit,
) {
    val avatar by produceState<ImageBitmap?>(null, cape, density) {
        value = withContext(Dispatchers.IO) {
            if (cape != EmptyCape) {
                getCapeAvatar(cape = cape, size = 72.dp, density = density)?.asImageBitmap()
            } else null
        }
    }
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (selected) Modifier.nevGlow(shape, 10.dp, 0.9f) else Modifier)
            .clip(shape)
            .background(
                if (com.movtery.zalithlauncher.ui.theme.isNevDesign()) com.movtery.zalithlauncher.ui.theme.tileDepthBrush()
                else androidx.compose.ui.graphics.SolidColor(NevRed.Panel)
            )
            .border(
                if (selected) BorderStroke(
                    2.dp,
                    Brush.linearGradient(listOf(NevRed.GradientStart, NevRed.GradientEnd))
                ) else BorderStroke(1.dp, NevRed.Outline),
                shape
            )
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.Black.copy(alpha = 0.4f)),
            contentAlignment = Alignment.Center
        ) {
            val bmp = avatar
            if (bmp != null) {
                Image(
                    modifier = Modifier
                        .fillMaxHeight(0.82f)
                        .aspectRatio(bmp.width.toFloat() / bmp.height.toFloat()),
                    bitmap = bmp,
                    contentDescription = null,
                    filterQuality = androidx.compose.ui.graphics.FilterQuality.None
                )
            } else if (cape == EmptyCape) {
                Icon(
                    modifier = Modifier.size(28.dp),
                    painter = painterResource(R.drawable.ic_close),
                    contentDescription = null,
                    tint = NevRed.Muted
                )
            }
            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(20.dp)
                        .nevGlow(CircleShape, 5.dp, 0.9f)
                        .background(NevRed.GradientDiagonal, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        modifier = Modifier.size(12.dp),
                        painter = painterResource(R.drawable.ic_check),
                        contentDescription = null,
                        tint = NevRed.OnGradient
                    )
                }
            }
        }
        AndroidStringText(
            text = name,
            style = MaterialTheme.typography.labelMedium.copy(color = NevRed.OnPanel),
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
fun CapeListItem(
    modifier: Modifier = Modifier,
    selected: Boolean,
    cape: PlayerProfile.Cape,
    name: AndroidStringText,
    size: Dp,
    density: Density,
    onClick: () -> Unit,
) {
    val avatar by produceState<ImageBitmap?>(null, cape, density) {
        value = withContext(Dispatchers.IO) {
            if (cape != EmptyCape) {
                getCapeAvatar(
                    cape = cape,
                    size = size,
                    density = density
                )?.asImageBitmap()
            } else null
        }
    }

    Row(
        modifier = modifier
            .clip(shape = MaterialTheme.shapes.large)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick
        )

        val avatarBitmap = avatar
        if (avatarBitmap != null) {
            val displayWidth = with(density) { avatarBitmap.width.toDp() }
            val displayHeight = with(density) { avatarBitmap.height.toDp() }
            Image(
                modifier = Modifier
                    .width(displayWidth)
                    .height(displayHeight),
                bitmap = avatarBitmap,
                contentDescription = null
            )

            Spacer(Modifier.width(12.dp))
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            AndroidStringText(
                text = name,
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

private val avatarPaint = Paint().apply { isFilterBitmap = false }

private fun getCapeAvatar(
    cape: PlayerProfile.Cape,
    size: Dp,
    density: Density
): Bitmap? {
    val capeFile = cape.getFile(PathManager.DIR_ACCOUNT_CAPE)
    if (capeFile.exists()) {
        runCatching {
            Files.newInputStream(capeFile.toPath()).use { stream ->
                val bitmap = BitmapFactory.decodeStream(stream)
                    ?: throw IOException("Failed to read the cape picture and try to parse it to a bitmap")
                return getCapeAvatar(bitmap, size, density)
            }
        }.onFailure { e ->
            Logger.error(TAG, "Failed to load cape avatar from locally!", e)
        }
    }
    return null
}

private fun getCapeAvatar(
    cape: Bitmap,
    size: Dp,
    density: Density
): Bitmap {
    val pixelSize = with(density) { size.roundToPx() }
    val scaleFactor = cape.width / 64.0f
    val start = scaleFactor.roundToInt()
    val capeWidth = (10 * scaleFactor).roundToInt()
    val capeHeight = (16 * scaleFactor).roundToInt()
    val targetWidth = (pixelSize.toFloat() * capeWidth / capeHeight).roundToInt()
    val avatar = createBitmap(targetWidth, pixelSize)
    val canvas = Canvas(avatar)

    canvas.drawBitmap(
        cape,
        Rect(start, start, start + capeWidth, start + capeHeight),
        RectF(0f, 0f, targetWidth.toFloat(), pixelSize.toFloat()),
        avatarPaint
    )
    return avatar
}

private fun getSkinAvatarFromAccount(
    context: Context,
    account: Account,
    size: Dp,
    density: Density
): Bitmap {
    val skin = account.getSkinFile()
    if (skin.exists()) {
        runCatching {
            Files.newInputStream(skin.toPath()).use { stream ->
                val bitmap = BitmapFactory.decodeStream(stream)
                    ?: throw IOException("Failed to read the skin picture and try to parse it to a bitmap")
                return getSkinAvatar(bitmap, size, density)
            }
        }.onFailure { e ->
            Logger.error(TAG, "Failed to load skin avatar from locally!", e)
        }
    }
    return getDefaultAvatar(context, size, density)
}

@Throws(Exception::class)
private fun getDefaultAvatar(
    context: Context,
    size: Dp,
    density: Density
): Bitmap {
    return getSkinAvatar(
        skin = BitmapFactory.decodeStream(
            context.assets.open("skin/steve.png")
        ),
        size = size,
        density = density
    )
}

private fun getSkinAvatar(
    skin: Bitmap,
    size: Dp,
    density: Density
): Bitmap {
    val pixelSize = with(density) { size.roundToPx() }
    val faceOffset = (pixelSize / 18.0).roundToInt().toFloat()
    val scaleFactor = skin.width / 64.0f
    val faceSize = (8 * scaleFactor).roundToInt()
    val faceEndY = faceSize * 2
    val hatSrcX = (40 * scaleFactor).roundToInt()
    val avatar = createBitmap(pixelSize, pixelSize)
    val canvas = Canvas(avatar)

    val innerEnd = pixelSize - faceOffset
    canvas.drawBitmap(
        skin,
        Rect(faceSize, faceSize, faceEndY, faceEndY),
        RectF(faceOffset, faceOffset, innerEnd, innerEnd),
        avatarPaint
    )

    canvas.drawBitmap(
        skin,
        Rect(hatSrcX, faceSize, hatSrcX + faceSize, faceEndY),
        RectF(0f, 0f, pixelSize.toFloat(), pixelSize.toFloat()),
        avatarPaint
    )
    return avatar
}


/** Baris aksi gaya Nev untuk dialog skin/cape: kotak berbingkai, ikon beraksen tema. */
@Composable
private fun SkinActionRow(
    title: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    number: Int = 0
) {
    val accent = NevRed.GradientStart
    if (LocalSkinCapsule.current) {
        FuturisticSkinCapsule(title, icon, onClick, enabled)
        return
    }
    val side = LocalSkinNodeSide.current
    if (side != null) {
        CyberSkinNode(side, number, title, icon, onClick, enabled)
        return
    }
    val tileWidth = LocalSkinTileWidth.current
    if (tileWidth != null && com.movtery.zalithlauncher.ui.theme.isNevDesign()) {
        //Default: ubin timbul dengan ikon berwarna
        val tint = skinTileTint(title)
        DepthTile(
            modifier = Modifier.width(tileWidth),
            title = title,
            enabled = enabled,
            onClick = onClick,
            leading = {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(tint.copy(alpha = 0.22f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.runtime.CompositionLocalProvider(
                        androidx.compose.material3.LocalContentColor provides tint
                    ) { icon() }
                }
            }
        )
        return
    }
    if (tileWidth != null) {
        //Cyber: kotak besar dua kolom
        CyberPanel(
            modifier = Modifier.width(tileWidth),
            onClick = { if (enabled) onClick() }
        ) {
            Column(
                modifier = Modifier.padding(14.dp).alpha(if (enabled) 1f else 0.4f),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                androidx.compose.runtime.CompositionLocalProvider(
                    androidx.compose.material3.LocalContentColor provides NevRed.AccentText
                ) { icon() }
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        return
    }
    NevGradientSurface(
        modifier = modifier,
        shape = nevShape(16.dp),
        color = NevRed.Panel.glassAlpha(0.9f),
        contentColor = if (enabled) NevRed.OnPanel else NevRed.Muted,
        border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = if (enabled) 0.45f else 0.15f)),
        enabled = enabled,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                modifier = Modifier.weight(1f),
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.material3.LocalContentColor provides accent
            ) { icon() }
        }
    }
}

private enum class SkinNodeSide { LEFT, RIGHT }

/** Sisi simpul aksi lemari gaya Cyber; null = bukan susunan simpul. */
private val LocalSkinNodeSide = androidx.compose.runtime.compositionLocalOf<SkinNodeSide?> { null }

/** Simpul aksi: jajar genjang + heksagon bernomor, dengan garis putus-putus ke arah skin. */
@Composable
private fun CyberSkinNode(
    side: SkinNodeSide,
    number: Int,
    title: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
    enabled: Boolean
) {
    val left = side == SkinNodeSide.LEFT
    val line = NevRed.OutlineBright
    val hex: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .size(width = 36.dp, height = 32.dp)
                .background(NevRed.SurfaceHighest, CyberHexShape)
                .border(1.dp, line, CyberHexShape),
            contentAlignment = Alignment.Center
        ) {
            //saat sibuk (nonaktif) tampilkan ikon/indikator proses
            if (!enabled) icon() else Text(
                text = number.toString().padStart(2, '0'),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
    val connector: @Composable () -> Unit = {
        Spacer(Modifier.size(width = 18.dp, height = 2.dp).cyberDashLine(NevRed.Outline))
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (!left) connector()
        Surface(
            modifier = Modifier.weight(1f),
            onClick = onClick,
            enabled = enabled,
            shape = CyberSlantShape,
            color = NevRed.SurfaceHigh,
            contentColor = NevRed.OnPanel,
            border = androidx.compose.foundation.BorderStroke(1.dp, NevRed.Outline)
        ) {
            Row(
                modifier = Modifier.heightIn(min = 50.dp).padding(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!left) hex()
                Text(
                    modifier = Modifier.weight(1f),
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (left) hex()
            }
        }
        if (left) connector()
    }
}

/** Lebar kotak aksi lemari pada gaya Cyber; null = baris biasa. */
private val LocalSkinTileWidth = androidx.compose.runtime.compositionLocalOf<Dp?> { null }

/** Tambah akun gaya Cyber: kartu tegak berjajar. */
@Composable
private fun CyberLoginMenu(
    onDismissRequest: () -> Unit,
    onMicrosoftLogin: () -> Unit,
    onLocalLogin: () -> Unit,
    authServers: List<AuthServer>,
    onAuthServerLogin: (server: AuthServer) -> Unit,
    onAddAuthServer: () -> Unit,
    onDeleteAuthServer: (server: AuthServer) -> Unit,
) {
    if (com.movtery.zalithlauncher.ui.theme.isNevDesign()) {
        NevLoginMenu(
            onDismissRequest, onMicrosoftLogin, onLocalLogin, authServers,
            onAuthServerLogin, onAddAuthServer, onDeleteAuthServer
        )
        return
    }
    CyberDialog(onDismissRequest = onDismissRequest) {
        CyberHeader(
            kicker = "AKUN // BARU",
            title = stringResource(R.string.account_add_new_account),
            onClose = onDismissRequest
        )
        BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val cardWidth = maxOf(130.dp, (maxWidth - 30.dp) / 4)
            val login: (() -> Unit) -> () -> Unit = { action ->
                {
                    action()
                    onDismissRequest()
                }
            }
            Row(
                modifier = Modifier.fillMaxSize().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val card = Modifier.width(cardWidth).fillMaxHeight()
                CyberLoginCard(card, stringResource(R.string.account_type_microsoft), R.drawable.ic_login, login(onMicrosoftLogin))
                CyberLoginCard(card, ElyBy.NAME, R.drawable.ic_login, login { onAuthServerLogin(ElyBy.server) })
                CyberLoginCard(card, stringResource(R.string.account_type_local), R.drawable.ic_login, login(onLocalLogin))
                authServers.filterNot { ElyBy.isElyBy(it) }.forEach { server ->
                    CyberLoginCard(
                        modifier = card,
                        title = server.serverName,
                        icon = R.drawable.ic_login,
                        onClick = login { onAuthServerLogin(server) },
                        onDelete = { onDeleteAuthServer(server) }
                    )
                }
                CyberLoginCard(card, stringResource(R.string.account_add_new_server_button), R.drawable.ic_add, login(onAddAuthServer))
            }
        }
    }
}

@Composable
private fun CyberLoginCard(
    modifier: Modifier,
    title: String,
    icon: Int,
    onClick: () -> Unit,
    onDelete: (() -> Unit)? = null
) {
    CyberPanel(modifier = modifier, onClick = onClick) {
        Box(modifier = Modifier.fillMaxSize().padding(10.dp)) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    modifier = Modifier.size(36.dp),
                    painter = painterResource(icon),
                    contentDescription = null,
                    tint = NevRed.AccentText
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (onDelete != null) {
                IconButton(
                    modifier = Modifier.align(Alignment.BottomCenter).size(36.dp),
                    onClick = onDelete
                ) {
                    Icon(
                        modifier = Modifier.size(20.dp),
                        painter = painterResource(R.drawable.ic_delete_outlined),
                        contentDescription = stringResource(R.string.generic_delete)
                    )
                }
            }
        }
    }
}

/** Pilih jubah gaya Cyber: pratinjau besar + tombol Pakai di kiri, kisi jubah di kanan. */
@Composable
private fun CyberCapeDialog(
    capes: List<PlayerProfile.Cape>,
    selectedCape: PlayerProfile.Cape?,
    capeLocals: Map<PlayerProfile.Cape, com.movtery.zalithlauncher.ui.AndroidStringText>,
    density: Density,
    onSelected: (PlayerProfile.Cape) -> Unit,
    onDismiss: () -> Unit
) {
    var picked by remember(selectedCape) { mutableStateOf(selectedCape ?: EmptyCape) }
    val avatar by produceState<ImageBitmap?>(null, picked, density) {
        value = withContext(Dispatchers.IO) {
            if (picked != EmptyCape) {
                getCapeAvatar(cape = picked, size = 160.dp, density = density)?.asImageBitmap()
            } else null
        }
    }
    CyberDialog(onDismissRequest = onDismiss) {
        CyberHeader(
            kicker = stringResource(R.string.account_cape_kicker),
            title = stringResource(R.string.account_change_cape_select_cape),
            onClose = onDismiss
        )
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CyberPanel(modifier = Modifier.width(170.dp).fillMaxHeight()) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        val bmp = avatar
                        if (bmp != null) {
                            Image(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .aspectRatio(bmp.width.toFloat() / bmp.height.toFloat()),
                                bitmap = bmp,
                                contentDescription = null,
                                filterQuality = androidx.compose.ui.graphics.FilterQuality.None
                            )
                        } else if (picked == EmptyCape) {
                            Icon(
                                modifier = Modifier.size(48.dp),
                                painter = painterResource(R.drawable.ic_close),
                                contentDescription = null,
                                tint = NevRed.Muted
                            )
                        }
                    }
                    AndroidStringText(
                        text = capeLocals[picked] ?: androidText(picked.alias),
                        style = MaterialTheme.typography.titleSmall.copy(color = NevRed.OnPanel),
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    CyberButton(
                        modifier = Modifier.fillMaxWidth(),
                        text = stringResource(R.string.cyber_cape_use),
                        icon = R.drawable.ic_check,
                        primary = true,
                        onClick = { onSelected(picked) }
                    )
                }
            }
            androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                columns = androidx.compose.foundation.lazy.grid.GridCells.Adaptive(minSize = 92.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(capes.size) { index ->
                    val cape = capes[index]
                    CapeGridCard(
                        selected = cape == picked,
                        cape = cape,
                        name = capeLocals[cape] ?: androidText(cape.alias),
                        density = density,
                        onClick = { picked = cape }
                    )
                }
            }
        }
    }
}

/** Warna ikon tiap aksi lemari. */
@Composable
private fun skinTileTint(title: String): Color = when (title) {
    stringResource(R.string.account_change_skin) -> IconTint.Blue
    stringResource(R.string.account_skin_get_url),
    stringResource(R.string.account_skin_source_title) -> IconTint.Purple
    stringResource(R.string.account_change_cape_import) -> IconTint.Green
    stringResource(R.string.generic_reset) -> IconTint.Red
    else -> IconTint.Gold
}

/** Tambah akun gaya Default: dialog ringkas berisi ubin dua kolom. */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun NevLoginMenu(
    onDismissRequest: () -> Unit,
    onMicrosoftLogin: () -> Unit,
    onLocalLogin: () -> Unit,
    authServers: List<AuthServer>,
    onAuthServerLogin: (server: AuthServer) -> Unit,
    onAddAuthServer: () -> Unit,
    onDeleteAuthServer: (server: AuthServer) -> Unit,
) {
    CyberDialog(onDismissRequest = onDismissRequest, fillHeight = false, widthFraction = 0.6f) {
        CyberHeader(
            kicker = "",
            title = stringResource(R.string.account_add_new_account),
            onClose = onDismissRequest
        )
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val width = (maxWidth - 10.dp) / 2
            val login: (() -> Unit) -> () -> Unit = { action ->
                {
                    action()
                    onDismissRequest()
                }
            }
            FlowRow(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val tile = Modifier.width(width)
                DepthTile(
                    modifier = tile,
                    title = stringResource(R.string.account_type_microsoft),
                    leading = { TintIcon(R.drawable.ic_login, IconTint.Blue) },
                    onClick = login(onMicrosoftLogin)
                )
                DepthTile(
                    modifier = tile,
                    title = ElyBy.NAME,
                    leading = { TintIcon(R.drawable.ic_login, IconTint.Green) },
                    onClick = login { onAuthServerLogin(ElyBy.server) }
                )
                DepthTile(
                    modifier = tile,
                    title = stringResource(R.string.account_type_local),
                    leading = { TintIcon(R.drawable.ic_login, IconTint.Gold) },
                    onClick = login(onLocalLogin)
                )
                authServers.filterNot { ElyBy.isElyBy(it) }.forEach { server ->
                    DepthTile(
                        modifier = tile,
                        title = server.serverName,
                        leading = { TintIcon(R.drawable.ic_login, IconTint.Teal) },
                        onClick = login { onAuthServerLogin(server) },
                        trailing = {
                            IconButton(modifier = Modifier.size(32.dp), onClick = { onDeleteAuthServer(server) }) {
                                Icon(
                                    modifier = Modifier.size(18.dp),
                                    painter = painterResource(R.drawable.ic_delete_outlined),
                                    contentDescription = stringResource(R.string.generic_delete)
                                )
                            }
                        }
                    )
                }
                DepthTile(
                    modifier = tile,
                    title = stringResource(R.string.account_add_new_server_button),
                    leading = { TintIcon(R.drawable.ic_add, IconTint.Purple) },
                    onClick = login(onAddAuthServer)
                )
            }
        }
    }
}

/** Pilih jubah gaya Default: kisi penuh, tombol Pakai di kepala. */
@Composable
private fun NevCapeDialog(
    capes: List<PlayerProfile.Cape>,
    selectedCape: PlayerProfile.Cape?,
    capeLocals: Map<PlayerProfile.Cape, com.movtery.zalithlauncher.ui.AndroidStringText>,
    density: Density,
    onSelected: (PlayerProfile.Cape) -> Unit,
    onDismiss: () -> Unit
) {
    var picked by remember(selectedCape) { mutableStateOf(selectedCape ?: EmptyCape) }
    CyberDialog(onDismissRequest = onDismiss) {
        CyberHeader(
            kicker = "",
            title = stringResource(R.string.account_change_cape_select_cape),
            onClose = onDismiss,
            trailing = {
                Text(
                    text = stringResource(R.string.cape_visible_hint),
                    style = MaterialTheme.typography.labelSmall,
                    color = NevRed.Muted,
                    maxLines = 1
                )
                CyberButton(
                    text = stringResource(R.string.cyber_cape_use),
                    icon = R.drawable.ic_check,
                    primary = true,
                    onClick = { onSelected(picked) }
                )
            }
        )
        androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            columns = androidx.compose.foundation.lazy.grid.GridCells.Adaptive(minSize = 92.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(capes.size) { index ->
                val cape = capes[index]
                CapeGridCard(
                    selected = cape == picked,
                    cape = cape,
                    name = capeLocals[cape] ?: androidText(cape.alias),
                    density = density,
                    onClick = { picked = cape }
                )
            }
        }
    }
}

/** true = aksi lemari digambar sebagai kapsul (gaya Futuristik). */
private val LocalSkinCapsule = androidx.compose.runtime.compositionLocalOf { false }

@Composable
private fun FuturisticSkinCapsule(
    title: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
    enabled: Boolean
) {
    BackgroundCard(
        modifier = Modifier.fillMaxWidth().alpha(if (enabled) 1f else 0.4f),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(50),
        onClick = onClick,
        enabled = enabled
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(MaterialTheme.colorScheme.primary, androidx.compose.foundation.shape.CircleShape),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.runtime.CompositionLocalProvider(
                    androidx.compose.material3.LocalContentColor provides MaterialTheme.colorScheme.onPrimary
                ) { icon() }
            }
            Text(
                modifier = Modifier.weight(1f),
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** Jendela gaya Futuristik: panel besar bersudut bulat di tengah layar. */
@Composable
private fun FuturisticDialog(
    onDismissRequest: () -> Unit,
    fillHeight: Boolean,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BackgroundCard(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(0.82f)
                .heightIn(max = rememberDialogMaxHeight())
                .then(if (fillHeight) Modifier.fillMaxHeight() else Modifier),
            influencedByBackground = false,
            shape = androidx.compose.foundation.shape.RoundedCornerShape(28.dp)
        ) {
            Column(
                modifier = Modifier
                    .then(if (fillHeight) Modifier.fillMaxSize() else Modifier.fillMaxWidth())
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                content = content
            )
        }
    }
}

/** Tambah akun gaya Futuristik: kartu tegak bersudut bulat. */
@Composable
private fun FuturisticLoginMenu(
    onDismissRequest: () -> Unit,
    onMicrosoftLogin: () -> Unit,
    onLocalLogin: () -> Unit,
    authServers: List<AuthServer>,
    onAuthServerLogin: (server: AuthServer) -> Unit,
    onAddAuthServer: () -> Unit,
    onDeleteAuthServer: (server: AuthServer) -> Unit,
) {
    FuturisticDialog(onDismissRequest = onDismissRequest, fillHeight = false) {
        Text(
            text = stringResource(R.string.account_add_new_account),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Black
        )
        val login: (() -> Unit) -> () -> Unit = { action ->
            {
                action()
                onDismissRequest()
            }
        }
        BoxWithConstraints(modifier = Modifier.weight(1f, fill = false).fillMaxWidth()) {
            val width = maxOf(130.dp, (maxWidth - 30.dp) / 4)
            val card = Modifier.width(width).height(minOf(190.dp, maxHeight))
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FuturisticLoginCard(card, stringResource(R.string.account_type_microsoft), R.drawable.ic_login, login(onMicrosoftLogin), highlight = true)
                FuturisticLoginCard(card, ElyBy.NAME, R.drawable.ic_login, login { onAuthServerLogin(ElyBy.server) })
                FuturisticLoginCard(card, stringResource(R.string.account_type_local), R.drawable.ic_login, login(onLocalLogin))
                authServers.filterNot { ElyBy.isElyBy(it) }.forEach { server ->
                    FuturisticLoginCard(
                        modifier = card,
                        title = server.serverName,
                        icon = R.drawable.ic_login,
                        onClick = login { onAuthServerLogin(server) },
                        onDelete = { onDeleteAuthServer(server) }
                    )
                }
                FuturisticLoginCard(card, stringResource(R.string.account_add_new_server_button), R.drawable.ic_add, login(onAddAuthServer))
            }
        }
        FutButton(
            modifier = Modifier.width(220.dp),
            text = stringResource(R.string.generic_close),
            primary = true,
            onClick = onDismissRequest
        )
    }
}

@Composable
private fun FuturisticLoginCard(
    modifier: Modifier,
    title: String,
    icon: Int,
    onClick: () -> Unit,
    highlight: Boolean = false,
    onDelete: (() -> Unit)? = null
) {
    val accent = MaterialTheme.colorScheme.primary
    BackgroundCard(
        modifier = modifier,
        shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
        onClick = onClick
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(10.dp)) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(
                            if (highlight) accent else accent.copy(alpha = 0.18f),
                            androidx.compose.foundation.shape.CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        modifier = Modifier.size(28.dp),
                        painter = painterResource(icon),
                        contentDescription = null,
                        tint = if (highlight) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (onDelete != null) {
                IconButton(
                    modifier = Modifier.align(Alignment.BottomCenter).size(36.dp),
                    onClick = onDelete
                ) {
                    Icon(
                        modifier = Modifier.size(20.dp),
                        painter = painterResource(R.drawable.ic_delete_outlined),
                        contentDescription = stringResource(R.string.generic_delete)
                    )
                }
            }
        }
    }
}
