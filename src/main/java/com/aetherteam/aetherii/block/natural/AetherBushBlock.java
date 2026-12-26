package com.aetherteam.aetherii.block.natural;

import com.aetherteam.aetherii.AetherIITags;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class AetherBushBlock extends BushBlock {
    @Override
    protected com.mojang.serialization.MapCodec<? extends BushBlock> codec() {
        return simpleCodec(AetherBushBlock::new);
    }

    public AetherBushBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(AetherIITags.Blocks.SUPPORTS_AETHER_PLANT) || super.mayPlaceOn(state, level, pos);
    }
}