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

package com.movtery.zalithlauncher.ui.screens.content.download.game

import com.movtery.zalithlauncher.ui.theme.glassAlpha
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import com.movtery.zalithlauncher.ui.theme.RoundedCornerShape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.movtery.zalithlauncher.ui.theme.NevActionButton
import com.movtery.zalithlauncher.ui.theme.NevInnerPanel
import com.movtery.zalithlauncher.ui.theme.NevPanelFrame
import com.movtery.zalithlauncher.ui.theme.NevRed
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.addons.modloader.ModLoader
import com.movtery.zalithlauncher.game.addons.modloader.fabriclike.fabric.FabricAPIVersions
import com.movtery.zalithlauncher.game.addons.modloader.fabriclike.fabric.FabricVersions
import com.movtery.zalithlauncher.game.addons.modloader.fabriclike.legacyfabric.LegacyFabricAPIVersions
import com.movtery.zalithlauncher.game.addons.modloader.fabriclike.legacyfabric.LegacyFabricVersions
import com.movtery.zalithlauncher.game.addons.modloader.fabriclike.quilt.QuiltAPIVersions
import com.movtery.zalithlauncher.game.addons.modloader.fabriclike.quilt.QuiltVersions
import com.movtery.zalithlauncher.game.addons.modloader.forgelike.forge.ForgeVersion
import com.movtery.zalithlauncher.game.addons.modloader.forgelike.forge.ForgeVersions
import com.movtery.zalithlauncher.game.addons.modloader.forgelike.neoforge.NeoForgeVersions
import com.movtery.zalithlauncher.game.addons.modloader.optifine.OptiFineVersion
import com.movtery.zalithlauncher.game.addons.modloader.optifine.OptiFineVersions
import com.movtery.zalithlauncher.game.download.game.GameDownloadInfo
import com.movtery.zalithlauncher.game.version.installed.VersionsManager.isVersionExists
import com.movtery.zalithlauncher.game.versioninfo.MinecraftVersion
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.ui.components.AnimatedColumn
import com.movtery.zalithlauncher.ui.components.SimpleTextInputField
import com.movtery.zalithlauncher.ui.components.animated
import com.movtery.zalithlauncher.ui.components.rememberAnimatedContext
import com.movtery.zalithlauncher.ui.components.verticalScrollWithBar
import com.movtery.zalithlauncher.ui.screens.NestedNavKey
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.screens.TitledNavKey
import com.movtery.zalithlauncher.ui.screens.content.elements.getGameVersionIconRes
import com.movtery.zalithlauncher.ui.screens.content.elements.isFilenameInvalid
import com.movtery.zalithlauncher.ui.theme.cardColor
import com.movtery.zalithlauncher.ui.theme.onCardColor
import com.movtery.zalithlauncher.utils.animation.getAnimateTween
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

