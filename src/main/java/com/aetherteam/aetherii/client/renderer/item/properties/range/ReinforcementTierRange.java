package com.aetherteam.aetherii.client.renderer.item.properties.range;

import com.aetherteam.aetherii.item.components.AetherIIDataComponents;
import com.aetherteam.aetherii.item.components.ReinforcementTier;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class ReinforcementTierRange {

    public static float get(ItemStack itemStack, @Nullable ClientLevel clientLevel, @Nullable LivingEntity itemOwner, int i) {
        ReinforcementTier tier = itemStack.get(AetherIIDataComponents.REINFORCEMENT_TIER);
        return tier != null ? tier.getTierNumber() * 0.1F : 0.0F;
    }

}
