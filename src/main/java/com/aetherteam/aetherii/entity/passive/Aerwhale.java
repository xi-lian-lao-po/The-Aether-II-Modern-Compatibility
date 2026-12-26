package com.aetherteam.aetherii.entity.passive;

import com.aetherteam.aetherii.client.sound.AetherIISoundEvents;
import com.aetherteam.aetherii.entity.ai.controller.FlightMovement;
import com.google.common.collect.ImmutableList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;

import java.util.EnumSet;
import java.util.List;
import javax.annotation.Nullable;

public class Aerwhale extends PathfinderMob {

    public static final List<Vec3> ENTITY_ATTACHMENT_POINT = ImmutableList.of(new Vec3(0.0, 0.5, 0.5));
    public static final List<Vec3> LEASHER_ATTACHMENT_POINT = ImmutableList.of(new Vec3(0.0, 0.5, 0.0));
    public static final List<Vec3> SHARED_QUAD_ATTACHMENT_POINTS = ImmutableList.of(
            new Vec3(-0.5, 0.5, 0.5), new Vec3(-0.5, 0.5, -0.5), new Vec3(0.5, 0.5, -0.5), new Vec3(0.5, 0.5, 0.5)
    );

    public Aerwhale(EntityType<? extends Aerwhale> type, Level level) {
        super(type, level);
        this.moveControl = new AerwhaleMoveControl(this, true);
        this.lookControl = new AerwhaleLookControl(this);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        var navigation = new FlyingPathNavigation(this, level);
        navigation.setCanOpenDoors(false);
        navigation.setCanFloat(false);
        return navigation;
    }

    @Override
    public void registerGoals() {
        this.goalSelector.addGoal(5, new Aerwhale.RandomFloatAroundGoal(this));
    }

