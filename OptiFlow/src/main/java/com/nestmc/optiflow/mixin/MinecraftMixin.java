package com.nestmc.optiflow.mixin;

import com.nestmc.optiflow.OptiFlow;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Inject(method = "runTick", at = @At("HEAD"))
    private void optiflow$onFrame(boolean advanceGameTime, CallbackInfo ci) {
        OptiFlow.onFrame((Minecraft) (Object) this);
    }

    @Inject(method = "stop", at = @At("HEAD"))
    private void optiflow$onStop(CallbackInfo ci) {
        OptiFlow.onStopping((Minecraft) (Object) this);
    }
}
