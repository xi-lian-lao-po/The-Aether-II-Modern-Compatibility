package com.aetherteam.aetherii.mixin.mixins.client;

import com.aetherteam.aetherii.entity.passive.Aerbunny;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin<T extends LivingEntity> {
    @Redirect(method = "shouldShowName(Lnet/minecraft/world/entity/LivingEntity;)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isVehicle()Z"))
    private boolean isVehicle(LivingEntity instance) {
        boolean isVehicle = instance.isVehicle();
        if (isVehicle && instance.getFirstPassenger() != null && instance.getFirstPassenger() instanceof Aerbunny) {
            return false;
        }
        return isVehicle;
    }
}
