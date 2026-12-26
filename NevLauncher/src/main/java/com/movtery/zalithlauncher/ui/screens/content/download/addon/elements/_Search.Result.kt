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

package com.movtery.zalithlauncher.ui.screens.content.download.addon.elements

import com.movtery.zalithlauncher.ui.theme.glassAlpha
import androidx.compose.foundation.BorderStroke
import com.movtery.zalithlauncher.ui.theme.NevCardBorder
import com.movtery.zalithlauncher.ui.theme.NevRed
import com.movtery.zalithlauncher.ui.theme.nevGlow
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import com.movtery.zalithlauncher.ui.theme.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.download.addon.platform.Platform
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformClasses
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformDisplayLabel
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformFilterCode
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformSearchData
import com.movtery.zalithlauncher.game.download.addon.utils.getMcmodTitle
import com.movtery.zalithlauncher.game.version.mod.InstalledMod
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.ui.AndroidStringText
import com.movtery.zalithlauncher.ui.androidText
import com.movtery.zalithlauncher.ui.components.MarqueeText
import com.movtery.zalithlauncher.ui.components.ScalingLabel
import com.movtery.zalithlauncher.ui.components.SmallOutlinedEditField
import com.movtery.zalithlauncher.ui.screens.content.elements.backgroundGlass
import com.movtery.zalithlauncher.ui.theme.cardColor
import com.movtery.zalithlauncher.ui.theme.onCardColor
import com.movtery.zalithlauncher.utils.animation.getAnimateTween
import com.movtery.zalithlauncher.utils.formatNumberByLocale
import com.movtery.zalithlauncher.utils.string.isEmptyOrBlank
import org.jackhuang.hmcl.addon.AddonProjectInfo

sealed interface SearchAddonState {
    data object Searching: SearchAddonState
    data class Success(val page: AddonPage): SearchAddonState
    data class Error(val message: AndroidStringText): SearchAddonState
}

/**
 * 资源搜索结果展示列表
 * @param swapToDownload 跳转到下载详情页
 * @param installedInfo 查询项目本地是否已安装，键为平台与平台项目ID
 * @param onNavigatePage 导航到指定页面
 */
@Composable
fun ResultListLayout(
    modifier: Modifier = Modifier,
    classes: PlatformClasses,
    searchState: SearchAddonState,
    controllerHeight: Dp = 54.dp,
    controllerMinScale: Float = 0.9f,
    controllerMinAlpha: Float = 0.8f,
    onReload: () -> Unit = {},
    onPreviousPage: (pageNumber: Int) -> Unit,
    onNextPage: (pageNumber: Int, isLastPage: Boolean) -> Unit,
    onNavigatePage: (Int) -> Unit,
    swapToDownload: (Platform, projectId: String, iconUrl: String?) -> Unit = { _, _, _ -> },
    installedInfo: ((Platform, projectId: String) -> InstalledMod?)? = null
) {
    PullToRefreshBox(
        modifier = modifier,
        isRefreshing = false,
        enabled = searchState !is SearchAddonState.Searching,
        onRefresh = onReload
    ) {
        when (searchState) {
            is SearchAddonState.Searching -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(all = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    LinearWavyProgressIndicator(
                        modifier = Modifier.width(168.dp),
                        wavelength = 32.dp
                    )
                }
            }
            is SearchAddonState.Success -> {
                val page = searchState.page

                val listState = rememberLazyListState()
                val gridState = androidx.compose.foundation.lazy.grid.rememberLazyGridState()
                val boxyGrid = RESULT_AS_GRID
                val maxCollapsePx = with(LocalDensity.current) { controllerHeight.toPx() }

                //计算缩放比例，滑动偏移限制在0 ~ maxCollapsePx之间
                val fraction by remember {
                    derivedStateOf {
                        val index = if (boxyGrid) gridState.firstVisibleItemIndex else listState.firstVisibleItemIndex
                        val offset = (if (boxyGrid) gridState.firstVisibleItemScrollOffset else listState.firstVisibleItemScrollOffset).toFloat()

                        when {
                            index > 0 -> 1f
                            else -> (offset.coerceIn(0f, maxCollapsePx) / maxCollapsePx)
                        }
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    ResultList(
                        modifier = Modifier.fillMaxSize(),
                        state = listState,
                        gridState = gridState,
                        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 60.dp, bottom = 6.dp),
                        classes = classes,
                        data = page.data,
                        swapToDownload = swapToDownload,
                        installedInfo = installedInfo
                    )

                    val targetScale = 1f - (1f - controllerMinScale) * fraction
                    val animatedScale by animateFloatAsState(targetScale)
                    val targetAlpha = 1f - (1f - controllerMinAlpha) * fraction
                    val animatedAlpha by animateFloatAsState(targetAlpha)

                    Row(
                        modifier = Modifier
                            .height(controllerHeight)
                            .align(Alignment.TopEnd)
                            .padding(top = 12.dp, end = 6.dp)
                            .graphicsLayer {
                                alpha = animatedAlpha
                                scaleX = animatedScale
                                scaleY = animatedScale
                                transformOrigin = TransformOrigin(1f, 0f)
                            }
                    ) {
                        PageController(
                            modifier = Modifier.padding(end = 6.dp),
                            page = page,
                            onPreviousPage = {
                                onPreviousPage(page.pageNumber)
                            },
                            onNextPage = {
                                onNextPage(page.pageNumber, page.isLastPage)
                            },
                            onNavigatePage = onNavigatePage,
                        )
                    }
                }
            }
            is SearchAddonState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(all = 12.dp)
                ) {
                    ScalingLabel(
                        modifier = Modifier.align(Alignment.Center),
                        text = {
                            AndroidStringText(
                                text = androidText(
                                    R.string.download_addon_failed_to_get_result,
                                    searchState.message
                                )
                            )
                        },
                        onClick = onReload
                    )
                }
            }
        }
    }
}

