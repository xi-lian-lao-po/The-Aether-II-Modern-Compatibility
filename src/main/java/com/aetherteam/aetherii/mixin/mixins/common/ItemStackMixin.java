package com.aetherteam.aetherii.mixin.mixins.common;

import com.aetherteam.aetherii.mixin.MixinHooks;
import java.util.function.Consumer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin<E> {
    @Inject(method = "isDamageableItem", at = @At("HEAD"), cancellable = true)
    private void aetherII$damageable(CallbackInfoReturnable<Boolean> cir) {
        ItemStack stack = (ItemStack) (Object) this;
        var tag = stack.getTag();
        if (!stack.isEmpty() && tag != null && tag.getInt("AetherMaxDamage") > 0) {
            cir.setReturnValue(!tag.getBoolean("Unbreakable"));
        }
    }

    @Inject(method = "getBarWidth", at = @At("HEAD"), cancellable = true)
    private void aetherII$barWidth(CallbackInfoReturnable<Integer> cir) {
        ItemStack stack = (ItemStack) (Object) this;
        var tag = stack.getTag();
        if (tag != null && tag.getInt("AetherMaxDamage") > 0) {
            cir.setReturnValue(Math.round(13.0F - stack.getDamageValue() * 13.0F / stack.getMaxDamage()));
        }
    }

    @Inject(method = "getBarColor", at = @At("HEAD"), cancellable = true)
    private void aetherII$barColor(CallbackInfoReturnable<Integer> cir) {
        ItemStack stack = (ItemStack) (Object) this;
        var tag = stack.getTag();
        if (tag != null && tag.getInt("AetherMaxDamage") > 0) {
            float left = Math.max(0, stack.getMaxDamage() - stack.getDamageValue()) / (float) stack.getMaxDamage();
            cir.setReturnValue(Mth.hsvToRgb(left / 3, 1, 1));
        }
    }

    @Inject(method = "getMaxDamage", at = @At("HEAD"), cancellable = true)
    private void aetherII$durability(CallbackInfoReturnable<Integer> cir) {
        var tag = ((ItemStack) (Object) this).getTag();
        if (tag != null && tag.contains("AetherMaxDamage")) cir.setReturnValue(tag.getInt("AetherMaxDamage"));
    }

    @Inject(method = "getRarity", at = @At("HEAD"), cancellable = true)
    private void aetherII$rarity(CallbackInfoReturnable<Rarity> cir) {
        var tag = ((ItemStack) (Object) this).getTag();
        if (tag != null && tag.contains("AetherRarity")) {
            for (var rarity : Rarity.values()) {
                if (rarity.name().equals(tag.getString("AetherRarity"))) cir.setReturnValue(rarity);
            }
        }
    }

    @Inject(method = "hurtAndBreak(ILnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Consumer;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V"))
    private void applyDamage(int damage, LivingEntity livingEntity, Consumer<LivingEntity> itemConsumer, CallbackInfo ci) {
        ItemStack itemStack = (ItemStack) (Object) this;
        MixinHooks.breakLootItem(itemStack, livingEntity);
    }
}
