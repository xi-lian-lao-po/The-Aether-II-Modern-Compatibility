package com.aetherteam.aetherii.client.renderer.item.model;

import com.aetherteam.aetherii.client.renderer.AetherIIModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

final class FungalCacheSpecialRenderer {
    static void render(ItemSpecialRenderer.Draw d) {
        d.draw(AetherIIModelLayers.FUNGAL_CACHE, d.buffers().getBuffer(RenderType.entityCutout(ResourceLocation.parse("aether_ii:textures/entity/fungal_cache/fungal_cache.png"))));
    }
}
