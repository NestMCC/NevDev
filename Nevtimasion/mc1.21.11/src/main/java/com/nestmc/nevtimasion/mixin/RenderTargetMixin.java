package com.nestmc.nevtimasion.mixin;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.nestmc.nevtimasion.RenderScale;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Selama dunia digambar, semua yang meminta target utama mendapat target Render Scale. */
@Mixin(Minecraft.class)
public abstract class RenderTargetMixin {
    @Inject(method = "getMainRenderTarget", at = @At("HEAD"), cancellable = true, require = 1)
    private void nevtimasion$target(CallbackInfoReturnable<RenderTarget> cir) {
        RenderTarget scaled = RenderScale.active();
        if (scaled != null) {
            cir.setReturnValue(scaled);
        }
    }
}
