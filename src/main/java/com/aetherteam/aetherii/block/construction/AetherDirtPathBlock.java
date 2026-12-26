package com.aetherteam.aetherii.block.construction;

import com.aetherteam.aetherii.block.AetherIIBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirtPathBlock;
import net.minecraft.world.level.block.state.BlockState;

public class AetherDirtPathBlock extends DirtPathBlock {
    public AetherDirtPathBlock(Properties properties) {
        super(properties);
    }

    /** 沿用土径放置判定 */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return !this.defaultBlockState().canSurvive(context.getLevel(), context.getClickedPos()) ? Block.pushEntitiesUp(this.defaultBlockState(), AetherIIBlocks.AETHER_DIRT.get().defaultBlockState(), context.getLevel(), context.getClickedPos()) : this.defaultBlockState();
    }

    /** 沿用土径计划刻逻辑 */
    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        AetherFarmlandBlock.turnToDirt(state, level, pos);
    }
}
