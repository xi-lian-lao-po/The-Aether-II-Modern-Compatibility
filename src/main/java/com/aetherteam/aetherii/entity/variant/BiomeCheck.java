package com.aetherteam.aetherii.entity.variant;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.biome.Biome;

public record BiomeCheck(HolderSet<Biome> biomes) implements SpawnCondition {
    public static final MapCodec<BiomeCheck> MAP_CODEC = Biome.LIST_CODEC.fieldOf("biomes").xmap(BiomeCheck::new, BiomeCheck::biomes);

    @Override
    public boolean test(SpawnContext context) {
        return biomes.contains(context.biome());
    }

    @Override
    public MapCodec<BiomeCheck> codec() {
        return MAP_CODEC;
    }
}
