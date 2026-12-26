package com.aetherteam.aetherii.mixin.mixins.client;

import com.aetherteam.aetherii.entity.passive.Moa;
import com.aetherteam.aetherii.mixin.ClientMixinHooks;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public class HumanoidModelMixin<T extends LivingEntity> {
    @Shadow
    @Final
    public ModelPart head;
    @Shadow
    @Final
    public ModelPart body;
    @Shadow
    @Final
    public ModelPart rightArm;
    @Shadow
    @Final
    public ModelPart leftArm;
    @Shadow
    @Final
    public ModelPart rightLeg;
    @Shadow
    @Final
    public ModelPart leftLeg;

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void setupAnim(T rider, float swing, float amount, float age, float yaw, float pitch, CallbackInfo ci) {
        if (rider.getVehicle() instanceof Moa) {
            ClientMixinHooks.positionMoaRider(this.head, this.body, this.rightArm, this.leftArm, this.rightLeg, this.leftLeg);
        }
    }
}
