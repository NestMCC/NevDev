package com.nestmc.nevtimasion.mixin;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.nestmc.nevtimasion.RenderScale;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** require = 1: bila satu titik pasang gagal, seluruh mixin ini tidak dipakai (tidak setengah jalan). */
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Shadow @Final private RenderTarget mainRenderTarget;

    private static final String LEVEL_RENDER =
            "Lnet/minecraft/client/renderer/LevelRenderer;render(Lcom/mojang/blaze3d/resource/GraphicsResourceAllocator;"
            + "Lnet/minecraft/client/DeltaTracker;ZLnet/minecraft/client/renderer/state/level/CameraRenderState;"
            + "Lorg/joml/Matrix4fc;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lorg/joml/Vector4f;Z)V";

    @Inject(method = "renderLevel", at = @At(value = "INVOKE", target = LEVEL_RENDER), require = 1)
    private void nevtimasion$beginScale(CallbackInfo ci) {
        RenderScale.begin(this.mainRenderTarget);
    }

    @Inject(method = "renderLevel", at = @At(value = "INVOKE", target = LEVEL_RENDER, shift = At.Shift.AFTER), require = 1)
    private void nevtimasion$endScale(CallbackInfo ci) {
        RenderScale.end();
    }

    @Inject(method = "mainRenderTarget", at = @At("HEAD"), cancellable = true, require = 1)
    private void nevtimasion$target(CallbackInfoReturnable<RenderTarget> cir) {
        RenderTarget scaled = RenderScale.active();
        if (scaled != null) {
            cir.setReturnValue(scaled);
        }
    }
}
