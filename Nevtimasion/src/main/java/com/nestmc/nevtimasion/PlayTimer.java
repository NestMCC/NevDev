package com.nestmc.nevtimasion;

import net.minecraft.client.Minecraft;

/** Timer waktu bermain: berjalan selama pemain berada di dunia dan game tidak dijeda; mulai dari 0 tiap masuk dunia; "Sesi" menjumlahkan semua dunia sejak game dibuka. */
public final class PlayTimer {
    private static long totalNanos;
    private static long sessionNanos;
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
            sessionNanos += dt;
        }
    }

    public static void reset() {
        totalNanos = 0;
    }

    /** Contoh: "Dunia 0:12:34 | Sesi 1:02:03". */
    public static String text() {
        return "Dunia " + format(totalNanos) + " | Sesi " + format(sessionNanos);
    }

    private static String format(long nanos) {
        long s = nanos / 1_000_000_000L;
        return String.format("%d:%02d:%02d", s / 3600, s / 60 % 60, s % 60);
    }
}
