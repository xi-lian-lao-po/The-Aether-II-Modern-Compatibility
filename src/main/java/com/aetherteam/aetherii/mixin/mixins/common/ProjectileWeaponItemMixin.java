package com.aetherteam.aetherii.mixin.mixins.common;

import com.aetherteam.aetherii.item.equipment.weapons.TieredCrossbowItem;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(CrossbowItem.class)
public class ProjectileWeaponItemMixin {
    @ModifyVariable(method = "tryLoadProjectiles", at = @At("STORE"), index = 3)
    private static int aetherII$count(int count, LivingEntity shooter, ItemStack weapon) {
        if (shooter.level() instanceof ServerLevel level && weapon.getItem() instanceof TieredCrossbowItem bow) {
            return bow.getProjectileCount(level, weapon, shooter, 1);
        }
        return count;
    }

    @ModifyVariable(method = "shootProjectile", at = @At("HEAD"), argsOnly = true, ordinal = 3)
    private static float aetherII$spread(float angle, Level world, LivingEntity shooter, InteractionHand hand,
                                         ItemStack weapon, ItemStack projectile, float pitch, boolean creative,
                                         float velocity, float inaccuracy, float original) {
        if (world instanceof ServerLevel level && weapon.getItem() instanceof TieredCrossbowItem bow) {
            return Math.signum(angle) * bow.getProjectileSpread(level, weapon, shooter, 0.0F);
        }
        return angle;
    }
}