    public static AttributeSupplier.Builder createMobAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.FLYING_SPEED, 0.2)
                .add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(ForgeMod.STEP_HEIGHT_ADDITION.get(), 0.4D - 0.6F);
    }

    /** 巨鲸生成需满足通用条件、无流体、可见天空且亮度大于八，概率四十分之一。 */
    public static boolean checkAerwhaleSpawnRules(EntityType<? extends Aerwhale> aerwhale, LevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) {
        return level.getFluidState(pos).is(Fluids.EMPTY)
                && level.getRawBrightness(pos, 0) > 8
                && level.canSeeSky(pos)
                && (reason != MobSpawnType.NATURAL || random.nextInt(40) == 0);
    }

    @Override
    public boolean onClimbable() {
        return false;
    }

    /** 修正飞行生物的移动异常 */
    @Override
    public void travel(Vec3 vector) {
        float speed = (float)this.getAttributeValue(Attributes.FLYING_SPEED) * 5.0f / 3.0f;
        FlightMovement.travel(this, vector, speed);
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        if (!level.isEmptyBlock(pos)) {
            return 0.0f;
        } else {
            var mutablepos = pos.mutable();
            for (int i = 0; i < 10; i++) {
                if (!level.isEmptyBlock(mutablepos.move(Direction.DOWN))) {
                    return 5.0f;
                }
            }
            return !level.isEmptyBlock(mutablepos.move(Direction.DOWN)) ? 10.0f : 5.0f;
        }
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {}

    @Override
    public float getVoicePitch() {
        return 1.0f;
    }

    @Override
    public SoundSource getSoundSource() {
        return SoundSource.NEUTRAL;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 1200;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return AetherIISoundEvents.ENTITY_AERWHALE_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
        return AetherIISoundEvents.ENTITY_AERWHALE_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return AetherIISoundEvents.ENTITY_AERWHALE_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return 2.0F;
    }

    /** 沿用动物基础经验奖励 */
    @Override
    public int getExperienceReward() {
        return 1 + this.random.nextInt(3);
    }

    /** 沿用寻路生物的跟随判定 */
    protected boolean shouldStayCloseToLeashHolder() {
        return false;
    }

    /** 沿用寻路生物的牵引速度 */
    protected double followLeashSpeed() {
        return 1.0;
    }

    public double getCameraDistance() {
        return 8.0;
    }

    public double leashElasticDistance() {
        return 10.0;
    }

    public double leashSnapDistance() {
        return 16.0;
    }

    public boolean supportQuadLeashAsHolder() {
        return true;
    }

    public boolean supportQuadLeash() {
        return true;
    }

    @Override
    public Vec3 getLeashOffset() {
        Entity entity = (Entity) this;
        return new Vec3(0.0, entity.getEyeHeight(), 0);
    }

    public Vec3[] getQuadLeashHolderOffsets() {
        return createQuadLeashOffsetsWithRotate(this, 0.0F, 0.35F, 0.35F, 0.5F);
    }

    public Vec3[] getQuadLeashOffsets() {
        return createQuadLeashOffsetsWithRotate(this, 0.0F, 0.35F, 0.35F, 0.7F);
    }

    private Vec3[] createQuadLeashOffsetsWithRotate(Entity entity, double zOffset, double z, double x, double y) {
        float f = entity.getBbWidth();
        double d0 = zOffset * (double) f;
        double d1 = z * (double) f;
        double d2 = x * (double) f;
        double d3 = y * (double) entity.getBbHeight();
        double lookAngleY = entity.getViewVector(1.0F).y;

        return new Vec3[]{new Vec3(-d2, d3 + lookAngleY, d1 + d0), new Vec3(-d2, d3 - lookAngleY, -d1 + d0), new Vec3(d2, d3 + lookAngleY, -d1 + d0), new Vec3(d2, d3 - lookAngleY, d1 + d0)};
    }

    @Override
    protected void tickLeash() {
        // 由原版恢复存档并处理死亡，避免寻路生物在十格处先行断绳。
        this.restoringLeash = true;
        try {
            super.tickLeash();
        } finally {
            this.restoringLeash = false;
        }
        Entity holder = this.getLeashHolder();
        if (holder != null && holder.level() == this.level()) {
            this.restrictTo(holder.blockPosition(), 5);
            this.handleLeashAtDistance(holder, this.distanceTo(holder));
        }
    }

    private boolean restoringLeash;

    @Override
    public Entity getLeashHolder() {
        return this.restoringLeash ? null : super.getLeashHolder();
    }

    private void elasticRangeLeashBehaviour(Entity holder, float distance) {
        Vec3 unit = holder.position().subtract(this.position()).scale(1.0D / distance);
        this.setDeltaMovement(this.getDeltaMovement().add(
                unit.x * Math.abs(unit.x) * 0.4D, unit.y * Math.abs(unit.y) * 0.4D, unit.z * Math.abs(unit.z) * 0.4D));
    }

    public boolean handleLeashAtDistance(Entity holder, float distance) {
        if (distance > this.leashSnapDistance()) {
            this.dropLeash(true, true);
        } else if (distance > this.leashElasticDistance()) {
            this.elasticRangeLeashBehaviour(holder, distance);
            this.checkSlowFallDistance();
            if (this.getMoveControl() instanceof AerwhaleMoveControl control) control.setWait();
        } else {
            this.onLeashDistance(distance);
        }
        return false;
    }

    public boolean isFlyingVehicle() {
        return true;
    }

    @Override
    public int getMaxSpawnClusterSize() {
        return 1;
    }

    @Override
    public boolean isOnFire() {
        return false;
    }

    public static void faceMovementDirection(Mob mob) {
        faceMovementDirection(mob, mob.getDeltaMovement());
    }

    public static void faceMovementDirection(Mob mob, Vec3 motion) {
        float xRotTarget = Mth.clamp(Mth.wrapDegrees(-((float)Mth.atan2(motion.y, Math.hypot(motion.x, motion.z))) * Mth.RAD_TO_DEG), -90.0F, 90.0F);
        float xRot = mob.getXRot();
        mob.setXRot(Mth.approachDegrees(xRot, xRotTarget, 2F));

        float yRotTarget = Mth.wrapDegrees(-((float)Mth.atan2(motion.x, motion.z)) * Mth.RAD_TO_DEG - 90.0F);
        float yRot = mob.getYRot();
        mob.setYRot(Mth.approachDegrees(yRot, yRotTarget, 5F));
        mob.yHeadRot = mob.yBodyRot = mob.getYRot();
    }

    @Override
    protected BodyRotationControl createBodyControl() {
        return new AerwhaleBodyRotationControl(this);
    }

    public static class AerwhaleBodyRotationControl extends BodyRotationControl {
        private final Mob whale;

        public AerwhaleBodyRotationControl(Mob whale) {
            super(whale);
            this.whale = whale;
        }

        @Override
        public void clientTick() {
            this.whale.yHeadRot = this.whale.yBodyRot = this.whale.getYRot() + 90.0f;
            super.clientTick();
        }
    }

    /** 选择巨鲸下一处飞行目标 */
    public static class RandomFloatAroundGoal extends Goal {
        private static final int MAX_ATTEMPTS = 64;
        private final Mob whale;
        private final int distanceToBlocks;

        public RandomFloatAroundGoal(Mob whale) {
            this(whale, 0);
        }

        public RandomFloatAroundGoal(Mob whale, int distanceToBlocks) {
            this.whale = whale;
            this.distanceToBlocks = distanceToBlocks;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            MoveControl movecontrol = this.whale.getMoveControl();
            if (!movecontrol.hasWanted()) {
                return true;
            } else {
                double d0 = movecontrol.getWantedX() - this.whale.getX();
                double d1 = movecontrol.getWantedY() - this.whale.getY();
                double d2 = movecontrol.getWantedZ() - this.whale.getZ();
                double d3 = d0 * d0 + d1 * d1 + d2 * d2;
                return d3 < 1.0 || d3 > 3600.0;
            }
        }

        @Override
        public boolean canContinueToUse() {
            return false;
        }

        @Override
        public void start() {
            Vec3 vec3 = getSuitableFlyToPosition(this.whale, this.distanceToBlocks);
            if (vec3 != null) {
                this.whale.getMoveControl().setWantedPosition(vec3.x, vec3.y, vec3.z, 1.0);
            }
        }

        /** 寻找合适的飞行位置 */
        @Nullable
        public static Vec3 getSuitableFlyToPosition(Mob mob, int distanceToBlocks) {
            var level = mob.level();
            var random = mob.getRandom();
            Vec3 pos = mob.position();
            Vec3 newPos;

            int i = 0;
            do {
                newPos = chooseRandomPositionWithRestriction(mob, pos, random);
                if (newPos != null && isGoodTarget(level, newPos, distanceToBlocks)) {
                    return newPos;
                }
            } while (++i < MAX_ATTEMPTS);

            if (newPos != null) {
                newPos = chooseRandomPosition(level, pos, random);
            }

            return newPos;
        }

        /** 验证飞行目标 */
        private static boolean isGoodTarget(Level level, Vec3 pos, int distanceToBlocks) {
            if (distanceToBlocks <= 0) {
                return true;
            } else {
                BlockPos blockpos = BlockPos.containing(pos);
                if (!level.getBlockState(blockpos).isAir()) {
                    return false;
                } else {
                    for (Direction direction : Direction.values()) {
                        for (int i = 1; i < distanceToBlocks; i++) {
                            BlockPos blockpos1 = blockpos.relative(direction, i);
                            if (!level.getBlockState(blockpos1).isAir()) {
                                return true;
                            }
                        }
                    }

                    return false;
                }
            }
        }

        private static Vec3 chooseRandomPosition(Level level, Vec3 pos, RandomSource random) {
            double d0 = pos.x + increaseBy32((random.nextFloat() * 2.0F - 1.0F) * 16.0F);
            double d1 = Mth.clamp(pos.y + (random.nextFloat() * 2.0F - 1.0F) * 16.0F, level.getMinBuildHeight(), level.getMaxBuildHeight() - 1);
            double d2 = pos.z + increaseBy32((random.nextFloat() * 2.0F - 1.0F) * 16.0F);
            return new Vec3(d0, d1, d2);
        }

        private static float increaseBy32(float f) {
            return f + (f >= 0.0f ? 32.0f : -32.0f);
        }

        /** 在限制区域内随机选点 */
        @Nullable
        private static Vec3 chooseRandomPositionWithRestriction(Mob mob, Vec3 pos, RandomSource random) {
            Vec3 vec3 = chooseRandomPosition(mob.level(), pos, random);
            return mob.hasRestriction() && !mob.isWithinRestriction(BlockPos.containing(vec3)) ? null : vec3;
        }
    }

    /** 平滑调整巨鲸航向 */
    public static class AerwhaleMoveControl extends MoveControl {
        private final Mob whale;
        private final boolean careful;

        public AerwhaleMoveControl(Mob whale, boolean careful) {
            super(whale);
            this.whale = whale;
            this.careful = careful;
        }

        @Override
        public void tick() {
            if (this.operation == MoveControl.Operation.MOVE_TO) {
                Vec3 vec3 = new Vec3(this.wantedX - this.whale.getX(), this.wantedY - this.whale.getY(), this.wantedZ - this.whale.getZ());
                if (this.canReach(vec3)) {
                    double speed = this.whale.getAttributeValue(Attributes.FLYING_SPEED) * 0.05;
                    this.whale.setDeltaMovement(this.whale.getDeltaMovement().add(vec3.normalize().scale(speed)));
                    Aerwhale.faceMovementDirection(this.whale, vec3);
                } else {
                    this.operation = MoveControl.Operation.WAIT;
                }
            }
        }

        /** 检查飞行路线能否通行 */
        private boolean canReach(Vec3 delta) {
            return FlightMovement.canReach(this.whale, delta, this.careful);
        }

        private void setWait() {
            this.operation = MoveControl.Operation.WAIT;
        }
    }

    public static class AerwhaleLookControl extends LookControl {
        public AerwhaleLookControl(Mob whale) {
            super(whale);
        }

        @Override
        public void tick() {
            Aerwhale.faceMovementDirection(this.mob);
        }
    }
}
