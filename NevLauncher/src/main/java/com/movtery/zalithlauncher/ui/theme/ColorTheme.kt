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

package com.movtery.zalithlauncher.ui.theme

import androidx.compose.ui.graphics.Color

data class ColorTheme(
    val embermire: Color,
    val velvetRose: Color,
    val mistwave: Color,
    val glacier: Color,
    val verdantField: Color,
    val urbanAsh: Color,
    val verdantDawn: Color,
    val nevLava: Color,
    val cyber: Color
)

enum class ColorThemeType {
    DYNAMIC,
    EMBERMIRE,
    VELVET_ROSE,
    MISTWAVE,
    GLACIER,
    VERDANTFIELD,
    URBAN_ASH,
    VERDANT_DAWN,
    NEV_LAVA,
    CRYOGENIC,
    CYBER,
    LIQUID,
    HERO,
    CUSTOM,
    SEED_OCEAN,
    SEED_SUNSET,
    SEED_EMERALD,
    SEED_AMETHYST,
    SEED_SAKURA,
    SEED_GOLD,
    SEED_TEAL,
    SEED_CRIMSON,
    SEED_LIME,
    SEED_INDIGO,
    SEED_MOCHA,
    SEED_MINT,
    SEED_SKY,
    SEED_MAGENTA,
    SEED_LAVENDER,
    SEED_PEACH,
    SEED_SLATE,
    SEED_NEON_GREEN,
    SEED_CHERRY,
    SEED_COPPER,
    SEED_ARCTIC,
    SEED_FOREST,
    SEED_SAND,
    SEED_MIDNIGHT,
    SEED_ORANGE,
    SEED_GRAPE,
    SEED_CORAL,
    SEED_OLIVE,
    SEED_ELECTRIC,
    SEED_NEON_PURPLE,
    SEED_MONO,
    SEED_RUBY,
    SEED_AQUA,
    SEED_SUNFLOWER,
    SEED_BERRY,
    ACC_RED_SOFT,
    ACC_RED_LIGHT,
    ACC_RED_BASE,
    ACC_RED_DEEP,
    ACC_ORANGE_SOFT,
    ACC_ORANGE_LIGHT,
    ACC_ORANGE_BASE,
    ACC_ORANGE_DEEP,
    ACC_YELLOW_SOFT,
    ACC_YELLOW_LIGHT,
    ACC_YELLOW_BASE,
    ACC_YELLOW_DEEP,
    ACC_GREEN_SOFT,
    ACC_GREEN_LIGHT,
    ACC_GREEN_BASE,
    ACC_GREEN_DEEP,
    ACC_BLUE_SOFT,
    ACC_BLUE_LIGHT,
    ACC_BLUE_BASE,
    ACC_BLUE_DEEP,
    ACC_INDIGO_SOFT,
    ACC_INDIGO_LIGHT,
    ACC_INDIGO_BASE,
    ACC_INDIGO_DEEP,
    ACC_VIOLET_SOFT,
    ACC_VIOLET_LIGHT,
    ACC_VIOLET_BASE,
    ACC_VIOLET_DEEP,
    ACC_RED_SOLID,
    ACC_ORANGE_SOLID,
    ACC_YELLOW_SOLID,
    ACC_GREEN_SOLID,
    ACC_BLUE_SOLID,
    ACC_INDIGO_SOLID,
    ACC_VIOLET_SOLID
}