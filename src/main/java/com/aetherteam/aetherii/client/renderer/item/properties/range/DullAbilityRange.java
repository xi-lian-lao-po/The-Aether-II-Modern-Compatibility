package com.aetherteam.aetherii.client.renderer.item.properties.range;

import com.aetherteam.aetherii.compat.forge.AetherIIAttachments;

import com.aetherteam.aetherii.attachment.AetherIIDataAttachments;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class DullAbilityRange {

    public static float get(ItemStack itemStack, @Nullable ClientLevel clientLevel, @Nullable LivingEntity owner, int i) {
        return owner == null ? 0.0F : owner instanceof Player player && !AetherIIAttachments.get(player, AetherIIDataAttachments.ABILITY_BEHAVIOR).getCanRefuelAbilities().getOrDefault(itemStack.getItemHolder(), true) ? 1.0F : 0.0F;
    }

}
