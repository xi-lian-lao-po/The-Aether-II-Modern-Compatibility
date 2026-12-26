package com.aetherteam.aetherii.mixin.mixins.client;

import com.aetherteam.aetherii.entity.vehicle.RiderSitContext;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LivingEntityRenderer.class)
public class HumanoidMobRendererMixin {
    @Redirect(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;shouldRiderSit()Z", remap = false))
    private boolean shouldRiderSit(Entity instance, LivingEntity entity, float yaw, float partial,
            PoseStack pose, MultiBufferSource buffers, int light) {
        if (instance instanceof RiderSitContext riderSitContext) {
            return riderSitContext.shouldRiderSit(instance, entity);
        } else {
            return instance.shouldRiderSit();
        }
    }
}
