package com.movtery.zalithlauncher.ui.screens.game.elements

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.setting.unit.BooleanSettingUnit
import com.movtery.zalithlauncher.ui.components.BackgroundCard
import com.movtery.zalithlauncher.ui.components.DefaultSwitch
import com.movtery.zalithlauncher.ui.components.MenuTextButton
import com.movtery.zalithlauncher.ui.theme.cardColor
import com.movtery.zalithlauncher.ui.theme.onCardColor

/** Satu modul: judul tetap bahasa Inggris, deskripsi dari resource (Indonesia/Inggris). [setting] null = butuh mod. */
private class OptModule(val title: String, val descRes: Int, val setting: BooleanSettingUnit?, val viaMod: Boolean = false)

private class OptSection(val title: String, val modules: List<OptModule>)

private fun sections(): List<OptSection> = listOf(
    OptSection("Detection", listOf(
        OptModule("Lag Detection", R.string.optimize_lag, AllSettings.adaptiveResolution),
        OptModule("Auto Restore", R.string.optimize_restore, AllSettings.adaptiveAutoRestore),
    )),
    OptSection("Smoothing", listOf(
        OptModule("View Distance", R.string.optimize_view, AllSettings.optRenderDistance),
        OptModule("Entity Distance", R.string.optimize_entity, AllSettings.optEntityDistance),
        OptModule("Mob Crowds", R.string.optimize_mobs, AllSettings.optMobCrowds, true),
        OptModule("Item Piles", R.string.optimize_items, AllSettings.optItemPiles, true),
        OptModule("Far Players", R.string.optimize_players, AllSettings.optFarPlayers, true),
        OptModule("Particles", R.string.optimize_particles, AllSettings.optModParticles, true),
        OptModule("Clouds", R.string.optimize_clouds, AllSettings.optClouds),
        OptModule("Shadows", R.string.optimize_shadows, AllSettings.optShadows),
        OptModule("Biome Blend", R.string.optimize_biome, AllSettings.optBiomeBlend),
        OptModule("Render Scale", R.string.optimize_rscale, AllSettings.optRenderScale),
        OptModule("Mob Updates", R.string.optimize_mobupd, AllSettings.optMobUpdates, true),
        OptModule("Light Rain", R.string.optimize_lightrain, AllSettings.optWeatherLight, true),
        OptModule("Weather", R.string.optimize_weather, AllSettings.optWeather, true),
        OptModule("Block Entities", R.string.optimize_blocks, AllSettings.optBlockEntities, true),
        OptModule("Heavy Particles", R.string.optimize_heavy, AllSettings.optHeavyParticles, true),
        OptModule("Motion Blur", R.string.optimize_blur, null),
    )),
    OptSection("Always On", listOf(
        OptModule("Entity Culling", R.string.optimize_culling, AllSettings.optEntityCulling, true),
        OptModule("Particle Limit", R.string.optimize_plimit, AllSettings.optParticleLimit, true),
        OptModule("Minimal particles", R.string.optimize_minimal, AllSettings.optParticles),
    )),
    OptSection("HUD", listOf(
        OptModule("Status Pill", R.string.optimize_pill, AllSettings.optStatusPill, true),
        OptModule("FPS Badge", R.string.optimize_badge, AllSettings.showFPS),
        OptModule("FPS Graph", R.string.optimize_graph, AllSettings.optFpsGraph, true),
    )),
    OptSection("Visibility", listOf(
        OptModule("Nametags", R.string.optimize_nametags, AllSettings.optNametags, true),
        OptModule("Armor stands", R.string.optimize_armor, AllSettings.optArmorStands, true),
        OptModule("Item frames", R.string.optimize_frames, AllSettings.optItemFrames, true),
        OptModule("XP orbs", R.string.optimize_xp, AllSettings.optXpOrbs, true),
        OptModule("Arrows", R.string.optimize_arrows, AllSettings.optProjectiles, true),
        OptModule("Beacons & Signs", R.string.optimize_beacons, AllSettings.optBeaconsSigns, true),
    )),
)

