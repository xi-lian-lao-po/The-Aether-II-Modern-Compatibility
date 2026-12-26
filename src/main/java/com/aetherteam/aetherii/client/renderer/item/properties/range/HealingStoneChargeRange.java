package com.aetherteam.aetherii.client.renderer.item.properties.range;

import com.aetherteam.aetherii.client.AetherIIClientExtensions.ClientComponents;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class HealingStoneChargeRange {

    public static float get(ItemStack itemStack, @Nullable ClientLevel clientLevel, @Nullable LivingEntity owner, int i) {
        Integer charge = ClientComponents.get(itemStack, ClientComponents.HEALING_STONE_CHARGES);
        return charge != null ? charge / 10.0F : 0.0F;
    }

}
