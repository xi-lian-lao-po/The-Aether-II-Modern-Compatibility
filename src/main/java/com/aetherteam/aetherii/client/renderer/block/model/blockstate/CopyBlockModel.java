package com.aetherteam.aetherii.client.renderer.block.model.blockstate;

import com.aetherteam.aetherii.blockentity.CopyBlockEntity.CopyData;
import com.aetherteam.aetherii.client.renderer.block.model.part.AOModelPart;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.IQuadTransformer;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;

public class CopyBlockModel extends BakedModelWrapper<BakedModel> {
    private static final ModelProperty<ModelData> TARGET = new ModelProperty<>();

    public CopyBlockModel(BakedModel model) {
        super(model);
    }

    private static BakedModel copied(CopyData copy) {
        if (copy == null || copy.state() == null) return null;
        BakedModel model = Minecraft.getInstance().getBlockRenderer().getBlockModel(copy.state());
        return model instanceof CopyBlockModel ? null : model;
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
        CopyData copy = data.get(CopyData.PROPERTY);
        BakedModel model = copied(copy);
        if (model == null) return data;
        return data.derive().with(TARGET, model.getModelData(level, pos, copy.state(), data)).build();
    }

    private static ModelData target(ModelData data) {
        return data.has(TARGET) ? data.get(TARGET) : data;
    }

    @Override
    public TextureAtlasSprite getParticleIcon(ModelData data) {
        BakedModel model = copied(data.get(CopyData.PROPERTY));
        return model == null ? super.getParticleIcon(data) : model.getParticleIcon(target(data));
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource random, ModelData data) {
        return ChunkRenderTypeSet.of(RenderType.solid(), RenderType.cutout());
    }

    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction face, RandomSource random, ModelData data, RenderType layer) {
        CopyData copy = data.get(CopyData.PROPERTY);
        BakedModel model = copied(copy);
        if (model == null) return List.of();
        var inner = target(data);
        var result = new ArrayList<BakedQuad>();
        if (model instanceof BreakingFixModel && layer != null) {
            for (var pass : model.getRenderTypes(copy.state(), random, inner)) {
                collectCopyParts(model.getQuads(copy.state(), face, random, inner, pass), result, layer);
            }
        } else {
            collectCopyParts(model.getQuads(copy.state(), face, random, inner, null), result, layer);
        }
        return result;
    }

    public static void collectCopyParts(List<BakedQuad> source, List<BakedQuad> result, RenderType layer) {
        for (var quad : source) {
            int[] vertices = quad.getVertices();
            boolean lit = false;
            for (int i = IQuadTransformer.UV2; i < vertices.length; i += IQuadTransformer.STRIDE) {
                lit |= vertices[i] != 0;
            }
            if (layer != null && layer != (lit ? RenderType.cutout() : RenderType.solid())) continue;
            int[] copy = vertices.clone();
            for (int i = IQuadTransformer.COLOR; i < copy.length; i += IQuadTransformer.STRIDE) copy[i] = 0xffbebebe;
            result.add(AOModelPart.copy(quad, copy, quad.getSprite(), 0));
        }
    }
}
