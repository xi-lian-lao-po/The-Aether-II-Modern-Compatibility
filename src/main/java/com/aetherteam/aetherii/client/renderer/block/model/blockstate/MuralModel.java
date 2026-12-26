package com.aetherteam.aetherii.client.renderer.block.model.blockstate;

import com.aetherteam.aetherii.blockentity.MuralBlockEntity.MuralData;
import com.aetherteam.aetherii.blockentity.MuralSection;
import com.aetherteam.aetherii.client.AetherIIAtlases;
import com.aetherteam.aetherii.client.renderer.block.model.part.AOModelPart;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.IQuadTransformer;
import net.minecraftforge.client.model.data.ModelData;

public class MuralModel extends BakedModelWrapper<BakedModel> {
    private record Key(MuralSection section, BakedQuad original) {}
    private final Map<Key, BakedQuad> faces = new ConcurrentHashMap<>();

    public MuralModel(BakedModel model) {
        super(model);
    }

    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction face, RandomSource random, ModelData data, RenderType layer) {
        var quads = originalModel.getQuads(state, face, random, data, layer);
        MuralData mural = data.get(MuralData.PROPERTY);
        if (mural == null || face != mural.facing()) return quads;
        return quads.stream().map(q -> faces.computeIfAbsent(new Key(mural.section(), q),
                key -> rebakeQuad(key.section(), key.original()))).toList();
    }

    public static BakedQuad rebakeQuad(MuralSection section, BakedQuad quad) {
        var material = AetherIIAtlases.MURAL_MATERIALS.get(section);
        if (material == null) return quad;
        var sprite = material.sprite();
        int[] vertices = quad.getVertices().clone();
        // 旧版精灵按十六个纹素定位，偏移和右下边界使用相同的单位。
        float inset = sprite.uvShrinkRatio() * 8F;
        for (int i = 0; i < 4; i++) {
            int index = i * IQuadTransformer.STRIDE + IQuadTransformer.UV0;
            vertices[index] = Float.floatToRawIntBits(sprite.getU(i < 2 ? inset : 16F - inset));
            vertices[index + 1] = Float.floatToRawIntBits(sprite.getV(i == 0 || i == 3 ? inset : 16F - inset));
        }
        return AOModelPart.copy(quad, vertices, sprite, quad.getTintIndex());
    }
}
