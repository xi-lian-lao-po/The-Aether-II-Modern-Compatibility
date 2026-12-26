package com.aetherteam.aetherii.client.renderer.item.model;

import com.aetherteam.aetherii.client.AetherIIAtlases;
import com.aetherteam.aetherii.client.renderer.AetherIIModelLayers;
import net.minecraft.client.renderer.RenderType;

final class SentryCrateSpecialRenderer {
    static void render(ItemSpecialRenderer.Draw d) {
        d.part(AetherIIModelLayers.SENTRY_CRATE).render(d.pose(), AetherIIAtlases.SENTRY_CRATE_MAPPER.apply(d.texture()).buffer(d.buffers(), RenderType::entitySolid), d.light(), d.overlay());
    }
}
