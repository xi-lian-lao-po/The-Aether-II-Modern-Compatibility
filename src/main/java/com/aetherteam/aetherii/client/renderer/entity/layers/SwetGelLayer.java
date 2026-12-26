package com.aetherteam.aetherii.client.renderer.entity.layers;

import com.aetherteam.aetherii.client.AetherIIColorResolvers.ARGB;

import com.aetherteam.aetherii.client.renderer.entity.model.SwetModel;
import com.aetherteam.aetherii.client.renderer.entity.state.SwetRenderState;
import com.aetherteam.aetherii.entity.monster.Swet;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public abstract class SwetGelLayer extends RenderLayer<Swet, SwetModel> {
    private final SwetModel model;

    public SwetGelLayer(RenderLayerParent<Swet, SwetModel> renderer, EntityModelSet modelSet, SwetModel model) {
        super(renderer);
        this.model = model;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffers, int i, Swet subject,
                       float swing, float amount, float partial, float age, float v, float v1) {
        SwetRenderState swetRenderState = getParentModel().frame();
        boolean flag = swetRenderState.appearsGlowing() && swetRenderState.isInvisible;
        if (!swetRenderState.isInvisible || flag) {
            this.model.setupAnim(swetRenderState);
            RenderType renderType = flag
                    ? RenderType.outline(this.getTextureLocation(swetRenderState))
                    : RenderType.entityTranslucent(this.getTextureLocation(swetRenderState));
            this.model.root().render(poseStack, buffers.getBuffer(renderType), swetRenderState.lightCoords, OverlayTexture.NO_OVERLAY, ARGB.redFloat(-1), ARGB.greenFloat(-1), ARGB.blueFloat(-1), ARGB.alphaFloat(-1));
        }
    }

    public abstract ResourceLocation getTextureLocation(SwetRenderState swetRenderState);
}
