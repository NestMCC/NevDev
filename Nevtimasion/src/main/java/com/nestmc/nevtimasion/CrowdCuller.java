package com.nestmc.nevtimasion;

import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;

/**
 * Menyembunyikan kerumunan mob dan tumpukan item yang jauh dari kamera.
 *
 * Dunia dibagi menjadi sel 4x4x4 blok. Di tiap sel, sejumlah entity pertama tetap terlihat;
 * sisanya (yang berada di luar jarak aman) tidak digambar. Analisis hanya satu kali lewat
 * dan berjalan sekitar 10x per detik, bukan per frame. Pengecekan saat menggambar hanya
 * satu pencarian int tanpa alokasi.
 */
public final class CrowdCuller {
    private static final long INTERVAL_NANOS = 100_000_000L;

    private static final IntOpenHashSet hidden = new IntOpenHashSet(256);
    private static final Long2IntOpenHashMap mobCells = new Long2IntOpenHashMap();
    private static final Long2IntOpenHashMap itemCells = new Long2IntOpenHashMap();
    private static boolean any;
    private static int mobLimit;
    private static int itemLimit;
    private static long nextRun;

    private CrowdCuller() {}

    /** Batas entity terlihat per sel; 0 = mati. */
    public static void configure(int mobs, int items) {
        mobLimit = mobs;
        itemLimit = items;
        if (mobs <= 0 && items <= 0) {
            clear();
        }
    }

    public static boolean isHidden(Entity entity) {
        return any && hidden.contains(entity.getId());
    }

    public static void clear() {
        if (any || !hidden.isEmpty()) {
            hidden.clear();
        }
        any = false;
    }

    public static void update(Minecraft mc, long now) {
        if ((mobLimit <= 0 && itemLimit <= 0) || now < nextRun) {
            return;
        }
        nextRun = now + INTERVAL_NANOS;

        ClientLevel level = mc.level;
        Entity camera = mc.getCameraEntity();
        if (level == null || camera == null) {
            clear();
            return;
        }

        double cx = camera.getX();
        double cy = camera.getY();
        double cz = camera.getZ();
        int safe = Config.get().neverHideWithin;
        double safeSq = (double) safe * safe;
        Entity vehicle = mc.player != null ? mc.player.getVehicle() : null;

        hidden.clear();
        mobCells.clear();
        itemCells.clear();

        for (Entity e : level.entitiesForRendering()) {
            boolean isItem = e instanceof ItemEntity;
            boolean isMob = !isItem && e instanceof Mob;
            if (!isItem && !isMob) {
                continue;
            }
            int limit = isItem ? itemLimit : mobLimit;
            if (limit <= 0 || e == camera || e == vehicle || e.hasCustomName()) {
                continue;
            }
            double dx = e.getX() - cx;
            double dy = e.getY() - cy;
            double dz = e.getZ() - cz;
            if (dx * dx + dy * dy + dz * dz <= safeSq) {
                continue;
            }
            long key = cellKey(e.getX(), e.getY(), e.getZ());
            Long2IntOpenHashMap cells = isItem ? itemCells : mobCells;
            int seen = cells.get(key);
            if (seen >= limit) {
                hidden.add(e.getId());
            } else {
                cells.put(key, seen + 1);
            }
        }
        any = !hidden.isEmpty();
    }

    private static long cellKey(double x, double y, double z) {
        long cx = (long) Math.floor(x) >> 2;
        long cy = (long) Math.floor(y) >> 2;
        long cz = (long) Math.floor(z) >> 2;
        return (cx & 0x1FFFFFL) << 42 | (cy & 0xFFFFFL) << 21 | (cz & 0x1FFFFFL);
    }
}
