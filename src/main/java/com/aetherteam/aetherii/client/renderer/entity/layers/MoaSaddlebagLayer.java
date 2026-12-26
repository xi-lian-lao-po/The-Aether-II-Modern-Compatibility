package com.aetherteam.aetherii.client.renderer.entity.layers;

import com.aetherteam.aetherii.client.AetherIIColorResolvers.ARGB;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.client.renderer.AetherIIModelLayers;
import com.aetherteam.aetherii.client.renderer.AetherIIRenderTypes;
import com.aetherteam.aetherii.client.renderer.entity.model.FrameModel;
import com.aetherteam.aetherii.client.renderer.entity.model.MoaLargeSaddlebagModel;
import com.aetherteam.aetherii.client.renderer.entity.model.MoaSaddlebagModel;
import com.aetherteam.aetherii.client.renderer.entity.state.MoaRenderState;
import com.aetherteam.aetherii.entity.passive.Moa;
import com.aetherteam.aetherii.item.AetherIIItems;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class MoaSaddlebagLayer extends RenderLayer<Moa, FrameModel<Moa, MoaRenderState>> {
    private static final ResourceLocation SADDLEBAG_TEXTURE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/mobs/moa/saddlebag/moa_saddlebag.png");
    private static final ResourceLocation LARGE_SADDLEBAG_TEXTURE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/mobs/moa/saddlebag/moa_saddlebag_large.png");

    private final MoaSaddlebagModel saddlebag;
    private final MoaLargeSaddlebagModel largeSaddlebag;

    public MoaSaddlebagLayer(RenderLayerParent<Moa, FrameModel<Moa, MoaRenderState>> renderer, EntityModelSet modelSet) {
        super(renderer);
        this.saddlebag = new MoaSaddlebagModel(modelSet.bakeLayer(AetherIIModelLayers.MOA_SADDLEBAG));
        this.largeSaddlebag = new MoaLargeSaddlebagModel(modelSet.bakeLayer(AetherIIModelLayers.MOA_LARGE_SADDLEBAG));
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffers, int packedLight, Moa subject,
                       float swing, float amount, float partial, float age, float v, float v1) {
        MoaRenderState moa = getParentModel().frame();
        if (!moa.isInvisible) {
            float opacity = moa.opacity;
            int color = ARGB.colorFromFloat(opacity, 1.0F, 1.0F, 1.0F);

            if (moa.saddlebag.is(AetherIIItems.MOA_SADDLEBAG.get())) {
                this.saddlebag.setupAnim(moa);
                this.saddlebag.root().render(poseStack, buffers.getBuffer(AetherIIRenderTypes.entityDitherNoCull(SADDLEBAG_TEXTURE)), packedLight, OverlayTexture.NO_OVERLAY, ARGB.redFloat(color), ARGB.greenFloat(color), ARGB.blueFloat(color), ARGB.alphaFloat(color));
            } else if (moa.saddlebag.is(AetherIIItems.LARGE_MOA_SADDLEBAG.get())) {
                this.largeSaddlebag.setupAnim(moa);
                this.largeSaddlebag.root().render(poseStack, buffers.getBuffer(AetherIIRenderTypes.entityDitherNoCull(LARGE_SADDLEBAG_TEXTURE)), packedLight, OverlayTexture.NO_OVERLAY, ARGB.redFloat(color), ARGB.greenFloat(color), ARGB.blueFloat(color), ARGB.alphaFloat(color));
            }
        }
    }
}
