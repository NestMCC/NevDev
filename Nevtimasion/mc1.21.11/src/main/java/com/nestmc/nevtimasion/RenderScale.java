package com.nestmc.nevtimasion;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import net.minecraft.client.renderer.RenderPipelines;

import java.util.OptionalInt;

/**
 * Render Scale: dunia digambar ke target yang lebih kecil lalu diperbesar ke layar.
 * Tangan, HUD, dan menu tetap pada resolusi penuh.
 */
public final class RenderScale {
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
        if (failed || !c.enabled || c.renderScale >= 100 || main == null) {
            release();
            return;
        }
        try {
            int w = Math.max(1, main.width * c.renderScale / 100);
            int h = Math.max(1, main.height * c.renderScale / 100);
            if (low == null) {
                low = new TextureTarget("nevtimasion_world", w, h, true);
            } else if (low.width != w || low.height != h) {
                low.resize(w, h);
            }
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
        if (!used) {
            return;
        }
        try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                () -> "Nevtimasion upscale", full.getColorTextureView(), OptionalInt.empty())) {
            RenderSystem.bindDefaultUniforms(pass);
            pass.setPipeline(RenderPipelines.TRACY_BLIT);
            pass.bindTexture("InSampler", low.getColorTextureView(),
                    RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
            pass.draw(0, 3);
        } catch (RuntimeException e) {
            fail(e);
        }
    }

    private static void release() {
        if (low != null) {
            low.destroyBuffers();
            low = null;
        }
    }

    /** Renderer tidak mendukung: matikan untuk sesi ini agar game tetap jalan. */
    private static void fail(RuntimeException e) {
        Nevtimasion.LOGGER.error("Render Scale failed, disabled for this session", e);
        failed = true;
        active = false;
    }
}
