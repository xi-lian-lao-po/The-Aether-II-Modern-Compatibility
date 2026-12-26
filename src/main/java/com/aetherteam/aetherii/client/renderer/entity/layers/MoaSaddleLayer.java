package com.aetherteam.aetherii.client.renderer.entity.layers;

import com.aetherteam.aetherii.client.AetherIIColorResolvers.ARGB;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.client.renderer.AetherIIModelLayers;
import com.aetherteam.aetherii.client.renderer.AetherIIRenderTypes;
import com.aetherteam.aetherii.client.renderer.entity.model.FrameModel;
import com.aetherteam.aetherii.client.renderer.entity.model.MoaSaddleModel;
import com.aetherteam.aetherii.client.renderer.entity.state.MoaRenderState;
import com.aetherteam.aetherii.entity.passive.Moa;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor.ARGB32;
import net.minecraft.world.item.ItemStack;

public class MoaSaddleLayer extends RenderLayer<Moa, FrameModel<Moa, MoaRenderState>> {
    private static final ResourceLocation SADDLE_TEXTURE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/mobs/moa/saddle/moa_saddle.png");
    private static final ResourceLocation SADDLE_OVERLAY_TEXTURE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/mobs/moa/saddle/moa_saddle_overlay.png");
    private final MoaSaddleModel saddle;

    public MoaSaddleLayer(RenderLayerParent<Moa, FrameModel<Moa, MoaRenderState>> renderer, EntityModelSet modelSet) {
        super(renderer);
        this.saddle = new MoaSaddleModel(modelSet.bakeLayer(AetherIIModelLayers.MOA_SADDLE));
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffers, int packedLight, Moa subject,
                       float swing, float amount, float partial, float age, float v, float v1) {
        MoaRenderState moa = getParentModel().frame();
        if (!moa.isInvisible && moa.isSaddled()) {
            this.saddle.setupAnim(moa);
            ItemStack saddle = moa.saddle;
            int colorRaw = com.aetherteam.aetherii.client.AetherIIClientExtensions.defaultDye(saddle);
            float opacity = moa.opacity;
            int baseColor = ARGB.colorFromFloat(opacity, ARGB32.red(colorRaw) / 255.0F, ARGB32.green(colorRaw) / 255.0F, ARGB32.blue(colorRaw) / 255.0F);
            int overlayColor = ARGB.colorFromFloat(opacity, 1.0F, 1.0F, 1.0F);

            this.saddle.root().render(poseStack, buffers.getBuffer(AetherIIRenderTypes.entityDitherNoCull(SADDLE_TEXTURE)), moa.lightCoords, OverlayTexture.NO_OVERLAY, ARGB.redFloat(baseColor), ARGB.greenFloat(baseColor), ARGB.blueFloat(baseColor), ARGB.alphaFloat(baseColor));
            this.saddle.root().render(poseStack, buffers.getBuffer(AetherIIRenderTypes.entityDitherNoCull(SADDLE_OVERLAY_TEXTURE)), moa.lightCoords, OverlayTexture.NO_OVERLAY, ARGB.redFloat(overlayColor), ARGB.greenFloat(overlayColor), ARGB.blueFloat(overlayColor), ARGB.alphaFloat(overlayColor));
        }
    }
}
