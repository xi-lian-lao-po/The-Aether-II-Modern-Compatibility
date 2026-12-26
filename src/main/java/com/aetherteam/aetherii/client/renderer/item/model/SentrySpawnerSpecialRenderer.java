package com.aetherteam.aetherii.client.renderer.item.model;

import com.aetherteam.aetherii.client.AetherIIAtlases;
import com.aetherteam.aetherii.client.renderer.AetherIIModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

final class SentrySpawnerSpecialRenderer {
    static void render(ItemSpecialRenderer.Draw d) {
        d.draw(AetherIIModelLayers.SENTRY_SPAWNER, AetherIIAtlases.SENTRY_SPAWNER_MATERIALS.get(0).buffer(d.buffers(), RenderType::entitySolid));
        d.draw(AetherIIModelLayers.SENTRY_SPAWNER_PISTON, d.buffers().getBuffer(RenderType.entitySolid(ResourceLocation.parse("aether_ii:textures/entity/sentry_spawner/piston_off.png"))));
    }
}
