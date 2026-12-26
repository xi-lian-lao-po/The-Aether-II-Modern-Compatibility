package com.aetherteam.aetherii.client.renderer.entity;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.client.renderer.AetherIIModelLayers;
import com.aetherteam.aetherii.client.renderer.entity.model.ZephyrModel;
import com.aetherteam.aetherii.client.renderer.entity.state.ZephyrRenderState;
import com.aetherteam.aetherii.entity.monster.Zephyr;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class ZephyrRenderer extends FrameMobRenderer<Zephyr, ZephyrRenderState, ZephyrModel> {
    private static final ResourceLocation ZEPHYR_TEXTURE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/mobs/zephyr/zephyr.png");

    public ZephyrRenderer(EntityRendererProvider.Context context) {
        super(context, new ZephyrModel(context.bakeLayer(AetherIIModelLayers.ZEPHYR)), 0.5F);
    }

    @Override
    public ZephyrRenderState createRenderState() {
        return new ZephyrRenderState();
    }

    @Override
    public void extractRenderState(Zephyr zephyr, ZephyrRenderState renderState, float p_361157_) {
        super.extractRenderState(zephyr, renderState, p_361157_);
        renderState.blowAnimationState = zephyr.blowAnimationState;
        renderState.webAnimationState = zephyr.webAnimationState;
    }

    @Override
    protected void scale(Zephyr subject, PoseStack poseStack, float partial) {
        ZephyrRenderState zephyr = model.frame();
        poseStack.scale(1.8F, 1.8F, 1.8F);

    }

    @Override
    public ResourceLocation getTextureLocation(ZephyrRenderState renderState) {
        return ZEPHYR_TEXTURE;
    }
}
