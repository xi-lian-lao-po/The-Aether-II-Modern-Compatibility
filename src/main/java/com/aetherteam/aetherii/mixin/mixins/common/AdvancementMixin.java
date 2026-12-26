package com.aetherteam.aetherii.mixin.mixins.common;

import net.minecraft.ChatFormatting;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.FrameType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Advancement.class)
public class AdvancementMixin {
    @Redirect(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/advancements/FrameType;getChatColor()Lnet/minecraft/ChatFormatting;"))
    private ChatFormatting aetherII$color(FrameType instance) {
        Component name = ((Advancement) (Object) this).getDisplay().getTitle();
        if (name.getContents() instanceof TranslatableContents translatableContents) {
            if (translatableContents.getKey().contains("advancement.aether_ii")) {
                if (instance != FrameType.CHALLENGE) {
                    return ChatFormatting.AQUA;
                } else {
                    return ChatFormatting.GOLD;
                }
            }
        }
        return instance.getChatColor();
    }
}
