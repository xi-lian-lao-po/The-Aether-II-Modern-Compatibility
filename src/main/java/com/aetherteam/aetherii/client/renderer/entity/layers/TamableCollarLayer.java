package com.aetherteam.aetherii.client.renderer.entity.layers;

import com.aetherteam.aetherii.client.AetherIIColorResolvers.ARGB;

import com.aetherteam.aetherii.client.renderer.entity.model.FrameModel;
import com.aetherteam.aetherii.client.renderer.entity.state.TamableRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;

public abstract class TamableCollarLayer<T extends net.minecraft.world.entity.Mob, S extends TamableRenderState, M extends FrameModel<T, S>> extends RenderLayer<T, M> {
    private final ResourceLocation collarLocation;
    private final M model;

    public TamableCollarLayer(RenderLayerParent<T, M> renderer, M model, ResourceLocation collarLocation) {
        super(renderer);
        this.collarLocation = collarLocation;
        this.model = model;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffers, int packedLight, T subject,
                       float swing, float amount, float partial, float age, float v, float v1) {
        S livingEntity = getParentModel().frame();
        if (livingEntity.tame && !livingEntity.isInvisible) {
            this.model.setupAnim(livingEntity);
            int color = this.getColor(livingEntity);
            this.model.root().render(poseStack, buffers.getBuffer(RenderType.entityCutoutNoCull(this.collarLocation)), packedLight, LivingEntityRenderer.getOverlayCoords(subject, 0), ARGB.redFloat(color), ARGB.greenFloat(color), ARGB.blueFloat(color), ARGB.alphaFloat(color));
        }
    }

    public abstract int getColor(S entity);
}
