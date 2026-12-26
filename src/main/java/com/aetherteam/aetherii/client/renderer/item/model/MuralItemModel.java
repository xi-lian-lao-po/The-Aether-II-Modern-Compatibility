package com.aetherteam.aetherii.client.renderer.item.model;

import com.aetherteam.aetherii.client.AetherIIClientExtensions.ClientComponents;

import com.aetherteam.aetherii.client.AetherIIAtlases;
import com.aetherteam.aetherii.client.AetherIIClientCaches;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import java.util.ArrayList;

final class MuralItemModel {
    static java.util.List<BakedQuad> quads(ItemStack stack, BakedModel model) {
        var section = ClientComponents.get(stack, ClientComponents.MURAL_SECTION);
        return AetherIIClientCaches.CACHED_MURAL_ITEM_PARTS.computeIfAbsent(section, key -> {
            var quads = new ArrayList<>(model.getQuads(null, null, RandomSource.create(42)));
            var material = AetherIIAtlases.MURAL_MATERIALS.get(key);
            if (material == null) return quads;
            var sprite = material.sprite();
            quads.replaceAll(quad -> {
                if (quad.getDirection() != Direction.NORTH) return quad;
                int[] vertices = quad.getVertices().clone();
                for (int i = 0; i < vertices.length; i += vertices.length / 4) {
                    float u = quad.getSprite().getUOffset(Float.intBitsToFloat(vertices[i + 4]));
                    float v = quad.getSprite().getVOffset(Float.intBitsToFloat(vertices[i + 5]));
                    vertices[i + 4] = Float.floatToRawIntBits(sprite.getU(u));
                    vertices[i + 5] = Float.floatToRawIntBits(sprite.getV(v));
                }
                return new BakedQuad(vertices, -1, quad.getDirection(), sprite, quad.isShade(), quad.hasAmbientOcclusion());
            });
            return quads;
        });
    }
}
