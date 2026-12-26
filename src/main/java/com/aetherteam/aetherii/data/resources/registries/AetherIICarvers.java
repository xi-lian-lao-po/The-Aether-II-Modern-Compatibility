package com.aetherteam.aetherii.data.resources.registries;

import com.aetherteam.aetherii.AetherII;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;

public class AetherIICarvers {
    public static final ResourceKey<ConfiguredWorldCarver<?>> HOLY_ISLES_CAVE = createKey("holy_isles_cave");
    public static final ResourceKey<ConfiguredWorldCarver<?>> HESTVEIL_CAVE = createKey("hestveil_cave");

    private static ResourceKey<ConfiguredWorldCarver<?>> createKey(String name) {
        return ResourceKey.create(Registries.CONFIGURED_CARVER, ResourceLocation.fromNamespaceAndPath(AetherII.MODID, name));
    }

}