@Composable
private fun PageController(
    modifier: Modifier = Modifier,
    page: AddonPage,
    shape: Shape = com.movtery.zalithlauncher.ui.theme.nevPillShape(),
    influencedByBackground: Boolean = true,
    color: Color = cardColor(influencedByBackground),
    contentColor: Color = onCardColor(),
    blur: Int = AllSettings.backgroundBlur.state,
    onPreviousPage: () -> Unit,
    onNextPage: () -> Unit,
    onNavigatePage: (Int) -> Unit
) {
    var editPageNumber by remember {
        mutableStateOf(false)
    }

    @Composable
    fun PageNumber(modifier: Modifier = Modifier) {
        Box(
            modifier = modifier,
            contentAlignment = Alignment.CenterStart
        ) {
            AnimatedVisibility(
                visible = editPageNumber,
                enter = expandHorizontally() + fadeIn(),
                exit = shrinkHorizontally() + fadeOut(),
            ) {
                var number by remember { mutableIntStateOf(page.pageNumber) }
                var numberText by remember { mutableStateOf("${page.pageNumber}") }
                //编辑页码
                SmallOutlinedEditField(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(vertical = 2.dp)
                        .padding(start = 2.dp, end = 8.dp)
                        .width(72.dp),
                    value = numberText,
                    onValueChange = onValueChange@ { value ->
                        if (page.totalPage <= 0) return@onValueChange
                        val number0 = if (value.isEmptyOrBlank()) {
                            1 //为了编辑体验，留空时视为1
                        } else {
                            value.toIntOrNull() ?: return@onValueChange
                        }
                        number = number0.coerceIn(1, page.totalPage)
                        numberText = if (value.isEmptyOrBlank()) value else number.toString()
                    },
                    shape = MaterialTheme.shapes.medium,
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (number != page.pageNumber) {
                                onNavigatePage(number)
                            }
                            editPageNumber = false
                        }
                    ),
                    singleLine = true
                )
            }

            //页码
            AnimatedVisibility(
                visible = !editPageNumber,
                enter = expandHorizontally() + fadeIn(),
                exit = shrinkHorizontally() + fadeOut(),
            ) {
                Text(
                    modifier = Modifier.padding(start = 16.dp),
                    text = "${page.pageNumber} ",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }

    Surface(
        modifier = modifier.nevGlow(shape, 6.dp, 0.4f),
        shape = shape,
        color = color,
        contentColor = contentColor,
        border = NevCardBorder
    ) {
        Row(
            modifier = Modifier
                .then(
                    if (com.movtery.zalithlauncher.ui.theme.isLayered()) Modifier.background(com.movtery.zalithlauncher.ui.theme.panelDepthBrush())
                    else Modifier.backgroundGlass(blur, color, influencedByBackground)
                )
                .padding(all = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .clickable(enabled = !editPageNumber && page.totalPage > 0) {
                        editPageNumber = true
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                PageNumber(
                    modifier = Modifier.fillMaxHeight()
                )

                Text(
                    modifier = Modifier.padding(end = 16.dp),
                    text = "/ ${page.totalPage}",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            IconButton(
                enabled = page.pageNumber > 1, //不是第一页
                onClick = {
                    onPreviousPage()
                    editPageNumber = false
                }
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_left_rounded),
                    contentDescription = stringResource(R.string.download_addon_result_previous_page)
                )
            }

            IconButton(
                enabled = !page.isLastPage, //不是最后一页
                onClick = {
                    onNextPage()
                    editPageNumber = false
                }
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_right_rounded),
                    contentDescription = stringResource(R.string.download_addon_result_next_page)
                )
            }
        }
    }
}

