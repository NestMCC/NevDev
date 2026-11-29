package com.nestmc.optiflow;

import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.multiplayer.ClientLevel;

import java.util.Properties;

/**
 * Pengatur beban. Naik satu tingkat bila FPS rendah terus-menerus, turun satu tingkat bila
 * sudah lancar cukup lama. Tiap tingkat menambah peringanan:
 *
 *  1 partikel dikurangi
 *  2 kerumunan mob/item jauh disembunyikan
 *  3 kerumunan lebih ketat, jarak entity, awan, bayangan, dan biome blend diturunkan
 *  4 jarak render turun 2
 *  5 jarak render turun 4, jarak entity lebih pendek
 */
public final class Governor {
    private static final long SECOND = 1_000_000_000L;
    private static final float[] PARTICLE_DROP = {0f, 0.35f, 0.5f, 0.6f, 0.7f, 0.8f};
    private static final int[] MOB_LIMIT = {0, 0, 16, 8, 8, 6};
    private static final int[] ITEM_LIMIT = {0, 0, 12, 6, 6, 4};

    private static final TrackedOption<Integer> RENDER_DISTANCE = new TrackedOption<>(Options::renderDistance);
    private static final TrackedOption<Double> ENTITY_DISTANCE = new TrackedOption<>(Options::entityDistanceScaling);
    private static final TrackedOption<CloudStatus> CLOUDS = new TrackedOption<>(Options::cloudStatus);
    private static final TrackedOption<Boolean> SHADOWS = new TrackedOption<>(Options::entityShadows);
    private static final TrackedOption<Integer> BIOME_BLEND = new TrackedOption<>(Options::biomeBlendRadius);

    private static int stage;
    private static float dropRate;
    private static float bucket;
    private static long belowSince;
    private static long aboveSince;
    private static long lastChange;
    private static long graceUntil;
    private static ClientLevel lastLevel;
    private static boolean recovered;

    private Governor() {}

    public static int stage() {
        return stage;
    }

    /** Dipanggil dari mixin partikel; deterministik, tanpa random. */
    public static boolean shouldDropParticle() {
        if (dropRate <= 0f) {
            return false;
        }
        bucket += dropRate;
        if (bucket >= 1f) {
            bucket -= 1f;
            return true;
        }
        return false;
    }

    public static void update(Minecraft mc, long now) {
        Options options = mc.options;
        if (options == null) {
            return;
        }
        if (!recovered) {
            recovered = true;
            recoverFromCrash(options);
        }

        Config cfg = Config.get();
        if (!cfg.enabled) {
            if (stage > 0) {
                setStage(mc, 0, now);
            }
            return;
        }

        ClientLevel level = mc.level;
        if (level != lastLevel) {
            lastLevel = level;
            FrameMonitor.reset();
            graceUntil = now + 10 * SECOND; // beri waktu dunia selesai dimuat
            belowSince = 0;
            aboveSince = 0;
            if (stage > 0) {
                setStage(mc, 0, now);
            }
            return;
        }
        if (level == null || mc.player == null) {
            return;
        }
        if (now < graceUntil || mc.isPaused() || !mc.isWindowActive() || !FrameMonitor.hasData()) {
            belowSince = 0;
            aboveSince = 0;
            return;
        }

        // Bila pemain membatasi FPS, patokan ikut menyesuaikan agar tidak selalu dianggap lag
        int cap = options.framerateLimit().get();
        boolean capped = cap < 260;
        double target = capped ? Math.min(cfg.targetFps, cap * 0.85) : cfg.targetFps;
        double smoothAt = capped ? Math.min(target * 1.25, cap * 0.92) : target * 1.25;

        double fps = FrameMonitor.averageFps();
        boolean lagging = fps < target;
        boolean smooth = fps >= smoothAt && FrameMonitor.lowFps() >= target * 0.7;

        if (lagging) {
            aboveSince = 0;
            if (belowSince == 0) {
                belowSince = now;
            }
            if (now - belowSince >= 2 * SECOND && now - lastChange >= 3 * SECOND && stage < cfg.maxStage) {
                setStage(mc, stage + 1, now);
            }
        } else if (smooth && stage > 0) {
            belowSince = 0;
            if (aboveSince == 0) {
                aboveSince = now;
            }
            if (now - aboveSince >= 12 * SECOND && now - lastChange >= 6 * SECOND) {
                setStage(mc, stage - 1, now);
            }
        } else {
            belowSince = 0;
            aboveSince = 0;
        }
    }

