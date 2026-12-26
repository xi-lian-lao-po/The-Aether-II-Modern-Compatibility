package com.aetherteam.aetherii.client.renderer.entity.layers;

import com.aetherteam.aetherii.client.AetherIIColorResolvers.ARGB;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.client.renderer.AetherIIModelLayers;
import com.aetherteam.aetherii.client.renderer.AetherIIRenderTypes;
import com.aetherteam.aetherii.client.renderer.entity.AerbunnyRenderer;
import com.aetherteam.aetherii.client.renderer.entity.model.AerbunnyModel;
import com.aetherteam.aetherii.client.renderer.entity.state.AerbunnyRenderState;
import com.aetherteam.aetherii.entity.passive.Aerbunny;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class AerbunnyCollarLayer extends RenderLayer<Aerbunny, AerbunnyModel> {
    private static final ResourceLocation COLLAR_LOCATION = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/mobs/aerbunny/aerbunny_collar.png");
    private final AerbunnyModel model;

    public AerbunnyCollarLayer(RenderLayerParent<Aerbunny, AerbunnyModel> renderer, EntityModelSet modelSet) {
        super(renderer);
        this.model = new AerbunnyModel(modelSet.bakeLayer(AetherIIModelLayers.AERBUNNY_COLLAR));
    }

    public void render(PoseStack poseStack, MultiBufferSource buffers, int lightCoords, Aerbunny subject,
                       float swing, float amount, float partial, float age, float yRot, float xRot_) {
        AerbunnyRenderState renderState = getParentModel().frame();
        int color = getColor(renderState);
        if (!renderState.isInvisible && renderState.tame) {
            this.model.setupAnim(renderState);
            this.getParentModel().root().render(poseStack, buffers.getBuffer(AetherIIRenderTypes.entityDitherNoCull(COLLAR_LOCATION)), lightCoords, OverlayTexture.NO_OVERLAY, ARGB.redFloat(color), ARGB.greenFloat(color), ARGB.blueFloat(color), ARGB.alphaFloat(color));
        }

    }

    protected int getColor(AerbunnyRenderState renderState) {
        float[] rgb = renderState.collarColor.getTextureDiffuseColors();
        int color = ARGB.colorFromFloat(1, rgb[0], rgb[1], rgb[2]);
        float opacity = AerbunnyRenderer.calculateOpacity(renderState);
        if (opacity < 1.0F) {
            return ((int)(opacity * 255) << 24) | (color & 0xffffff);
        }
        return color;
    }
}
