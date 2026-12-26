package com.aetherteam.aetherii.entity.ai.goal.boss;

import com.aetherteam.aetherii.entity.monster.dungeon.boss.Slider;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

public class SliderDeathWithBreakDoorGoal extends Goal {
    private final Slider slider;
    private Vec3 targetPoint;
    private float velocity;
    private boolean startMakeBreak;

    public SliderDeathWithBreakDoorGoal(Slider slider) {
        this.slider = slider;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (this.slider.isDeadOrDying() && this.slider.getMoveDelay() <= 0 && this.slider.getDungeon() != null) {
            if (this.slider.sliderDeathTime >= 110) {
                targetPoint = this.slider.getDungeon().originCoordinates();
                this.startMakeBreak = true;
            } else {
                targetPoint = this.slider.getDungeon().originCoordinates().add(0, 3, 0);
            }

            return targetPoint != null;
        } else {
            if (this.slider.sliderDeathTime >= 110) {
                this.startMakeBreak = true;
                targetPoint = this.slider.position().add(0, -3, 0);
                return targetPoint != null;
            }
        }
        return false;
    }

    @Override
    public boolean canContinueToUse() {
        if (!this.canUse()) {
            return false;
        }
        if (this.slider.getMoveDelay() > 0) {
            return false;
        }
        return !this.slider.horizontalCollision && !this.slider.verticalCollision;
    }

    @Override
    public void start() {
        this.slider.setMoveDirection(null);
        this.slider.playSound(this.slider.getMoveSound(), 2.5F, 1.0F / (this.slider.getRandom().nextFloat() * 0.2F + 0.9F));
    }

    @Override
    public void tick() {
        // 沿计算路径移动
        if (this.targetPoint == null) {
            this.stop();
            return;
        }
        Direction moveDir = getMoveDirection(this.slider, this.targetPoint);
        if (axisDistance(this.targetPoint, this.slider.position(), moveDir) <= 0) {
            this.stop();
            return;
        }
        if (this.velocity < this.slider.getMaxVelocity()) { // 根据已积累的速度加速
            this.velocity = Math.min(this.slider.getMaxVelocity(), this.velocity + this.slider.getVelocityIncrease());
        }
        this.slider.setDeltaMovement(new Vec3(moveDir.getStepX() * this.velocity, moveDir.getStepY() * this.velocity, moveDir.getStepZ() * this.velocity));
    }

    @Override
    public void stop() {
        this.slider.setMoveDelay(this.slider.calculateMoveDelay());
        this.slider.setTargetPoint(null);
        this.targetPoint = null;
        this.velocity = 0;
        this.slider.setDeltaMovement(Vec3.ZERO);

        if (this.startMakeBreak) {
            this.slider.setBreakTreasureVault();
        }
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    /** 复用方向或重新计算 */
    private static Direction getMoveDirection(Slider slider, Vec3 targetPoint) {
        Direction moveDir = slider.getMoveDirection();

        if (moveDir == null) { // 检查方向变化
            double x = targetPoint.x - slider.getX();
            double y = targetPoint.y - slider.getY();
            double z = targetPoint.z - slider.getZ();
            moveDir = Slider.calculateDirection(x, y, z);
            slider.setMoveDirection(moveDir);
        }
        return moveDir;
    }

    /** 计算单轴距离 */
    private static double axisDistance(Vec3 target, Vec3 start, Direction direction) {
        double x = target.x() - start.x();
        double y = target.y() - start.y();
        double z = target.z() - start.z();
        return x * direction.getStepX() + y * direction.getStepY() + z * direction.getStepZ();
    }
}
