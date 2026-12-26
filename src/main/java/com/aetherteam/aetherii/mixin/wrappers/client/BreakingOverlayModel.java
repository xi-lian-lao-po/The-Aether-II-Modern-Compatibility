package com.aetherteam.aetherii.mixin.wrappers.client;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;

import java.util.List;

public final class BreakingOverlayModel extends BakedModelWrapper<BakedModel> {
    public BreakingOverlayModel(BakedModel model) { super(model); }

    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource random, ModelData data, RenderType layer) {
        List<BakedQuad> quads = super.getQuads(state, side, random, data, layer);
        return quads.isEmpty() ? quads : List.of(quads.getLast());
    }

    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource random) {
        return getQuads(state, side, random, ModelData.EMPTY, null);
    }
}
