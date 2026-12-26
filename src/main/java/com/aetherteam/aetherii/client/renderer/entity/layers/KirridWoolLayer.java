package com.aetherteam.aetherii.client.renderer.entity.layers;

import com.aetherteam.aetherii.client.AetherIIColorResolvers.ARGB;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.client.renderer.entity.model.FrameModel;
import com.aetherteam.aetherii.client.renderer.entity.state.KirridRenderState;
import com.aetherteam.aetherii.entity.AetherIIEntityTypes;
import com.aetherteam.aetherii.entity.passive.Kirrid;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;

public class KirridWoolLayer extends RenderLayer<Kirrid, FrameModel<Kirrid, KirridRenderState>> {
    private static final ResourceLocation ARCTIC_KIRRID_WOOL_TEXTURE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/mobs/kirrid/arctic/kirrid_arctic_wool.png");
    private static final ResourceLocation ARCTIC_KIRRID_BABY_WOOL_TEXTURE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/mobs/kirrid/arctic/kirrid_arctic_baby_wool.png");
    private static final ResourceLocation HIGHFIELDS_KIRRID_WOOL_TEXTURE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/mobs/kirrid/highfields/kirrid_highfields_wool.png");
    private static final ResourceLocation HIGHFIELDS_KIRRID_BABY_WOOL_TEXTURE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/mobs/kirrid/highfields/kirrid_highfields_baby_wool.png");
    private static final ResourceLocation MAGNETIC_KIRRID_WOOL_TEXTURE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/mobs/kirrid/magnetic/kirrid_magnetic_wool.png");
    private static final ResourceLocation MAGNETIC_KIRRID_BABY_WOOL_TEXTURE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/mobs/kirrid/magnetic/kirrid_magnetic_baby_wool.png");

    public KirridWoolLayer(RenderLayerParent<Kirrid, FrameModel<Kirrid, KirridRenderState>> renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffers, int packedLight, Kirrid subject,
                       float swing, float amount, float partial, float age, float v, float v1) {
        KirridRenderState kirrid = getParentModel().frame();
        if (kirrid.isInvisible) {
            if (kirrid.appearsGlowing()) {
                this.getParentModel().root().render(poseStack, buffers.getBuffer(RenderType.outline(this.getTexture(kirrid))), packedLight, LivingEntityRenderer.getOverlayCoords(subject, 0.0F), ARGB.redFloat(-16777216), ARGB.greenFloat(-16777216), ARGB.blueFloat(-16777216), ARGB.alphaFloat(-16777216));
            }
        } else {
            kirrid.woolColor.ifPresent((woolColor) -> {
                this.getParentModel().root().render(poseStack, buffers.getBuffer(RenderType.entityCutoutNoCull(this.getTexture(kirrid))), packedLight, LivingEntityRenderer.getOverlayCoords(subject, 0), ARGB.redFloat(woolColor), ARGB.greenFloat(woolColor), ARGB.blueFloat(woolColor), ARGB.alphaFloat(woolColor));
            });
        }
    }

    private ResourceLocation getTexture(KirridRenderState kirrid) {
        if (kirrid.entityType == AetherIIEntityTypes.ARCTIC_KIRRID.get()) {
            return kirrid.isBaby ? ARCTIC_KIRRID_BABY_WOOL_TEXTURE : ARCTIC_KIRRID_WOOL_TEXTURE;
        } else if (kirrid.entityType == AetherIIEntityTypes.MAGNETIC_KIRRID.get()) {
            return kirrid.isBaby ? MAGNETIC_KIRRID_BABY_WOOL_TEXTURE : MAGNETIC_KIRRID_WOOL_TEXTURE;
        } else {
            return kirrid.isBaby ? HIGHFIELDS_KIRRID_BABY_WOOL_TEXTURE : HIGHFIELDS_KIRRID_WOOL_TEXTURE;
        }
    }
}
