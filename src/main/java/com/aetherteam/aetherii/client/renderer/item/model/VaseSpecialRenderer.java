package com.aetherteam.aetherii.client.renderer.item.model;

import com.aetherteam.aetherii.client.renderer.AetherIIModelLayers;
import net.minecraft.client.renderer.RenderType;

final class VaseSpecialRenderer {
    static void render(ItemSpecialRenderer.Draw d) {
        d.draw(AetherIIModelLayers.VASE, d.buffers().getBuffer(RenderType.entityCutout(d.texture())));
    }
}
