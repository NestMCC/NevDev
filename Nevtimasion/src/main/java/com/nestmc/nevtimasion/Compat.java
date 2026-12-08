package com.nestmc.nevtimasion;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/** Panggilan yang namanya beda antar versi Minecraft (ini versi 26.2). */
public final class Compat {
    private Compat() {}

    public static void setScreen(Minecraft mc, Screen screen) {
        mc.gui.setScreen(screen);
    }

    public static void reloadChunks(Minecraft mc) {
        mc.levelExtractor.allChanged();
    }
}
