package com.aetherteam.aetherii.client.renderer.entity;

import com.aetherteam.aetherii.client.renderer.entity.model.FrameModel;
import com.aetherteam.aetherii.client.renderer.entity.state.EntityFrame;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;

public abstract class FrameMobRenderer<T extends Mob, S extends EntityFrame, M extends FrameModel<T, S>> extends MobRenderer<T, M> {
    protected FrameMobRenderer(EntityRendererProvider.Context context, M model, float radius) {
        super(context, model, radius);
    }

    public abstract S createRenderState();
    public abstract ResourceLocation getTextureLocation(S frame);

    public void extractRenderState(T entity, S state, float partial) {
        state.isBaby = entity.isBaby();
        state.ageScale = entity.getAgeScale();
        state.deathTime = entity.deathTime > 0 ? entity.deathTime + partial : 0;
        state.pose = entity.getPose();
        state.bodyRot = Mth.rotLerp(partial, entity.yBodyRotO, entity.yBodyRot);
        state.xRot = entity.getViewXRot(partial);
    }

    protected M getModel(S state) {
        return model;
    }

    protected int getModelTint(S state) {
        return -1;
    }

    @Override
    public final ResourceLocation getTextureLocation(T entity) {
        S frame = model.frame();
        if (frame == null || frame.entity != entity) {
            frame = createRenderState();
            frame.capture(entity, 0, 0);
            extractRenderState(entity, frame, 0);
        }
        return getTextureLocation(frame);
    }

    @Override
    public void render(T entity, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        S state = createRenderState();
        state.capture(entity, partial, light);
        extractRenderState(entity, state, partial);
        M previous = model;
        model = getModel(state);
        S outer = model.frame();
        model.bind(state, getModelTint(state));
        try {
            super.render(entity, yaw, partial, pose, buffers, light);
        } finally {
            model.bind(outer, outer == null ? -1 : getModelTint(outer));
            model = previous;
        }
    }
}
