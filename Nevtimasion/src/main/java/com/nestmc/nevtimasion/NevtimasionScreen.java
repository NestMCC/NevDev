package com.nestmc.nevtimasion;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

/** Layar pengaturan Nevtimasion: lima halaman berisi tombol; tiap perubahan langsung disimpan. */
public class NevtimasionScreen extends Screen {
    private static final String[] PAGES = {"Otomatis", "Grafis", "Sembunyikan", "HUD", "Preset"};
    private static final int COL_W = 150;
    private static final int GAP = 6;
    private static final int ROW_H = 22;
    private static int page;

    private final Screen parent;
    private int index;
    private int top;

    public NevtimasionScreen(Screen parent) {
        super(Component.literal("Nevtimasion"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        index = 0;
        Config c = Config.get();

        int tabW = Math.min(74, (this.width - 8) / PAGES.length);
        int tabLeft = this.width / 2 - tabW * PAGES.length / 2;
        for (int i = 0; i < PAGES.length; i++) {
            int target = i;
            Button tab = Button.builder(Component.literal(PAGES[i]), b -> {
                page = target;
                this.rebuildWidgets();
            }).bounds(tabLeft + i * tabW, 6, tabW - 2, 20).build();
            tab.active = i != page;
            this.addRenderableWidget(tab);
        }
        top = 32;

        switch (page) {
            case 0 -> {
                toggle("Nevtimasion", () -> c.enabled, v -> c.enabled = v);
                toggle("Deteksi lag", () -> c.lagDetection, v -> c.lagDetection = v);
                toggle("Pulihkan otomatis", () -> c.autoRestore, v -> c.autoRestore = v);
                cycle("Target FPS", new int[]{30, 40, 50, 60, 90, 120}, () -> c.targetFps, v -> c.targetFps = v);
                toggle("Kerumunan mob", () -> c.mobCrowds, v -> c.mobCrowds = v);
                toggle("Tumpukan item", () -> c.itemPiles, v -> c.itemPiles = v);
                toggle("Kurangi partikel", () -> c.thinParticles, v -> c.thinParticles = v);
                toggle("Turunkan opsi video", () -> c.lowerOptions, v -> c.lowerOptions = v);
                toggle("Turunkan jarak render", () -> c.lowerRenderDistance, v -> c.lowerRenderDistance = v);
                cycle("Jarak render min", new int[]{2, 4, 6, 8, 10, 12}, () -> c.minRenderDistance, v -> c.minRenderDistance = v);
                toggle("Muat ulang chunk", () -> c.reloadChunks, v -> c.reloadChunks = v);
                place(Button.builder(Component.literal("Muat chunk sekarang"), b -> {
                    if (this.minecraft != null) {
                        Governor.reloadChunks(this.minecraft, System.nanoTime());
                    }
                }).bounds(0, 0, COL_W, 20).build());
            }
            case 1 -> {
                toggle("Jarak render pendek", () -> c.shortRender, v -> c.shortRender = v);
                toggle("Jarak entity pendek", () -> c.shortEntity, v -> c.shortEntity = v);
                toggle("Tanpa awan", () -> c.noClouds, v -> c.noClouds = v);
                toggle("Tanpa bayangan", () -> c.noShadows, v -> c.noShadows = v);
                toggle("Tanpa biome blend", () -> c.noBiomeBlend, v -> c.noBiomeBlend = v);
                toggle("Batasi partikel", () -> c.particleLimit, v -> c.particleLimit = v);
                toggle("Partikel minimal", () -> c.minimalParticles, v -> c.minimalParticles = v);
                toggle("Buang asap/ledakan", () -> c.dropHeavyParticles, v -> c.dropHeavyParticles = v);
                toggle("Hujan ringan", () -> c.weatherLight, v -> c.weatherLight = v);
                toggle("Tanpa cuaca", () -> c.hideWeather, v -> c.hideWeather = v);
                cycle("Skala render %", new int[]{50, 60, 75, 90, 100}, () -> c.renderScale, v -> c.renderScale = v);
            }
            case 2 -> {
                toggle("Mob/item jauh", () -> c.entityCulling, v -> c.entityCulling = v);
                toggle("Update mob jauh 1/2", () -> c.mobUpdates, v -> c.mobUpdates = v);
                toggle("Pemain jauh", () -> c.hideFarPlayers, v -> c.hideFarPlayers = v);
                toggle("Nama di atas kepala", () -> c.hideNametags, v -> c.hideNametags = v);
                toggle("Armor stand", () -> c.hideArmorStands, v -> c.hideArmorStands = v);
                toggle("Item frame", () -> c.hideItemFrames, v -> c.hideItemFrames = v);
                toggle("Bola XP", () -> c.hideXpOrbs, v -> c.hideXpOrbs = v);
                toggle("Panah/proyektil", () -> c.hideProjectiles, v -> c.hideProjectiles = v);
                toggle("Block entity jauh", () -> c.hideBlockEntities, v -> c.hideBlockEntities = v);
                toggle("Beacon & papan", () -> c.hideBeaconsSigns, v -> c.hideBeaconsSigns = v);
                toggle("Mob tersembunyi", () -> c.hiddenMobs, v -> c.hiddenMobs = v);
            }
            case 3 -> {
                toggle("Angka FPS", () -> c.fpsBadge, v -> c.fpsBadge = v);
                toggle("Grafik FPS", () -> c.fpsGraph, v -> c.fpsGraph = v);
                toggle("Waktu bermain", () -> c.playTimer, v -> c.playTimer = v);
                place(Button.builder(Component.literal("Reset timer dunia"), b -> PlayTimer.reset()).bounds(0, 0, COL_W, 20).build());
                toggle("Pil status", () -> c.statusPill, v -> c.statusPill = v);
            }
            default -> {
                preset("Low-end", 1);
                preset("Balanced", 2);
                preset("Quality", 3);
                preset("Matikan semua", 0);
            }
        }

        int rows = (index + 1) / 2;
        this.addRenderableWidget(Button.builder(Component.literal("Selesai"), b -> this.onClose())
                .bounds(this.width / 2 - 100, top + rows * ROW_H + 6, 200, 20).build());
    }

    private void place(Button button) {
        button.setX(this.width / 2 - COL_W - GAP / 2 + (index % 2) * (COL_W + GAP));
        button.setY(top + (index / 2) * ROW_H);
        index++;
        this.addRenderableWidget(button);
    }

    /** Simpan lalu terapkan langsung ke game. */
    private void changed() {
        Config.save();
        if (this.minecraft != null) {
            Governor.refresh(this.minecraft);
        }
    }

    private void toggle(String name, BooleanSupplier get, Consumer<Boolean> set) {
        place(Button.builder(label(name, get.getAsBoolean() ? "Ya" : "Tidak"), b -> {
            set.accept(!get.getAsBoolean());
            changed();
            b.setMessage(label(name, get.getAsBoolean() ? "Ya" : "Tidak"));
        }).bounds(0, 0, COL_W, 20).build());
    }

    private void cycle(String name, int[] steps, IntSupplier get, IntConsumer set) {
        place(Button.builder(label(name, String.valueOf(get.getAsInt())), b -> {
            int next = steps[0];
            for (int s : steps) {
                if (s > get.getAsInt()) {
                    next = s;
                    break;
                }
            }
            set.accept(next);
            changed();
            b.setMessage(label(name, String.valueOf(get.getAsInt())));
        }).bounds(0, 0, COL_W, 20).build());
    }

    private void preset(String name, int preset) {
        place(Button.builder(Component.literal(name), b -> {
            Config.get().applyPreset(preset);
            changed();
            b.setMessage(Component.literal(name + " (dipakai)"));
        }).bounds(0, 0, COL_W, 20).build());
    }

    private static Component label(String name, String value) {
        return Component.literal(name + ": " + value);
    }

    @Override
    public void onClose() {
        Config.save();
        if (this.minecraft != null) {
            Compat.setScreen(this.minecraft, parent);
        }
    }
}
