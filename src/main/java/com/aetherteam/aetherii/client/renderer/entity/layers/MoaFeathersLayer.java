package com.aetherteam.aetherii.client.renderer.entity.layers;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.client.AetherIIAtlases;
import com.aetherteam.aetherii.client.renderer.AetherIIRenderTypes;
import com.aetherteam.aetherii.client.renderer.entity.model.FrameModel;
import com.aetherteam.aetherii.client.renderer.entity.state.MoaRenderState;
import com.aetherteam.aetherii.entity.passive.Moa;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor.ARGB32;

public class MoaFeathersLayer extends RenderLayer<Moa, FrameModel<Moa, MoaRenderState>> {

    public MoaFeathersLayer(RenderLayerParent<Moa, FrameModel<Moa, MoaRenderState>> renderer, EntityRendererProvider.Context context) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffers, int packedLight, Moa subject,
                       float swing, float amount, float partial, float age, float v, float v1) {
        MoaRenderState moa = getParentModel().frame();
        if (!moa.isInvisible && !moa.hasSpecialTexture()) {
            String name = moa.isBaby ? "moa_baby_feather" : "moa_feather";
            ResourceLocation texture = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "entity/mobs/moa/" + name + "_" + moa.featherShape + "_" + moa.featherColor);
            float opacity = moa.opacity;

            this.getParentModel().root().render(poseStack, new Material(AetherIIAtlases.MOA_FEATHER_SHEET, texture).buffer(buffers, AetherIIRenderTypes::entityDitherNoCull), packedLight, LivingEntityRenderer.getOverlayCoords(subject, 0.0F), ARGB32.colorFromFloat(opacity, 1.0F, 1.0F, 1.0F));
        }
    }
}
