package com.aetherteam.aetherii.entity.attributes;

import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;

public final class EffectAttributeHooks {
    private EffectAttributeHooks() {}

    public static void jump(LivingEvent.LivingJumpEvent event) {
        var entity = event.getEntity();
        var power = entity.getAttribute(AetherIIAttributes.JUMP_STRENGTH.get());
        if (power != null && power.getValue() != 0.42D) {
            var motion = entity.getDeltaMovement();
            double boost = entity.getJumpBoostPower();
            entity.setDeltaMovement(motion.x, (motion.y - boost) * power.getValue() / 0.42D + boost, motion.z);
        }
    }

    public static void fall(LivingFallEvent event) {
        var distance = event.getEntity().getAttribute(AetherIIAttributes.SAFE_FALL_DISTANCE.get());
        if (distance != null && distance.getValue() != 3.0D) {
            event.setDistance((float) Math.max(0.0D, event.getDistance() + 3.0D - distance.getValue()));
        }
    }
}
