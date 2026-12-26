package com.aetherteam.aetherii.client.renderer.entity.layers;

import com.aetherteam.aetherii.client.AetherIIColorResolvers.ARGB;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.client.renderer.entity.model.SheepuffModel;
import com.aetherteam.aetherii.client.renderer.entity.state.SheepuffRenderState;
import com.aetherteam.aetherii.entity.passive.Sheepuff;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;

public class SheepuffWoolLayer extends RenderLayer<Sheepuff, SheepuffModel> {
    private static final ResourceLocation SHEEPUFF_WOOL_TEXTURE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/mobs/sheepuff/sheepuff_wool.png");

    public SheepuffWoolLayer(RenderLayerParent<Sheepuff, SheepuffModel> entityRenderer) {
        super(entityRenderer);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffers, int packedLight, Sheepuff subject,
                       float swing, float amount, float partial, float age, float v, float v1) {
        SheepuffRenderState sheepuff = getParentModel().frame();
        if (!sheepuff.isSheared) {
            if (sheepuff.isInvisible) {
                if (sheepuff.appearsGlowing()) {
                    this.getParentModel().root().render(poseStack, buffers.getBuffer(RenderType.outline(SHEEPUFF_WOOL_TEXTURE)), packedLight, LivingEntityRenderer.getOverlayCoords(subject, 0.0F), ARGB.redFloat(-16777216), ARGB.greenFloat(-16777216), ARGB.blueFloat(-16777216), ARGB.alphaFloat(-16777216));
                }
            } else {
                getParentModel().root().render(poseStack, buffers.getBuffer(RenderType.entityCutoutNoCull(SHEEPUFF_WOOL_TEXTURE)), packedLight, LivingEntityRenderer.getOverlayCoords(subject, 0), ARGB.redFloat(sheepuff.woolColor), ARGB.greenFloat(sheepuff.woolColor), ARGB.blueFloat(sheepuff.woolColor), ARGB.alphaFloat(sheepuff.woolColor));
            }
        }
    }
}
