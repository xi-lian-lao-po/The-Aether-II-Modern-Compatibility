package com.aetherteam.aetherii.client.renderer.entity;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.client.renderer.AetherIIModelLayers;
import com.aetherteam.aetherii.client.renderer.entity.layers.GravititeTalutonEyesLayer;
import com.aetherteam.aetherii.client.renderer.entity.model.GravititeTalutonModel;
import com.aetherteam.aetherii.client.renderer.entity.state.GravititeTalutonRenderState;
import com.aetherteam.aetherii.entity.monster.GravititeTaluton;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class GravititeTalutonRenderer extends FrameMobRenderer<GravititeTaluton, GravititeTalutonRenderState, GravititeTalutonModel> {
    private static final ResourceLocation GRAVITITE_TALUTON_TEXTURE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/mobs/gravitite_taluton/gravitite_taluton.png");

    public GravititeTalutonRenderer(EntityRendererProvider.Context context) {
        super(context, new GravititeTalutonModel(context.bakeLayer(AetherIIModelLayers.GRAVITITE_TALUTON)), 0.5F);
        this.addLayer(new GravititeTalutonEyesLayer(this));
    }

    @Override
    public GravititeTalutonRenderState createRenderState() {
        return new GravititeTalutonRenderState();
    }

    @Override
    public void extractRenderState(GravititeTaluton entity, GravititeTalutonRenderState renderState, float partialTick) {
        super.extractRenderState(entity, renderState, partialTick);
        renderState.attackAnimationState = entity.attackAnimationState;
        renderState.reloadAnimationState = entity.reloadAnimationState;
        renderState.debrisVisible = entity.debrisVisible;
        renderState.viewYRot = entity.getViewYRot(partialTick);
    }

    @Override
    protected void scale(GravititeTaluton subject, PoseStack poseStack, float partial) {
        poseStack.translate(0.0, -0.3, 0.0);
    }

    @Override
    protected void setupRotations(GravititeTaluton subject, PoseStack poseStack, float age, float bodyRot, float partial, float scale) {
        GravititeTalutonRenderState renderState = model.frame();
        if (renderState.deathTime > 0.0F) {
            float f = (renderState.deathTime - 1.0F) / 20.0F * 1.6F;
            f = Mth.sqrt(f);
            if (f > 1.0F) {
                f = 1.0F;
            }
            poseStack.translate(0.0, f * 0.3, 0.0);
            poseStack.mulPose(Axis.ZP.rotationDegrees(f * this.getFlipDegrees(subject)));
        } else if (isEntityUpsideDown(subject)) {
            poseStack.translate(0.0F, (subject.getBbHeight() + 0.1F) / scale, 0.0F);
            poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
        }
    }

    @Override
    public ResourceLocation getTextureLocation(GravititeTalutonRenderState renderState) {
        return GRAVITITE_TALUTON_TEXTURE;
    }
}