private class AddonsViewModel(
    private val gameVersion: String,
    loaderSupports: LoaderVerSupports
) : ViewModel() {
    val addonList = AddonList()
    val currentAddon = CurrentAddon()
    var refreshIcon by mutableStateOf(false)
        private set

    fun refreshIcon() {
        refreshIcon = !refreshIcon
    }

    fun reloadOptiFine() = launchAddonReload(
        { currentAddon.optifineState = it },
        { OptiFineVersions.fetchOptiFineList(gameVersion = gameVersion) },
        { addonList.optifineList = it }
    )

    fun reloadForge() = launchAddonReload(
        { currentAddon.forgeState = it },
        { ForgeVersions.fetchForgeList(gameVersion) },
        { addonList.forgeList = it }
    )

    fun reloadNeoForge() = launchAddonReload(
        { currentAddon.neoforgeState = it },
        { NeoForgeVersions.fetchNeoForgeList(gameVersion = gameVersion) },
        { addonList.neoforgeList = it }
    )

    fun reloadFabric() = launchAddonReload(
        { currentAddon.fabricState = it },
        { FabricVersions.fetchFabricLoaderList(gameVersion) },
        { addonList.fabricList = it }
    )

    fun reloadFabricAPI() = launchAddonReload(
        { currentAddon.fabricAPIState = it },
        { FabricAPIVersions.fetchVersionList(gameVersion) },
        {
            addonList.fabricAPIList = it
            //检查用户是否已经选择了 Fabric Loader
            if (currentAddon.fabricVersion.value != null) {
                //如果已经选择，这里将会自动选择 Fabric API
                currentAddon.fabricAPIVersion.value = it?.firstOrNull()
            }
        }
    )

    fun reloadLegacyFabric() = launchAddonReload(
        { currentAddon.legacyFabricState = it },
        { LegacyFabricVersions.fetchFabricLoaderList(gameVersion) },
        { addonList.legacyFabricList = it }
    )

    fun reloadLegacyFabricAPI() = launchAddonReload(
        { currentAddon.legacyFabricAPIState = it },
        { LegacyFabricAPIVersions.fetchVersionList(gameVersion) },
        {
            addonList.legacyFabricAPIList = it
            //检查用户是否已经选择了 Legacy Fabric
            if (currentAddon.legacyFabricVersion.value != null) {
                //如果已经选择，这里将会自动选择 Legacy Fabric API
                currentAddon.legacyFabricAPIVersion.value = it?.firstOrNull()
            }
        }
    )

    fun reloadQuilt() = launchAddonReload(
        { currentAddon.quiltState = it },
        { QuiltVersions.fetchQuiltLoaderList(gameVersion) },
        { addonList.quiltList = it }
    )

    fun reloadQuiltAPI() = launchAddonReload(
        { currentAddon.quiltAPIState = it },
        { QuiltAPIVersions.fetchVersionList(gameVersion) },
        {
            addonList.quiltAPIList = it
            //检查用户是否已经选择了 Quilt Loader
            if (currentAddon.quiltVersion.value != null) {
                //如果已经选择，这里将会自动选择 Quilted Fabric API
                currentAddon.quiltAPIVersion.value = it?.firstOrNull()
            }
        }
    )

    /** Pilih otomatis versi terbaru loader yang dipilih dari dropdown baris versi (Hero). */
    fun applyPreselect() {
        val loader = PendingLoaderPreselect.loader ?: return
        PendingLoaderPreselect.loader = null
        viewModelScope.launch {
            fun ready(): Boolean = when (loader) {
                ModLoader.OPTIFINE -> addonList.optifineList != null
                ModLoader.FORGE -> addonList.forgeList != null
                ModLoader.NEOFORGE -> addonList.neoforgeList != null
                ModLoader.FABRIC -> addonList.fabricList != null
                ModLoader.QUILT -> addonList.quiltList != null
                ModLoader.LEGACY_FABRIC -> addonList.legacyFabricList != null
                else -> true
            }
            var waited = 0
            while (!ready() && waited < 20000) {
                kotlinx.coroutines.delay(150)
                waited += 150
            }
            when (loader) {
                ModLoader.OPTIFINE -> currentAddon.optifineVersion.value = addonList.optifineList?.firstOrNull()
                ModLoader.FORGE -> currentAddon.forgeVersion.value = addonList.forgeList?.firstOrNull()
                ModLoader.NEOFORGE -> currentAddon.neoforgeVersion.value = addonList.neoforgeList?.firstOrNull()
                ModLoader.FABRIC -> {
                    currentAddon.fabricVersion.value = addonList.fabricList?.firstOrNull()
                    currentAddon.fabricAPIVersion.value = addonList.fabricAPIList?.firstOrNull()
                }
                ModLoader.QUILT -> {
                    currentAddon.quiltVersion.value = addonList.quiltList?.firstOrNull()
                    currentAddon.quiltAPIVersion.value = addonList.quiltAPIList?.firstOrNull()
                }
                ModLoader.LEGACY_FABRIC -> {
                    currentAddon.legacyFabricVersion.value = addonList.legacyFabricList?.firstOrNull()
                    currentAddon.legacyFabricAPIVersion.value = addonList.legacyFabricAPIList?.firstOrNull()
                }
                else -> return@launch
            }
            currentAddon.updateIncompatibleState(loader, addonList)
            refreshIcon()
        }
    }

    private fun <T> launchAddonReload(
        updateState: (AddonState) -> Unit,
        fetch: suspend () -> T?,
        onSuccess: (T?) -> Unit
    ) {
        viewModelScope.launch {
            runWithState(updateState, fetch).also(onSuccess)
        }
    }

    init {
        reloadOptiFine()
        reloadForge()
        if (loaderSupports.isNeoForgeSupports) {
            reloadNeoForge()
        }
        if (loaderSupports.isFabricSupports) {
            reloadFabric()
            reloadFabricAPI()
        }
        if (loaderSupports.isLegacyFabricSupports) {
            reloadLegacyFabric()
            reloadLegacyFabricAPI()
        }
        if (loaderSupports.isQuiltSupports) {
            reloadQuilt()
            reloadQuiltAPI()
        }
    }

    override fun onCleared() {
        viewModelScope.cancel()
    }
}

/**
 * 下载游戏页面（选择附加内容）
 * @param refreshErrorCheck 刷新版本名称错误检查
 */