@Composable
private fun ResultList(
    modifier: Modifier = Modifier,
    state: LazyListState = rememberLazyListState(),
    gridState: androidx.compose.foundation.lazy.grid.LazyGridState = androidx.compose.foundation.lazy.grid.rememberLazyGridState(),
    contentPadding: PaddingValues = PaddingValues(),
    classes: PlatformClasses,
    data: List<Pair<PlatformSearchData, AddonProjectInfo?>>,
    swapToDownload: (Platform, projectId: String, iconUrl: String?) -> Unit = { _, _, _ -> },
    installedInfo: ((Platform, projectId: String) -> InstalledMod?)? = null
) {
    val context = LocalContext.current

    if (RESULT_AS_GRID) {
        //kisi kartu landscape bersudut bulat, layout sama dengan daftar versi game
        androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
            modifier = modifier,
            state = gridState,
            columns = if (com.movtery.zalithlauncher.ui.theme.isBoxy()) androidx.compose.foundation.lazy.grid.GridCells.Fixed(1)
            else androidx.compose.foundation.lazy.grid.GridCells.Adaptive(minSize = 300.dp),
            contentPadding = contentPadding,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(if (com.movtery.zalithlauncher.ui.theme.isBoxy()) 8.dp else 12.dp)
        ) {
            items(data.size) { index ->
                val (item, mcmod) = data[index]
                val platform = remember(item) { item.platform() }
                val title = remember(item) { item.platformTitle() }
                val categories = remember(item, classes) { item.platformCategories(classes) }
                val isInstalled = installedInfo?.invoke(platform, item.platformId()) != null
                val iconUrl = remember(item) { item.platformIconUrl() }

                if (com.movtery.zalithlauncher.ui.theme.isBoxy()) {
                    //Hero: baris lebar polos dengan tombol hijau "+ INSTAL"
                    val quickInstall = com.movtery.zalithlauncher.ui.screens.content.download.addon.elements.LocalQuickAddonInstall.current
                    val authorsText = remember(item) { item.platformAuthors() }?.joinToString(", ")
                    val cats = remember(item, classes) { categories }
                    com.movtery.zalithlauncher.ui.screens.content.download.HeroListRow(
                        onClick = { swapToDownload(platform, item.platformId(), iconUrl) },
                        title = mcmod.getMcmodTitle(title, context),
                        subtitle = authorsText,
                        description = remember(item) { item.platformDescription() },
                        downloadsText = formatNumberByLocale(context, remember(item) { item.platformDownloadCount() }),
                        chips = cats?.sortedWith { o1, o2 -> o1.index() - o2.index() }
                            ?.take(4)?.map { stringResource(it.getDisplayName()) } ?: emptyList(),
                        //modpack: tombol "LIHAT" (buka halaman); mod/paket sumber daya/shader: "+ INSTAL" langsung unduh
                        actionText = stringResource(
                            if (classes == PlatformClasses.MOD_PACK) R.string.generic_view else R.string.download_install
                        ),
                        plusPrefix = classes != PlatformClasses.MOD_PACK,
                        onActionClick = quickInstall.takeIf { classes != PlatformClasses.MOD_PACK }?.let { quick ->
                            {
                                quick(platform, item.platformId(), classes) {
                                    swapToDownload(platform, item.platformId(), iconUrl)
                                }
                            }
                        },
                        icon = { AddonIcon(size = 52.dp, iconUrl = iconUrl) },
                        //tanda centang "sudah terpasang" di kiri tombol
                        extra = if (isInstalled) {
                            { InstalledModBadge() }
                        } else null
                    )
                    return@items
                }
                ResultProjectWideCard(
                    modifier = Modifier.fillMaxWidth(),
                    platform = platform,
                    title = mcmod.getMcmodTitle(title, context),
                    description = remember(item) { item.platformDescription() },
                    iconUrl = iconUrl,
                    authors = remember(item) { item.platformAuthors() },
                    downloads = remember(item) { item.platformDownloadCount() },
                    followsCount = remember(item) { item.platformFollows() },
                    isInstalled = isInstalled,
                    onClick = { swapToDownload(platform, item.platformId(), iconUrl) }
                )
            }
        }
        return
    }

    LazyColumn(
        modifier = modifier,
        state = state,
        contentPadding = contentPadding
    ) {
        items(data) { (item, mcmod) ->
            val platform = remember(item) { item.platform() }
            val title = remember(item) { item.platformTitle() }
            val description = remember(item) { item.platformDescription() }
            val iconUrl = remember(item) { item.platformIconUrl() }
            val authors = remember(item) { item.platformAuthors() }
            val downloads = remember(item) { item.platformDownloadCount() }
            val modloaders = remember(item) { item.platformModLoaders() }
            val categories = remember(item, classes) { item.platformCategories(classes) }
            val followsCount = remember(item) { item.platformFollows() }

            val isInstalled = installedInfo?.invoke(platform, item.platformId()) != null
//            val isFavorite = FavoriteProjectsRepository.isFavorite(platform, item.platformId())

            ResultProjectLayout(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                platform = platform,
                title = mcmod.getMcmodTitle(title, context),
                description = description,
                iconUrl = iconUrl,
                authors = authors,
                downloads = downloads,
                modloaders = modloaders,
                categories = categories?.sortedWith { o1, o2 -> o1.index() - o2.index() },
                followsCount = followsCount,
                isInstalled = isInstalled,
//                isFavorite = isFavorite,
//                onFavoriteClick = {
//                    FavoriteProjectsRepository.toggle(item, classes)
//                },
                onClick = {
                    swapToDownload(platform, item.platformId(), iconUrl)
                }
            )
        }
    }
}

