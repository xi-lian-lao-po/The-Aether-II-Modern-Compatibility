package com.aetherteam.aetherii.client.renderer.entity.layers;

import com.aetherteam.aetherii.client.AetherIIColorResolvers.ARGB;

import com.aetherteam.aetherii.client.renderer.entity.model.GlitterwingModel;
import com.aetherteam.aetherii.client.renderer.entity.state.GlitterwingRenderState;
import com.aetherteam.aetherii.entity.passive.Glitterwing;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class GlitterwingGlowLayer extends RenderLayer<Glitterwing, GlitterwingModel> {
    public GlitterwingGlowLayer(RenderLayerParent<Glitterwing, GlitterwingModel> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffers, int i, Glitterwing subject,
                       float swing, float amount, float partial, float age, float v, float v1) {
        GlitterwingRenderState glitterwingRenderState = getParentModel().frame();
        ResourceLocation emissiveTexture = glitterwingRenderState.emissiveTexture;
        if (emissiveTexture != null) {
            RenderType renderType = RenderType.eyes(emissiveTexture);
            this.getParentModel().root().render(poseStack, buffers.getBuffer(renderType), i, OverlayTexture.NO_OVERLAY, ARGB.redFloat(-1), ARGB.greenFloat(-1), ARGB.blueFloat(-1), ARGB.alphaFloat(-1));
        }
    }
}
