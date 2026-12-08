package com.nestmc.nevtimasion;

import java.util.Arrays;

/**
 * Mengukur waktu frame. Selain rata-rata FPS, dihitung juga "1% low"
 * (FPS dari frame terlambat) agar tersendat terlihat, bukan hanya rata-rata.
 */
public final class FrameMonitor {
    private static final int SAMPLES = 120;
    private static final long REFRESH_NANOS = 250_000_000L;

    private static final long[] frames = new long[SAMPLES];
    private static final long[] scratch = new long[SAMPLES];
    private static int index;
    private static int count;
    private static long sum;
    private static long last;
    private static long statsAt;
    private static double avgFps;
    private static double lowFps;

    private FrameMonitor() {}

    public static void record(long now) {
        if (last != 0) {
            long dt = now - last;
            // frame yang sangat panjang (loading, jeda) tidak dihitung agar tidak menipu
            if (dt > 0 && dt < 500_000_000L) {
                if (count == SAMPLES) {
                    sum -= frames[index];
                } else {
                    count++;
                }
                frames[index] = dt;
                sum += dt;
                index = (index + 1) % SAMPLES;
            }
        }
        last = now;
        if (now - statsAt >= REFRESH_NANOS && count >= 30) {
            statsAt = now;
            computeStats();
        }
    }

    private static void computeStats() {
        avgFps = 1_000_000_000.0 * count / sum;
        System.arraycopy(frames, 0, scratch, 0, count);
        Arrays.sort(scratch, 0, count);
        int p99 = Math.min(count - 1, (int) Math.ceil(count * 0.99) - 1);
        lowFps = 1_000_000_000.0 / Math.max(1L, scratch[p99]);
    }

    public static boolean hasData() {
        return count >= 60 && avgFps > 0;
    }

    public static double averageFps() {
        return avgFps;
    }

    public static double lowFps() {
        return lowFps;
    }

    public static void reset() {
        index = 0;
        count = 0;
        sum = 0;
        last = 0;
        statsAt = 0;
        avgFps = 0;
        lowFps = 0;
    }
}
