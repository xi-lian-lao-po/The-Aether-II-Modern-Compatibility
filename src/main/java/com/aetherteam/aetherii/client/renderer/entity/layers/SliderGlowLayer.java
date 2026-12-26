package com.aetherteam.aetherii.client.renderer.entity.layers;

import com.aetherteam.aetherii.client.AetherIIColorResolvers.ARGB;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.client.renderer.entity.model.SliderModel;
import com.aetherteam.aetherii.client.renderer.entity.state.SliderRenderState;
import com.aetherteam.aetherii.entity.monster.dungeon.boss.Slider;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class SliderGlowLayer extends EyesLayer<Slider, SliderModel> {
    private static final RenderType SLIDER_AWAKE_EMISSIVE = RenderType.eyes(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/mobs/slider/slider_awake_emissive.png"));
    private static final RenderType SLIDER_AWAKE_CRITICAL_EMISSIVE = RenderType.eyes(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/mobs/slider/slider_awake_critical_emissive.png"));

    public SliderGlowLayer(RenderLayerParent<Slider, SliderModel> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffers, int p_434650_, Slider subject,
                       float swing, float amount, float partial, float age, float p_433542_, float p_435619_) {
        SliderRenderState sliderRenderState = getParentModel().frame();
        if (sliderRenderState.awake) {
            this.getParentModel().root().render(poseStack, buffers.getBuffer(this.renderType(sliderRenderState)), 15728640, OverlayTexture.NO_OVERLAY, ARGB.redFloat(-1), ARGB.greenFloat(-1), ARGB.blueFloat(-1), ARGB.alphaFloat(-1));
        }
    }

    public RenderType renderType(SliderRenderState slider) {
        if (slider.critical) {
            return SLIDER_AWAKE_CRITICAL_EMISSIVE;
        }
        return this.renderType();
    }

    @Override
    public RenderType renderType() {
        return SLIDER_AWAKE_EMISSIVE;
    }
}
