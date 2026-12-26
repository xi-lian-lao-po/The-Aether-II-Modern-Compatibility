package com.aetherteam.aetherii.client.renderer.entity;

import com.aetherteam.aetherii.client.renderer.entity.model.FrameModel;
import com.aetherteam.aetherii.client.renderer.entity.state.EntityFrame;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

public abstract class MultiBabyModelRenderer<T extends Mob, S extends EntityFrame, M extends FrameModel<T, S>, MDefault extends M, MBaby extends M> extends FrameMobRenderer<T, S, M> {
    public MultiBabyModelRenderer(EntityRendererProvider.Context context, MDefault defaultModel, float shadowRadius) {
        super(context, defaultModel, shadowRadius);
    }

    public M getModel(S entity) {
        return entity.isBaby ? this.getBabyModel(entity) : this.getDefaultModel(entity);
    }

    public abstract MDefault getDefaultModel(S entity);

    public abstract MBaby getBabyModel(S entity);

    @Override
    public ResourceLocation getTextureLocation(S entity) {
        return entity.isBaby ? this.getBabyTexture(entity) : this.getDefaultTexture(entity);
    }

    public abstract ResourceLocation getDefaultTexture(S entity);

    public abstract ResourceLocation getBabyTexture(S entity);
}
