package com.aetherteam.aetherii.mixin.mixins.client.optifine;

import com.aetherteam.aetherii.client.event.hooks.RenderHooks;
import com.aetherteam.aetherii.entity.monster.dungeon.boss.AetherBossMob;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BossHealthOverlay.class)
public class BossHealthOverlayMixin {
    @Redirect(method = "render(Lnet/minecraft/client/gui/GuiGraphics;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraftforge/client/ForgeHooksClient;onCustomizeBossEventProgress(Lnet/minecraft/client/gui/GuiGraphics;Lcom/mojang/blaze3d/platform/Window;Lnet/minecraft/client/gui/components/LerpingBossEvent;III)Lnet/minecraftforge/client/event/CustomizeGuiOverlayEvent$BossEventProgress;", remap = false))
    private CustomizeGuiOverlayEvent.BossEventProgress aetherII$event(GuiGraphics graphics,
            Window window, LerpingBossEvent boss,
            int x, int y, int increment) {
        var event = ForgeHooksClient.onCustomizeBossEventProgress(graphics, window, boss, x, y, increment);
        if (Minecraft.getInstance().level != null &&
                RenderHooks.BOSS_EVENTS.containsKey(event.getBossEvent().getId()) &&
                Minecraft.getInstance().level.getEntity(RenderHooks.BOSS_EVENTS.get(event.getBossEvent().getId())) instanceof AetherBossMob<?>) {
            event.setCanceled(true);
        }
        return event;
    }
}
