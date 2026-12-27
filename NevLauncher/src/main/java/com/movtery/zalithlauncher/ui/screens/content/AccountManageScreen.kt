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

package com.movtery.zalithlauncher.ui.screens.content

import com.movtery.zalithlauncher.ui.components.HeroBlock
import com.movtery.zalithlauncher.ui.components.HeroButton
import com.movtery.zalithlauncher.ui.components.HeroHeading
import com.movtery.zalithlauncher.ui.screens.content.elements.PlayerFace
import com.movtery.zalithlauncher.game.account.AccountType
import com.movtery.zalithlauncher.game.account.getAccountTypeName
import androidx.compose.foundation.lazy.LazyRow
import com.movtery.zalithlauncher.ui.components.DepthTile
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.movtery.zalithlauncher.ui.components.CyberButton
import com.movtery.zalithlauncher.ui.components.CyberPanel
import com.movtery.zalithlauncher.ui.theme.glassAlpha
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import com.movtery.zalithlauncher.ui.theme.NevRed
import com.movtery.zalithlauncher.ui.theme.LocalNevStyle
import com.movtery.zalithlauncher.ui.theme.NevGradientButton
import com.movtery.zalithlauncher.ui.theme.nevShape
import com.movtery.zalithlauncher.ui.theme.nevPillShape
import com.movtery.zalithlauncher.ui.screens.content.elements.AccountRowCard
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.nonInteractiveScrollbar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.context.COPY_LABEL_ACCOUNT_UUID
import com.movtery.zalithlauncher.game.account.Account
import com.movtery.zalithlauncher.game.account.AccountsManager
import com.movtery.zalithlauncher.game.account.auth_server.data.AuthServer
import com.movtery.zalithlauncher.game.account.isAuthServerAccount
import com.movtery.zalithlauncher.game.account.isSkinChangeAllowed
import com.movtery.zalithlauncher.game.account.isMicrosoftAccount
import com.movtery.zalithlauncher.game.account.isMicrosoftLogging
import com.movtery.zalithlauncher.game.account.wardrobe.toArmModel
import com.movtery.zalithlauncher.game.account.yggdrasil.PlayerProfile
import com.movtery.zalithlauncher.ui.AndroidStringText
import com.movtery.zalithlauncher.ui.androidText
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.ui.components.AnimatedDirection
import com.movtery.zalithlauncher.ui.components.BackgroundCard
import com.movtery.zalithlauncher.ui.components.FutButton
import com.movtery.zalithlauncher.ui.components.FutRings
import com.movtery.zalithlauncher.ui.components.MarqueeText
import com.movtery.zalithlauncher.ui.components.PetModelView
import com.movtery.zalithlauncher.ui.components.ScalingActionButton
import com.movtery.zalithlauncher.ui.components.ScalingLabel
import com.movtery.zalithlauncher.ui.components.SimpleAlertDialog
import com.movtery.zalithlauncher.ui.components.SimpleEditDialog
import com.movtery.zalithlauncher.ui.components.SimpleListDialog
import com.movtery.zalithlauncher.ui.components.SimpleListItem
import com.movtery.zalithlauncher.ui.components.animated
import com.movtery.zalithlauncher.ui.components.rememberAnimatedContext
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.screens.content.elements.AccountItem
import com.movtery.zalithlauncher.ui.screens.content.elements.AccountOperation
import com.movtery.zalithlauncher.ui.screens.content.elements.AccountSkinOperation
import com.movtery.zalithlauncher.ui.screens.content.elements.ChangeSkinDialog
import com.movtery.zalithlauncher.ui.screens.content.elements.LocalLoginDialog
import com.movtery.zalithlauncher.ui.screens.content.elements.LocalLoginOperation
import com.movtery.zalithlauncher.ui.screens.content.elements.LoginMenuDialog
import com.movtery.zalithlauncher.ui.screens.content.elements.LoginMenuOperation
import com.movtery.zalithlauncher.ui.screens.content.elements.MicrosoftLoginMethodDialog
import com.movtery.zalithlauncher.ui.screens.content.elements.MicrosoftLoginOperation
import com.movtery.zalithlauncher.ui.screens.content.elements.MicrosoftLoginTipDialog
import com.movtery.zalithlauncher.ui.screens.content.elements.MicrosoftReloginDialog
import com.movtery.zalithlauncher.ui.screens.content.elements.OtherAccountReloginDialog
import com.movtery.zalithlauncher.ui.screens.content.elements.OtherLoginOperation
import com.movtery.zalithlauncher.ui.screens.content.elements.OtherServerLoginDialog
import com.movtery.zalithlauncher.ui.screens.content.elements.ServerOperation
import com.movtery.zalithlauncher.utils.copyText
import com.movtery.zalithlauncher.utils.string.getMessageOrToString
import com.movtery.zalithlauncher.viewmodel.AccountManageEffect
import com.movtery.zalithlauncher.viewmodel.AccountManageIntent
import com.movtery.zalithlauncher.viewmodel.AccountManageViewModel
import com.movtery.zalithlauncher.viewmodel.ErrorViewModel
import com.movtery.zalithlauncher.viewmodel.EventViewModel
import com.movtery.zalithlauncher.viewmodel.LocalBackgroundViewModel
import com.movtery.zalithlauncher.viewmodel.ScreenBackStackViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 封装账号界面 UI 交互的回调函数
 * 
 * @property onIntent 发送 MVI Intent 到 ViewModel
 * @property openLink 打开外部链接
 * @property backToMainScreen 返回主界面
 * @property navigateToWeb 导航到应用内浏览器界面
 * @property checkIfInWebScreen 检查当前是否在浏览器界面中（用于微软登录逻辑判断）
 * @property formatError 格式化异常为本地化字符串
 * @property submitError 提交错误到全局错误展示系统
 */
private data class AccountActions(
    val onIntent: (AccountManageIntent) -> Unit,
    val openLink: (url: String) -> Unit,
    val backToMainScreen: () -> Unit,
    val navigateToWeb: (url: String) -> Unit,
    val checkIfInWebScreen: () -> Boolean,
    val formatError: (Throwable) -> AndroidStringText,
    val submitError: (ErrorViewModel.ThrowableMessage) -> Unit,
)

/**
 * 进入账号管理器时，可附加的打开登录菜单选项
 */
enum class FirstLoginMenu {
    /** 不打开菜单 */
    NONE,
    /** 打开微软登录菜单 */
    MICROSOFT,
    /** 打开总登录菜单 */
    NORMAL
}

/**
 * 账号管理主界面
 *
 * @param backStackViewModel 屏幕堆栈管理器
 * @param backToMainScreen 返回主屏幕的回调
 * @param openLink 外部链接跳转回调
 * @param submitError 全局错误提交回调
 */
