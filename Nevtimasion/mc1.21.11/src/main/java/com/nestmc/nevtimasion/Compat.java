package com.nestmc.nevtimasion;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/** Panggilan yang namanya beda antar versi Minecraft (ini versi 1.21.11). */
public final class Compat {
    private Compat() {}

    public static void setScreen(Minecraft mc, Screen screen) {
        mc.setScreen(screen);
    }

    public static void reloadChunks(Minecraft mc) {
        mc.levelRenderer.allChanged();
    }
}