@Composable
fun DownloadGameWithAddonScreen(
    mainScreenKey: TitledNavKey?,
    downloadScreenKey: TitledNavKey?,
    downloadGameScreenKey: TitledNavKey?,
    key: NormalNavKey.DownloadGame.Addons,
    refreshErrorCheck: Any? = null,
    slots: AddonSlots? = null,
    onInstall: (GameDownloadInfo) -> Unit = {}
) {
    val loaderSupports = rememberLoaderVerSupports(key.gameVersion)

    val viewModel = viewModel(
        key = key.toString() + "_" + loaderSupports
    ) {
        AddonsViewModel(key.gameVersion, loaderSupports)
    }

    androidx.compose.runtime.LaunchedEffect(viewModel) { viewModel.applyPreselect() }

    //disisipkan di panel versi: tidak ada di tumpukan navigasi, jadi selalu tampak
    val screenHost: @Composable (@Composable (Boolean) -> Unit) -> Unit = { content ->
        if (slots != null) {
            content(true)
        } else {
            BaseScreen(
                listOf(
                    Pair(NestedNavKey.Download::class.java, mainScreenKey),
                    Pair(NestedNavKey.DownloadGame::class.java, downloadScreenKey),
                    Pair(NormalNavKey.DownloadGame.Addons::class.java, downloadGameScreenKey)
                )
            ) { visible -> content(visible) }
        }
    }

    screenHost { isVisible ->
        val animatedCtx = rememberAnimatedContext(isVisible = isVisible)

        AddonScreenFrame(
            modifier = Modifier
                .fillMaxSize()
                .then(if (slots != null) Modifier else Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                .animated(animatedCtx)
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val wide = slots == null && maxWidth >= 600.dp

                val install: (String) -> Unit = { customVersionName ->
                    onInstall(
                        GameDownloadInfo(
                            gameVersion = key.gameVersion,
                            customVersionName = customVersionName,
                            optifine = viewModel.currentAddon.optifineVersion.value,
                            forge = viewModel.currentAddon.forgeVersion.value,
                            neoforge = viewModel.currentAddon.neoforgeVersion.value
                                .takeIf { loaderSupports.isNeoForgeSupports },
                            fabric = viewModel.currentAddon.fabricVersion.value
                                .takeIf { loaderSupports.isFabricSupports },
                            fabricAPI = viewModel.currentAddon.fabricAPIVersion.value
                                .takeIf { loaderSupports.isFabricSupports },
                            legacyFabric = viewModel.currentAddon.legacyFabricVersion.value
                                .takeIf { loaderSupports.isLegacyFabricSupports },
                            legacyFabricAPI = viewModel.currentAddon.legacyFabricAPIVersion.value
                                .takeIf { loaderSupports.isLegacyFabricSupports },
                            quilt = viewModel.currentAddon.quiltVersion.value
                                .takeIf { loaderSupports.isQuiltSupports },
                            quiltAPI = viewModel.currentAddon.quiltAPIVersion.value
                                .takeIf { loaderSupports.isQuiltSupports }
                        )
                    )
                }

                val sidePanel: @Composable (Modifier) -> Unit = { hm ->
                    ScreenHeader(
                modifier = hm,
                compact = !wide,
                itemContainerColor = cardColor(),
                itemContentColor = onCardColor(),
                gameVersion = key.gameVersion,
                gameType = key.type,
                currentAddon = viewModel.currentAddon,
                refreshIcon = viewModel.refreshIcon,
                refreshErrorCheck = refreshErrorCheck,
                onInstall = install
            )

                }

                //memilih Fabric secara manual otomatis memilih API terbaru
                val onFabric: (Boolean) -> Unit = { chosen ->
                    viewModel.refreshIcon()
                    if (chosen) viewModel.currentAddon.fabricAPIVersion.value = viewModel.addonList.fabricAPIList?.firstOrNull()
                }
                //memilih LegacyFabric secara manual otomatis memilih API terbaru
                val onLegacyFabric: (Boolean) -> Unit = { chosen ->
                    viewModel.refreshIcon()
                    if (chosen) viewModel.currentAddon.legacyFabricAPIVersion.value = viewModel.addonList.legacyFabricAPIList?.firstOrNull()
                }
                //memilih Quilt secara manual otomatis memilih API terbaru
                val onQuilt: (Boolean) -> Unit = { chosen ->
                    viewModel.refreshIcon()
                    if (chosen) viewModel.currentAddon.quiltAPIVersion.value = viewModel.addonList.quiltAPIList?.firstOrNull()
                }

                val addonList: @Composable (Modifier) -> Unit = { m ->
            AnimatedColumn(
                modifier = m
                    .padding(horizontal = 4.dp)
                    .verticalScrollWithBar(state = rememberScrollState()),
                isVisible = isVisible
            ) {
                Spacer(Modifier)

                AnimatedItem { ctx ->
                    OptiFineList(
                        modifier = Modifier.animated(ctx),
                        currentAddon = viewModel.currentAddon,
                        onValueChanged = { viewModel.refreshIcon() },
                        addonList = viewModel.addonList
                    ) { viewModel.reloadOptiFine() }
                }

                AnimatedItem { ctx ->
                    ForgeList(
                        modifier = Modifier.animated(ctx),
                        currentAddon = viewModel.currentAddon,
                        onValueChanged = { viewModel.refreshIcon() },
                        addonList = viewModel.addonList
                    ) { viewModel.reloadForge() }
                }

                if (loaderSupports.isNeoForgeSupports) {
                    AnimatedItem { ctx ->
                        NeoForgeList(
                            modifier = Modifier.animated(ctx),
                            currentAddon = viewModel.currentAddon,
                            onValueChanged = { viewModel.refreshIcon() },
                            addonList = viewModel.addonList
                        ) { viewModel.reloadNeoForge() }
                    }
                }

                if (loaderSupports.isFabricSupports) {
                    AnimatedItem { ctx ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animated(ctx),
                        ) {
                            val isFabricAPIWarning =
                                viewModel.currentAddon.fabricVersion.value != null &&
                                        viewModel.currentAddon.fabricAPIState == AddonState.None &&
                                        !viewModel.addonList.fabricAPIList.isNullOrEmpty() &&
                                        viewModel.currentAddon.fabricAPIVersion.value == null

                            AnimatedVisibility(
                                visible = isFabricAPIWarning
                            ) {
                                AddonWarningItem(
                                    modifier = Modifier.padding(bottom = 12.dp),
                                    text = stringResource(
                                        R.string.download_game_addon_warning_api,
                                        ModLoader.FABRIC_API.displayName
                                    )
                                )
                            }

                            FabricList(
                                modifier = Modifier.fillMaxWidth(),
                                currentAddon = viewModel.currentAddon,
                                onValueChanged = { version -> onFabric(version != null) },
                                addonList = viewModel.addonList
                            ) { viewModel.reloadFabric() }
                        }
                    }

                    AnimatedItem { ctx ->
                        FabricAPIList(
                            modifier = Modifier.animated(ctx),
                            currentAddon = viewModel.currentAddon,
                            onValueChanged = { viewModel.refreshIcon() },
                            addonList = viewModel.addonList
                        ) { viewModel.reloadFabricAPI() }
                    }
                }

                if (loaderSupports.isLegacyFabricSupports) {
                    AnimatedItem { ctx ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animated(ctx),
                        ) {
                            val isFabricAPIWarning =
                                viewModel.currentAddon.legacyFabricVersion.value != null &&
                                        viewModel.currentAddon.legacyFabricAPIState == AddonState.None &&
                                        !viewModel.addonList.legacyFabricAPIList.isNullOrEmpty() &&
                                        viewModel.currentAddon.legacyFabricAPIVersion.value == null

                            AnimatedVisibility(
                                visible = isFabricAPIWarning
                            ) {
                                AddonWarningItem(
                                    modifier = Modifier.padding(bottom = 12.dp),
                                    text = stringResource(
                                        R.string.download_game_addon_warning_api,
                                        ModLoader.LEGACY_FABRIC_API.displayName
                                    )
                                )
                            }

                            LegacyFabricList(
                                modifier = Modifier.fillMaxWidth(),
                                currentAddon = viewModel.currentAddon,
                                onValueChanged = { version -> onLegacyFabric(version != null) },
                                addonList = viewModel.addonList
                            ) { viewModel.reloadLegacyFabric() }
                        }
                    }

                    AnimatedItem { ctx ->
                        LegacyFabricAPIList(
                            modifier = Modifier.animated(ctx),
                            currentAddon = viewModel.currentAddon,
                            onValueChanged = { viewModel.refreshIcon() },
                            addonList = viewModel.addonList
                        ) { viewModel.reloadLegacyFabricAPI() }
                    }
                }

                if (loaderSupports.isQuiltSupports) {
                    AnimatedItem { ctx ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animated(ctx),
                        ) {
                            val isQuiltAPIWarning =
                                viewModel.currentAddon.quiltVersion.value != null &&
                                        viewModel.currentAddon.quiltAPIState == AddonState.None &&
                                        !viewModel.addonList.quiltAPIList.isNullOrEmpty() &&
                                        viewModel.currentAddon.quiltAPIVersion.value == null

                            AnimatedVisibility(
                                visible = isQuiltAPIWarning
                            ) {
                                AddonWarningItem(
                                    modifier = Modifier.padding(bottom = 12.dp),
                                    text = stringResource(
                                        R.string.download_game_addon_warning_api,
                                        ModLoader.QUILT_API.displayName
                                    )
                                )
                            }

                            QuiltList(
                                modifier = Modifier.fillMaxWidth(),
                                currentAddon = viewModel.currentAddon,
                                onValueChanged = { version -> onQuilt(version != null) },
                                addonList = viewModel.addonList
                            ) { viewModel.reloadQuilt() }
                        }
                    }

                    AnimatedItem { ctx ->
                        QuiltAPIList(
                            modifier = Modifier.animated(ctx),
                            currentAddon = viewModel.currentAddon,
                            onValueChanged = { viewModel.refreshIcon() },
                            addonList = viewModel.addonList
                        ) { viewModel.reloadQuiltAPI() }
                    }
                }

                Spacer(Modifier)
            }
                }

                val loaderCards: @Composable (Modifier) -> Unit = { m ->
                    val addon = viewModel.currentAddon
                    val lists = viewModel.addonList
                    val changed: () -> Unit = { viewModel.refreshIcon() }
                    OptiFineList(modifier = m, currentAddon = addon, addonList = lists, onValueChanged = changed) { viewModel.reloadOptiFine() }
                    ForgeList(modifier = m, currentAddon = addon, addonList = lists, onValueChanged = { changed() }) { viewModel.reloadForge() }
                    if (loaderSupports.isNeoForgeSupports) {
                        NeoForgeList(modifier = m, currentAddon = addon, addonList = lists, onValueChanged = { changed() }) { viewModel.reloadNeoForge() }
                    }
                    if (loaderSupports.isFabricSupports) {
                        FabricList(modifier = m, currentAddon = addon, addonList = lists, onValueChanged = { v -> onFabric(v != null) }) { viewModel.reloadFabric() }
                        FabricAPIList(modifier = m, currentAddon = addon, addonList = lists, onValueChanged = { changed() }) { viewModel.reloadFabricAPI() }
                    }
                    if (loaderSupports.isLegacyFabricSupports) {
                        LegacyFabricList(modifier = m, currentAddon = addon, addonList = lists, onValueChanged = { v -> onLegacyFabric(v != null) }) { viewModel.reloadLegacyFabric() }
                        LegacyFabricAPIList(modifier = m, currentAddon = addon, addonList = lists, onValueChanged = { changed() }) { viewModel.reloadLegacyFabricAPI() }
                    }
                    if (loaderSupports.isQuiltSupports) {
                        QuiltList(modifier = m, currentAddon = addon, addonList = lists, onValueChanged = { v -> onQuilt(v != null) }) { viewModel.reloadQuilt() }
                        QuiltAPIList(modifier = m, currentAddon = addon, addonList = lists, onValueChanged = { changed() }) { viewModel.reloadQuiltAPI() }
                    }
                }

                //API yang belum dipilih padahal loadernya sudah
                val missingApis = with(viewModel.currentAddon) {
                    val lists = viewModel.addonList
                    listOfNotNull(
                        ModLoader.FABRIC_API.displayName.takeIf {
                            fabricVersion.value != null && fabricAPIState == AddonState.None &&
                                    !lists.fabricAPIList.isNullOrEmpty() && fabricAPIVersion.value == null
                        },
                        ModLoader.LEGACY_FABRIC_API.displayName.takeIf {
                            legacyFabricVersion.value != null && legacyFabricAPIState == AddonState.None &&
                                    !lists.legacyFabricAPIList.isNullOrEmpty() && legacyFabricAPIVersion.value == null
                        },
                        ModLoader.QUILT_API.displayName.takeIf {
                            quiltVersion.value != null && quiltAPIState == AddonState.None &&
                                    !lists.quiltAPIList.isNullOrEmpty() && quiltAPIVersion.value == null
                        }
                    )
                }

                if (slots != null) {
                    slots(sidePanel, addonList)
                } else if (wide && com.movtery.zalithlauncher.ui.theme.LocalNevStyle.current.cyber) {
                    CyberInstallLayout(
                        gameVersion = key.gameVersion,
                        gameType = key.type,
                        currentAddon = viewModel.currentAddon,
                        refreshIcon = viewModel.refreshIcon,
                        refreshErrorCheck = refreshErrorCheck,
                        missingApis = missingApis,
                        onInstall = install,
                        cards = loaderCards
                    )
                } else if (wide && com.movtery.zalithlauncher.ui.theme.isBoxy()) {
                    HeroInstallLayout(
                        gameVersion = key.gameVersion,
                        currentAddon = viewModel.currentAddon,
                        refreshErrorCheck = refreshErrorCheck,
                        missingApis = missingApis,
                        tileCount = 2 +
                                (if (loaderSupports.isNeoForgeSupports) 1 else 0) +
                                (if (loaderSupports.isFabricSupports) 2 else 0) +
                                (if (loaderSupports.isLegacyFabricSupports) 2 else 0) +
                                (if (loaderSupports.isQuiltSupports) 2 else 0),
                        onInstall = install,
                        cards = loaderCards
                    )
                } else if (wide && !com.movtery.zalithlauncher.ui.theme.isNevDesign()) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        sidePanel(
                            Modifier
                                .weight(0.4f)
                                .fillMaxHeight()
                        )
                        addonList(
                            Modifier
                                .weight(0.6f)
                                .fillMaxHeight()
                        )
                    }
                } else {
                    //tampilan seperti daftar bawaan: kartu nama versi + tombol Pasang di atas, daftar addon selebar layar
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        sidePanel(Modifier.fillMaxWidth())
                        addonList(
                            Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScreenHeader(
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    itemContainerColor: Color,
    itemContentColor: Color,
    gameVersion: String,
    gameType: MinecraftVersion.Type,
    currentAddon: CurrentAddon,
    refreshIcon: Any? = null,
    refreshErrorCheck: Any? = null,
    onInstall: (String) -> Unit = {}
) {
    //tampilan baru hanya untuk desain Nev Lava; tema lain tetap tampilan sebelumnya
    if (com.movtery.zalithlauncher.ui.theme.isNevDesign()) {
        NevScreenHeader(modifier, compact, itemContainerColor, itemContentColor, gameVersion, gameType, currentAddon, refreshIcon, refreshErrorCheck, onInstall)
    } else {
        LegacyScreenHeader(modifier, compact, itemContainerColor, itemContentColor, gameVersion, gameType, currentAddon, refreshIcon, refreshErrorCheck, onInstall)
    }
}

@Composable
private fun AddonScreenFrame(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    if (com.movtery.zalithlauncher.ui.theme.isNevDesign()) {
        Box(modifier = modifier) { content() }
    } else {
        NevPanelFrame(modifier = modifier, content = content)
    }
}

@Composable
private fun NevScreenHeader(
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    itemContainerColor: Color,
    itemContentColor: Color,
    gameVersion: String,
    gameType: MinecraftVersion.Type,
    currentAddon: CurrentAddon,
    refreshIcon: Any? = null,
    refreshErrorCheck: Any? = null,
    onInstall: (String) -> Unit = {}
) {
    var nameValue by remember { mutableStateOf(gameVersion) }
    //用户是否对版本名称进行过编辑
    var editedByUser by remember { mutableStateOf(false) }

    AutoChangeVersionName(
        gameVersion = gameVersion,
        currentAddon = currentAddon,
        editedByUser = editedByUser,
        changeValue = {
            nameValue = it
        }
    )

    val emptyError = stringResource(R.string.generic_cannot_empty)
    val existsError = stringResource(R.string.versions_manage_install_exists)

    val filenameInvalidMessage = key(nameValue) {
        isFilenameInvalid(nameValue)
    }
    //目标版本已存在时，阻止安装
    val isVersionExists = remember(nameValue, refreshErrorCheck) {
        isVersionExists(nameValue, true)
    }

    val isError = remember(nameValue, refreshErrorCheck) {
        nameValue.isEmpty() || filenameInvalidMessage != null || isVersionExists
    }

    com.movtery.zalithlauncher.ui.theme.NevGradientSurface(
        modifier = modifier,
        shape = com.movtery.zalithlauncher.ui.theme.nevShape(28.dp),
        color = itemContainerColor,
        contentColor = itemContentColor,
        border = com.movtery.zalithlauncher.ui.theme.boxyBorder()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                VersionIconPreview(
                    modifier = Modifier.size(44.dp),
                    currentAddon = currentAddon,
                    gameType = gameType,
                    refreshIcon = refreshIcon
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.download_game_install_label).uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = NevRed.GradientStart,
                        maxLines = 1
                    )
                    Text(
                        text = gameVersion,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
                if (!compact) {
                    NevActionButton(
                        modifier = Modifier.width(200.dp),
                        text = stringResource(R.string.download_game_install_button),
                        painter = painterResource(R.drawable.ic_download_2_filled),
                        enabled = !isError,
                        cornerRadius = 24.dp,
                        onClick = {
                            if (!isError) {
                                onInstall(nameValue)
                            }
                        }
                    )
                }
            }

            Column(modifier = Modifier.animateContentSize(animationSpec = getAnimateTween())) {
                SimpleTextInputField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, NevRed.OutlineBright.copy(alpha = 0.8f), RoundedCornerShape(50)),
                    value = nameValue,
                    onValueChange = {
                        nameValue = it
                        if (!editedByUser) {
                            //用户已经对版本名称进行了编辑
                            editedByUser = true
                        }
                    },
                    color = NevRed.PanelDeep.glassAlpha(0.9f),
                    contentColor = itemContentColor,
                    contextPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                    singleLine = true,
                    hint = {
                        Text(
                            text = stringResource(R.string.download_game_version_name),
                            style = TextStyle(color = itemContentColor).copy(fontSize = 14.sp)
                        )
                    }
                )

                if (isError) {
                    val message = filenameInvalidMessage
                        ?: (if (isVersionExists) existsError else emptyError)

                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        text = message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            if (compact) {
                NevActionButton(
                    modifier = Modifier.fillMaxWidth(),
                    text = stringResource(R.string.download_game_install_button),
                    painter = painterResource(R.drawable.ic_download_2_filled),
                    enabled = !isError,
                    cornerRadius = 24.dp,
                    onClick = {
                        if (!isError) {
                            onInstall(nameValue)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun LegacyScreenHeader(
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    itemContainerColor: Color,
    itemContentColor: Color,
    gameVersion: String,
    gameType: MinecraftVersion.Type,
    currentAddon: CurrentAddon,
    refreshIcon: Any? = null,
    refreshErrorCheck: Any? = null,
    onInstall: (String) -> Unit = {}
) {
    var nameValue by remember { mutableStateOf(gameVersion) }
    //用户是否对版本名称进行过编辑
    var editedByUser by remember { mutableStateOf(false) }

    AutoChangeVersionName(
        gameVersion = gameVersion,
        currentAddon = currentAddon,
        editedByUser = editedByUser,
        changeValue = {
            nameValue = it
        }
    )

    val emptyError = stringResource(R.string.generic_cannot_empty)
    val existsError = stringResource(R.string.versions_manage_install_exists)

    val filenameInvalidMessage = key(nameValue) {
        isFilenameInvalid(nameValue)
    }
    //目标版本已存在时，阻止安装
    val isVersionExists = remember(nameValue, refreshErrorCheck) {
        isVersionExists(nameValue, true)
    }

    val isError = remember(nameValue, refreshErrorCheck) {
        nameValue.isEmpty() || filenameInvalidMessage != null || isVersionExists
    }

    NevInnerPanel(modifier = modifier) {
        Text(
            text = stringResource(R.string.download_game_install_label).uppercase(),
            style = MaterialTheme.typography.labelMedium,
            fontFamily = FontFamily.Monospace,
            color = NevRed.GradientEnd,
            maxLines = 1
        )
        Text(
            text = gameVersion,
            style = if (compact) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.ExtraBold,
            color = lerp(NevRed.GradientEnd, Color.White, 0.55f),
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .background(NevRed.Gradient, RoundedCornerShape(50))
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            VersionIconPreview(
                modifier = Modifier.size(32.dp),
                currentAddon = currentAddon,
                gameType = gameType,
                refreshIcon = refreshIcon
            )
            Text(
                text = stringResource(R.string.download_game_version_name).uppercase(),
                style = MaterialTheme.typography.labelLarge,
                fontFamily = FontFamily.Monospace,
                color = NevRed.GradientEnd,
                maxLines = 1
            )
        }
        Spacer(modifier = Modifier.height(8.dp))

        Column(modifier = Modifier.animateContentSize(animationSpec = getAnimateTween())) {
            SimpleTextInputField(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, NevRed.OutlineBright.copy(alpha = 0.8f), RoundedCornerShape(50)),
                value = nameValue,
                onValueChange = {
                    nameValue = it
                    if (!editedByUser) {
                        //用户已经对版本名称进行了编辑
                        editedByUser = true
                    }
                },
                color = NevRed.PanelDeep.glassAlpha(0.9f),
                contentColor = itemContentColor,
                contextPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                singleLine = true,
                hint = {
                    Text(
                        text = stringResource(R.string.download_game_version_name),
                        style = TextStyle(color = itemContentColor).copy(fontSize = 14.sp)
                    )
                }
            )

            if (isError) {
                val message = filenameInvalidMessage
                    ?: (if (isVersionExists) existsError else emptyError)

                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    text = message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }

        if (compact) Spacer(modifier = Modifier.height(10.dp)) else Spacer(modifier = Modifier.weight(1f))

        NevActionButton(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(R.string.download_game_install_button),
            painter = painterResource(R.drawable.ic_download_2_filled),
            enabled = !isError,
            cornerRadius = 24.dp,
            onClick = {
                if (!isError) {
                    onInstall(nameValue)
                }
            }
        )
    }
}

/** Pasang versi gaya Cyber: judul + nama versi di atas, kartu loader berjajar, bilah Pasang di bawah. */
@Composable
private fun CyberInstallLayout(
    gameVersion: String,
    gameType: MinecraftVersion.Type,
    currentAddon: CurrentAddon,
    refreshIcon: Any?,
    refreshErrorCheck: Any?,
    missingApis: List<String>,
    onInstall: (String) -> Unit,
    cards: @Composable (Modifier) -> Unit
) {
    var nameValue by remember { mutableStateOf(gameVersion) }
    var editedByUser by remember { mutableStateOf(false) }

    AutoChangeVersionName(
        gameVersion = gameVersion,
        currentAddon = currentAddon,
        editedByUser = editedByUser,
        changeValue = { nameValue = it }
    )

    val emptyError = stringResource(R.string.generic_cannot_empty)
    val existsError = stringResource(R.string.versions_manage_install_exists)
    val filenameInvalidMessage = key(nameValue) { isFilenameInvalid(nameValue) }
    val isVersionExists = remember(nameValue, refreshErrorCheck) { isVersionExists(nameValue, true) }
    val isError = nameValue.isEmpty() || filenameInvalidMessage != null || isVersionExists

    val chosen = with(currentAddon) {
        listOfNotNull(
            optifineVersion.value?.let { "${ModLoader.OPTIFINE.displayName} ${it.realVersion}" },
            forgeVersion.value?.let { "${ModLoader.FORGE.displayName} ${it.versionName}" },
            neoforgeVersion.value?.let { "${ModLoader.NEOFORGE.displayName} ${it.versionName}" },
            fabricVersion.value?.let { "${ModLoader.FABRIC.displayName} ${it.version}" },
            legacyFabricVersion.value?.let { "${ModLoader.LEGACY_FABRIC.displayName} ${it.version}" },
            quiltVersion.value?.let { "${ModLoader.QUILT.displayName} ${it.version}" }
        )
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.download_game_install_label).uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = FontFamily.Monospace,
                    color = NevRed.AccentText,
                    maxLines = 1
                )
                Text(
                    text = gameVersion,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                SimpleTextInputField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, NevRed.Outline, com.movtery.zalithlauncher.ui.theme.nevShape(20.dp)),
                    value = nameValue,
                    onValueChange = {
                        nameValue = it
                        editedByUser = true
                    },
                    color = NevRed.PanelDeep,
                    contentColor = onCardColor(),
                    contextPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    singleLine = true,
                    hint = {
                        Text(
                            text = stringResource(R.string.download_game_version_name),
                            style = TextStyle(color = onCardColor()).copy(fontSize = 14.sp)
                        )
                    }
                )
                if (isError) {
                    Text(
                        text = filenameInvalidMessage ?: (if (isVersionExists) existsError else emptyError),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }

        missingApis.forEach {
            AddonWarningItem(text = stringResource(R.string.download_game_addon_warning_api, it))
        }

        BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val cardWidth = ((maxWidth - 40.dp) / 6).coerceAtLeast(132.dp)
            Row(
                modifier = Modifier.fillMaxSize().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompositionLocalProvider(LocalAddonCardMode provides true) {
                    cards(Modifier.width(cardWidth).fillMaxHeight())
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(NevRed.SurfaceHigh, com.movtery.zalithlauncher.ui.theme.nevShape(28.dp))
                .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            VersionIconPreview(
                modifier = Modifier.size(32.dp),
                currentAddon = currentAddon,
                gameType = gameType,
                refreshIcon = refreshIcon
            )
            Text(
                modifier = Modifier.weight(1f),
                text = stringResource(
                    R.string.settings_element_selected,
                    (listOf("Minecraft $gameVersion") + chosen).joinToString(" + ")
                ),
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2
            )
            NevActionButton(
                text = stringResource(R.string.download_game_install_button),
                painter = painterResource(R.drawable.ic_download_2_filled),
                enabled = !isError,
                cornerRadius = 24.dp,
                onClick = { if (!isError) onInstall(nameValue) }
            )
        }
    }
}

@Composable
private fun VersionIconPreview(
    modifier: Modifier = Modifier,
    currentAddon: CurrentAddon,
    gameType: MinecraftVersion.Type,
    refreshIcon: Any? = null
) {
    val iconRes = remember(refreshIcon, gameType) {
        when {
            currentAddon.optifineVersion.value != null && currentAddon.forgeVersion.value != null -> R.drawable.img_anvil //OptiFine & Forge 同时选择
            currentAddon.optifineVersion.value != null -> R.drawable.img_loader_optifine
            currentAddon.forgeVersion.value != null -> R.drawable.img_anvil
            currentAddon.neoforgeVersion.value != null -> R.drawable.img_loader_neoforge
            currentAddon.fabricVersion.value != null -> R.drawable.img_loader_fabric
            currentAddon.legacyFabricVersion.value != null -> R.drawable.img_loader_legacy_fabric
            currentAddon.quiltVersion.value != null -> R.drawable.img_loader_quilt
            else -> getGameVersionIconRes(gameType)
        }
    }

    Image(
        modifier = modifier,
        painter = painterResource(id = iconRes),
        contentDescription = null
    )
}

/**
 * 根据当前已选择的Addon，自动修改版本名称
 * @param editedByUser 版本名称是否已被用户修改，如果用户已经修改过版本名称，则阻止自动修改
 */
@Composable
internal fun AutoChangeVersionName(
    gameVersion: String,
    currentAddon: CurrentAddon,
    editedByUser: Boolean,
    changeValue: (String) -> Unit = {}
) {
    LaunchedEffect(
        currentAddon.optifineVersion.value,
        currentAddon.forgeVersion.value,
        currentAddon.neoforgeVersion.value,
        currentAddon.fabricVersion.value,
        currentAddon.legacyFabricVersion.value,
        currentAddon.quiltVersion.value,
    ) {
        if (editedByUser) return@LaunchedEffect

        fun formatModloader(name: String, version: String) = "$name $version"
        fun formatOptiFine(optifine: OptiFineVersion) = formatModloader(ModLoader.OPTIFINE.displayName, optifine.realVersion)
        fun formatForge(forge: ForgeVersion) = formatModloader(ModLoader.FORGE.displayName, forge.versionName)

        val modloaderValue = buildString {
            with(currentAddon) {
                when {
                    optifineVersion.value != null && forgeVersion.value != null -> {
                        append(formatForge(forgeVersion.value!!))
                        append('-')
                        append(formatOptiFine(optifineVersion.value!!))
                    }
                    optifineVersion.value != null -> append(formatOptiFine(optifineVersion.value!!))
                    forgeVersion.value != null -> append(formatForge(forgeVersion.value!!))
                    neoforgeVersion.value != null -> append(formatModloader(ModLoader.NEOFORGE.displayName, neoforgeVersion.value!!.versionName))
                    fabricVersion.value != null -> append(formatModloader(ModLoader.FABRIC.displayName, fabricVersion.value!!.version))
                    legacyFabricVersion.value != null -> append(formatModloader(ModLoader.LEGACY_FABRIC.displayName, legacyFabricVersion.value!!.version))
                    quiltVersion.value != null -> append(formatModloader(ModLoader.QUILT.displayName, quiltVersion.value!!.version))
                    else -> {
                        changeValue(gameVersion)
                        return@LaunchedEffect
                    }
                }
            }
        }

        changeValue("$gameVersion $modloaderValue")
    }
}