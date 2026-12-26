package com.aetherteam.aetherii.client.renderer.entity;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.client.renderer.AetherIIModelLayers;
import com.aetherteam.aetherii.client.renderer.entity.model.DemolitionProjectileModel;
import com.aetherteam.aetherii.client.renderer.entity.state.DemolitionProjectileRenderState;
import com.aetherteam.aetherii.entity.projectile.DemolitionProjectile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

public class DemolitionProjectileRenderer extends EntityRenderer<DemolitionProjectile> {
    private static final RenderType DEMOLITION_PROJECTILE = RenderType.entityCutout(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/projectile/demolition_projectile.png"));
    private static final RenderType DEMOLITION_PROJECTILE_EMISSIVE = RenderType.eyes(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/projectile/demolition_projectile_emissive.png"));
    private final DemolitionProjectileModel projectile;

    public DemolitionProjectileRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.projectile = new DemolitionProjectileModel(context.bakeLayer(AetherIIModelLayers.DEMOLITION_PROJECTILE));
    }

    private void extractRenderState(DemolitionProjectile entity, DemolitionProjectileRenderState reusedState, float partialTick) {
        reusedState.xRot = entity.getViewXRot(partialTick);
        reusedState.yRot = entity.getViewYRot(partialTick);
    }

    @Override
    protected int getBlockLightLevel(DemolitionProjectile entity, BlockPos pos) {
        return 15;
    }

    @Override
    public void render(DemolitionProjectile subject, float yaw, float partial, PoseStack poseStack, MultiBufferSource buffers, int light) {
        DemolitionProjectileRenderState renderState = new DemolitionProjectileRenderState();
        renderState.capture(subject, partial, light);
        extractRenderState(subject, renderState, partial);
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(renderState.yRot));
        poseStack.scale(2.0F, 2.0F, 2.0F);
        poseStack.translate(0.0F, -1.1F, 0.0F);
        this.projectile.setupAnim(renderState);
        this.projectile.renderToBuffer(poseStack, buffers.getBuffer(DEMOLITION_PROJECTILE), light, OverlayTexture.NO_OVERLAY, 1F, 1F, 1F, 1F);
        this.projectile.renderToBuffer(poseStack, buffers.getBuffer(DEMOLITION_PROJECTILE_EMISSIVE), 15728880, OverlayTexture.NO_OVERLAY, 1F, 1F, 1F, 1F);
        poseStack.popPose();

        super.render(subject, yaw, partial, poseStack, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(DemolitionProjectile entity) {
        return ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/projectile/demolition_projectile.png");
    }
}
