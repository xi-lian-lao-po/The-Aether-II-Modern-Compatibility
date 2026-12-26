package com.aetherteam.aetherii.block;

import com.aetherteam.aetherii.mixin.mixins.common.accessor.AbstractBoatAccessor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public interface FrictionCapped {
    /** 限制高速移动时的摩擦系数 */
    default float getCappedFriction(@Nullable Entity entity, float defaultFriction) {
        if (entity != null) {
            Vec3 motion = entity.getDeltaMovement();
            if (entity instanceof net.minecraft.world.entity.vehicle.Boat boat) {
                float deltaRotation = ((AbstractBoatAccessor) boat).aether$getDeltaRotation();
                if (deltaRotation > 25.0F) {
                    ((AbstractBoatAccessor) boat).aether$setDeltaRotation(25.0F);
                } else if (deltaRotation < -25.0F) {
                    ((AbstractBoatAccessor) boat).aether$setDeltaRotation(-25.0F);
                }
            }
            if (Math.abs(motion.x()) > 1.0 || Math.abs(motion.z()) > 1.0) {
                return 0.99F;
            }
        }
        return defaultFriction;
    }
}

