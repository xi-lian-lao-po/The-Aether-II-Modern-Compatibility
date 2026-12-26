package com.aetherteam.aetherii.client.renderer.item.properties.range;

import com.aetherteam.aetherii.entity.CooldownEntity;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public record BetterCooldown() {

    public static float get(ItemStack itemStack, @Nullable ClientLevel clientLevel, @Nullable LivingEntity owner, int i) {
        if (owner instanceof Player player) {
            return player.getCooldowns().getCooldownPercent(itemStack.getItem(), net.minecraft.client.Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));
        } else if (owner instanceof CooldownEntity entity) {
            return entity.getCooldowns().getCooldownPercent(itemStack.getItem(), net.minecraft.client.Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));
        }
        return 0.0F;
    }

}
