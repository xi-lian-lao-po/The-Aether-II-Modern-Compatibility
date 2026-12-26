package com.aetherteam.aetherii.mixin.mixins.client;

import com.aetherteam.aetherii.advancement.AetherIIAdvancementSoundOverrides;
import net.minecraft.advancements.Advancement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.AdvancementToast;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AdvancementToast.class)
public class ToastManagerMixin {
    @Shadow private boolean playedSound;
    @Shadow @Final private Advancement advancement;

    @Inject(method = "render", at = @At("HEAD"))
    private void playOverride(GuiGraphics graphics,
                              ToastComponent component, long elapsed,
                              CallbackInfoReturnable<Toast.Visibility> cir) {
        if (!playedSound && elapsed > 0 && Minecraft.getInstance().player != null) {
            SoundEvent override = AetherIIAdvancementSoundOverrides.retrieveOverride(advancement);
            if (override != null && override != SoundEvents.EMPTY) {
                playedSound = true;
                Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(override, 1.0F));
            }
        }
    }
}
