package com.aetherteam.aetherii.effect.beneficial;

import com.aetherteam.aetherii.effect.AetherIIMobEffects;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;

public class HealingOverflowEffect extends MobEffect {
    public HealingOverflowEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xFCD400);
    }

    @Override
    public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientMobEffectExtensions> consumer) {
        com.aetherteam.aetherii.client.AetherIIClientExtensions.initializeEffect("healing_overflow", consumer);
    }

    @Override
    public void applyEffectTick(LivingEntity mob, int amplification) {
        if (mob.getAbsorptionAmount() <= 0.0F) {
            mob.removeEffect(AetherIIMobEffects.HEALING_OVERFLOW.get());
            return;
        }
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public void addAttributeModifiers(LivingEntity mob, AttributeMap attributes, int amplifier) {
        super.addAttributeModifiers(mob, attributes, amplifier);
        mob.setAbsorptionAmount(Math.max(mob.getAbsorptionAmount(), amplifier));
    }
}
