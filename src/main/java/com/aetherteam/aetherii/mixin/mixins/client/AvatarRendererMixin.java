package com.aetherteam.aetherii.mixin.mixins.client;

import com.aetherteam.aetherii.client.AetherIIArmPoses;
import com.aetherteam.aetherii.client.renderer.accessory.FirstPersonRendering;
import com.aetherteam.aetherii.entity.vehicle.CloudSkiff;
import com.aetherteam.aetherii.integration.AccessoryUtil;
import com.aetherteam.aetherii.inventory.container.AccessoryContainer;
import com.aetherteam.aetherii.item.equipment.accessories.AccessoryItem;
import com.aetherteam.aetherii.item.equipment.weapons.TieredCrossbowItem;
import com.aetherteam.aetherii.mixin.MixinHooks;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.common.Tags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerRenderer.class)
public abstract class AvatarRendererMixin extends LivingEntityRenderer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    public AvatarRendererMixin(EntityRendererProvider.Context context, PlayerModel<AbstractClientPlayer> model, float shadowRadius) {
        super(context, model, shadowRadius);
    }

    @Inject(method = "renderHand", at = @At("HEAD"), cancellable = true)
    private void aetherII$onlyAccessory(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player,
                                        ModelPart arm, ModelPart sleeve, CallbackInfo ci) {
        if (MixinHooks.RENDERING_ACCESSORY) {
            aetherII$draw(pose, buffers, light, player, arm);
            ci.cancel();
        }
    }

    @Inject(method = "renderHand", at = @At("RETURN"))
    private void aetherII$afterArm(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player,
                                  ModelPart arm, ModelPart sleeve, CallbackInfo ci) {
        if (!MixinHooks.RENDERING_ACCESSORY) aetherII$draw(pose, buffers, light, player, arm);
    }

    @Unique
    private void aetherII$draw(PoseStack poseStack, MultiBufferSource collector, int packedLight,
                               AbstractClientPlayer player, ModelPart arm) {
        PlayerModel<AbstractClientPlayer> playerModel = getModel();
        HumanoidArm currentArm = arm == playerModel.rightArm ? HumanoidArm.RIGHT : HumanoidArm.LEFT;
        AccessoryUtil.getFirst(player, AccessoryContainer.SlotType.HANDWEAR).ifPresent(stack -> {
            if (stack.getItem() instanceof AccessoryItem accessory && accessory.rendersInFirstPerson(stack)) {
                for (var layer : this.layers) {
                    if (layer instanceof FirstPersonRendering firstPersonRendering) {
                        poseStack.pushPose();
                        try {
                            firstPersonRendering.renderOnFirstPerson(currentArm, stack, player, poseStack, playerModel, collector, packedLight);
                        } finally {
                            poseStack.popPose();
                        }
                    }
                }
            }
        });
    }

    @Inject(method = "getArmPose", at = @At("HEAD"), cancellable = true)
    private static void getArmPose(AbstractClientPlayer player, InteractionHand hand, CallbackInfoReturnable<HumanoidModel.ArmPose> cir) {
        ItemStack stack = player.getItemInHand(hand);
        IClientItemExtensions extensions = IClientItemExtensions.of(stack);
        HumanoidModel.ArmPose armPose = extensions.getArmPose(player, hand, stack);
        if (armPose == null) {
            if (player.getVehicle() instanceof CloudSkiff && !player.swinging && !(player.getUsedItemHand() == hand && player.getUseItemRemainingTicks() > 0)) {
                cir.setReturnValue(AetherIIArmPoses.SKIFF_SAILING);
            }
            if (!stack.isEmpty()) {
                if (player.getUsedItemHand() != hand || player.getUseItemRemainingTicks() <= 0) {
                    if (!player.swinging && stack.is(Tags.Items.TOOLS_CROSSBOWS) && stack.getItem() instanceof TieredCrossbowItem && TieredCrossbowItem.isCharged(stack)) {
                        cir.setReturnValue(HumanoidModel.ArmPose.CROSSBOW_HOLD);
                    }
                }
            }
        }
    }
}
