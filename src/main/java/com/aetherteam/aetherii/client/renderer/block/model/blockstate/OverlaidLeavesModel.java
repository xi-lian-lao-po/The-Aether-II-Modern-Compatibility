package com.aetherteam.aetherii.client.renderer.block.model.blockstate;

import com.aetherteam.aetherii.block.natural.AetherLeavesBlock;
import java.util.List;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;

public class OverlaidLeavesModel extends BreakingFixModel {
    private static final ModelProperty<Integer> MATCH = new ModelProperty<>();

    public OverlaidLeavesModel(BakedModel model) {
        super(model);
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData input) {
        int mask = 0;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockState neighbor = level.getBlockState(pos.relative(side));
            if (neighbor.getBlock() instanceof AetherLeavesBlock
                    && neighbor.getValue(AetherLeavesBlock.SNOWY).equals(state.getValue(AetherLeavesBlock.SNOWY))
                    && neighbor.getValue(AetherLeavesBlock.MOSSY).equals(state.getValue(AetherLeavesBlock.MOSSY))) {
                mask |= 1 << side.ordinal();
            }
        }
        return super.getModelData(level, pos, state, input).derive().with(MATCH, mask).build();
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource random, ModelData data) {
        return ChunkRenderTypeSet.of(ItemBlockRenderTypes.getChunkRenderType(state), RenderType.cutout());
    }

    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction face, RandomSource random, ModelData data, RenderType layer) {
        if (layer == null || state == null) return super.getQuads(state, face, random, data, layer);
        var all = originalModel.getQuads(state, face, random, data, null);
        boolean base = layer == ItemBlockRenderTypes.getChunkRenderType(state);
        boolean overlay = layer == RenderType.cutout();
        if (face != null && face.getAxis().isHorizontal() && all.size() >= 3) {
            Integer mask = data.get(MATCH);
            if (mask != null && (mask & (1 << face.ordinal())) != 0) return base ? List.of(all.get(1)) : List.of();
            return select(all, 2, base, overlay);
        }
        if (face == Direction.UP && all.size() >= 2) return select(all, 1, base, overlay);
        return base ? all : List.of();
    }

    private static List<BakedQuad> select(List<BakedQuad> all, int index, boolean base, boolean overlay) {
        if (base && overlay) return List.of(all.getFirst(), all.get(index));
        if (base) return List.of(all.getFirst());
        return overlay ? List.of(all.get(index)) : List.of();
    }
}
