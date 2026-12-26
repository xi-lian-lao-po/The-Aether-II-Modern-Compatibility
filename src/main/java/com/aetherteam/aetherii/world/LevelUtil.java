package com.aetherteam.aetherii.world;

import com.aetherteam.aetherii.AetherIIConfig;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

public final class LevelUtil {
    /** 确定天境传送目标维度 */
    public static ResourceKey<Level> destinationDimension() {
        return ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(AetherIIConfig.SERVER.portal_destination_dimension_ID.get()));
    }

    /** 确定天境返程维度 */
    public static ResourceKey<Level> returnDimension() {
        return ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(AetherIIConfig.SERVER.portal_return_dimension_ID.get()));
    }
}
