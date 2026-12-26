package com.aetherteam.aetherii.entity.ai.goal;

import it.unimi.dsi.fastutil.objects.Object2DoubleMap;
import it.unimi.dsi.fastutil.objects.Object2DoubleOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.Map;

/** 地牢强敌优先攻击仇恨最高者 */
public class MostDamageTargetGoal extends TargetGoal {
    private static final TargetingConditions HURT_BY_TARGETING = TargetingConditions.forCombat().ignoreLineOfSight().ignoreInvisibilityTesting();
    /** 记录近期攻击者的仇恨值 */
    private final Object2DoubleMap<LivingEntity> attackers = new Object2DoubleOpenHashMap<>();
    /** 保存上次反击计时 */
    private int lastHurtTimestamp;
    /** 当前目标 */
    @Nullable
    private LivingEntity primaryTarget;
    /** 每秒仇恨衰减量 */
    private final float calmDownRate;
    private int aiTicks;

    public MostDamageTargetGoal(Mob mob) {
        this(mob, 1.0F);
    }

    public MostDamageTargetGoal(Mob mob, float calmDownRate) {
        super(mob, true);
        this.setFlags(EnumSet.of(Flag.TARGET));
        this.calmDownRate = calmDownRate;
    }

    /** 初始化目标数据 */
    @Override
    public boolean canUse() {
        this.tickAggro();
        if (this.attackers.isEmpty()) {
            return false;
        }
        int mobTimestamp = this.mob.getLastHurtByMobTimestamp();
        LivingEntity lastAttacker = this.mob.getLastHurtByMob();
        if (lastAttacker != null && mobTimestamp != this.lastHurtTimestamp) {
            this.primaryTarget = this.getStrongestAttacker();
        }
        return this.primaryTarget != null;
    }

    /** 检查是否需要重新选择目标 */
    @Override
    public boolean canContinueToUse() {
        this.tickAggro();
        return this.mob.getLastHurtByMobTimestamp() == this.lastHurtTimestamp && this.mob.getTarget() != null && !this.mob.getTarget().isDeadOrDying() && super.canContinueToUse();
    }

    /** 设置目标 */
    @Override
    public void start() {
        this.mob.setTarget(this.primaryTarget);
        this.lastHurtTimestamp = this.mob.getLastHurtByMobTimestamp();
        super.start();
    }

    /** 移除目标 */
    @Override
    public void stop() {
        this.primaryTarget = null;
        super.stop();
    }

    /** 增加指定实体的仇恨值 */
    public void addAggro(LivingEntity attacker, double damage) {
        this.attackers.mergeDouble(attacker, damage, (Double::sum));
        this.hurtByAttacker(attacker, this.attackers.getOrDefault(attacker, damage));
    }

    // 供反击系统调用
    public void hurtByAttacker(LivingEntity attacker, double damage) {
    }

    /** 每秒衰减仇恨并清除失效目标 */
    private void tickAggro() {
        if (++this.aiTicks >= 10) {
            this.aiTicks = 0;
            for (ObjectIterator<Object2DoubleMap.Entry<LivingEntity>> iterator = this.attackers.object2DoubleEntrySet().iterator(); iterator.hasNext(); ) {
                Map.Entry<LivingEntity, Double> entry = iterator.next();
                LivingEntity livingEntity = entry.getKey();
                Double oldAggro = entry.getValue();
                double aggro = oldAggro - this.calmDownRate;
                if (!livingEntity.isAlive() || (aggro <= 0 && !this.canAttack(livingEntity, HURT_BY_TARGETING)) || (livingEntity instanceof Player player && (player.isCreative() || player.isSpectator()))) {
                    iterator.remove();
                } else {
                    entry.setValue(aggro);
                }
            }
        }
    }

    /** 选择范围内造成伤害最多的实体 */
    @Nullable
    private LivingEntity getStrongestAttacker() {
        Map.Entry<LivingEntity, Double> entry = attackers.object2DoubleEntrySet().stream()
                .filter((entityEntry) -> this.canAttack(entityEntry.getKey(), HURT_BY_TARGETING))
                .max(Comparator.comparingDouble(Map.Entry::getValue)).orElse(null);
        if (entry == null) {
            return null;
        } else {
            return entry.getKey();
        }
    }

    @Nullable
    public LivingEntity getPrimaryTarget() {
        return this.primaryTarget;
    }
}
