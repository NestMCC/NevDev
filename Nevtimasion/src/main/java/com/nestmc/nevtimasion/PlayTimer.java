package com.nestmc.nevtimasion;

import net.minecraft.client.Minecraft;

/** Timer waktu bermain: berjalan selama pemain berada di dunia dan game tidak dijeda; mulai dari 0 tiap masuk dunia. */
public final class PlayTimer {
    private static long totalNanos;
    private static long last;
    private static Object lastLevel;

    private PlayTimer() {}

    public static void update(Minecraft mc, long now) {
        Object level = mc.level;
        if (level != lastLevel) {
            lastLevel = level;
            totalNanos = 0;
        }
        long dt = last == 0 ? 0 : now - last;
        last = now;
        if (level != null && !mc.isPaused() && dt > 0 && dt < 1_000_000_000L) {
            totalNanos += dt;
        }
    }

    public static void reset() {
        totalNanos = 0;
    }

    public static String text() {
        long s = totalNanos / 1_000_000_000L;
        return String.format("%d:%02d:%02d", s / 3600, s / 60 % 60, s % 60);
    }
}
