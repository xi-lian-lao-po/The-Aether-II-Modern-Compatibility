package com.aetherteam.aetherii.block.natural;

import com.aetherteam.aetherii.client.sound.AetherIISoundEvents;
import com.aetherteam.aetherii.entity.vehicle.CloudSkiff;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BlueAercloudBlock extends AercloudBlock {
    protected static final VoxelShape COLLISION_SHAPE = Shapes.empty();

    public BlueAercloudBlock(Properties properties) {
        super(properties);
    }

    /** 向上弹射并清除摔落距离 */
    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!entity.isShiftKeyDown() && (!entity.isVehicle() || !(entity.getControllingPassenger() instanceof Player))) {
            entity.resetFallDistance();
            this.runAercloudEffect(state, level, pos, entity);
            if (!(entity instanceof Projectile)) {
                entity.setOnGround(false);
            }
        } else {
            super.entityInside(state, level, pos, entity);
        }
    }

    @Override
    public void runAercloudEffect(BlockState state, Level level, BlockPos pos, Entity entity) {
        Vec3 prevMotion = entity.getDeltaMovement();
        entity.hurtMarked = true;
        if (entity instanceof CloudSkiff) {
            entity.setDeltaMovement(entity.getDeltaMovement().x(), 1.0, entity.getDeltaMovement().z());
        } else {
            entity.setDeltaMovement(entity.getDeltaMovement().x(), 2.0, entity.getDeltaMovement().z());
        }
        int amount = 50; // 默认弹射量
        if (entity.getY() == entity.yOld) {
            amount = 10; // 纵坐标不变时的弹射量
        }
        for (int count = 0; count < amount; count++) {
            double xOffset = pos.getX() + level.getRandom().nextDouble();
            double yOffset = pos.getY() + level.getRandom().nextDouble();
            double zOffset = pos.getZ() + level.getRandom().nextDouble();
            level.addParticle(ParticleTypes.SPLASH, xOffset, yOffset, zOffset, 0.0, 0.0, 0.0);
        }
        if (entity.getDeltaMovement().y() != prevMotion.y()) {
            level.playSound((entity instanceof Player player ? player : null), pos, AetherIISoundEvents.BLOCK_BLUE_AERCLOUD_BOUNCE.get(), SoundSource.BLOCKS, 0.8F, 0.5F + (((float) (Math.pow(level.getRandom().nextDouble(), 2.5))) * 0.5F));
        }
    }

    @Override
    public VoxelShape getDefaultCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return COLLISION_SHAPE;
    }
}
