package com.aetherteam.aetherii.client.renderer.entity.layers;

import com.aetherteam.aetherii.client.AetherIIColorResolvers.ARGB;

import com.aetherteam.aetherii.client.renderer.entity.model.FrameModel;
import com.aetherteam.aetherii.client.renderer.entity.model.QuadrupedWingsModel;
import com.aetherteam.aetherii.client.renderer.entity.state.WingEntityRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;

public class QuadrupedWingsLayer<T extends net.minecraft.world.entity.Mob, M extends FrameModel<T, WingEntityRenderState>> extends RenderLayer<T, M> {
    private final ResourceLocation resourceLocation;
    private final QuadrupedWingsModel<T> wings;

    public QuadrupedWingsLayer(RenderLayerParent<T, M> entityRenderer, QuadrupedWingsModel<T> wingsModel, ResourceLocation resourceLocation) {
        super(entityRenderer);
        this.wings = wingsModel;
        this.resourceLocation = resourceLocation;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffers, int packedLight, T subject,
                       float swing, float amount, float partial, float age, float v, float v1) {
        WingEntityRenderState entity = getParentModel().frame();
        if (!entity.isInvisible) {
            poseStack.pushPose();
            if (entity.isBaby) {
                poseStack.scale(0.5F, 0.5F, 0.5F);
                poseStack.translate(0.0F, 1.5F, 0.0F);
            }
            this.wings.setupAnim(entity);

            this.wings.root().render(poseStack, buffers.getBuffer(RenderType.entityCutout(this.resourceLocation)), packedLight, LivingEntityRenderer.getOverlayCoords(subject, 0.0F), ARGB.redFloat(-1), ARGB.greenFloat(-1), ARGB.blueFloat(-1), ARGB.alphaFloat(-1));
            poseStack.popPose();
        }
    }
}
