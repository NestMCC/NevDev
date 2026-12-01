package com.movtery.zalithlauncher.ui.screens.game.elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.setting.unit.BooleanSettingUnit
import com.movtery.zalithlauncher.ui.components.MenuSwitchButton
import com.movtery.zalithlauncher.ui.components.lazyScrollWithBar
import com.movtery.zalithlauncher.ui.theme.cardColor
import com.movtery.zalithlauncher.ui.theme.onCardColor

/**
 * Isi tab "Optimasi" pada Menu Game (gaya daftar modul seperti Smeariom, tema mengikuti launcher).
 * Modul "options.txt" berlaku pada peluncuran game berikutnya; deteksi lag berlaku langsung.
 * Modul yang butuh mod ditampilkan nonaktif.
 */
@Composable
fun OptimizeMenuContent(
    modifier: Modifier = Modifier,
    color: Color = cardColor(false),
    contentColor: Color = onCardColor(),
) {
    val listState = rememberLazyListState()
    LazyColumn(
        modifier = modifier.lazyScrollWithBar(listState),
        state = listState,
        contentPadding = PaddingValues(all = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item { OptHeader(stringResource(R.string.optimize_section_detection), contentColor) }
        item { OptSwitch(R.string.optimize_lag_detection, AllSettings.adaptiveResolution, color, contentColor) }
        item { OptSwitch(R.string.optimize_auto_restore, AllSettings.adaptiveAutoRestore, color, contentColor) }

        item { OptHeader(stringResource(R.string.optimize_section_smoothing), contentColor) }
        item { OptSwitch(R.string.optimize_view_distance, AllSettings.optRenderDistance, color, contentColor) }
        item { OptSwitch(R.string.optimize_entity_distance, AllSettings.optEntityDistance, color, contentColor) }
        item { OptSwitch(R.string.optimize_particles, AllSettings.optParticles, color, contentColor) }
        item { OptSwitch(R.string.optimize_clouds, AllSettings.optClouds, color, contentColor) }
        item { OptSwitch(R.string.optimize_shadows, AllSettings.optShadows, color, contentColor) }
        item { OptSwitch(R.string.optimize_biome_blend, AllSettings.optBiomeBlend, color, contentColor) }

        item { OptHeader(stringResource(R.string.optimize_section_mod_only), contentColor) }
        listOf(
            R.string.optimize_mob_crowds,
            R.string.optimize_item_piles,
            R.string.optimize_far_players,
            R.string.optimize_weather,
            R.string.optimize_block_entities,
            R.string.optimize_heavy_particles
        ).forEach { res ->
            item {
                MenuSwitchButton(
                    modifier = Modifier.fillMaxWidth(),
                    text = stringResource(res),
                    switch = false,
                    onSwitch = {},
                    enabled = false,
                    color = color,
                    contentColor = contentColor
                )
            }
        }
        item {
            Text(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                text = stringResource(R.string.optimize_note),
                style = MaterialTheme.typography.bodySmall,
                color = contentColor.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun OptHeader(text: String, contentColor: Color) {
    Text(
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = contentColor.copy(alpha = 0.8f)
    )
}

@Composable
private fun OptSwitch(
    labelRes: Int,
    setting: BooleanSettingUnit,
    color: Color,
    contentColor: Color
) {
    MenuSwitchButton(
        modifier = Modifier.fillMaxWidth(),
        text = stringResource(labelRes),
        switch = setting.state,
        onSwitch = { setting.save(it) },
        color = color,
        contentColor = contentColor
    )
}
