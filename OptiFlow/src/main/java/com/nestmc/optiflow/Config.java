package com.nestmc.optiflow;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Pengaturan OptiFlow (config/optiflow.json). */
public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Config instance = new Config();

    /** Saklar utama. */
    public boolean enabled = true;
    /** FPS yang dianggap lancar. Di bawah ini OptiFlow mulai meringankan beban. */
    public int targetFps = 50;
    /** Tingkat peringanan maksimum (1-5). */
    public int maxStage = 5;
    /** Sembunyikan kerumunan mob/item yang jauh. */
    public boolean hideCrowds = true;
    /** Kurangi partikel saat lag. */
    public boolean thinParticles = true;
    /** Turunkan jarak entity, awan, bayangan, dan biome blend saat lag. */
    public boolean lowerOptions = true;
    /** Turunkan jarak render saat lag. */
    public boolean lowerRenderDistance = true;
    /** Jarak render terendah yang boleh dipakai. */
    public int minRenderDistance = 6;
    /** Mob/item sedekat ini (blok) tidak pernah disembunyikan. */
    public int neverHideWithin = 10;

    /** Selalu sembunyikan pemain yang jauh (server). */
    public boolean hideFarPlayers = false;
    /** Jarak (blok) pemain mulai disembunyikan. */
    public int farPlayerDistance = 48;
    /** Selalu sembunyikan armor stand. */
    public boolean hideArmorStands = false;
    /** Selalu sembunyikan item frame. */
    public boolean hideItemFrames = false;
    /** Selalu sembunyikan bola XP. */
    public boolean hideXpOrbs = false;
    /** Selalu sembunyikan panah dan proyektil. */
    public boolean hideProjectiles = false;
    /** Selalu buang partikel asap dan ledakan. */
    public boolean dropHeavyParticles = false;

    /** Selalu sembunyikan mob dan item yang lebih jauh dari cullDistance. */
    public boolean entityCulling = false;
    public int cullDistance = 64;
    /** Selalu buang sebagian partikel baru. */
    public boolean particleLimit = false;
    /** Hilangkan hujan, salju, dan petir. */
    public boolean hideWeather = false;

    /** Sembunyikan nama di atas pemain dan mob. */
    public boolean hideNametags = false;
    /** Sembunyikan block entity (peti, kepala, spanduk) yang jauh. */
    public boolean hideBlockEntities = false;
    public int blockEntityDistance = 40;
    /** Sembunyikan beacon dan papan tulisan jauh. */
    public boolean hideBeaconsSigns = false;

    /** Pil status OptiFlow di kanan atas. */
    public boolean statusPill = false;
    /** Grafik riwayat FPS di kanan bawah. */
    public boolean fpsGraph = false;

    /** Mob yang jauh diperbarui setengah kali (hanya di sisi klien). */
    public boolean mobUpdates = false;
    public int mobUpdateDistance = 40;
    /** Hujan ringan: tetap ada tapi lebih sedikit. */
    public boolean weatherLight = false;
    /** Jarak culling item (mob memakai cullDistance). */
    public int itemCullDistance = 48;

    public static Config get() {
        return instance;
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("optiflow.json");
    }

    public static void load() {
        Path file = file();
        try {
            if (Files.isRegularFile(file)) {
                Config read = GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8), Config.class);
                if (read != null) {
                    instance = read;
                }
            }
            instance.sanitize();
            Files.writeString(file, GSON.toJson(instance), StandardCharsets.UTF_8);
        } catch (Exception e) {
            OptiFlow.LOGGER.warn("Could not read {}, using defaults", file, e);
            instance = new Config();
        }
    }

    /** Terapkan batas nilai lalu simpan ke berkas. */
    public static void save() {
        instance.sanitize();
        try {
            Files.writeString(file(), GSON.toJson(instance), StandardCharsets.UTF_8);
        } catch (Exception e) {
            OptiFlow.LOGGER.warn("Could not save config", e);
        }
    }

    private void sanitize() {
        targetFps = Math.max(20, Math.min(240, targetFps));
        maxStage = Math.max(1, Math.min(5, maxStage));
        minRenderDistance = Math.max(2, Math.min(32, minRenderDistance));
        neverHideWithin = Math.max(0, Math.min(64, neverHideWithin));
        farPlayerDistance = Math.max(16, Math.min(256, farPlayerDistance));
        cullDistance = Math.max(16, Math.min(256, cullDistance));
        blockEntityDistance = Math.max(8, Math.min(128, blockEntityDistance));
        mobUpdateDistance = Math.max(16, Math.min(128, mobUpdateDistance));
        itemCullDistance = Math.max(16, Math.min(256, itemCullDistance));
    }
}
