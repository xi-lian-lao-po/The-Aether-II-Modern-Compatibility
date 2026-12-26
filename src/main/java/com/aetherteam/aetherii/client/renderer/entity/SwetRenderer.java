package com.aetherteam.aetherii.client.renderer.entity;

import com.aetherteam.aetherii.client.renderer.entity.model.SwetModel;
import com.aetherteam.aetherii.client.renderer.entity.state.SwetRenderState;
import com.aetherteam.aetherii.entity.monster.Swet;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;

public abstract class SwetRenderer extends FrameMobRenderer<Swet, SwetRenderState, SwetModel> {
    public SwetRenderer(EntityRendererProvider.Context context, SwetModel model) {
        super(context, model, 0.3F);
    }

    @Override
    public SwetRenderState createRenderState() {
        return new SwetRenderState();
    }

    @Override
    public void extractRenderState(Swet entity, SwetRenderState renderState, float partialTick) {
        super.extractRenderState(entity, renderState, partialTick);
        renderState.jumpAnimationState = entity.jumpAnimationState;
        renderState.groundAnimationState = entity.groundAnimationState;
        renderState.swetScale = entity.getSwetScale();
    }

    @Override
    protected void scale(Swet subject, PoseStack poseStack, float partial) {
        SwetRenderState renderState = model.frame();
        float minScale = 0.6F;
        float defaultScale = 0.95F;
        float currentScale = renderState.swetScale;
        float scaleRange = defaultScale - minScale;
        float scaleDiff = defaultScale - currentScale;

        poseStack.translate(0.0F, Mth.clamp((scaleDiff / scaleRange), 0.0F, 0.2F), 0.0F);

        super.scale(subject, poseStack, partial);
    }
}