private val optSettings: List<BooleanSettingUnit>
    get() = listOf(
        AllSettings.optRenderDistance, AllSettings.optEntityDistance, AllSettings.optClouds,
        AllSettings.optShadows, AllSettings.optBiomeBlend, AllSettings.optParticles
    )

private val modSettings: List<BooleanSettingUnit>
    get() = listOf(
        AllSettings.optMobCrowds, AllSettings.optItemPiles, AllSettings.optModParticles, AllSettings.optFarPlayers,
        AllSettings.optHeavyParticles, AllSettings.optArmorStands, AllSettings.optItemFrames,
        AllSettings.optXpOrbs, AllSettings.optProjectiles,
        AllSettings.optEntityCulling, AllSettings.optParticleLimit, AllSettings.optWeather,
        AllSettings.optNametags, AllSettings.optBlockEntities, AllSettings.optBeaconsSigns,
        AllSettings.optStatusPill, AllSettings.optFpsGraph,
        AllSettings.optMobUpdates, AllSettings.optWeatherLight
    )

private fun applyPreset(index: Int) {
    val on = when (index) { 0 -> listOf(0, 1, 2, 3, 4, 9, 10, 13, 14, 17); 1 -> listOf(0, 1, 2); 2 -> listOf(0, 1, 2); else -> listOf(0, 1, 2) }
    modSettings.forEachIndexed { i, st -> st.save(i in on) }
    AllSettings.optPreset.save(if (index in 0..2) index + 1 else 0)
    when (index) {
        0 -> { //Low-end
            optSettings.forEach { it.save(true) }
            AllSettings.adaptiveResolution.save(true)
            AllSettings.adaptiveAutoRestore.save(true)
        }
        1 -> { //Balanced
            optSettings.forEach { it.save(false) }
            AllSettings.optClouds.save(true)
            AllSettings.optShadows.save(true)
            AllSettings.adaptiveResolution.save(true)
            AllSettings.adaptiveAutoRestore.save(true)
        }
        2 -> { //Quality
            optSettings.forEach { it.save(false) }
            AllSettings.adaptiveResolution.save(false)
            AllSettings.adaptiveAutoRestore.save(true)
        }
        else -> { //Reset all
            optSettings.forEach { it.save(false) }
            AllSettings.adaptiveResolution.save(false)
            AllSettings.adaptiveAutoRestore.save(true)
        }
    }
}

/**
 * Isi tab "Optimasi" pada Menu Game (gaya modul Smeariom, tema mengikuti launcher).
 * Modul bersetting: berlaku saat game diluncurkan berikutnya (options.txt) atau langsung (Lag Detection).
 * Modul tanpa setting butuh mod, jadi ditampilkan nonaktif.
 */
@Composable
fun OptimizeMenuContent(
    modifier: Modifier = Modifier,
    color: Color = cardColor(false),
    contentColor: Color = onCardColor(),
) {
    var page by remember { mutableIntStateOf(0) }
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(selected = page == 0, onClick = { page = 0 },
                label = { Text(stringResource(R.string.optimize_modules)) })
            FilterChip(selected = page == 1, onClick = { page = 1 },
                label = { Text(stringResource(R.string.optimize_presets)) })
        }
        if (page == 0) ModulesGrid(Modifier.fillMaxSize(), color, contentColor)
        else PresetsGrid(Modifier.fillMaxSize(), color, contentColor)
    }
}

