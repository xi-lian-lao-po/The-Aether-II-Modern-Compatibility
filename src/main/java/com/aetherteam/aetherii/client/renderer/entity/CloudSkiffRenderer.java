package com.aetherteam.aetherii.client.renderer.entity;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.client.renderer.AetherIIModelLayers;
import com.aetherteam.aetherii.client.renderer.entity.model.CloudSkiffModel;
import com.aetherteam.aetherii.client.renderer.entity.state.CloudSkiffRenderState;
import com.aetherteam.aetherii.entity.vehicle.CloudSkiff;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;

public class CloudSkiffRenderer extends EntityRenderer<CloudSkiff> {
    private static final ResourceLocation CLOUD_SKIFF_TEXTURE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/cloud_skiff/cloud_skiff.png");
    private final CloudSkiffModel model;

    public CloudSkiffRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new CloudSkiffModel(context.bakeLayer(AetherIIModelLayers.CLOUD_SKIFF));
        this.shadowRadius = 0.8F;
    }

    @Override
    public void render(CloudSkiff subject, float yaw, float partial, PoseStack poseStack, MultiBufferSource buffers, int light) {
        CloudSkiffRenderState renderState = new CloudSkiffRenderState();
        renderState.capture(subject, partial, light);
        extractRenderState(subject, renderState, partial);
        if (renderState.animationTick > 1) {
            poseStack.pushPose();
            poseStack.translate(0.0F, 0.375F, 0.0F);
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - renderState.yRot));
            float f = renderState.hurtTime;
            if (f > 0.0F) {
                poseStack.mulPose(Axis.XP.rotationDegrees(Mth.sin(f) * f * renderState.damageTime / 10.0F * (float) renderState.hurtDir));
            }
            if (!renderState.isUnderWater && !Mth.equal(renderState.bubbleAngle, 0.0F)) {
                poseStack.mulPose(new Quaternionf().setAngleAxis(renderState.bubbleAngle * Mth.DEG_TO_RAD, 1.0F, 0.0F, 1.0F));
            }
            poseStack.translate(0.0F, 1.125F, 0.0F);
            poseStack.mulPose(Axis.YN.rotationDegrees(90.0F));
            poseStack.scale(-1.0F, -1.0F, 1.0F);
            poseStack.mulPose(Axis.YN.rotationDegrees(90.0F));
            poseStack.translate(0.0F, 0.0F, -0.125F);
            this.model.setupAnim(renderState);
            this.model.renderToBuffer(poseStack, buffers.getBuffer(this.model.renderType(CLOUD_SKIFF_TEXTURE)), light, OverlayTexture.NO_OVERLAY, 1F, 1F, 1F, 1F);

            poseStack.popPose();

            super.render(subject, yaw, partial, poseStack, buffers, light);
        }
    }

    @Override
    public boolean shouldRender(CloudSkiff entity, net.minecraft.client.renderer.culling.Frustum frustum, double x, double y, double z) {
        return super.shouldRender(entity, frustum, x, y, z) || entity.shouldRender(x, y, z)
                && frustum.isVisible(entity.getBoundingBoxForCulling().inflate(0.5 + 0.3));
    }

    private void extractRenderState(CloudSkiff entity, CloudSkiffRenderState reusedState, float partialTick) {
        reusedState.unfoldAnimationState = entity.unfoldAnimationState;
        reusedState.foldAnimationState = entity.foldAnimationState;
        reusedState.animationTick = entity.tickCount;
        reusedState.yRot = entity.getViewYRot(partialTick);
        reusedState.hurtTime = (float) entity.getHurtTime() - partialTick;
        reusedState.hurtDir = entity.getHurtDir();
        reusedState.damageTime = Math.max(entity.getDamage() - partialTick, 0.0F);
        reusedState.bubbleAngle = entity.getBubbleAngle(partialTick);
        reusedState.isUnderWater = entity.isUnderWater();
        reusedState.rowingTimeLeft = entity.getRowingTime(0, partialTick);
        reusedState.rowingTimeRight = entity.getRowingTime(1, partialTick);
        reusedState.steering = Mth.lerp(partialTick, entity.steeringO * Mth.DEG_TO_RAD, entity.steering * Mth.DEG_TO_RAD);
        reusedState.wingLift = Mth.lerp(partialTick, entity.wingLiftO * Mth.DEG_TO_RAD, entity.wingLift * Mth.DEG_TO_RAD);
    }

    @Override
    public ResourceLocation getTextureLocation(CloudSkiff entity) {
        return CLOUD_SKIFF_TEXTURE;
    }
}
