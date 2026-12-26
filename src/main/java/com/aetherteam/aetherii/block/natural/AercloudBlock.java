package com.aetherteam.aetherii.block.natural;

import com.aetherteam.aetherii.entity.vehicle.CloudSkiff;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class AercloudBlock extends HalfTransparentBlock implements LiquidBlockContainer {
    protected static final VoxelShape COLLISION_SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 0.01, 16.0);
    protected static final VoxelShape FALLING_COLLISION_SHAPE = Shapes.box(0.0, 0.0, 0.0, 1.0, 0.9, 1.0);
    protected static final VoxelShape ITEM_COLLISION_SHAPE = Shapes.box(0.0, 0.0, 0.0, 1.0, 0.65, 1.0);

    public AercloudBlock(Properties properties) {
        super(properties);
    }

    /** 在气云内减速并重置摔落距离 */
    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        entity.resetFallDistance();
        if (!(entity instanceof ItemEntity itemEntity)) {
            if (entity.getDeltaMovement().y < -0.0784000015258789) {
                if (!(entity instanceof Projectile) && !(entity instanceof CloudSkiff)) {
                    entity.setDeltaMovement(entity.getDeltaMovement().x(), -0.08, entity.getDeltaMovement().z());
                }
                entity.setOnGround(entity instanceof LivingEntity livingEntity && (!(livingEntity instanceof Player player) || !player.getAbilities().flying));
            }
        } else {
            itemEntity.setDeltaMovement(entity.getDeltaMovement().scale(0.99F));
        }
    }

    public void runAercloudEffect(BlockState state, Level level, BlockPos pos, Entity entity) {

    }

    /** 气云免除摔落伤害 */
    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
    }

    /** 沿用玻璃的天光传播规则 */
    @Override
    public boolean propagatesSkylightDown(BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos) {
        return false;
    }

    /** 沿用玻璃的阴影亮度 */
    @Override
    public float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return 0.25F;
    }

    /** 按细雪碰撞规则选择形状 */
    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (!this.getDefaultCollisionShape(state, level, pos, context).isEmpty() && level.getBlockState(pos.above()).getBlock() instanceof AercloudBlock) { // 上方还有气云时提供实体支撑
            return Shapes.block();
        }
        if (context instanceof EntityCollisionContext entityCollisionContext) {
            Entity entity = entityCollisionContext.getEntity();
            if (entity != null) {
                if (entity instanceof CloudSkiff) {
                    if (context.isAbove(Shapes.block(), pos, true)) {
                        return Shapes.block();
                    } else {
                        return Shapes.empty();
                    }
                } else if (entity instanceof ItemEntity) {
                    return ITEM_COLLISION_SHAPE;
                } else if (entity.fallDistance > 2.5F && (!(entity instanceof LivingEntity livingEntity) || !livingEntity.isFallFlying())) {
                    return FALLING_COLLISION_SHAPE; // 快速下落时采用另一碰撞形状
                }
            }
        }
        return this.getDefaultCollisionShape(state, level, pos, context); // 默认形状
    }

    @Override
    public float getFriction(BlockState state, LevelReader level, BlockPos pos, @Nullable Entity entity) {
        if (!(entity instanceof ItemEntity)) {
            return entity instanceof CloudSkiff ? 0.92F : super.getFriction(state, level, pos, entity);
        } else {
            return 0.85F;
        }
    }

    protected VoxelShape getDefaultCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return COLLISION_SHAPE;
    }

    /** 沿用玻璃的可视形状 */
    @SuppressWarnings("deprecation")
    @Override
    public VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    public boolean canPlaceLiquid(@Nullable net.minecraft.world.entity.player.Player livingEntity, BlockGetter blockGetter, BlockPos blockPos, BlockState blockState, Fluid fluid) {
        return blockGetter.getBlockState(blockPos.above()).is(fluid.defaultFluidState().createLegacyBlock().getBlock());
    }

    @Override
    public boolean placeLiquid(LevelAccessor level, BlockPos pos, BlockState state, FluidState fluidState) {
        return false;
    }

    @Override
    public boolean isPathfindable(BlockState p_279414_, PathComputationType p_279299_) {
        return false;
    }
}