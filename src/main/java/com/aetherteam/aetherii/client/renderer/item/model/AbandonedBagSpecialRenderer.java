package com.aetherteam.aetherii.client.renderer.item.model;

import com.aetherteam.aetherii.client.renderer.AetherIIModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

final class AbandonedBagSpecialRenderer {
    static void render(ItemSpecialRenderer.Draw d) {
        d.draw(AetherIIModelLayers.ABANDONED_BAG, d.buffers().getBuffer(RenderType.entityCutout(ResourceLocation.parse("aether_ii:textures/entity/abandoned_bag/abandoned_bag.png"))));
    }
}
