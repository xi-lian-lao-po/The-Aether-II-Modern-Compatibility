package com.aetherteam.aetherii.client.renderer.block.model.blockstate;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.common.util.TriState;

public class AmbientOcclusionLightModel extends BakedModelWrapper<BakedModel> {
    public AmbientOcclusionLightModel(BakedModel model) {
        super(model);
    }

    @Override
    public boolean useAmbientOcclusion() {
        return true;
    }

    @Override
    public TriState useAmbientOcclusion(BlockState state, ModelData data, RenderType layer) {
        return TriState.TRUE;
    }
}
