package com.movtery.zalithlauncher.ui.screens.content.download

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.addons.modloader.ModLoader
import com.movtery.zalithlauncher.game.download.addon.platform.Platform
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformSearchData
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformVersion
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.ui.components.AnimatedDirection
import com.movtery.zalithlauncher.ui.components.NevAlertDialog
import com.movtery.zalithlauncher.ui.components.animated
import com.movtery.zalithlauncher.ui.components.rememberAnimatedContext
import com.movtery.zalithlauncher.ui.resolveAndroidString
import com.movtery.zalithlauncher.ui.screens.NestedNavKey
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.screens.TitledNavKey
import com.movtery.zalithlauncher.ui.theme.Button
import com.movtery.zalithlauncher.ui.theme.DropdownMenu
import com.movtery.zalithlauncher.ui.theme.NevRed
import com.movtery.zalithlauncher.ui.theme.OutlinedButton
import com.movtery.zalithlauncher.ui.theme.isLayered
import com.movtery.zalithlauncher.ui.theme.nevShape
import com.movtery.zalithlauncher.ui.theme.nevTextFieldColors
import com.movtery.zalithlauncher.ui.theme.panelDepthBrush
import com.movtery.zalithlauncher.utils.file.formatFileSize
import com.movtery.zalithlauncher.viewmodel.BuildAction
import com.movtery.zalithlauncher.viewmodel.CreateModpackViewModel
import com.movtery.zalithlauncher.viewmodel.EventViewModel
import com.movtery.zalithlauncher.viewmodel.ModpackImportViewModel
import com.movtery.zalithlauncher.viewmodel.ModpackMessage
import com.movtery.zalithlauncher.viewmodel.PickedMod
import com.movtery.zalithlauncher.viewmodel.sendKeepScreen

private val PACK_VERSION_PRESETS = listOf("1.0.0", "1.1.0", "2.0.0")
private val LOADERS = listOf(ModLoader.FABRIC, ModLoader.FORGE, ModLoader.NEOFORGE, ModLoader.QUILT)

