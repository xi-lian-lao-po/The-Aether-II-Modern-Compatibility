package com.aetherteam.aetherii.block.dungeon;

import com.aetherteam.aetherii.blockentity.TreasureDoorwayBlockEntity;
import com.aetherteam.aetherii.client.particle.AetherIIParticleTypes;
import com.mojang.serialization.MapCodec;
import com.aetherteam.aetherii.client.ClientFeedback;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

public class TreasureDoorwayBlock extends CopyBlock {
    public static final MapCodec<TreasureDoorwayBlock> CODEC = simpleCodec(TreasureDoorwayBlock::new);

    @Override
    protected MapCodec<TreasureDoorwayBlock> codec() {
        return CODEC;
    }

    public TreasureDoorwayBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(CopyBlock.WATERLOGGED, false).setValue(CopyBlock.EMPTY, true));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return new TreasureDoorwayBlockEntity(blockPos, blockState);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CopyBlock.WATERLOGGED, CopyBlock.EMPTY);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        ClientFeedback.dungeonMarker(level, pos, this, false, AetherIIParticleTypes.TREASURE_DOORWAY_BLOCK.get());
    }
}
