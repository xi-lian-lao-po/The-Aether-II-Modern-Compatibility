package com.aetherteam.aetherii.mixin.mixins.client;

import com.aetherteam.aetherii.item.miscellaneous.glider.AercloudGliderItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.PlayerItemInHandLayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerItemInHandLayer.class)
public class PlayerItemInHandLayerMixin {
    @Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true)
    private void renderArmWithItem(LivingEntity player, ItemStack stack,
                                   ItemDisplayContext display, HumanoidArm arm,
                                   PoseStack pose, MultiBufferSource buffers, int light, CallbackInfo ci) {
        if (player.getUseItem().getItem() instanceof AercloudGliderItem) {
            HumanoidArm held = player.getUsedItemHand() == InteractionHand.MAIN_HAND
                    ? player.getMainArm() : player.getMainArm().getOpposite();
            if (arm != held) ci.cancel();
        }
    }
}