@Composable
fun CreateModpackScreen(
    mainScreenKey: TitledNavKey?,
    downloadScreenKey: TitledNavKey?,
    viewModel: CreateModpackViewModel,
    importerViewModel: ModpackImportViewModel,
    eventViewModel: EventViewModel
) {
    BaseScreen(
        levels1 = listOf(
            Pair(NestedNavKey.Download::class.java, mainScreenKey)
        ),
        Triple(NormalNavKey.CreateModpack, downloadScreenKey, false)
    ) { isVisible ->
        val context = LocalContext.current
        //perubahan versi/loader/sumber yang menunggu konfirmasi
        var pendingChange by remember { mutableStateOf<(() -> Unit)?>(null) }

        val exportLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.CreateDocument("application/octet-stream")
        ) { uri ->
            if (uri != null) viewModel.export(context, uri)
            else viewModel.pendingExport = null
        }
        LaunchedEffect(viewModel.pendingExport) {
            viewModel.pendingExport?.let { exportLauncher.launch(it.name) }
        }

        fun change(action: () -> Unit) {
            if (viewModel.picked.isEmpty()) action() else pendingChange = action
        }

        val ctx = rememberAnimatedContext(isVisible = isVisible)

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SettingsPanel(
                modifier = Modifier
                    .weight(0.29f)
                    .fillMaxHeight()
                    .animated(ctx, from = AnimatedDirection.Bottom),
                viewModel = viewModel,
                onChange = ::change
            )
            SearchPanel(
                modifier = Modifier
                    .weight(0.43f)
                    .fillMaxHeight()
                    .animated(ctx, from = AnimatedDirection.Bottom),
                viewModel = viewModel
            )
            PickedPanel(
                modifier = Modifier
                    .weight(0.28f)
                    .fillMaxHeight()
                    .animated(ctx, from = AnimatedDirection.Bottom),
                viewModel = viewModel,
                onInstall = {
                    viewModel.build(context, BuildAction.Install) { file ->
                        importerViewModel.import(
                            context = context.applicationContext,
                            uri = Uri.fromFile(file),
                            onStart = { eventViewModel.sendKeepScreen(true) },
                            onStop = { eventViewModel.sendKeepScreen(false) }
                        )
                    }
                },
                onExport = {
                    viewModel.build(context, BuildAction.Export) {}
                }
            )
        }

        pendingChange?.let { action ->
            NevAlertDialog(
                title = stringResource(R.string.create_modpack_change_title),
                onDismissRequest = { pendingChange = null },
                confirmText = stringResource(R.string.generic_confirm),
                onConfirm = {
                    action()
                    pendingChange = null
                },
                dismissText = stringResource(R.string.generic_cancel),
                onDismiss = { pendingChange = null }
            ) {
                Text(
                    text = stringResource(R.string.create_modpack_change_message),
                    textAlign = TextAlign.Center
                )
            }
        }

        val message = viewModel.message
        if (message != ModpackMessage.None) {
            val text = when (message) {
                is ModpackMessage.NoVersion ->
                    stringResource(R.string.create_modpack_error_no_version, message.title)
                is ModpackMessage.MissingDependency ->
                    stringResource(R.string.create_modpack_error_dependency, message.title)
                ModpackMessage.NoLoader -> stringResource(R.string.create_modpack_error_no_loader)
                is ModpackMessage.Failed ->
                    stringResource(R.string.create_modpack_error_failed, message.reason)
                ModpackMessage.None -> ""
            }
            NevAlertDialog(
                title = stringResource(R.string.create_modpack_notice),
                onDismissRequest = { viewModel.message = ModpackMessage.None },
                confirmText = stringResource(R.string.generic_confirm),
                onConfirm = { viewModel.message = ModpackMessage.None }
            ) {
                Text(text = text, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
private fun Panel(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = nevShape(16.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(if (isLayered()) panelDepthBrush() else SolidColor(NevRed.PanelDeep))
            .border(1.dp, NevRed.Outline, shape)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = content
    )
}

@Composable
private fun PanelTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = NevRed.OnPanel,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun Hint(text: String, modifier: Modifier = Modifier) {
    Text(
        modifier = modifier,
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = NevRed.Muted
    )
}

/** Kotak pilihan dengan dropdown. */
@Composable
private fun <T> PickField(
    label: String,
    value: String,
    options: List<T>,
    optionText: (T) -> String,
    onPick: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val shape = nevShape(10.dp)
    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .border(1.dp, NevRed.Outline, shape)
                .clickable { expanded = true }
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Hint(label)
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium,
                    color = NevRed.OnPanel,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                modifier = Modifier.size(20.dp),
                painter = painterResource(R.drawable.ic_arrow_drop_down_rounded),
                contentDescription = null,
                tint = NevRed.Muted
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.heightIn(max = 260.dp)
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(optionText(option)) },
                    onClick = {
                        expanded = false
                        onPick(option)
                    }
                )
            }
        }
    }
}