@Composable
private fun ModulesGrid(modifier: Modifier, color: Color, contentColor: Color) {
    val state: LazyGridState = rememberLazyGridState()
    LazyVerticalGrid(
        modifier = modifier,
        state = state,
        columns = GridCells.Adaptive(minSize = 240.dp),
        contentPadding = PaddingValues(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        sections().forEach { section ->
            val on = section.modules.count { it.setting?.state == true }
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(section.title, style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold, color = contentColor)
                    HorizontalDivider(modifier = Modifier.weight(1f), color = contentColor.copy(alpha = 0.25f))
                    Text(stringResource(R.string.optimize_on, on, section.modules.size),
                        style = MaterialTheme.typography.labelSmall, color = contentColor.copy(alpha = 0.7f))
                }
            }
            section.modules.forEach { m ->
                item { ModuleCard(m, color, contentColor) }
            }
            if (section.title == "Smoothing") item(span = { GridItemSpan(maxLineSpan) }) { RenderScaleSlider(contentColor) }
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            Text(
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                text = stringResource(R.string.optimize_note),
                style = MaterialTheme.typography.bodySmall,
                color = contentColor.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun ModuleCard(m: OptModule, color: Color, contentColor: Color) {
    val setting = m.setting
    val enabled = setting != null
    BackgroundCard(
        modifier = Modifier.fillMaxWidth().alpha(if (enabled) 1f else 0.55f),
        influencedByBackground = false,
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = enabled) { setting?.save(!setting.state) }
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    modifier = Modifier.weight(1f),
                    text = m.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = contentColor
                )
                DefaultSwitch(
                    checked = setting?.state ?: false,
                    onCheckedChange = { setting?.save(it) },
                    enabled = enabled
                )
            }
            Text(
                text = stringResource(m.descRes) +
                        if (!enabled) "  (${stringResource(R.string.optimize_needs_mod)})" else if (m.viaMod) "  (${stringResource(R.string.optimize_via_mod)})" else "",
                style = MaterialTheme.typography.bodySmall,
                color = contentColor.copy(alpha = 0.75f)
            )
        }
    }
}

@Composable
private fun PresetsGrid(modifier: Modifier, color: Color, contentColor: Color) {
    val presets = listOf(
        "Low-end" to R.string.optimize_preset_low,
        "Balanced" to R.string.optimize_preset_bal,
        "Quality" to R.string.optimize_preset_qual,
    )
    LazyVerticalGrid(
        modifier = modifier,
        columns = GridCells.Adaptive(minSize = 240.dp),
        contentPadding = PaddingValues(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column {
                Text("Presets", style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold, color = contentColor)
                Text(stringResource(R.string.optimize_preset_note), style = MaterialTheme.typography.bodySmall,
                    color = contentColor.copy(alpha = 0.7f))
            }
        }
        presets.forEachIndexed { i, (title, descRes) ->
            item {
                BackgroundCard(
                    modifier = Modifier.fillMaxWidth(),
                    influencedByBackground = false,
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(if (AllSettings.optPreset.state == i + 1) "$title  ✓ " + stringResource(R.string.optimize_active) else title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold, color = contentColor)
                        Text(stringResource(descRes), style = MaterialTheme.typography.bodySmall,
                            color = contentColor.copy(alpha = 0.75f))
                        MenuTextButton(
                            modifier = Modifier.fillMaxWidth(),
                            text = stringResource(R.string.optimize_apply),
                            onClick = { applyPreset(i) }
                        )
                    }
                }
            }
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            Text("Reset", style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold, color = contentColor,
                modifier = Modifier.padding(top = 6.dp))
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            BackgroundCard(
                modifier = Modifier.fillMaxWidth(),
                influencedByBackground = false,
                shape = MaterialTheme.shapes.medium
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Reset everything", style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold, color = contentColor)
                        Text(stringResource(R.string.optimize_reset_desc), style = MaterialTheme.typography.bodySmall,
                            color = contentColor.copy(alpha = 0.75f))
                    }
                    MenuTextButton(
                        modifier = Modifier.width(130.dp),
                        text = stringResource(R.string.optimize_reset),
                        onClick = { applyPreset(3) }
                    )
                }
            }
        }
    }
}

@Composable
private fun RenderScaleSlider(contentColor: Color) {
    val percent = AllSettings.optRenderScalePercent.state
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
        Text(
            text = stringResource(R.string.optimize_rscale_level, percent),
            style = MaterialTheme.typography.bodySmall,
            color = contentColor.copy(alpha = 0.85f)
        )
        androidx.compose.material3.Slider(
            value = percent.toFloat(),
            onValueChange = { AllSettings.optRenderScalePercent.updateState((it / 5).toInt() * 5) },
            onValueChangeFinished = { AllSettings.optRenderScalePercent.save(AllSettings.optRenderScalePercent.state) },
            valueRange = 40f..100f
        )
    }
}
