package com.aetherteam.aetherii.block.natural;

import com.aetherteam.aetherii.block.FrictionCapped;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class QuicksoilBlock extends Block implements FrictionCapped {
    public QuicksoilBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    /** 参见摩擦系数上限计算 */
    @Override
    public float getFriction(BlockState state, LevelReader level, BlockPos pos, @Nullable Entity entity) {
        return this.getCappedFriction(entity, super.getFriction());
    }
}
