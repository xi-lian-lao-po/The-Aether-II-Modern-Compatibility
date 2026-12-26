package com.aetherteam.aetherii.mixin.wrappers.common;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

public interface LivingEntityDrops {
    default ItemEntity callCreateItemStackToDrop(ItemStack stack, boolean randomToss, boolean trace) {
        LivingEntity owner = (LivingEntity) this;
        ItemEntity item = new ItemEntity(owner.level(), owner.getX(), owner.getEyeY() - 0.3, owner.getZ(), stack);
        item.setPickUpDelay(40);
        if (trace) item.setThrower(owner.getUUID());
        if (randomToss) {
            float speed = owner.getRandom().nextFloat() * 0.5F;
            float angle = owner.getRandom().nextFloat() * 6.2831855F;
            item.setDeltaMovement(-Math.sin(angle) * speed, 0.2, Math.cos(angle) * speed);
        } else {
            item.setDeltaMovement(owner.getLookAngle().scale(0.3).add(0, 0.1, 0));
        }
        return item;
    }
}
