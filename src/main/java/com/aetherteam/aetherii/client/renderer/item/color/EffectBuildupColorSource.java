package com.aetherteam.aetherii.client.renderer.item.color;

import com.aetherteam.aetherii.client.AetherIIClientExtensions.ClientComponents;

import com.aetherteam.aetherii.item.components.BuildupContents;
import net.minecraft.client.multiplayer.ClientLevel;
import com.aetherteam.aetherii.client.AetherIIColorResolvers.ARGB;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

public record EffectBuildupColorSource(int defaultColor) {

    public EffectBuildupColorSource() {
        this(BuildupContents.DEFAULT_COLOR);
    }

    public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity livingEntity) {
        BuildupContents buildupContents = ClientComponents.get(stack, ClientComponents.BUILDUP_CONTENTS);
        return buildupContents != null ? ARGB.opaque(buildupContents.getColor()) : ARGB.opaque(this.defaultColor);
    }

}
