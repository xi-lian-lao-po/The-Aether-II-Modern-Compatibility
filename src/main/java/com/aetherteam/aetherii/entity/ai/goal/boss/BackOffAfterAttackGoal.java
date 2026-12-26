package com.aetherteam.aetherii.entity.ai.goal.boss;

import com.aetherteam.aetherii.entity.monster.dungeon.boss.Slider;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

/** 攻击后玩家仍在附近时滑行方块后退 */
public class BackOffAfterAttackGoal extends Goal {
    private final Slider slider;

    public BackOffAfterAttackGoal(Slider slider) {
        this.slider = slider;
    }

    @Override
    public boolean canUse() {
        return this.slider.getMoveDelay() == 1 && this.slider.attackCooldown() > 0;
    }

    public boolean canContinueToUse() {
        return false;
    }

    @Override
    public void start() {
        LivingEntity target = this.slider.getTarget();
        if (target != null && this.slider.getBoundingBox().inflate(1.5).contains(target.position())) {
            // 向目标反方向移动一格
            Direction direction = Slider.calculateDirection(this.slider.getX() - target.getX(), 0, this.slider.getZ() - target.getZ());
            this.slider.setTargetPoint(this.slider.position().relative(direction, 2));
        }
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }
}
