package com.nestmc.nevtimasion.mixin;

import com.nestmc.nevtimasion.CrowdCuller;
import com.nestmc.nevtimasion.HiddenMobs;
import com.nestmc.nevtimasion.StaticFilter;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
    /** Jalur terpanas: satu bacaan boolean + satu pencarian int, tanpa alokasi. */
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void nevtimasion$hide(Entity entity, Frustum frustum, double x, double y, double z,
                               CallbackInfoReturnable<Boolean> cir) {
        if (CrowdCuller.isHidden(entity) || HiddenMobs.isHidden(entity) || StaticFilter.hides(entity)) {
            cir.setReturnValue(false);
        }
    }
}