@Composable
fun AccountManageScreen(
    key: NormalNavKey.AccountManager,
    backStackViewModel: ScreenBackStackViewModel,
    backToMainScreen: () -> Unit,
    openLink: (url: String) -> Unit,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit,
    eventViewModel: EventViewModel
) {
    val viewModel: AccountManageViewModel = hiltViewModel { factory: AccountManageViewModel.Factory ->
        factory.create(eventViewModel)
    }

    val loginUiState by viewModel.loginUiState.collectAsStateWithLifecycle()
    val profileUiState by viewModel.profileUiState.collectAsStateWithLifecycle()
    val operationUiState by viewModel.operationUiState.collectAsStateWithLifecycle()

    val actions = remember(
        viewModel,
        backToMainScreen,
        openLink,
        backStackViewModel,
        submitError
    ) {
        AccountActions(
            onIntent = viewModel::onIntent,
            openLink = openLink,
            backToMainScreen = backToMainScreen,
            navigateToWeb = { url -> backStackViewModel.mainScreen.backStack.navigateToWeb(url) },
            checkIfInWebScreen = { backStackViewModel.mainScreen.currentKey is NormalNavKey.WebScreen },
            formatError = { th -> viewModel.formatAccountError(th) },
            submitError = submitError,
        )
    }

    LaunchedEffect(Unit) {
        when (key.loginMenu) {
            FirstLoginMenu.NONE -> {}
            FirstLoginMenu.MICROSOFT -> {
                actions.onIntent(AccountManageIntent.UpdateMicrosoftLoginOp(MicrosoftLoginOperation.Tip))
            }
            FirstLoginMenu.NORMAL -> {
                actions.onIntent(AccountManageIntent.UpdateLoginMenuOp(LoginMenuOperation.Login))
            }
        }

        viewModel.effect.collect { effect ->
            when (effect) {
                is AccountManageEffect.ShowError -> {
                    submitError(ErrorViewModel.ThrowableMessage(effect.title, effect.message))
                }
            }
        }
    }

    BaseScreen(
        screenKey = key,
        currentKey = backStackViewModel.mainScreen.currentKey
    ) { isVisible ->
        AccountManageContent(
            isVisible = isVisible,
            loginUiState = loginUiState,
            profileUiState = profileUiState,
            operationUiState = operationUiState,
            actions = actions
        )
    }
}

/**
 * 账号管理界面的实际内容布局
 */
@Composable
private fun AccountManageContent(
    isVisible: Boolean,
    loginUiState: AccountManageViewModel.LoginUiState,
    profileUiState: AccountManageViewModel.ProfileUiState,
    operationUiState: AccountManageViewModel.OperationUiState,
    actions: AccountActions,
) {
    if (LocalNevStyle.current.futuristic) {
        FuturisticAccountContent(isVisible, profileUiState, operationUiState, actions)
    } else if (com.movtery.zalithlauncher.ui.theme.isBoxy()) {
        HeroAccountContent(isVisible, profileUiState, operationUiState, actions)
    } else if (com.movtery.zalithlauncher.ui.theme.isNevDesign()) {
        NevAccountContent(isVisible, profileUiState, operationUiState, actions)
    } else if (com.movtery.zalithlauncher.ui.theme.isModern()) {
        CyberAccountContent(isVisible, profileUiState, operationUiState, actions)
    } else Row(
        modifier = Modifier.fillMaxSize()
    ) {
        ActionsLayout(
            isVisible = isVisible,
            modifier = Modifier
                .fillMaxHeight()
                .padding(all = 12.dp)
                .weight(3f),
            currentAccount = profileUiState.currentAccount,
            actions = actions
        )

        AccountsLayout(
            isVisible = isVisible,
            modifier = Modifier
                .fillMaxHeight()
                .padding(top = 12.dp, end = 12.dp, bottom = 12.dp)
                .weight(7f),
            accounts = profileUiState.accounts,
            currentAccount = profileUiState.currentAccount,
            accountOperation = operationUiState.accountOp,
            accountSkinOperation = operationUiState.accountSkinOp,
            accountSkinDialogState = operationUiState.accountSkinDialogState,
            accountCapes = profileUiState.accountCapeOpMap,
            actions = actions
        )
    }

    LoginMenuOperation(loginUiState.menuOp, actions, profileUiState.authServers)
    MicrosoftLoginOperation(loginUiState.microsoftOp, actions)
    LocalLoginOperation(loginUiState.localOp, actions)
    OtherLoginOperation(loginUiState.otherOp, actions)
    ServerTypeOperation(operationUiState.serverOp, actions)
}

/**
 * 左侧登录方式菜单组件
 */
