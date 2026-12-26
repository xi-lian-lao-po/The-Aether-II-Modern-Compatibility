package com.aetherteam.aetherii.client.renderer.block.model.part;

import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

public final class AOModelPart {
    private AOModelPart() {}

    public static BakedQuad copy(BakedQuad source, int[] vertices, TextureAtlasSprite sprite, int tint) {
        return new BakedQuad(vertices, tint, source.getDirection(), sprite, source.isShade(), source.hasAmbientOcclusion());
    }
}
