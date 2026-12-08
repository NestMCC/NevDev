package com.nestmc.nevtimasion.mixin;

import com.nestmc.nevtimasion.Compat;
import com.nestmc.nevtimasion.NevtimasionScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tombol "Nevtimasion" di pojok kiri atas menu jeda (bisa disentuh di HP, tanpa Mod Menu). */
@Mixin(PauseScreen.class)
public abstract class PauseScreenMixin extends Screen {
    protected PauseScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void nevtimasion$button(CallbackInfo ci) {
        this.addRenderableWidget(Button.builder(Component.literal("Nevtimasion"),
                        b -> Compat.setScreen(this.minecraft, new NevtimasionScreen((Screen) (Object) this)))
                .bounds(4, 4, 80, 20).build());
    }
}
