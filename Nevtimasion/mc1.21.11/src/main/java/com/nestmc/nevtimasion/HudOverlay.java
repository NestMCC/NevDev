package com.nestmc.nevtimasion;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/** Status Pill (kanan atas) dan FPS Graph (kanan bawah). */
public final class HudOverlay {
    private static final int N = 60;
    private static final float[] history = new float[N];
    private static int head;
    private static long nextSample;

    private HudOverlay() {}

    public static void draw(GuiGraphics g) {
        Config c = Config.get();
        if (!c.enabled || (!c.statusPill && !c.fpsGraph && !c.fpsBadge && !c.playTimer)) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        Font font = mc.font;
        if (font == null) {
            return;
        }
        int w = mc.getWindow().getGuiScaledWidth();
        int h = mc.getWindow().getGuiScaledHeight();
        long now = System.nanoTime();

        if (now >= nextSample && FrameMonitor.hasData()) {
            nextSample = now + 500_000_000L;
            history[head] = (float) FrameMonitor.averageFps();
            head = (head + 1) % N;
        }

        if (c.statusPill) {
            int stage = Governor.stage();
            String text = stage == 0 ? "Nevtimasion: lancar" : "Nevtimasion: meringankan (tahap " + stage + ")";
            int tw = font.width(text);
            int x = w - tw - 10;
            g.fill(x - 3, 4, w - 4, 16, 0x99000000);
            g.drawString(font, text, x, 6, stage == 0 ? 0xFF7CFC9A : 0xFFFFC857);
        }

        if (c.fpsBadge && FrameMonitor.hasData()) {
            String text = Math.round(FrameMonitor.averageFps()) + " FPS";
            int x = w - font.width(text) - 10;
            int y = c.statusPill ? 20 : 6;
            g.fill(x - 3, y - 2, w - 4, y + 10, 0x99000000);
            g.drawString(font, text, x, y, 0xFFFFFFFF);
        }

        if (c.playTimer) {
            String text = "Waktu: " + PlayTimer.text();
            int x = w - font.width(text) - 10;
            int y2 = 6 + (c.statusPill ? 14 : 0) + (c.fpsBadge && FrameMonitor.hasData() ? 14 : 0);
            g.fill(x - 3, y2 - 2, w - 4, y2 + 10, 0x99000000);
            g.drawString(font, text, x, y2, 0xFFFFFFFF);
        }

        if (c.fpsGraph) {
            int gw = N * 2;
            int gh = 30;
            int x0 = w - gw - 6;
            int y0 = h - gh - 24;
            g.fill(x0 - 2, y0 - 2, x0 + gw + 2, y0 + gh + 2, 0x88000000);
            float max = 60f;
            for (float v : history) {
                max = Math.max(max, v);
            }
            for (int i = 0; i < N; i++) {
                float v = history[(head + i) % N];
                int bar = Math.max(0, Math.min(gh, Math.round(v / max * gh)));
                int color = v < 30f ? 0xFFFF5C5C : v < 50f ? 0xFFFFC857 : 0xFF7CFC9A;
                g.fill(x0 + i * 2, y0 + gh - bar, x0 + i * 2 + 2, y0 + gh, color);
            }
        }
    }
}
