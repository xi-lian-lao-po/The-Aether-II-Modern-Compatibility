package com.aetherteam.aetherii.entity.passive;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.entity.NotGrounded;
import com.aetherteam.aetherii.entity.ai.navigator.FallPathNavigation;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;

public abstract class WingedAnimal extends MountableAetherAnimal implements PlayerRideableJumping {
    private double slowFall = 0;
    /** 用于翅膀动画 */
    private float wingFold;
    private float wingAngle;
    protected float playerJumpPendingScale;

    public WingedAnimal(EntityType<? extends Animal> type, Level level) {
        super(type, level);
    }

    /** 下落实体寻路 */
    @Override
    protected PathNavigation createNavigation(Level level) {
        return new FallPathNavigation(this, level);
    }

    /** 使实体缓慢下落 */
    @Override
    public void tick() {
        super.tick();
        AttributeInstance gravity = this.getAttribute(Attributes.GRAVITY);
        if (gravity != null) {
            double fallSpeed = Math.min(gravity.getValue() * -2.0, -0.1); // 限制受重力影响时的最低下落速度
            if (this.getDeltaMovement().y() < fallSpeed && !this.playerTriedToCrouch()) {
                if (this.slowFall == 0 || this.hasImpulse) {
                    this.slowFall = this.getDeltaMovement().y();
                    this.hasImpulse = false;
                }
                this.slowFall = Mth.lerp(0.1, this.slowFall, fallSpeed);

                this.setDeltaMovement(this.getDeltaMovement().x(), this.slowFall, this.getDeltaMovement().z());
                this.setEntityOnGround(false);
            } else if (this.getDeltaMovement().y() == fallSpeed) {
                this.slowFall = 0;
            }
        }
        if (this.level().isClientSide()) {
            float aimingForFold;
            if (this.isEntityOnGround()) {
                aimingForFold = 0.0F;
            } else {
                aimingForFold = 1.0F;
            }
            this.setWingFold(this.getWingFold() + ((aimingForFold - this.getWingFold()) / 37.5F));
        }
    }

    @Override
    protected void tickRidden(Player controller, Vec3 riddenInput) {
        super.tickRidden(controller, riddenInput);
        if (this.isControlledByLocalInstance()) {
            if (this.playerJumpPendingScale > 0.0F && !this.jumping) {
                this.executeRidersJump(this.playerJumpPendingScale, riddenInput);
            }
            this.playerJumpPendingScale = 0.0F;
            this.checkSlowFallDistance();
        }
    }

    @Override
    public void onPlayerJump(int jumpAmount) {
        if (jumpAmount < 0) {
            jumpAmount = 0;
        }
        this.playerJumpPendingScale = jumpAmount >= 90 ? 1.0F : 0.4F + 0.4F * Math.max(0, jumpAmount) / 90.0F;
    }

    @Override
    public boolean canJump() {
        return !this.isMountJumping();
    }

    @Override
    public void handleStartJump(int jumpScale) {

    }

    @Override
    public void handleStopJump() {

    }

    /** 翅膀折叠幅度 */
    public float getWingFold() {
        return this.wingFold;
    }

    /** 设置翅膀折叠幅度 */
    public void setWingFold(float wingFold) {
        this.wingFold = wingFold;
    }

    /** 翅膀角度 */
    public float getWingAngle() {
        return this.wingAngle;
    }

    /** 设置翅膀角度 */
    public void setWingAngle(float wingAngle) {
        this.wingAngle = wingAngle;
    }

    /** 计算骑乘和非骑乘时的移动速度 */
    @Override
    public float getFlyingSpeed() {
        if (this.isEffectiveAi() && !this.onGround() && this.getPassengers().isEmpty()) {
            return this.getSpeed() * (0.24F / ((float) Math.pow(0.91F, 3)));
        } else {
            return super.getFlyingSpeed();
        }
    }

    /** 寻路允许的最大跳跃高度 */
    @Override
    public int getMaxFallDistance() {
        return this.onGround() || this.fallDistance < 4 ? 3 : 14;
    }
}
