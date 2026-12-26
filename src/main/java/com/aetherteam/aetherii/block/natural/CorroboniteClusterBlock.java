package com.aetherteam.aetherii.block.natural;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CorroboniteClusterBlock extends MultifaceBlock {
    private final net.minecraft.world.level.block.MultifaceSpreader spreader = new net.minecraft.world.level.block.MultifaceSpreader(this);

    @Override
    public net.minecraft.world.level.block.MultifaceSpreader getSpreader() {
        return this.spreader;
    }

    public CorroboniteClusterBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }
}