@Composable
fun ResultProjectLayout(
    modifier: Modifier = Modifier,
    platform: Platform,
    title: String,
    description: String,
    classes: PlatformClasses? = null,
    iconUrl: String? = null,
    authors: List<String>? = null,
    downloads: Long = 0L,
    modloaders: List<PlatformDisplayLabel>? = null,
    categories: List<PlatformFilterCode>? = null,
    followsCount: Long? = null,
    isInstalled: Boolean = false,
//    isFavorite: Boolean = false,
//    onFavoriteClick: (() -> Unit)? = null,
    shape: Shape = RoundedCornerShape(com.movtery.zalithlauncher.ui.theme.nevRectRadius(20.dp, 22.dp)),
    influencedByBackground: Boolean = true,
    color: Color = cardColor(influencedByBackground),
    contentColor: Color = onCardColor(),
    blur: Int = AllSettings.backgroundBlur.state,
    onClick: () -> Unit = {}
) {
    val context = LocalContext.current

    val scale = remember { Animatable(initialValue = 0.95f) }
    LaunchedEffect(Unit) {
        scale.animateTo(targetValue = 1f, animationSpec = getAnimateTween())
    }

    Surface(
        modifier = modifier
            .nevGlow(shape, 6.dp, 0.4f)
            .graphicsLayer(scaleY = scale.value, scaleX = scale.value),
        shape = shape,
        color = color,
        contentColor = contentColor,
        border = NevCardBorder,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .backgroundGlass(blur, color, influencedByBackground)
                .padding(all = 8.dp)
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AddonIcon(
                modifier = Modifier
                    .clip(shape = RoundedCornerShape(10.dp))
                    .align(Alignment.CenterVertically),
                size = 72.dp,
                iconUrl = iconUrl
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                ProjectTitleHead(
                    platform = platform,
                    title = title,
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .alpha(0.7f)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // 作者
                        authors?.let {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    modifier = Modifier.size(14.dp),
                                    painter = painterResource(R.drawable.ic_person_filled),
                                    contentDescription = null
                                )
                                MarqueeText(
                                    text = it.joinToString(", "),
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                        }

                        // 下载量
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                modifier = Modifier.size(14.dp),
                                painter = painterResource(R.drawable.ic_download_2_filled),
                                contentDescription = null
                            )
                            Text(
                                text = formatNumberByLocale(context, downloads),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }

                        // 收藏数量（Modrinth）
                        followsCount?.let {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    modifier = Modifier.size(14.dp),
                                    painter = painterResource(R.drawable.ic_star_filled),
                                    contentDescription = null
                                )
                                Text(
                                    text = formatNumberByLocale(context, it),
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }

                    //描述
                    Text(
                        text = description,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    //标签栏
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .basicMarquee(Int.MAX_VALUE)
                            .alpha(0.7f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        modloaders?.let {
                            it.forEach { modloader ->
                                Text(
                                    text = modloader.getDisplayName(),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                        categories?.let {
                            it.forEach { category ->
                                Text(
                                    text = stringResource(category.getDisplayName()),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }

                    //资源的类别
                    if (classes != null) {
                        ClassesIdentifier(classes = classes)
                    }

                    if (isInstalled) {
                        InstalledModBadge()
                    }

//                    onFavoriteClick?.let { onFavorite ->
//                        FavoriteToggleLabel(
//                            isFavorite = isFavorite,
//                            onClick = onFavorite
//                        )
//                    }
                }
            }
        }
    }
}

@Composable
fun ProjectTitleHead(
    modifier: Modifier = Modifier,
    platform: Platform,
    title: String,
) {
    //标题栏、作者栏、平台标签
    Row(
        modifier = modifier.height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        //标题栏
        MarqueeText(
            modifier = Modifier
                .weight(1f)
                .basicMarquee(iterations = Int.MAX_VALUE),
            text = title,
            style = MaterialTheme.typography.titleSmall,
        )
        //平台标签
        PlatformIdentifier(platform = platform)
    }
}

/**
 * Kartu proyek (mod, modpack, paket sumber daya, dunia, shader) untuk kisi gaya kotak:
 * ikon besar di atas, lalu judul, penulis, deskripsi, statistik, dan label.
 */
@Composable
fun ResultProjectCard(
    modifier: Modifier = Modifier,
    platform: Platform,
    title: String,
    description: String,
    iconUrl: String? = null,
    authors: List<String>? = null,
    downloads: Long = 0L,
    modloaders: List<PlatformDisplayLabel>? = null,
    categories: List<PlatformFilterCode>? = null,
    followsCount: Long? = null,
    isInstalled: Boolean = false,
    onClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val shape = if (com.movtery.zalithlauncher.ui.theme.isNevDesign()) RoundedCornerShape(6.dp) else com.movtery.zalithlauncher.ui.theme.nevShape(12.dp)
    val accent = NevRed.GradientStart

    Surface(
        modifier = modifier.nevGlow(shape, 6.dp, 0.4f),
        shape = shape,
        color = NevRed.PanelDeep.glassAlpha(0.9f),
        contentColor = NevRed.OnPanel,
        border = NevCardBorder,
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            //kepala: ikon + label platform
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(NevRed.Panel.glassAlpha(0.8f))
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                AddonIcon(
                    modifier = Modifier.clip(RoundedCornerShape(10.dp)),
                    size = 80.dp,
                    iconUrl = iconUrl
                )
                PlatformIdentifier(
                    modifier = Modifier.align(Alignment.TopEnd).padding(end = 6.dp),
                    platform = platform
                )
                if (isInstalled) {
                    InstalledModBadge(modifier = Modifier.align(Alignment.TopStart).padding(start = 6.dp))
                }
            }

            MarqueeText(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
            )

            authors?.takeIf { it.isNotEmpty() }?.let {
                Row(
                    modifier = Modifier.alpha(0.7f),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        modifier = Modifier.size(13.dp),
                        painter = painterResource(R.drawable.ic_person_filled),
                        contentDescription = null
                    )
                    MarqueeText(text = it.joinToString(", "), style = MaterialTheme.typography.labelSmall)
                }
            }

            Text(
                modifier = Modifier.alpha(0.85f).heightIn(min = 32.dp),
                text = description,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            //statistik
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        modifier = Modifier.size(14.dp),
                        painter = painterResource(R.drawable.ic_download_2_filled),
                        contentDescription = null,
                        tint = accent
                    )
                    Text(text = formatNumberByLocale(context, downloads), style = MaterialTheme.typography.labelSmall)
                }
                followsCount?.let {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            modifier = Modifier.size(14.dp),
                            painter = painterResource(R.drawable.ic_star_filled),
                            contentDescription = null,
                            tint = accent
                        )
                        Text(text = formatNumberByLocale(context, it), style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            //label: mod loader + kategori (maksimal 3)
            val labels = buildList {
                modloaders?.forEach { add(it.getDisplayName()) }
                categories?.forEach { add(stringResource(it.getDisplayName())) }
            }.take(3)
            if (labels.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    labels.forEach { label ->
                        Text(
                            modifier = Modifier
                                .border(1.dp, accent.copy(alpha = 0.55f), com.movtery.zalithlauncher.ui.theme.nevShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

/** true: hasil pencarian mod/modpack/dst tampil sebagai grid kartu landscape (sama dengan daftar versi game). */
private const val RESULT_AS_GRID = true

/**
 * Kartu hasil pencarian bergaya kartu seri versi game: persegi panjang landscape bersudut bulat,
 * bingkai gradasi aksen, isi gradasi gelap. Ikon di kiri; judul, penulis, deskripsi, statistik di kanan.
 */
@Composable
fun ResultProjectWideCard(
    modifier: Modifier = Modifier,
    platform: Platform,
    title: String,
    description: String,
    iconUrl: String? = null,
    authors: List<String>? = null,
    downloads: Long = 0L,
    followsCount: Long? = null,
    isInstalled: Boolean = false,
    onClick: () -> Unit = {}
) {
    val context = LocalContext.current
    //Cyber: bentuk, garis tepi, dan warna judul sama dengan kartu seri di tab Game
    val cyber = com.movtery.zalithlauncher.ui.theme.LocalNevStyle.current.cyber
    val shape = if (cyber) com.movtery.zalithlauncher.ui.theme.nevShape(28.dp)
    else RoundedCornerShape(com.movtery.zalithlauncher.ui.theme.nevRectRadius(28.dp, 22.dp))
    val accent = NevRed.GradientStart

    val scale = remember { Animatable(initialValue = 0.95f) }
    LaunchedEffect(Unit) {
        scale.animateTo(targetValue = 1f, animationSpec = getAnimateTween())
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(2.25f)
            .graphicsLayer(scaleX = scale.value, scaleY = scale.value),
        onClick = onClick,
        shape = shape,
        color = Color.Transparent,
        contentColor = NevRed.OnPanel,
        //Hero (kotak): polos tanpa gradasi
        border = if (cyber) BorderStroke(if (isInstalled) 2.dp else 1.dp, if (isInstalled) accent else NevRed.Outline)
        else if (com.movtery.zalithlauncher.ui.theme.isBoxy()) com.movtery.zalithlauncher.ui.theme.boxyBorder() else BorderStroke(
            1.5.dp,
            androidx.compose.ui.graphics.Brush.linearGradient(listOf(accent.copy(alpha = 0.9f), accent.copy(alpha = 0.35f)))
        )
    ) {
        Box(
            //Default/Futuristik/Cyber: isi kartu sama dengan panel lain
            modifier = if (com.movtery.zalithlauncher.ui.theme.isBoxy()) Modifier.background(NevRed.PanelDeep)
            else if (com.movtery.zalithlauncher.ui.theme.isLayered()) Modifier.background(com.movtery.zalithlauncher.ui.theme.panelDepthBrush())
            else Modifier.background(
                androidx.compose.ui.graphics.Brush.verticalGradient(
                    listOf(accent.copy(alpha = 0.28f), NevRed.PanelDeep, NevRed.Panel)
                )
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(all = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box {
                    AddonIcon(
                        modifier = Modifier.clip(RoundedCornerShape(14.dp)),
                        size = 72.dp,
                        iconUrl = iconUrl
                    )
                    if (isInstalled) {
                        InstalledModBadge(modifier = Modifier.align(Alignment.TopStart).padding(all = 4.dp))
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MarqueeText(
                            modifier = Modifier.weight(1f),
                            text = title,
                            color = if (cyber) androidx.compose.ui.graphics.Color.White else accent,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold)
                        )
                        PlatformIdentifier(platform = platform)
                    }

                    authors?.takeIf { it.isNotEmpty() }?.let {
                        Row(
                            modifier = Modifier.alpha(0.75f),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                modifier = Modifier.size(13.dp),
                                painter = painterResource(R.drawable.ic_person_filled),
                                contentDescription = null
                            )
                            MarqueeText(text = it.joinToString(", "), style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    Text(
                        modifier = Modifier.alpha(0.85f),
                        text = description,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                modifier = Modifier.size(14.dp),
                                painter = painterResource(R.drawable.ic_download_2_filled),
                                contentDescription = null,
                                tint = accent
                            )
                            Text(text = formatNumberByLocale(context, downloads), style = MaterialTheme.typography.labelSmall)
                        }
                        followsCount?.let {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    modifier = Modifier.size(14.dp),
                                    painter = painterResource(R.drawable.ic_star_filled),
                                    contentDescription = null,
                                    tint = accent
                                )
                                Text(text = formatNumberByLocale(context, it), style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}
