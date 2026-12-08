package com.nestmc.nevtimasion.mixin;

import com.nestmc.nevtimasion.Nevtimasion;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Inject(method = "runTick", at = @At("HEAD"))
    private void nevtimasion$onFrame(boolean advanceGameTime, CallbackInfo ci) {
        Nevtimasion.onFrame((Minecraft) (Object) this);
    }

    @Inject(method = "stop", at = @At("HEAD"))
    private void nevtimasion$onStop(CallbackInfo ci) {
        Nevtimasion.onStopping((Minecraft) (Object) this);
    }
}
