package com.aetherteam.aetherii.client.renderer.entity;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.client.renderer.AetherIIModelLayers;
import com.aetherteam.aetherii.client.renderer.entity.model.CarrionSproutModel;
import com.aetherteam.aetherii.client.renderer.entity.state.CarrionSproutRenderState;
import com.aetherteam.aetherii.entity.monster.CarrionSprout;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class CarrionSproutRenderer extends FrameMobRenderer<CarrionSprout, CarrionSproutRenderState, CarrionSproutModel> {
    private static final ResourceLocation CARRION_SPROUT_TEXTURE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/mobs/carrion_sprout/carrion_sprout.png");

    public CarrionSproutRenderer(EntityRendererProvider.Context context) {
        super(context, new CarrionSproutModel(context.bakeLayer(AetherIIModelLayers.CARRION_SPROUT)), 0.3F);
    }

    @Override
    public CarrionSproutRenderState createRenderState() {
        return new CarrionSproutRenderState();
    }

    @Override
    public void extractRenderState(CarrionSprout aechorPlant, CarrionSproutRenderState aechorPlantRenderState, float p_361157_) {
        super.extractRenderState(aechorPlant, aechorPlantRenderState, p_361157_);
        aechorPlantRenderState.trapActivateAnimationState = aechorPlant.trapActiveAnimationState;
        aechorPlantRenderState.trapDeactivateAnimationState = aechorPlant.trapDeactiveAnimationState;
    }

    @Override
    protected void scale(CarrionSprout subject, PoseStack poseStack, float partial) {
        CarrionSproutRenderState aechorPlant = model.frame();

    }

    @Override
    public ResourceLocation getTextureLocation(CarrionSproutRenderState renderState) {
        return CARRION_SPROUT_TEXTURE;
    }
}
