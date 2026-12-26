package com.aetherteam.aetherii.client.renderer.item.color;

import com.aetherteam.aetherii.client.AetherIIColorResolvers;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

public record AetherGrassColorSource(int tintIndex, int defaultColor, float darkSaturationOffset, float lightSaturationOffset) {

    public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity livingEntity) {
        return AetherIIColorResolvers.createTriTintGrassColor(this.tintIndex, this.defaultColor(), this.darkSaturationOffset(), this.lightSaturationOffset());
    }

}
