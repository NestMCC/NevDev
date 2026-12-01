package com.nestmc.optiflow;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** OptiFlow oleh NestMC: meringankan beban hanya saat game mulai lag. */
public class OptiFlow implements ClientModInitializer {
    public static final String MOD_ID = "optiflow";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        Config.load();
        LOGGER.info("OptiFlow ready (target {} FPS)", Config.get().targetFps);
    }

    /** Dipanggil di awal setiap frame (lewat mixin Minecraft#runTick). */
    public static void onFrame(Minecraft mc) {
        long now = System.nanoTime();
        FrameMonitor.record(now);
        try {
            Governor.update(mc, now);
            CrowdCuller.update(mc, now);
            StaticFilter.tick(mc);
        } catch (RuntimeException e) {
            // satu kesalahan tidak boleh menjatuhkan game: matikan OptiFlow untuk sesi ini
            LOGGER.error("OptiFlow failed, disabling for this session", e);
            Config.get().enabled = false;
            CrowdCuller.clear();
            try {
                Governor.restoreAll(mc);
            } catch (RuntimeException ignored) {
            }
        }
    }

    /** Dipanggil saat game berhenti agar opsi video asli tidak ikut tersimpan. */
    public static void onStopping(Minecraft mc) {
        try {
            Governor.restoreAll(mc);
        } catch (RuntimeException ignored) {
        }
    }
}