@Composable
private fun SettingsPanel(
    modifier: Modifier,
    viewModel: CreateModpackViewModel,
    onChange: (() -> Unit) -> Unit
) {
    val context = LocalContext.current
    val logoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { viewModel.setLogo(context, it) }
    }

    Panel(modifier = modifier) {
        PanelTitle(stringResource(R.string.create_modpack_settings))
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { logoPicker.launch("image/*") },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val shape = nevShape(12.dp)
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(shape)
                        .border(1.dp, NevRed.OutlineBright, shape),
                    contentAlignment = Alignment.Center
                ) {
                    val logo = viewModel.logo
                    if (logo != null) {
                        AsyncImage(
                            modifier = Modifier.fillMaxSize(),
                            model = logo,
                            contentDescription = null,
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            painter = painterResource(R.drawable.ic_add),
                            contentDescription = null,
                            tint = NevRed.AccentText
                        )
                    }
                }
                Column {
                    Text(
                        text = stringResource(R.string.create_modpack_logo),
                        style = MaterialTheme.typography.bodyMedium,
                        color = NevRed.OnPanel
                    )
                    Hint(stringResource(R.string.create_modpack_logo_hint))
                }
            }

            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = viewModel.name,
                onValueChange = { viewModel.name = it.take(60) },
                label = { Text(stringResource(R.string.create_modpack_name)) },
                singleLine = true,
                shape = nevShape(10.dp),
                colors = nevTextFieldColors()
            )

            PickField(
                label = stringResource(R.string.create_modpack_game_version),
                value = viewModel.gameVersion.ifEmpty { "…" },
                options = viewModel.releaseVersions,
                optionText = { it },
                onPick = { version -> onChange { viewModel.changeTarget(newGameVersion = version) } },
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PickField(
                    label = stringResource(R.string.create_modpack_loader),
                    value = viewModel.loader.displayName,
                    options = LOADERS,
                    optionText = { it.displayName },
                    onPick = { loader -> onChange { viewModel.changeTarget(newLoader = loader) } },
                    modifier = Modifier.weight(1f)
                )
                PickField(
                    label = stringResource(R.string.create_modpack_source),
                    value = viewModel.source.displayName,
                    options = Platform.entries.reversed(),
                    optionText = { it.displayName },
                    onPick = { source -> onChange { viewModel.changeTarget(newSource = source) } },
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = viewModel.category,
                onValueChange = { viewModel.category = it.take(100) },
                label = { Text(stringResource(R.string.create_modpack_category)) },
                placeholder = { Text(stringResource(R.string.create_modpack_category_hint)) },
                singleLine = true,
                shape = nevShape(10.dp),
                colors = nevTextFieldColors()
            )

            var presets by remember { mutableStateOf(false) }
            Box {
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = viewModel.packVersion,
                    onValueChange = { viewModel.packVersion = it.take(30) },
                    label = { Text(stringResource(R.string.create_modpack_pack_version)) },
                    singleLine = true,
                    shape = nevShape(10.dp),
                    colors = nevTextFieldColors(),
                    trailingIcon = {
                        IconButton(onClick = { presets = true }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_arrow_drop_down_rounded),
                                contentDescription = null
                            )
                        }
                    }
                )
                DropdownMenu(expanded = presets, onDismissRequest = { presets = false }) {
                    PACK_VERSION_PRESETS.forEach { preset ->
                        DropdownMenuItem(
                            text = { Text(preset) },
                            onClick = {
                                viewModel.packVersion = preset
                                presets = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchPanel(
    modifier: Modifier,
    viewModel: CreateModpackViewModel
) {
    val focusManager = LocalFocusManager.current
    fun submit() {
        focusManager.clearFocus()
        if (viewModel.releaseVersions.isEmpty()) viewModel.loadGameVersions()
        viewModel.search()
    }

    Panel(modifier = modifier) {
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = viewModel.query,
            onValueChange = { viewModel.query = it },
            placeholder = { Text(stringResource(R.string.create_modpack_search)) },
            singleLine = true,
            shape = nevShape(10.dp),
            colors = nevTextFieldColors(),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { submit() }),
            trailingIcon = {
                IconButton(onClick = { submit() }) {
                    Icon(
                        painter = painterResource(R.drawable.ic_search),
                        contentDescription = stringResource(R.string.create_modpack_search)
                    )
                }
            }
        )

        val error = viewModel.searchError
        when {
            viewModel.searching -> Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            error != null -> Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clickable { submit() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = resolveAndroidString(error),
                    color = NevRed.OnPanel,
                    textAlign = TextAlign.Center
                )
            }
            viewModel.results.isEmpty() -> Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Hint(stringResource(R.string.create_modpack_search_empty))
            }
            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(bottom = 4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(
                    items = viewModel.results.distinctBy { it.platformId() },
                    key = { it.platformId() }
                ) { data ->
                    ResultRow(data = data, viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
private fun ModIcon(url: String?) {
    AsyncImage(
        modifier = Modifier
            .size(34.dp)
            .clip(nevShape(8.dp))
            .background(NevRed.SurfaceHigh),
        model = url,
        contentDescription = null,
        contentScale = ContentScale.Crop
    )
}

private fun PlatformVersion.label(): String =
    platformVersion().ifBlank { platformDisplayName() }

@Composable
private fun ResultRow(
    data: PlatformSearchData,
    viewModel: CreateModpackViewModel
) {
    val id = data.platformId()
    val picked = viewModel.picked.firstOrNull { it.projectId == id }
    val loading = viewModel.loading[id] == true
    val selected = picked?.version ?: viewModel.chosen[id]
    val shape = nevShape(10.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(NevRed.SurfaceHigh)
            .border(1.dp, if (picked != null) NevRed.OutlineBright else NevRed.Outline, shape)
            .padding(6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        ModIcon(data.platformIconUrl())
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = data.platformTitle(),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = NevRed.OnPanel,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = data.platformDescription(),
                style = MaterialTheme.typography.bodySmall,
                color = NevRed.Muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        var expanded by remember { mutableStateOf(false) }
        Box {
            Text(
                modifier = Modifier
                    .widthIn(max = 96.dp)
                    .clip(nevShape(8.dp))
                    .border(1.dp, NevRed.Outline, nevShape(8.dp))
                    .clickable {
                        expanded = true
                        viewModel.loadVersions(id)
                    }
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                text = (selected?.label() ?: stringResource(R.string.create_modpack_latest)) + " ▾",
                style = MaterialTheme.typography.bodySmall,
                color = NevRed.OnPanel,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.heightIn(max = 260.dp)
            ) {
                val list = viewModel.versions[id]
                if (list.isNullOrEmpty()) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                stringResource(
                                    if (list == null) R.string.create_modpack_loading
                                    else R.string.create_modpack_no_versions
                                )
                            )
                        },
                        onClick = { expanded = false }
                    )
                } else {
                    list.take(40).forEach { version ->
                        DropdownMenuItem(
                            text = { Text(version.label()) },
                            onClick = {
                                viewModel.chooseVersion(id, version)
                                expanded = false
                            }
                        )
                    }
                }
            }
        }

        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                strokeWidth = 2.dp
            )
        } else if (picked != null) {
            OutlinedButton(
                onClick = { viewModel.toggle(data) },
                contentPadding = PaddingValues(horizontal = 10.dp)
            ) {
                Text(text = stringResource(R.string.create_modpack_added), maxLines = 1)
            }
        } else {
            Button(
                onClick = { viewModel.toggle(data) },
                contentPadding = PaddingValues(horizontal = 10.dp)
            ) {
                Text(text = stringResource(R.string.create_modpack_add), maxLines = 1)
            }
        }
    }
}

@Composable
private fun PickedRow(
    mod: PickedMod,
    onRemove: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(nevShape(10.dp))
            .background(NevRed.SurfaceHigh)
            .padding(start = 6.dp, top = 2.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        ModIcon(mod.iconUrl)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = mod.title,
                style = MaterialTheme.typography.bodyMedium,
                color = NevRed.OnPanel,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val version = mod.version.label()
            Hint(
                if (mod.dependency) {
                    stringResource(R.string.create_modpack_dependency, version)
                } else version
            )
        }
        IconButton(onClick = onRemove) {
            Icon(
                modifier = Modifier.size(18.dp),
                painter = painterResource(R.drawable.ic_close),
                contentDescription = stringResource(R.string.create_modpack_remove),
                tint = NevRed.Muted
            )
        }
    }
}

