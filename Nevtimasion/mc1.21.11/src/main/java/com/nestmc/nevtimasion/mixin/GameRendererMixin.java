package com.nestmc.nevtimasion.mixin;

import com.nestmc.nevtimasion.RenderScale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** require = 1: bila satu titik pasang gagal, seluruh mixin ini tidak dipakai (tidak setengah jalan). */
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    private static final String LEVEL_RENDER =
            "Lnet/minecraft/client/renderer/LevelRenderer;renderLevel(Lcom/mojang/blaze3d/resource/GraphicsResourceAllocator;"
            + "Lnet/minecraft/client/DeltaTracker;ZLnet/minecraft/client/Camera;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;"
            + "Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lorg/joml/Vector4f;Z)V";

    @Inject(method = "renderLevel", at = @At(value = "INVOKE", target = LEVEL_RENDER), require = 1)
    private void nevtimasion$beginScale(CallbackInfo ci) {
        RenderScale.begin(Minecraft.getInstance().getMainRenderTarget());
    }

    @Inject(method = "renderLevel", at = @At(value = "INVOKE", target = LEVEL_RENDER, shift = At.Shift.AFTER), require = 1)
    private void nevtimasion$endScale(CallbackInfo ci) {
        RenderScale.end();
    }
}
