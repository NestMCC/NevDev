package com.nestmc.nevtimasion.mixin;

import com.nestmc.nevtimasion.Governor;
import com.nestmc.nevtimasion.StaticFilter;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ParticleEngine.class)
public abstract class ParticleEngineMixin {
    @Inject(method = "add(Lnet/minecraft/client/particle/Particle;)V", at = @At("HEAD"), cancellable = true)
    private void nevtimasion$thin(Particle particle, CallbackInfo ci) {
        if (StaticFilter.isHeavyParticle(particle) || StaticFilter.limitParticle() || Governor.shouldDropParticle()) {
            ci.cancel();
        }
    }
}