@Composable
private fun PickedPanel(
    modifier: Modifier,
    viewModel: CreateModpackViewModel,
    onInstall: () -> Unit,
    onExport: () -> Unit
) {
    val ready = viewModel.name.isNotBlank() &&
            viewModel.gameVersion.isNotEmpty() &&
            viewModel.picked.isNotEmpty() &&
            viewModel.loading.isEmpty() &&
            !viewModel.building

    Panel(modifier = modifier) {
        PanelTitle(stringResource(R.string.create_modpack_picked, viewModel.picked.size))
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(items = viewModel.picked, key = { it.projectId }) { mod ->
                PickedRow(mod = mod, onRemove = { viewModel.remove(mod.projectId) })
            }
        }
        Hint(
            if (viewModel.name.isBlank() && viewModel.picked.isNotEmpty()) {
                stringResource(R.string.create_modpack_need_name)
            } else {
                stringResource(
                    R.string.create_modpack_summary,
                    viewModel.picked.size,
                    formatFileSize(viewModel.estimatedSize())
                )
            }
        )
        Button(
            modifier = Modifier.fillMaxWidth(),
            enabled = ready,
            onClick = onInstall
        ) {
            if (viewModel.building) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            } else {
                Text(text = stringResource(R.string.create_modpack_install), maxLines = 1)
            }
        }
        OutlinedButton(
            modifier = Modifier.fillMaxWidth(),
            enabled = ready,
            onClick = onExport
        ) {
            Text(
                text = stringResource(
                    if (viewModel.source == Platform.MODRINTH) R.string.create_modpack_export_mrpack
                    else R.string.create_modpack_export_zip
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
