package com.nestmc.nevtimasion;

import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;

/**
 * Tidak menggambar mob di bawah tanah yang terhalang blok. Diperiksa sekitar 4x per detik,
 * bukan per frame, dengan jumlah pemeriksaan garis pandang yang dibatasi.
 */
public final class HiddenMobs {
    private static final long INTERVAL_NANOS = 250_000_000L;
    private static final int MAX_RAYS = 48;
    private static final double NEAR_SQ = 16.0 * 16.0;

    private static final IntOpenHashSet hidden = new IntOpenHashSet(128);
    private static long nextRun;
    private static int cursor;

    private HiddenMobs() {}

    public static boolean isHidden(Entity entity) {
        return !hidden.isEmpty() && hidden.contains(entity.getId());
    }

    public static void update(Minecraft mc, long now) {
        Config c = Config.get();
        ClientLevel level = mc.level;
        if (!c.enabled || !c.hiddenMobs || level == null || mc.player == null) {
            hidden.clear();
            return;
        }
        if (now < nextRun) {
            return;
        }
        nextRun = now + INTERVAL_NANOS;

        int index = 0;
        int rays = 0;
        boolean more = false;
        for (Entity e : level.entitiesForRendering()) {
            if (!(e instanceof Mob)) {
                continue;
            }
            // giliran: mulai dari tempat berhenti pada putaran sebelumnya
            if (index++ < cursor) {
                continue;
            }
            if (rays >= MAX_RAYS) {
                more = true;
                break;
            }
            boolean hide = false;
            if (!e.hasCustomName() && !e.isCurrentlyGlowing() && e.distanceToSqr(mc.player) > NEAR_SQ
                    && !level.canSeeSky(e.blockPosition())) {
                rays++;
                hide = !mc.player.hasLineOfSight(e);
            }
            if (hide) {
                hidden.add(e.getId());
            } else {
                hidden.remove(e.getId());
            }
        }
        cursor = more ? index - 1 : 0;
    }
}
