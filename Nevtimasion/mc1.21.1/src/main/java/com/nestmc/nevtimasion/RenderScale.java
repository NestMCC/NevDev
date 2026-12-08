package com.nestmc.nevtimasion;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import net.minecraft.client.Minecraft;

/**
 * Render Scale untuk 1.21.1 dan 1.20.1 (OpenGL langsung): dunia digambar ke framebuffer kecil lalu disalin
 * membesar ke layar. Dimatikan pada grafik "Fabulous" karena target tembus pandangnya seukuran layar.
 */
public final class RenderScale {
    private static final int GL_READ_FRAMEBUFFER = 0x8CA8;
    private static final int GL_DRAW_FRAMEBUFFER = 0x8CA9;
    private static final int GL_COLOR_BUFFER_BIT = 0x4000;
    private static final int GL_LINEAR = 0x2601;

    private static TextureTarget low;
    private static RenderTarget full;
    private static boolean active;
    private static boolean failed;
    private static boolean used;

    private RenderScale() {}

    /** Target pengganti selama dunia digambar; null di luar itu. */
    public static RenderTarget active() {
        if (!active) {
            return null;
        }
        used = true;
        return low;
    }

    public static void begin(RenderTarget main) {
        Config c = Config.get();
        if (failed || !c.enabled || c.renderScale >= 100 || main == null || Minecraft.useShaderTransparency()) {
            release();
            return;
        }
        try {
            int w = Math.max(1, main.width * c.renderScale / 100);
            int h = Math.max(1, main.height * c.renderScale / 100);
            if (low == null) {
                low = new TextureTarget(w, h, true, Minecraft.ON_OSX);
            } else if (low.width != w || low.height != h) {
                low.resize(w, h, Minecraft.ON_OSX);
            }
            low.clear(Minecraft.ON_OSX);
            low.bindWrite(true);
            full = main;
            used = false;
            active = true;
        } catch (RuntimeException e) {
            fail(e);
        }
    }

    public static void end() {
        if (!active) {
            return;
        }
        active = false;
        try {
            if (used) {
                GlStateManager._glBindFramebuffer(GL_READ_FRAMEBUFFER, low.frameBufferId);
                GlStateManager._glBindFramebuffer(GL_DRAW_FRAMEBUFFER, full.frameBufferId);
                GlStateManager._glBlitFrameBuffer(0, 0, low.width, low.height, 0, 0, full.width, full.height,
                        GL_COLOR_BUFFER_BIT, GL_LINEAR);
            }
            full.bindWrite(true);
        } catch (RuntimeException e) {
            fail(e);
        }
    }

    private static void release() {
        if (low != null) {
            low.destroyBuffers();
            low = null;
            // destroyBuffers melepas ikatan framebuffer: ikat kembali layar utama
            Minecraft.getInstance().getMainRenderTarget().bindWrite(true);
        }
    }

    private static void fail(RuntimeException e) {
        Nevtimasion.LOGGER.error("Render Scale failed, disabled for this session", e);
        failed = true;
        active = false;
        if (full != null) {
            full.bindWrite(true);
        }
    }
}
