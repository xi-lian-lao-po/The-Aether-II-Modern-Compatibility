package com.aetherteam.aetherii.client.renderer.entity.layers;

import com.aetherteam.aetherii.client.AetherIIColorResolvers.ARGB;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.client.renderer.entity.model.SentryGolemModel;
import com.aetherteam.aetherii.client.renderer.entity.state.SentryGolemRenderState;
import com.aetherteam.aetherii.entity.monster.dungeon.SentryGolem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class SentryGolemLayer extends EyesLayer<SentryGolem, SentryGolemModel> {
    private static final RenderType GLOW = RenderType.eyes(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/mobs/sentry_golem/sentry_golem_emissive.png"));
    private static final RenderType RANGED_GLOW = RenderType.eyes(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/mobs/sentry_golem/sentry_golem_ranged_emissive.png"));

    public SentryGolemLayer(RenderLayerParent<SentryGolem, SentryGolemModel> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffers, int p_434650_, SentryGolem subject,
                       float swing, float amount, float partial, float age, float p_433542_, float p_435619_) {
        SentryGolemRenderState sentry = getParentModel().frame();
        RenderType renderType = sentry.ranged ? RANGED_GLOW : GLOW;

        this.getParentModel().root().render(poseStack, buffers.getBuffer(renderType), 15728640, OverlayTexture.NO_OVERLAY, ARGB.redFloat(-1), ARGB.greenFloat(-1), ARGB.blueFloat(-1), ARGB.alphaFloat(-1));
    }

    @Override
    public RenderType renderType() {
        return GLOW;
    }
}
