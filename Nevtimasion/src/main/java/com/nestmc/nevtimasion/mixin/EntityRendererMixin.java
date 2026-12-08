package com.nestmc.nevtimasion.mixin;

import com.nestmc.nevtimasion.Config;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {
    @Inject(method = "shouldShowName", at = @At("HEAD"), cancellable = true)
    private void nevtimasion$noNametags(Entity entity, double distanceSq, CallbackInfoReturnable<Boolean> cir) {
        Config c = Config.get();
        if (c.enabled && c.hideNametags) {
            cir.setReturnValue(false);
        }
    }
}