@Composable
private fun ActionsLayout(
    isVisible: Boolean,
    modifier: Modifier = Modifier,
    currentAccount: Account?,
    actions: AccountActions
) {
    val ctx = rememberAnimatedContext(isVisible = isVisible)
    val cyber = LocalNevStyle.current.cyber

    Column(
        modifier = modifier
            .animated(ctx, from = AnimatedDirection.Left)
            .fillMaxHeight()
    ) {
        //玩家模型预览
        val refreshWardrobe by AccountsManager.refreshWardrobe.collectAsStateWithLifecycle()
        val armModel = currentAccount?.skinModelType?.toArmModel()
        val skinStamp = currentAccount?.getSkinFile()?.lastModified()
        val capeStamp = currentAccount?.getCapeFile()?.lastModified()
        val skinBytes by produceState<ByteArray?>(
            null, currentAccount, refreshWardrobe, skinStamp, armModel
        ) {
            value = withContext(Dispatchers.IO) {
                currentAccount?.getSkinFile()?.takeIf { it.exists() }
                    ?.inputStream()?.use { it.readBytes() }
            }
        }
        val capeBytes by produceState<ByteArray?>(null, currentAccount, refreshWardrobe, capeStamp) {
            value = withContext(Dispatchers.IO) {
                currentAccount?.getCapeFile()?.takeIf { it.exists() }
                    ?.inputStream()?.use { it.readBytes() }
            }
        }
        val frameColor = NevRed.GradientStart
        if (cyber) {
            CyberAccountTitle(
                text = currentAccount?.username ?: stringResource(R.string.account_no_account),
                label = stringResource(R.string.account_cyber_active_profile)
            )
            Spacer(Modifier.height(8.dp))
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(nevShape(22.dp))
                .background(NevRed.PanelDeep.glassAlpha(0.85f))
                .border(1.dp, frameColor.copy(alpha = 0.4f), nevShape(22.dp))
                .drawBehind {
                    //penanda sudut ala HUD + cincin pijakan di bawah model
                    val len = 22.dp.toPx()
                    val m = 10.dp.toPx()
                    val w = 3.dp.toPx()
                    fun corner(x: Float, y: Float, dx: Float, dy: Float) {
                        drawLine(frameColor, Offset(x, y), Offset(x + dx * len, y), w)
                        drawLine(frameColor, Offset(x, y), Offset(x, y + dy * len), w)
                    }
                    corner(m, m, 1f, 1f)
                    corner(size.width - m, m, -1f, 1f)
                    corner(m, size.height - m, 1f, -1f)
                    corner(size.width - m, size.height - m, -1f, -1f)
                    val cx = size.width / 2f
                    val cy = size.height - 34.dp.toPx()
                    for (r in listOf(70.dp.toPx(), 50.dp.toPx())) {
                        drawOval(
                            color = frameColor.copy(alpha = 0.5f),
                            topLeft = Offset(cx - r, cy - r * 0.22f),
                            size = Size(r * 2, r * 0.44f),
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                    }
                }
        ) {
        PetModelView(
            modifier = Modifier.fillMaxSize(),
            skin = skinBytes,
            cape = capeBytes,
            arm = armModel,
            yaw = Math.toRadians(35.0).toFloat()
        )
        }

        Spacer(Modifier.height(12.dp))

        //添加账号
        NevGradientButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                actions.onIntent(AccountManageIntent.UpdateLoginMenuOp(LoginMenuOperation.Login))
            }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    modifier = Modifier.size(20.dp),
                    painter = painterResource(R.drawable.ic_add),
                    contentDescription = null
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.account_add_new_account),
                    fontWeight = FontWeight.Bold,
                    letterSpacing = if (cyber) 2.sp else TextUnit.Unspecified,
                    maxLines = 1
                )
            }
        }

        //Lemari Pakaian: buka dialog skin/jubah untuk akun aktif
        val canWardrobe = currentAccount != null &&
                currentAccount.isSkinChangeAllowed() && !currentAccount.isAuthServerAccount()
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(nevPillShape())
                .border(1.dp, NevRed.GradientStart.copy(alpha = if (canWardrobe) 0.5f else 0.2f), nevPillShape())
                .clickable(enabled = canWardrobe) {
                    currentAccount?.let {
                        actions.onIntent(
                            AccountManageIntent.UpdateAccountSkinOp(AccountSkinOperation.ChangeSkin(it))
                        )
                    }
                }
                .padding(vertical = 13.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                modifier = Modifier.size(20.dp),
                painter = painterResource(R.drawable.ic_checkroom),
                contentDescription = null,
                tint = NevRed.GradientStart.copy(alpha = if (canWardrobe) 1f else 0.4f)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.account_wardrobe),
                fontWeight = FontWeight.SemiBold,
                letterSpacing = if (cyber) 2.sp else TextUnit.Unspecified,
                color = NevRed.OnPanel.copy(alpha = if (canWardrobe) 1f else 0.4f),
                maxLines = 1
            )
        }
    }
}

