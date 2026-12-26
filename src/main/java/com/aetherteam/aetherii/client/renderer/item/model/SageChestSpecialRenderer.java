package com.aetherteam.aetherii.client.renderer.item.model;

import com.aetherteam.aetherii.client.AetherIIAtlases;
import com.aetherteam.aetherii.client.renderer.AetherIIModelLayers;
import net.minecraft.client.renderer.RenderType;

final class SageChestSpecialRenderer {
    static void render(ItemSpecialRenderer.Draw d) {
        d.draw(AetherIIModelLayers.SAGE_CHEST, AetherIIAtlases.SAGE_CHEST_MAPPER.apply(d.texture()).buffer(d.buffers(), RenderType::entityCutout));
    }
}
