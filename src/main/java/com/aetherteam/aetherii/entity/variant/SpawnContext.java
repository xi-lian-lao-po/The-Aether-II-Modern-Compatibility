package com.aetherteam.aetherii.entity.variant;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;

public record SpawnContext(ServerLevelAccessor level, BlockPos pos, Holder<Biome> biome) {
    public static SpawnContext create(ServerLevelAccessor level, BlockPos pos) {
        return new SpawnContext(level, pos, level.getBiome(pos));
    }
}
