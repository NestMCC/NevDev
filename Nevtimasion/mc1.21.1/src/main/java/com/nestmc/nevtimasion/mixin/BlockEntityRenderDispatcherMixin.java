package com.nestmc.nevtimasion.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nestmc.nevtimasion.StaticFilter;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntityRenderDispatcher.class)
public abstract class BlockEntityRenderDispatcherMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void nevtimasion$hideBlockEntity(BlockEntity entity, float partialTick, PoseStack poseStack,
                                          MultiBufferSource buffers, CallbackInfo ci) {
        if (StaticFilter.hidesBlockEntity(entity.getBlockPos(), entity.getType())) {
            ci.cancel();
        }
    }
}