/** Daftar Akun gaya Futuristik: akun aktif di kiri, skin di panggung, daftar akun di kanan. */
@Composable
private fun FuturisticAccountContent(
    isVisible: Boolean,
    profileUiState: AccountManageViewModel.ProfileUiState,
    operationUiState: AccountManageViewModel.OperationUiState,
    actions: AccountActions
) {
    val ctx = rememberAnimatedContext(isVisible = isVisible)
    val context = LocalContext.current
    val accounts = profileUiState.accounts
    val currentAccount = profileUiState.currentAccount

    AccountOperation(operationUiState.accountOp, actions)
    AccountSkinOperation(
        accountSkinOperation = operationUiState.accountSkinOp,
        skinDialogState = operationUiState.accountSkinDialogState,
        accountCapes = profileUiState.accountCapeOpMap,
        actions = actions
    )

    val refreshWardrobe by AccountsManager.refreshWardrobe.collectAsStateWithLifecycle()
    val armModel = currentAccount?.skinModelType?.toArmModel()
    val skinStamp = currentAccount?.getSkinFile()?.lastModified()
    val capeStamp = currentAccount?.getCapeFile()?.lastModified()
    val skinBytes by produceState<ByteArray?>(null, currentAccount, refreshWardrobe, skinStamp, armModel) {
        value = withContext(Dispatchers.IO) {
            currentAccount?.getSkinFile()?.takeIf { it.exists() }?.inputStream()?.use { it.readBytes() }
        }
    }
    val capeBytes by produceState<ByteArray?>(null, currentAccount, refreshWardrobe, capeStamp) {
        value = withContext(Dispatchers.IO) {
            currentAccount?.getCapeFile()?.takeIf { it.exists() }?.inputStream()?.use { it.readBytes() }
        }
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .animated(ctx),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        BackgroundCard(
            modifier = Modifier.weight(1f).fillMaxHeight(),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.account_cyber_active_profile),
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 2.sp
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        currentAccount?.let { PlayerFace(account = it, avatarSize = 40.dp) }
                        Column {
                            Text(
                                text = currentAccount?.username ?: stringResource(R.string.account_no_account),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            currentAccount?.let {
                                Text(
                                    text = getAccountTypeName(it),
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
                FutButton(
                    modifier = Modifier.fillMaxWidth(),
                    text = stringResource(R.string.account_add_new_account),
                    icon = R.drawable.ic_add,
                    primary = true,
                    onClick = {
                        actions.onIntent(AccountManageIntent.UpdateLoginMenuOp(LoginMenuOperation.Login))
                    }
                )
                FutButton(
                    modifier = Modifier.fillMaxWidth(),
                    text = stringResource(R.string.account_wardrobe),
                    icon = R.drawable.ic_checkroom,
                    enabled = currentAccount != null &&
                            currentAccount.isSkinChangeAllowed() && !currentAccount.isAuthServerAccount(),
                    onClick = {
                        currentAccount?.let {
                            actions.onIntent(
                                AccountManageIntent.UpdateAccountSkinOp(AccountSkinOperation.ChangeSkin(it))
                            )
                        }
                    }
                )
            }
        }

        Column(
            modifier = Modifier.weight(1.1f).fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                FutRings(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(80.dp)
                )
                PetModelView(
                    modifier = Modifier.fillMaxSize().padding(bottom = 24.dp),
                    skin = skinBytes,
                    cape = capeBytes,
                    arm = armModel,
                    yaw = Math.toRadians(35.0).toFloat()
                )
            }
            Text(
                text = currentAccount?.username ?: stringResource(R.string.account_no_account),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        BackgroundCard(
            modifier = Modifier.weight(1.6f).fillMaxHeight(),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text(
                        text = stringResource(R.string.account_cyber_list_title) + " · " + accounts.size,
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 2.sp
                    )
                }
                items(accounts, key = { it.uniqueUUID }) { account ->
                    AccountRowCard(
                        modifier = Modifier.fillMaxWidth(),
                        currentAccount = currentAccount,
                        account = account,
                        onSelected = { AccountsManager.setCurrentAccount(it) },
                        onRefreshClick = {
                            actions.onIntent(AccountManageIntent.RefreshAccount(account))
                        },
                        onCopyUUID = {
                            copyText(COPY_LABEL_ACCOUNT_UUID, account.profileId, context, true)
                        },
                        onDeleteClick = {
                            actions.onIntent(
                                AccountManageIntent.UpdateAccountOp(AccountOperation.Delete(account))
                            )
                        }
                    )
                }
            }
        }
    }
}

/** Daftar Akun gaya Default: profil + tombol di kiri, daftar akun dengan tombol ikon di kanan. */
@Composable
private fun NevAccountContent(
    isVisible: Boolean,
    profileUiState: AccountManageViewModel.ProfileUiState,
    operationUiState: AccountManageViewModel.OperationUiState,
    actions: AccountActions
) {
    val ctx = rememberAnimatedContext(isVisible = isVisible)
    val context = LocalContext.current
    val accounts = profileUiState.accounts
    val currentAccount = profileUiState.currentAccount

    AccountOperation(operationUiState.accountOp, actions)
    AccountSkinOperation(
        accountSkinOperation = operationUiState.accountSkinOp,
        skinDialogState = operationUiState.accountSkinDialogState,
        accountCapes = profileUiState.accountCapeOpMap,
        actions = actions
    )

    val refreshWardrobe by AccountsManager.refreshWardrobe.collectAsStateWithLifecycle()
    val armModel = currentAccount?.skinModelType?.toArmModel()
    val skinStamp = currentAccount?.getSkinFile()?.lastModified()
    val capeStamp = currentAccount?.getCapeFile()?.lastModified()
    val skinBytes by produceState<ByteArray?>(null, currentAccount, refreshWardrobe, skinStamp, armModel) {
        value = withContext(Dispatchers.IO) {
            currentAccount?.getSkinFile()?.takeIf { it.exists() }?.inputStream()?.use { it.readBytes() }
        }
    }
    val capeBytes by produceState<ByteArray?>(null, currentAccount, refreshWardrobe, capeStamp) {
        value = withContext(Dispatchers.IO) {
            currentAccount?.getCapeFile()?.takeIf { it.exists() }?.inputStream()?.use { it.readBytes() }
        }
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .animated(ctx),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CyberPanel(modifier = Modifier.weight(1f).fillMaxHeight()) {
            Column(
                modifier = Modifier.padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PetModelView(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    skin = skinBytes,
                    cape = capeBytes,
                    arm = armModel,
                    yaw = Math.toRadians(35.0).toFloat()
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = currentAccount?.username ?: stringResource(R.string.account_no_account),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    currentAccount?.let {
                        Text(
                            text = getAccountTypeName(it) + " · " + stringResource(R.string.account_active_badge),
                            style = MaterialTheme.typography.labelSmall,
                            color = NevRed.Muted,
                            maxLines = 1
                        )
                    }
                }
                CyberButton(
                    modifier = Modifier.fillMaxWidth(),
                    text = stringResource(R.string.account_add_new_account),
                    icon = R.drawable.ic_add,
                    primary = true,
                    onClick = {
                        actions.onIntent(AccountManageIntent.UpdateLoginMenuOp(LoginMenuOperation.Login))
                    }
                )
                CyberButton(
                    modifier = Modifier.fillMaxWidth(),
                    text = stringResource(R.string.account_wardrobe),
                    icon = R.drawable.ic_checkroom,
                    enabled = currentAccount != null &&
                            currentAccount.isSkinChangeAllowed() && !currentAccount.isAuthServerAccount(),
                    onClick = {
                        currentAccount?.let {
                            actions.onIntent(
                                AccountManageIntent.UpdateAccountSkinOp(AccountSkinOperation.ChangeSkin(it))
                            )
                        }
                    }
                )
            }
        }

        CyberPanel(modifier = Modifier.weight(2.2f).fillMaxHeight()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(accounts, key = { it.uniqueUUID }) { account ->
                    val selected = currentAccount?.uniqueUUID == account.uniqueUUID
                    DepthTile(
                        modifier = Modifier.fillMaxWidth(),
                        title = account.username,
                        subtitle = if (selected) {
                            getAccountTypeName(account) + " · " + stringResource(R.string.account_active_badge)
                        } else getAccountTypeName(account),
                        onClick = { if (!selected) AccountsManager.setCurrentAccount(account) },
                        leading = { PlayerFace(account = account, avatarSize = 36.dp) },
                        trailing = {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                CyberButton(
                                    text = null,
                                    description = stringResource(R.string.generic_refresh),
                                    icon = R.drawable.ic_refresh,
                                    enabled = account.accountType != AccountType.LOCAL.tag,
                                    onClick = {
                                        actions.onIntent(AccountManageIntent.RefreshAccount(account))
                                    }
                                )
                                CyberButton(
                                    text = null,
                                    description = stringResource(R.string.account_local_uuid_copy),
                                    icon = R.drawable.ic_copy_all_outlined,
                                    onClick = {
                                        copyText(COPY_LABEL_ACCOUNT_UUID, account.profileId, context, true)
                                    }
                                )
                                CyberButton(
                                    text = null,
                                    description = stringResource(R.string.generic_delete),
                                    icon = R.drawable.ic_delete_outlined,
                                    onClick = {
                                        actions.onIntent(
                                            AccountManageIntent.UpdateAccountOp(AccountOperation.Delete(account))
                                        )
                                    }
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}

/** Daftar Akun gaya Cyber: profil di kiri, model di tengah, aksi di kanan, daftar akun di bawah. */
@Composable
private fun CyberAccountContent(
    isVisible: Boolean,
    profileUiState: AccountManageViewModel.ProfileUiState,
    operationUiState: AccountManageViewModel.OperationUiState,
    actions: AccountActions
) {
    val ctx = rememberAnimatedContext(isVisible = isVisible)
    val context = LocalContext.current
    val accounts = profileUiState.accounts
    val currentAccount = profileUiState.currentAccount

    AccountOperation(operationUiState.accountOp, actions)
    AccountSkinOperation(
        accountSkinOperation = operationUiState.accountSkinOp,
        skinDialogState = operationUiState.accountSkinDialogState,
        accountCapes = profileUiState.accountCapeOpMap,
        actions = actions
    )

    val refreshWardrobe by AccountsManager.refreshWardrobe.collectAsStateWithLifecycle()
    val armModel = currentAccount?.skinModelType?.toArmModel()
    val skinStamp = currentAccount?.getSkinFile()?.lastModified()
    val capeStamp = currentAccount?.getCapeFile()?.lastModified()
    val skinBytes by produceState<ByteArray?>(null, currentAccount, refreshWardrobe, skinStamp, armModel) {
        value = withContext(Dispatchers.IO) {
            currentAccount?.getSkinFile()?.takeIf { it.exists() }?.inputStream()?.use { it.readBytes() }
        }
    }
    val capeBytes by produceState<ByteArray?>(null, currentAccount, refreshWardrobe, capeStamp) {
        value = withContext(Dispatchers.IO) {
            currentAccount?.getCapeFile()?.takeIf { it.exists() }?.inputStream()?.use { it.readBytes() }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .animated(ctx),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                CyberAccountTitle(
                    text = currentAccount?.username ?: stringResource(R.string.account_no_account),
                    label = stringResource(R.string.account_cyber_active_profile)
                )
            }
            CyberPanel(modifier = Modifier.weight(1.6f).fillMaxHeight()) {
                PetModelView(
                    modifier = Modifier.fillMaxSize(),
                    skin = skinBytes,
                    cape = capeBytes,
                    arm = armModel,
                    yaw = Math.toRadians(35.0).toFloat()
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val account = currentAccount
                val canWardrobe = account != null &&
                        account.isSkinChangeAllowed() && !account.isAuthServerAccount()
                CyberButton(
                    modifier = Modifier.fillMaxWidth(),
                    text = stringResource(R.string.account_wardrobe),
                    icon = R.drawable.ic_checkroom,
                    primary = true,
                    enabled = canWardrobe,
                    onClick = {
                        account?.let {
                            actions.onIntent(
                                AccountManageIntent.UpdateAccountSkinOp(AccountSkinOperation.ChangeSkin(it))
                            )
                        }
                    }
                )
                CyberButton(
                    modifier = Modifier.fillMaxWidth(),
                    text = stringResource(R.string.account_local_uuid_copy),
                    icon = R.drawable.ic_copy_all_outlined,
                    enabled = account != null,
                    onClick = {
                        account?.let { copyText(COPY_LABEL_ACCOUNT_UUID, it.profileId, context, true) }
                    }
                )
                CyberButton(
                    modifier = Modifier.fillMaxWidth(),
                    text = stringResource(R.string.generic_refresh),
                    icon = R.drawable.ic_refresh,
                    enabled = account != null && account.accountType != AccountType.LOCAL.tag,
                    onClick = {
                        account?.let { actions.onIntent(AccountManageIntent.RefreshAccount(it)) }
                    }
                )
                CyberButton(
                    modifier = Modifier.fillMaxWidth(),
                    text = stringResource(R.string.generic_delete),
                    icon = R.drawable.ic_delete_outlined,
                    enabled = account != null,
                    onClick = {
                        account?.let {
                            actions.onIntent(
                                AccountManageIntent.UpdateAccountOp(AccountOperation.Delete(it))
                            )
                        }
                    }
                )
            }
        }

        Text(
            text = stringResource(R.string.account_cyber_list_title) + " · " + accounts.size,
            style = MaterialTheme.typography.labelSmall,
            color = NevRed.Muted,
            letterSpacing = 2.sp
        )
        LazyRow(
            modifier = Modifier.fillMaxWidth().height(58.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(accounts, key = { it.uniqueUUID }) { account ->
                val selected = currentAccount?.uniqueUUID == account.uniqueUUID
                CyberPanel(
                    modifier = Modifier.width(190.dp).fillMaxHeight(),
                    selected = selected,
                    onClick = { if (!selected) AccountsManager.setCurrentAccount(account) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PlayerFace(account = account, avatarSize = 36.dp)
                        Column {
                            Text(
                                text = account.username,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = getAccountTypeName(account),
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
            item {
                CyberButton(
                    modifier = Modifier.fillMaxHeight(),
                    text = stringResource(R.string.account_add_new_account),
                    icon = R.drawable.ic_add,
                    primary = true,
                    onClick = {
                        actions.onIntent(AccountManageIntent.UpdateLoginMenuOp(LoginMenuOperation.Login))
                    }
                )
            }
        }
    }
}

@Composable
private fun LoginMenuOperation(
    operation: LoginMenuOperation,
    actions: AccountActions,
    authServers: List<AuthServer>
) {
    when (operation) {
        LoginMenuOperation.None -> {}
        LoginMenuOperation.Login -> {
            LoginMenuDialog(
                onDismissRequest = {
                    actions.onIntent(
                        AccountManageIntent.UpdateLoginMenuOp(LoginMenuOperation.None)
                    )
                },
                authServers = authServers,
                onMicrosoftLogin = {
                    if (!isMicrosoftLogging()) {
                        actions.onIntent(
                            AccountManageIntent.UpdateMicrosoftLoginOp(
                                MicrosoftLoginOperation.Tip
                            )
                        )
                    }
                },
                onLocalLogin = {
                    actions.onIntent(AccountManageIntent.UpdateLocalLoginOp(LocalLoginOperation.Edit))
                },
                onAuthServerLogin = { server ->
                    actions.onIntent(
                        AccountManageIntent.UpdateOtherLoginOp(
                            OtherLoginOperation.OnLogin(server)
                        )
                    )
                },
                onAddAuthServer = {
                    actions.onIntent(AccountManageIntent.UpdateServerOp(ServerOperation.AddNew))
                },
                onDeleteAuthServer = { server ->
                    actions.onIntent(
                        AccountManageIntent.UpdateServerOp(
                            ServerOperation.Delete(server)
                        )
                    )
                }
            )
        }
    }
}

/**
 * 微软登录相关逻辑处理
 */
@Composable
private fun MicrosoftLoginOperation(
    operation: MicrosoftLoginOperation,
    actions: AccountActions
) {
    when (operation) {
        is MicrosoftLoginOperation.None -> {}
        is MicrosoftLoginOperation.Tip -> {
            MicrosoftLoginTipDialog(
                onDismissRequest = {
                    actions.onIntent(
                        AccountManageIntent.UpdateMicrosoftLoginOp(
                            MicrosoftLoginOperation.None
                        )
                    )
                },
                onConfirm = {
                    actions.onIntent(
                        AccountManageIntent.UpdateMicrosoftLoginOp(
                            MicrosoftLoginOperation.SelectBrowser
                        )
                    )
                },
                openLink = actions.openLink
            )
        }
        is MicrosoftLoginOperation.SelectBrowser -> {
            MicrosoftLoginMethodDialog(
                onDismissRequest = {
                    actions.onIntent(
                        AccountManageIntent.UpdateMicrosoftLoginOp(
                            MicrosoftLoginOperation.None
                        )
                    )
                },
                onSystemBrowser = {
                    actions.onIntent(
                        AccountManageIntent.PerformMicrosoftLogin(
                            useSystemBrowser = true,
                            toWeb = actions.navigateToWeb,
                            toSystemBrowser = actions.openLink,
                            backToMain = actions.backToMainScreen,
                            checkIfInWebScreen = actions.checkIfInWebScreen
                        )
                    )
                },
                onInternalBrowser = {
                    actions.onIntent(
                        AccountManageIntent.PerformMicrosoftLogin(
                            useSystemBrowser = false,
                            toWeb = actions.navigateToWeb,
                            toSystemBrowser = actions.openLink,
                            backToMain = actions.backToMainScreen,
                            checkIfInWebScreen = actions.checkIfInWebScreen
                        )
                    )
                }
            )
        }
    }
}

/**
 * 离线账号登录相关逻辑处理
 */
@Composable
private fun LocalLoginOperation(
    operation: LocalLoginOperation,
    actions: AccountActions
) {
    when (operation) {
        is LocalLoginOperation.None -> {}
        is LocalLoginOperation.Edit -> {
            LocalLoginDialog(
                onDismissRequest = {
                    actions.onIntent(
                        AccountManageIntent.UpdateLocalLoginOp(
                            LocalLoginOperation.None
                        )
                    )
                },
                onConfirm = { isInvalid, name, uuid ->
                    val nextOp = if (isInvalid) LocalLoginOperation.Alert(
                        name,
                        uuid
                    ) else LocalLoginOperation.Create(name, uuid)
                    actions.onIntent(AccountManageIntent.UpdateLocalLoginOp(nextOp))
                },
                openLink = actions.openLink
            )
        }

        is LocalLoginOperation.Create -> {
            LaunchedEffect(operation) {
                actions.onIntent(
                    AccountManageIntent.CreateLocalAccount(
                        operation.userName,
                        operation.userUUID
                    )
                )
            }
        }

        is LocalLoginOperation.Alert -> {
            SimpleAlertDialog(
                title = stringResource(R.string.account_supporting_username_invalid_title),
                text = {
                    Text(text = stringResource(R.string.account_supporting_username_invalid_local_message_hint1))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.account_supporting_username_invalid_local_message_hint2),
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = stringResource(R.string.account_supporting_username_invalid_local_message_hint3))
                    Text(text = stringResource(R.string.account_supporting_username_invalid_local_message_hint4))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.account_supporting_username_invalid_local_message_hint5),
                        fontWeight = FontWeight.Bold
                    )
                },
                confirmText = stringResource(R.string.account_supporting_username_invalid_still_use),
                onConfirm = {
                    actions.onIntent(
                        AccountManageIntent.UpdateLocalLoginOp(
                            LocalLoginOperation.Create(operation.userName, operation.userUUID)
                        )
                    )
                },
                onCancel = {
                    actions.onIntent(
                        AccountManageIntent.UpdateLocalLoginOp(
                            LocalLoginOperation.None
                        )
                    )
                }
            )
        }
    }
}

/**
 * 第三方验证服务器登录逻辑处理
 */
@Composable
private fun OtherLoginOperation(
    operation: OtherLoginOperation,
    actions: AccountActions
) {
    when (operation) {
        is OtherLoginOperation.None -> {}
        is OtherLoginOperation.OnLogin -> {
            OtherServerLoginDialog(
                server = operation.server,
                onRegisterClick = { url ->
                    actions.openLink(url)
                    actions.onIntent(AccountManageIntent.UpdateOtherLoginOp(OtherLoginOperation.None))
                },
                onDismissRequest = {
                    actions.onIntent(
                        AccountManageIntent.UpdateOtherLoginOp(
                            OtherLoginOperation.None
                        )
                    )
                },
                onConfirm = { email, password ->
                    actions.onIntent(AccountManageIntent.UpdateOtherLoginOp(OtherLoginOperation.None))
                    actions.onIntent(
                        AccountManageIntent.LoginWithOtherServer(
                            operation.server,
                            email,
                            password
                        )
                    )
                }
            )
        }

        is OtherLoginOperation.OnFailed -> {
            LaunchedEffect(operation) {
                actions.submitError(
                    ErrorViewModel.ThrowableMessage(
                        title = androidText(R.string.account_logging_in_failed),
                        message = actions.formatError(operation.th)
                    )
                )
                actions.onIntent(AccountManageIntent.UpdateOtherLoginOp(OtherLoginOperation.None))
            }
        }

        is OtherLoginOperation.SelectRole -> {
            SimpleListDialog(
                title = stringResource(R.string.account_other_login_select_role),
                items = operation.profiles,
                onItemSelected = { operation.selected(it) },
                onDismissRequest = {
                    actions.onIntent(
                        AccountManageIntent.UpdateOtherLoginOp(
                            OtherLoginOperation.None
                        )
                    )
                },
                itemLayout = { item, isCurrent, onClick ->
                    SimpleListItem(
                        selected = isCurrent,
                        itemName = item.name,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onClick
                    )
                }
            )
        }
    }
}

/**
 * 验证服务器管理操作逻辑处理
 */
@Composable
private fun ServerTypeOperation(
    operation: ServerOperation,
    actions: AccountActions
) {
    when (operation) {
        is ServerOperation.AddNew -> {
            var serverUrl by rememberSaveable { mutableStateOf("") }
            SimpleEditDialog(
                title = stringResource(R.string.account_add_new_server),
                value = serverUrl,
                onValueChange = { serverUrl = it.trim() },
                label = { Text(text = stringResource(R.string.account_label_server_url)) },
                singleLine = true,
                onDismissRequest = {
                    actions.onIntent(
                        AccountManageIntent.UpdateServerOp(
                            ServerOperation.None
                        )
                    )
                },
                onConfirm = {
                    if (serverUrl.isNotEmpty()) {
                        actions.onIntent(AccountManageIntent.AddServer(serverUrl))
                    }
                }
            )
        }

        is ServerOperation.Delete -> {
            SimpleAlertDialog(
                title = stringResource(R.string.account_other_login_delete_server_title),
                text = stringResource(
                    R.string.account_other_login_delete_server_message,
                    operation.server.serverName
                ),
                onDismiss = { actions.onIntent(AccountManageIntent.UpdateServerOp(ServerOperation.None)) },
                onConfirm = { actions.onIntent(AccountManageIntent.DeleteServer(operation.server)) }
            )
        }

        is ServerOperation.OnThrowable -> {
            LaunchedEffect(operation) {
                actions.submitError(
                    ErrorViewModel.ThrowableMessage(
                        title = androidText(R.string.account_other_login_adding_failure),
                        message = androidText(operation.throwable.getMessageOrToString())
                    )
                )
                actions.onIntent(AccountManageIntent.UpdateServerOp(ServerOperation.None))
            }
        }

        is ServerOperation.None -> {}
    }
}

/**
 * 账号列表组件
 */
@Composable
private fun AccountsLayout(
    isVisible: Boolean,
    modifier: Modifier = Modifier,
    accounts: List<Account>,
    currentAccount: Account?,
    accountOperation: AccountOperation,
    accountSkinOperation: AccountSkinOperation,
    accountSkinDialogState: AccountManageViewModel.AccountSkinDialogState,
    accountCapes: Map<String, List<PlayerProfile.Cape>>,
    actions: AccountActions
) {
    val ctx = rememberAnimatedContext(isVisible = isVisible)
    val context = LocalContext.current

    AccountOperation(accountOperation, actions)

    AccountSkinOperation(
        accountSkinOperation = accountSkinOperation,
        skinDialogState = accountSkinDialogState,
        accountCapes = accountCapes,
        actions = actions
    )

    Column(modifier = modifier.animated(ctx)) {
        if (LocalNevStyle.current.cyber) {
            CyberAccountTitle(
                text = stringResource(R.string.account_cyber_list_title),
                label = accounts.size.toString()
            )
            Spacer(Modifier.height(8.dp))
        }
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
        if (accounts.isNotEmpty()) {
            val scrollState = rememberLazyListState()
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .nonInteractiveScrollbar(
                        state = scrollState.scrollIndicatorState!!,
                        orientation = Orientation.Vertical,
                    ),
                contentPadding = PaddingValues(vertical = 2.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                state = scrollState,
            ) {
                items(accounts, key = { it.uniqueUUID }) { account ->
                    AccountRowCard(
                        modifier = Modifier.fillMaxWidth(),
                        currentAccount = currentAccount,
                        account = account,
                        onSelected = { AccountsManager.setCurrentAccount(it) },
                        onRefreshClick = {
                            actions.onIntent(AccountManageIntent.RefreshAccount(account))
                        },
                        onCopyUUID = {
                            copyText(COPY_LABEL_ACCOUNT_UUID, account.profileId, context, true)
                        },
                        onDeleteClick = {
                            actions.onIntent(
                                AccountManageIntent.UpdateAccountOp(AccountOperation.Delete(account))
                            )
                        }
                    )
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                ScalingLabel(
                    modifier = Modifier.align(Alignment.Center),
                    text = stringResource(R.string.account_no_account)
                )
            }
        }
        }
    }
}

/** Judul bagian bergaya Cyber: huruf berjarak, keterangan kecil, dan garis neon pendek. */
@Composable
private fun CyberAccountTitle(text: String, label: String) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                modifier = Modifier.weight(1f),
                text = text,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                letterSpacing = 3.sp,
                color = NevRed.OnPanel,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                letterSpacing = 2.sp,
                color = NevRed.GradientStart,
                maxLines = 1
            )
        }
        Box(
            modifier = Modifier
                .padding(top = 4.dp)
                .width(64.dp)
                .height(2.dp)
                .background(NevRed.GradientStart)
        )
    }
}

/**
 * 账号皮肤操作逻辑处理
 */
@Composable
private fun AccountSkinOperation(
    accountSkinOperation: AccountSkinOperation,
    skinDialogState: AccountManageViewModel.AccountSkinDialogState,
    accountCapes: Map<String, List<PlayerProfile.Cape>>,
    actions: AccountActions
) {
    when (accountSkinOperation) {
        is AccountSkinOperation.None -> {}
        is AccountSkinOperation.ChangeSkin -> {
            val account = accountSkinOperation.account
            ChangeSkinDialog(
                account = account,
                availableCapes = accountCapes[account.uniqueUUID],
                skinState = skinDialogState.pendingSkinData,
                onSkinStateChange = { skinState ->
                    actions.onIntent(
                        AccountManageIntent.UpdatePendingSkinData(
                            skinState
                        )
                    )
                },
                capeState = skinDialogState.pendingCapeData,
                onCapeStateChange = { capeState ->
                    actions.onIntent(
                        AccountManageIntent.UpdatePendingCapeData(
                            capeState
                        )
                    )
                },
                isImportingSkin = skinDialogState.importingSkin,
                onSkinPicked = { uri ->
                    actions.onIntent(
                        AccountManageIntent.OnSkinPicked(uri)
                    )
                },
                onSkinFromSource = { direct, texture, value, signature ->
                    actions.onIntent(
                        AccountManageIntent.OnSkinSource(direct, texture, value, signature)
                    )
                },
                onDismissRequest = {
                    actions.onIntent(AccountManageIntent.ResetAccountSkinDialogState)
                    actions.onIntent(AccountManageIntent.UpdateAccountSkinOp(AccountSkinOperation.None))
                },
                onResetSkin = {
                    actions.onIntent(AccountManageIntent.ResetSkin(account))
                },
                onFetchCapes = {
                    actions.onIntent(AccountManageIntent.FetchMicrosoftCapes(account))
                },
                onApplySkin = { file, model ->
                    actions.onIntent(AccountManageIntent.ApplySkin(account, file, model))
                },
                onApplyCape = { cape ->
                    if (account.isMicrosoftAccount()) {
                        actions.onIntent(AccountManageIntent.ApplyMicrosoftCape(account, cape))
                    } else {
                        actions.onIntent(AccountManageIntent.ApplyLocalCape(account, cape))
                    }
                }
            )
        }
    }
}

/**
 * 通用账号管理操作逻辑处理（如删除确认）
 */
@Composable
private fun AccountOperation(
    operation: AccountOperation,
    actions: AccountActions
) {
    when (operation) {
        is AccountOperation.Delete -> {
            SimpleAlertDialog(
                title = stringResource(R.string.account_delete_title),
                text = stringResource(R.string.account_delete_message, operation.account.username),
                onConfirm = { actions.onIntent(AccountManageIntent.DeleteAccount(operation.account)) },
                onDismiss = { actions.onIntent(AccountManageIntent.UpdateAccountOp(AccountOperation.None)) }
            )
        }

        is AccountOperation.OnFailed -> {
            LaunchedEffect(operation) {
                actions.submitError(
                    ErrorViewModel.ThrowableMessage(
                        title = androidText(R.string.account_logging_in_failed),
                        message = actions.formatError(operation.th)
                    )
                )
                actions.onIntent(AccountManageIntent.UpdateAccountOp(AccountOperation.None))
            }
        }

        is AccountOperation.OnRelogin -> {
            if (operation.account.isMicrosoftAccount()) {
                MicrosoftReloginDialog(
                    onDismissRequest = {
                        actions.onIntent(AccountManageIntent.UpdateAccountOp(AccountOperation.None))
                    },
                    onConfirm = {
                        actions.onIntent(AccountManageIntent.UpdateAccountOp(AccountOperation.None))
                        actions.onIntent(
                            AccountManageIntent.UpdateMicrosoftLoginOp(
                                MicrosoftLoginOperation.SelectBrowser
                            )
                        )
                    }
                )
            } else {
                OtherAccountReloginDialog(
                    account = operation.account,
                    logging = operation.logging,
                    error = operation.error,
                    onDismissRequest = {
                        actions.onIntent(AccountManageIntent.UpdateAccountOp(AccountOperation.None))
                    },
                    onConfirm = { password ->
                        actions.onIntent(
                            AccountManageIntent.UpdateAccountOp(
                                AccountOperation.OnRelogin(operation.account, logging = true)
                            )
                        )
                        actions.onIntent(
                            AccountManageIntent.ReloginOtherAccount(
                                account = operation.account,
                                password = password
                            )
                        )
                    }
                )
            }
        }

        is AccountOperation.None -> {}
    }
}

@Preview(showBackground = true, widthDp = 800, heightDp = 480)
@Composable
private fun AccountManageContentPreview() {
    CompositionLocalProvider(LocalBackgroundViewModel provides null) {
        MaterialExpressiveTheme {
            Surface {
                AccountManageContent(
                    isVisible = true,
                    loginUiState = AccountManageViewModel.LoginUiState(),
                    profileUiState = AccountManageViewModel.ProfileUiState(),
                    operationUiState = AccountManageViewModel.OperationUiState(),
                    actions = AccountActions(
                        onIntent = {},
                        openLink = {},
                        backToMainScreen = {},
                        navigateToWeb = {},
                        checkIfInWebScreen = { false },
                        formatError = { AndroidStringText.Text("") },
                        submitError = {},
                    )
                )
            }
        }
    }
}

/** Daftar Akun gaya Hero: model + tombol di kiri, akun berupa blok di kanan. */
@Composable
private fun HeroAccountContent(
    isVisible: Boolean,
    profileUiState: AccountManageViewModel.ProfileUiState,
    operationUiState: AccountManageViewModel.OperationUiState,
    actions: AccountActions
) {
    val ctx = rememberAnimatedContext(isVisible = isVisible)
    val context = LocalContext.current
    val accounts = profileUiState.accounts
    val currentAccount = profileUiState.currentAccount

    AccountOperation(operationUiState.accountOp, actions)
    AccountSkinOperation(
        accountSkinOperation = operationUiState.accountSkinOp,
        skinDialogState = operationUiState.accountSkinDialogState,
        accountCapes = profileUiState.accountCapeOpMap,
        actions = actions
    )

    val refreshWardrobe by AccountsManager.refreshWardrobe.collectAsStateWithLifecycle()
    val armModel = currentAccount?.skinModelType?.toArmModel()
    val skinStamp = currentAccount?.getSkinFile()?.lastModified()
    val capeStamp = currentAccount?.getCapeFile()?.lastModified()
    val skinBytes by produceState<ByteArray?>(null, currentAccount, refreshWardrobe, skinStamp, armModel) {
        value = withContext(Dispatchers.IO) {
            currentAccount?.getSkinFile()?.takeIf { it.exists() }?.inputStream()?.use { it.readBytes() }
        }
    }
    val capeBytes by produceState<ByteArray?>(null, currentAccount, refreshWardrobe, capeStamp) {
        value = withContext(Dispatchers.IO) {
            currentAccount?.getCapeFile()?.takeIf { it.exists() }?.inputStream()?.use { it.readBytes() }
        }
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .animated(ctx),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(
            modifier = Modifier.weight(3f).fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            HeroBlock(modifier = Modifier.weight(1f).fillMaxWidth()) {
                PetModelView(
                    modifier = Modifier.fillMaxSize(),
                    skin = skinBytes,
                    cape = capeBytes,
                    arm = armModel,
                    yaw = Math.toRadians(35.0).toFloat()
                )
            }
            HeroButton(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(R.string.account_add_new_account),
                icon = R.drawable.ic_add,
                primary = true,
                onClick = {
                    actions.onIntent(AccountManageIntent.UpdateLoginMenuOp(LoginMenuOperation.Login))
                }
            )
            HeroButton(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(R.string.account_wardrobe),
                icon = R.drawable.ic_checkroom,
                enabled = currentAccount != null &&
                        currentAccount.isSkinChangeAllowed() && !currentAccount.isAuthServerAccount(),
                onClick = {
                    currentAccount?.let {
                        actions.onIntent(
                            AccountManageIntent.UpdateAccountSkinOp(AccountSkinOperation.ChangeSkin(it))
                        )
                    }
                }
            )
        }

        Column(
            modifier = Modifier.weight(7f).fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            HeroHeading(
                title = stringResource(R.string.account_cyber_list_title) + " · " + accounts.size
            )
            if (accounts.isNotEmpty()) {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    items(accounts, key = { it.uniqueUUID }) { account ->
                        val selected = currentAccount?.uniqueUUID == account.uniqueUUID
                        HeroBlock(
                            modifier = Modifier.fillMaxWidth(),
                            selected = selected,
                            onClick = { if (!selected) AccountsManager.setCurrentAccount(account) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PlayerFace(account = account, avatarSize = 44.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = account.username,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Black,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = getAccountTypeName(account) +
                                                if (selected) " · " + stringResource(R.string.account_active_badge) else "",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                                HeroButton(
                                    text = null,
                                    icon = R.drawable.ic_refresh,
                                    description = stringResource(R.string.generic_refresh),
                                    enabled = account.accountType != AccountType.LOCAL.tag,
                                    onClick = { actions.onIntent(AccountManageIntent.RefreshAccount(account)) }
                                )
                                HeroButton(
                                    text = null,
                                    icon = R.drawable.ic_copy_all_outlined,
                                    description = stringResource(R.string.account_local_uuid_copy),
                                    onClick = { copyText(COPY_LABEL_ACCOUNT_UUID, account.profileId, context, true) }
                                )
                                HeroButton(
                                    text = null,
                                    icon = R.drawable.ic_delete_outlined,
                                    description = stringResource(R.string.generic_delete),
                                    danger = true,
                                    onClick = {
                                        actions.onIntent(
                                            AccountManageIntent.UpdateAccountOp(AccountOperation.Delete(account))
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    ScalingLabel(text = stringResource(R.string.account_no_account))
                }
            }
        }
    }
}
