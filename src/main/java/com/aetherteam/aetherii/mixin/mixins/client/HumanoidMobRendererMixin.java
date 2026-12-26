package com.aetherteam.aetherii.mixin.mixins.client;

import com.aetherteam.aetherii.entity.vehicle.RiderSitContext;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntityRenderer.class)
public class HumanoidMobRendererMixin {
    @WrapOperation(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;shouldRiderSit()Z"))
    private boolean shouldRiderSit(Entity instance, Operation<Boolean> original, @Local(argsOnly = true) LivingEntity entity) {
        if (instance instanceof RiderSitContext riderSitContext) {
            return riderSitContext.shouldRiderSit(instance, entity);
        } else {
            return original.call(instance);
        }
    }
}
