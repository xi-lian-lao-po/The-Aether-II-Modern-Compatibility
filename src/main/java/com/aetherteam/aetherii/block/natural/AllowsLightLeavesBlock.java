package com.aetherteam.aetherii.block.natural;

import net.minecraft.core.BlockPos;

import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Supplier;

public class AllowsLightLeavesBlock extends AetherLeavesBlock{
    public AllowsLightLeavesBlock(Properties properties, Supplier<? extends ParticleOptions> leavesParticle, Holder<Block> leavesPile) {
        super(properties, leavesParticle, leavesPile);
    }

    @Override
    protected int getLightBlock(BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos) {
        return 0;
    }
}
