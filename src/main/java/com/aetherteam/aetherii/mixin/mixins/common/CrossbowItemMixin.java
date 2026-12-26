package com.aetherteam.aetherii.mixin.mixins.common;

import com.aetherteam.aetherii.item.equipment.weapons.TieredCrossbowItem;
import net.minecraft.util.Mth;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CrossbowItem.class)
public class CrossbowItemMixin {
    @Inject(method = "getShootingPower", at = @At("HEAD"), cancellable = true)
    private static void aetherII$power(ItemStack stack, CallbackInfoReturnable<Float> cir) {
        if (stack.getItem() instanceof TieredCrossbowItem bow) {
            cir.setReturnValue(bow.getCrossbowShootingPower(stack));
        }
    }

    @Inject(method = "getChargeDuration", at = @At("HEAD"), cancellable = true)
    private static void aetherII$charge(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        // 此版本的蓄力接口没有射手参数，天境弩的蓄力时间仅由弩决定。
        if (stack.getItem() instanceof TieredCrossbowItem bow) {
            cir.setReturnValue(Mth.floor(bow.getChargeTime(stack, null, 1.25F) * 20.0F));
        }
    }
}
