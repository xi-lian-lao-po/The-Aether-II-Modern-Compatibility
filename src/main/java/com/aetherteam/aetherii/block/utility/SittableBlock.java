package com.aetherteam.aetherii.block.utility;

import com.aetherteam.aetherii.entity.block.SittableEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public abstract class SittableBlock extends Block {
    public SittableBlock(Properties properties) {
        super(properties);
    }

    private net.minecraft.world.InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!this.seatBlocked(level, pos) && !this.seatExists(state, level, pos)) {
            SittableEntity sittable = new SittableEntity(level, net.minecraft.world.phys.Vec3.atBottomCenterOf(pos).add(this.offsetSeatFromBottom(state, pos)), this.getFacing(state, pos).toYRot(), state);
            if (!level.isClientSide()) {
                level.addFreshEntity(sittable);
            }
            player.startRiding(sittable);
            return InteractionResult.SUCCESS;
        }
        return super.use(state, level, pos, player, net.minecraft.world.InteractionHand.MAIN_HAND, hitResult);
    }

    public boolean seatBlocked(Level level, BlockPos pos) {
        return !level.getBlockState(pos.above()).getCollisionShape(level, pos).isEmpty();
    }

    private boolean seatExists(BlockState state, Level level, BlockPos pos) {
        return !level.getEntitiesOfClass(SittableEntity.class, new AABB(pos)).isEmpty();
    }

    public abstract Vec3 offsetSeatFromBottom(BlockState state, BlockPos pos);

    public abstract Direction getFacing(BlockState state, BlockPos pos);

    @Override
    public boolean isPathfindable(BlockState state, net.minecraft.world.level.BlockGetter world, BlockPos pos, PathComputationType pathComputationType) {
        return false;
    }

    @Override
    public net.minecraft.world.InteractionResult use(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand, net.minecraft.world.phys.BlockHitResult hit) {
        if (hand == net.minecraft.world.InteractionHand.MAIN_HAND) return useWithoutItem(state, level, pos, player, hit);
        return super.use(state, level, pos, player, hand, hit);
    }
}
