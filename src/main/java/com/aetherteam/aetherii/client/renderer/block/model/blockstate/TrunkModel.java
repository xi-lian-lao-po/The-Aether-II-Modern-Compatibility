package com.aetherteam.aetherii.client.renderer.block.model.blockstate;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.block.natural.TrunkBlock;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.Variant;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.WallSide;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.IDynamicBakedModel;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import net.neoforged.neoforge.client.model.geometry.IGeometryBakingContext;
import net.neoforged.neoforge.client.model.geometry.IUnbakedGeometry;

public final class TrunkModel extends BakedModelWrapper<BakedModel> implements IDynamicBakedModel {
    private static final ModelProperty<List<BakedModel>> CORNERS = new ModelProperty<>();
    private final Map<Holder, BakedModel> connections;

    private TrunkModel(Map<Holder, BakedModel> connections) {
        super(connections.values().iterator().next());
        this.connections = Map.copyOf(connections);
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
        var parts = new ArrayList<BakedModel>(4);
        TrunkBlock.getCornerProperties(level, pos).forEach((name, height) -> {
            var part = connections.get(new Holder(name, height));
            if (part != null) parts.add(part);
        });
        return data.derive().with(CORNERS, List.copyOf(parts)).build();
    }

    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction face, RandomSource random) {
        return getQuads(state, face, random, ModelData.EMPTY, null);
    }

    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction face, RandomSource random, ModelData data, RenderType layer) {
        var parts = data.get(CORNERS);
        if (parts == null || parts.isEmpty()) return List.of();
        var result = new ArrayList<BakedQuad>();
        for (var part : parts) result.addAll(part.getQuads(state, face, random, data, layer));
        return result;
    }

    public record Holder(String name, WallSide value) {}

    public record Unbaked(ResourceLocation corner, ResourceLocation cornerTall) implements IUnbakedGeometry<Unbaked> {
        public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "trunk_corners");

        @Override
        public void resolveParents(Function<ResourceLocation, UnbakedModel> models, IGeometryBakingContext context) {
            models.apply(corner).resolveParents(models);
            models.apply(cornerTall).resolveParents(models);
        }

        @Override
        public BakedModel bake(IGeometryBakingContext context, ModelBaker baker, Function<Material, TextureAtlasSprite> sprites,
                                ModelState state, ItemOverrides overrides) {
            Map<Holder, BakedModel> parts = new HashMap<>();
            String[] names = {"northwest_connection", "northeast_connection", "southeast_connection", "southwest_connection"};
            for (int i = 0; i < names.length; i++) {
                var rotation = BlockModelRotation.by(0, i * 90).getRotation();
                for (WallSide height : List.of(WallSide.LOW, WallSide.TALL)) {
                    ResourceLocation id = height == WallSide.LOW ? corner : cornerTall;
                    parts.put(new Holder(names[i], height), baker.bake(id, new Variant(id, rotation, true, 1), sprites));
                }
            }
            return new TrunkModel(parts);
        }
    }
}
