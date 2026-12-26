package com.aetherteam.aetherii.client.renderer.entity;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.client.renderer.AetherIIModelLayers;
import com.aetherteam.aetherii.client.renderer.entity.model.MimicModel;
import com.aetherteam.aetherii.client.renderer.entity.state.MimicRenderState;
import com.aetherteam.aetherii.entity.monster.dungeon.Mimic;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class MimicRenderer extends FrameMobRenderer<Mimic, MimicRenderState, MimicModel> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/mobs/mimic/sentry_crate_mimic.png");
    private static final ResourceLocation TEXTURE_EYE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/mobs/mimic/sentry_crate_mimic_eye.png");
    private static final ResourceLocation TEXTURE_EMISSIVE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/mobs/mimic/sentry_crate_mimic_emissive.png");

    public MimicRenderer(EntityRendererProvider.Context renderer) {
        super(renderer, new MimicModel(renderer.bakeLayer(AetherIIModelLayers.MIMIC)), 1.0F);
        this.addLayer(new EyesLayer<>(this) {
            @Override
            public RenderType renderType() {
                return RenderType.eyes(TEXTURE_EMISSIVE);
            }
        });
    }

    @Override
    public MimicRenderState createRenderState() {
        return new MimicRenderState();
    }

    @Override
    public void extractRenderState(Mimic mimic, MimicRenderState mimicRenderState, float particalTick) {
        super.extractRenderState(mimic, mimicRenderState, particalTick);
        mimicRenderState.spawnAnimationState = mimic.spawnAnimationState;
        mimicRenderState.attackAnimationState = mimic.attackAnimationState;
    }

    @Override
    public void render(Mimic subject, float yaw, float partial, PoseStack poseStack, MultiBufferSource buffers, int light) {
        super.render(subject, yaw, partial, poseStack, buffers, light);

        if (subject.deathTime <= 0.0F) {
            poseStack.pushPose();
            poseStack.scale(0.45F, 0.45F, 0.45F);
            poseStack.translate(0.0F, 2.25F, 0.0F);
            poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
            var pose = poseStack.last();
        var vertexConsumer = buffers.getBuffer(RenderType.entityCutout(TEXTURE_EYE));

                vertex(vertexConsumer, pose, light, -0.5F, -0.5F, 0, 1);
                vertex(vertexConsumer, pose, light, 0.5F, -0.5F, 1, 1);
                vertex(vertexConsumer, pose, light, 0.5F, 0.5F, 1, 0);
                vertex(vertexConsumer, pose, light, -0.5F, 0.5F, 0, 0);

            poseStack.popPose();
        }
    }

    private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, int packedLight, float x, float y, int u, int v) {
        consumer.vertex(pose.pose(), x, y, 0.0F)
                .color(-1)
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(packedLight)
                .normal(pose.normal(), 0.0F, 1.0F, 0.0F).endVertex();
    }

    @Override
    public ResourceLocation getTextureLocation(MimicRenderState Mimic) {
        return TEXTURE;
    }
}
