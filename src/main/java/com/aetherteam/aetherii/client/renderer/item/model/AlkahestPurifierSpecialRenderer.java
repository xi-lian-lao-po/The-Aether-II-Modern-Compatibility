package com.aetherteam.aetherii.client.renderer.item.model;

import com.aetherteam.aetherii.client.AetherIIAtlases;
import com.aetherteam.aetherii.client.renderer.AetherIIModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

final class AlkahestPurifierSpecialRenderer {
    static void render(ItemSpecialRenderer.Draw d) {
        d.draw(AetherIIModelLayers.ALKAHEST_PURIFIER, AetherIIAtlases.ALKAHEST_PURIFIER_MAPPER.apply(ResourceLocation.parse("aether_ii:alkahest_purifier_0")).buffer(d.buffers(), RenderType::entitySolid));
    }
}
