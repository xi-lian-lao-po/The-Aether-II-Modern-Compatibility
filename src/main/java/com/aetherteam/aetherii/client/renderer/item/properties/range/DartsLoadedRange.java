package com.aetherteam.aetherii.client.renderer.item.properties.range;

import com.aetherteam.aetherii.client.AetherIIClientExtensions.ClientComponents;

import com.aetherteam.aetherii.item.equipment.weapons.AmberDartsItem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class DartsLoadedRange {

    public static float get(ItemStack itemStack, @Nullable ClientLevel clientLevel, @Nullable LivingEntity owner, int i) {
        Integer amount = ClientComponents.get(itemStack, ClientComponents.DARTS_LOADED);
        return amount != null ? ((float) (AmberDartsItem.FULL_AMOUNT - amount) / AmberDartsItem.FULL_AMOUNT) : 0.0F;
    }

}
