package com.aetherteam.aetherii.mixin.mixins.client.optifine;

import com.aetherteam.aetherii.client.event.hooks.RenderHooks;
import com.aetherteam.aetherii.entity.monster.dungeon.boss.AetherBossMob;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BossHealthOverlay.class)
public class BossHealthOverlayMixin {
    @com.llamalad7.mixinextras.injector.ModifyExpressionValue(method = "render(Lnet/minecraft/client/gui/GuiGraphics;)V",
            at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/client/ClientHooks;onCustomizeBossEventProgress(Lnet/minecraft/client/gui/GuiGraphics;Lcom/mojang/blaze3d/platform/Window;Lnet/minecraft/client/gui/components/LerpingBossEvent;III)Lnet/neoforged/neoforge/client/event/CustomizeGuiOverlayEvent$BossEventProgress;"))
    private CustomizeGuiOverlayEvent.BossEventProgress event(CustomizeGuiOverlayEvent.BossEventProgress event) {
        if (Minecraft.getInstance().level != null &&
                RenderHooks.BOSS_EVENTS.containsKey(event.getBossEvent().getId()) &&
                Minecraft.getInstance().level.getEntity(RenderHooks.BOSS_EVENTS.get(event.getBossEvent().getId())) instanceof AetherBossMob<?>) {
            event.setCanceled(true);
        }
        return event;
    }
}
