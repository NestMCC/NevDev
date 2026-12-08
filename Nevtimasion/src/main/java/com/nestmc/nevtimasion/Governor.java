package com.nestmc.nevtimasion;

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
    private static long lagSince;
    private static long lastReload = -3600L * SECOND;
    private static long aboveSince;
    private static long lastChange;
    private static long graceUntil;
    private static ClientLevel lastLevel;
    private static boolean recovered;
    private static boolean optionsApplied;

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
        if (!cfg.enabled || !cfg.lagDetection) {
            if (stage > 0) {
                setStage(mc, 0, now);
            }
            refreshOnce(options);
            return;
        }
        refreshOnce(options);

        ClientLevel level = mc.level;
        if (level != lastLevel) {
            lastLevel = level;
            FrameMonitor.reset();
            graceUntil = now + 6 * SECOND; // beri waktu dunia selesai dimuat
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

        if (!lagging) {
            lagSince = 0;
        }
        if (lagging) {
            aboveSince = 0;
            if (belowSince == 0) {
                belowSince = now;
            }
            if (lagSince == 0) {
                lagSince = now;
            }
            if (cfg.reloadChunks && now - lagSince >= 4 * SECOND && now - lastReload >= 60 * SECOND) {
                reloadChunks(mc, now);
                return;
            }
            if (now - belowSince >= SECOND && now - lastChange >= 2 * SECOND && stage < cfg.maxStage) {
                // lag parah: naik dua tingkat sekaligus
                int step = fps < target * 0.6 ? 2 : 1;
                setStage(mc, Math.min(cfg.maxStage, stage + step), now);
            }
        } else if (smooth && stage > 0 && cfg.autoRestore) {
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
        stage = 0;
        dropRate = 0f;
        CrowdCuller.configure(0, 0);
        Options options = mc.options;
        if (options != null) {
            RENDER_DISTANCE.restore(options);
            ENTITY_DISTANCE.restore(options);
            CLOUDS.restore(options);
            SHADOWS.restore(options);
            BIOME_BLEND.restore(options);
            persistState();
        }
    }

    /** Bangun ulang semua chunk (seperti F3+A). Jeda setelahnya agar sendatannya tidak dihitung lag. */
    public static void reloadChunks(Minecraft mc, long now) {
        if (mc.level == null) {
            return;
        }
        lastReload = now;
        lagSince = 0;
        belowSince = 0;
        graceUntil = now + 6 * SECOND;
        FrameMonitor.reset();
        mc.levelExtractor.allChanged();
        Nevtimasion.LOGGER.info("Nevtimasion reloaded chunks");
    }

    /** Terapkan ulang setelah pengaturan diubah dari layar Nevtimasion. */
    public static void refresh(Minecraft mc) {
        if (mc.options == null) {
            return;
        }
        Config cfg = Config.get();
        if (!cfg.enabled || !cfg.lagDetection) {
            stage = 0;
        }
        setStage(mc, stage, System.nanoTime());
    }

    private static void refreshOnce(Options options) {
        if (!optionsApplied) {
            optionsApplied = true;
            applyOptions(options);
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
        CrowdCuller.configure(cfg.mobCrowds ? MOB_LIMIT[newStage] : 0, cfg.itemPiles ? ITEM_LIMIT[newStage] : 0);

        if (options != null) {
            applyOptions(options);
        }
        Nevtimasion.LOGGER.info("Nevtimasion stage {} (fps {})", newStage, Math.round(FrameMonitor.averageFps()));
    }

    /** Gabungan saklar tetap dan tingkat lag; opsi yang tidak diminta dikembalikan ke nilai pemain. */
    private static void applyOptions(Options options) {
        Config cfg = Config.get();
        boolean on = cfg.enabled;
        boolean lagOptions = on && cfg.lowerOptions && stage >= 3;

        if (on && (cfg.shortEntity || lagOptions)) {
            double base = valueOr(options.entityDistanceScaling().get(), ENTITY_DISTANCE, 1.0);
            double scale = lagOptions ? (stage >= 5 ? 0.5 : 0.65) : 1.0;
            double target = Math.max(0.5, base * scale);
            ENTITY_DISTANCE.apply(options, cfg.shortEntity ? 0.5 : target);
        } else {
            ENTITY_DISTANCE.restore(options);
        }
        if (on && (cfg.noClouds || lagOptions)) {
            CLOUDS.apply(options, CloudStatus.OFF);
        } else {
            CLOUDS.restore(options);
        }
        if (on && (cfg.noShadows || lagOptions)) {
            SHADOWS.apply(options, Boolean.FALSE);
        } else {
            SHADOWS.restore(options);
        }
        if (on && (cfg.noBiomeBlend || lagOptions)) {
            int base = valueOr(options.biomeBlendRadius().get(), BIOME_BLEND, 1);
            BIOME_BLEND.apply(options, cfg.noBiomeBlend ? 0 : Math.min(1, base));
        } else {
            BIOME_BLEND.restore(options);
        }

        int base = valueOr(options.renderDistance().get(), RENDER_DISTANCE, 12);
        int target = base;
        if (on && cfg.shortRender) {
            target = Math.min(target, 6);
        }
        if (on && cfg.lowerRenderDistance && stage >= 4) {
            target = Math.max(Math.min(cfg.minRenderDistance, target), target - (stage >= 5 ? 4 : 2));
        }
        if (target < base) {
            RENDER_DISTANCE.apply(options, target);
        } else {
            RENDER_DISTANCE.restore(options);
        }
        persistState();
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
            Nevtimasion.LOGGER.info("Nevtimasion restored video options from the previous session");
        } catch (RuntimeException e) {
            Nevtimasion.LOGGER.warn("Could not restore saved options", e);
        } finally {
            StateFile.delete();
        }
    }
}
