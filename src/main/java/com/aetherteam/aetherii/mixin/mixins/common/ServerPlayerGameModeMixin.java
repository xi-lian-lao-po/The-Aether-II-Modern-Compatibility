package com.aetherteam.aetherii.mixin.mixins.common;

import com.aetherteam.aetherii.mixin.MixinHooks;
import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayerGameMode.class)
public class ServerPlayerGameModeMixin {
    @Unique
    private final Deque<ItemStack> aetherII$beforeUse = new ArrayDeque<>();

    @Inject(at = @At(value = "HEAD"), method = "useItem(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;")
    private void handleUseItemOnHead(ServerPlayer player, Level level, ItemStack stack, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        aetherII$beforeUse.push(stack.copy());
    }

    @Inject(at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;setItemInHand(Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/ItemStack;)V", ordinal = 1, shift = At.Shift.AFTER), method = "useItem(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;")
    private void handleUseItemOn(ServerPlayer player, Level level, ItemStack stack, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        ItemStack original = aetherII$beforeUse.peek();
        if (original != null && original.getDamageValue() == original.getMaxDamage() - 1) {
            MixinHooks.breakLootItem(original, player);
        }
    }
    // 使用物品事件可嵌套触发，返回时只移除本次使用前的副本。
    @Inject(method = "useItem", at = @At("RETURN"))
    private void aetherII$finishUse(CallbackInfoReturnable<InteractionResult> cir) {
        aetherII$beforeUse.pop();
    }
}