    /** Kembalikan semuanya sekarang (mis. saat game berhenti). */
    public static void restoreAll(Minecraft mc) {
        if (stage > 0 || RENDER_DISTANCE.isActive() || ENTITY_DISTANCE.isActive()) {
            setStage(mc, 0, System.nanoTime());
        }
    }

    private static void setStage(Minecraft mc, int newStage, long now) {
        Config cfg = Config.get();
        Options options = mc.options;
        stage = newStage;
        lastChange = now;
        belowSince = 0;
        aboveSince = 0;
        FrameMonitor.reset();

        dropRate = cfg.thinParticles ? PARTICLE_DROP[newStage] : 0f;
        if (cfg.hideCrowds) {
            CrowdCuller.configure(MOB_LIMIT[newStage], ITEM_LIMIT[newStage]);
        } else {
            CrowdCuller.configure(0, 0);
        }

        if (options != null) {
            if (cfg.lowerOptions && newStage >= 3) {
                double scale = newStage >= 5 ? 0.5 : 0.65;
                ENTITY_DISTANCE.apply(options, Math.max(0.5, valueOr(options.entityDistanceScaling().get(), ENTITY_DISTANCE, 1.0) * scale));
                CLOUDS.apply(options, CloudStatus.OFF);
                SHADOWS.apply(options, Boolean.FALSE);
                BIOME_BLEND.apply(options, Math.min(1, valueOr(options.biomeBlendRadius().get(), BIOME_BLEND, 1)));
            } else {
                ENTITY_DISTANCE.restore(options);
                CLOUDS.restore(options);
                SHADOWS.restore(options);
                BIOME_BLEND.restore(options);
            }

            if (cfg.lowerRenderDistance && newStage >= 4) {
                int step = newStage >= 5 ? 4 : 2;
                int base = valueOr(options.renderDistance().get(), RENDER_DISTANCE, 12);
                int target = Math.max(cfg.minRenderDistance, base - step);
                if (target < base) {
                    RENDER_DISTANCE.apply(options, target);
                }
            } else {
                RENDER_DISTANCE.restore(options);
            }
            persistState();
        }
        OptiFlow.LOGGER.info("OptiFlow stage {} (fps {})", newStage, Math.round(FrameMonitor.averageFps()));
    }

    /** Nilai dasar: nilai asli bila sedang diturunkan, bukan nilai yang sudah turun. */
    private static <T> T valueOr(T current, TrackedOption<T> tracked, T fallback) {
        return tracked.isActive() && tracked.original() != null ? tracked.original() : (current != null ? current : fallback);
    }

    private static void persistState() {
        if (!RENDER_DISTANCE.isActive() && !ENTITY_DISTANCE.isActive() && !CLOUDS.isActive()
                && !SHADOWS.isActive() && !BIOME_BLEND.isActive()) {
            StateFile.delete();
            return;
        }
        Properties p = new Properties();
        if (RENDER_DISTANCE.isActive()) p.setProperty("renderDistance", String.valueOf(RENDER_DISTANCE.original()));
        if (ENTITY_DISTANCE.isActive()) p.setProperty("entityDistance", String.valueOf(ENTITY_DISTANCE.original()));
        if (CLOUDS.isActive()) p.setProperty("clouds", CLOUDS.original().name());
        if (SHADOWS.isActive()) p.setProperty("shadows", String.valueOf(SHADOWS.original()));
        if (BIOME_BLEND.isActive()) p.setProperty("biomeBlend", String.valueOf(BIOME_BLEND.original()));
        StateFile.save(p);
    }

    /** Game sebelumnya berhenti saat opsi masih diturunkan: pulihkan nilai aslinya. */
    private static void recoverFromCrash(Options options) {
        Properties p = StateFile.load();
        if (p == null) {
            return;
        }
        try {
            if (p.containsKey("renderDistance")) options.renderDistance().set(Integer.parseInt(p.getProperty("renderDistance")));
            if (p.containsKey("entityDistance")) options.entityDistanceScaling().set(Double.parseDouble(p.getProperty("entityDistance")));
            if (p.containsKey("clouds")) options.cloudStatus().set(CloudStatus.valueOf(p.getProperty("clouds")));
            if (p.containsKey("shadows")) options.entityShadows().set(Boolean.parseBoolean(p.getProperty("shadows")));
            if (p.containsKey("biomeBlend")) options.biomeBlendRadius().set(Integer.parseInt(p.getProperty("biomeBlend")));
            OptiFlow.LOGGER.info("OptiFlow restored video options from the previous session");
        } catch (RuntimeException e) {
            OptiFlow.LOGGER.warn("Could not restore saved options", e);
        } finally {
            StateFile.delete();
        }
    }
}
