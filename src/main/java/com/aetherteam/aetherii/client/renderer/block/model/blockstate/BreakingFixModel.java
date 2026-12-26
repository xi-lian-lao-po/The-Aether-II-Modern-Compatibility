package com.aetherteam.aetherii.client.renderer.block.model.blockstate;

import java.util.List;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;

public class BreakingFixModel extends BakedModelWrapper<BakedModel> {
    private static final ModelProperty<Boolean> IN_WORLD = new ModelProperty<>();

    public BreakingFixModel(BakedModel model) {
        super(model);
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
        return super.getModelData(level, pos, state, data).derive().with(IN_WORLD, true).build();
    }

    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction face, RandomSource random, ModelData data, RenderType layer) {
        var quads = originalModel.getQuads(state, face, random, data, layer);
        // 原版破坏贴图在世界内以空渲染类型请求所有面，只保留最外层。
        if (layer == null && data.has(IN_WORLD) && quads.size() > 1) return List.of(quads.getLast());
        return quads;
    }
}
