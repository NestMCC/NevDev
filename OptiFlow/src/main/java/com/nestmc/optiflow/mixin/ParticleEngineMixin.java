package com.nestmc.optiflow.mixin;

import com.nestmc.optiflow.Governor;
import com.nestmc.optiflow.StaticFilter;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ParticleEngine.class)
public abstract class ParticleEngineMixin {
    @Inject(method = "add(Lnet/minecraft/client/particle/Particle;)V", at = @At("HEAD"), cancellable = true)
    private void optiflow$thin(Particle particle, CallbackInfo ci) {
        if (StaticFilter.isHeavyParticle(particle) || StaticFilter.limitParticle() || Governor.shouldDropParticle()) {
            ci.cancel();
        }
    }
}
