package com.aetherteam.aetherii.client.renderer.entity;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.client.renderer.AetherIIModelLayers;
import com.aetherteam.aetherii.client.renderer.entity.model.GravititeDebrisShotModel;
import com.aetherteam.aetherii.client.renderer.entity.state.GravititeDebrisShotRenderState;
import com.aetherteam.aetherii.entity.projectile.GravititeDebrisShot;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class GravititeDebrisShotRenderer extends EntityRenderer<GravititeDebrisShot> {
    private static final ResourceLocation TEXTURE_LOCATION = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/projectile/gravitite_debris_shot.png");
    private final GravititeDebrisShotModel model;

    public GravititeDebrisShotRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new GravititeDebrisShotModel(context.bakeLayer(AetherIIModelLayers.GRAVITITE_DEBRIS_SHOT));
    }

    private void extractRenderState(GravititeDebrisShot entity, GravititeDebrisShotRenderState renderState, float partialTick) {
        renderState.xRot = entity.getViewXRot(partialTick);
        renderState.yRot = entity.getViewYRot(partialTick);
    }

    @Override
    public void render(GravititeDebrisShot subject, float yaw, float partial, PoseStack poseStack, MultiBufferSource buffers, int light) {
        GravititeDebrisShotRenderState renderState = new GravititeDebrisShotRenderState();
        renderState.capture(subject, partial, light);
        extractRenderState(subject, renderState, partial);
        poseStack.pushPose();
        poseStack.translate(0, 0.25, 0);
        poseStack.mulPose(Axis.XN.rotationDegrees(renderState.xRot));
        poseStack.mulPose(Axis.YN.rotationDegrees(renderState.yRot));
        this.model.setupAnim(renderState);

        this.model.renderToBuffer(poseStack, buffers.getBuffer(this.model.renderType(TEXTURE_LOCATION)), light, OverlayTexture.NO_OVERLAY, 1F, 1F, 1F, 1F);
        poseStack.popPose();
        super.render(subject, yaw, partial, poseStack, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(GravititeDebrisShot entity) {
        return TEXTURE_LOCATION;
    }
}
