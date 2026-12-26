package com.aetherteam.aetherii.client.renderer.item.model;

import net.minecraft.client.Minecraft;

final class SkyrootBedSpecialRenderer {
    static void render(ItemSpecialRenderer.Draw d) {
        new com.aetherteam.aetherii.client.renderer.blockentity.SkyrootBedRenderer(Minecraft.getInstance().getEntityModels())
                .renderInHand(d.pose(), d.buffers(), d.light(), d.overlay(), d.texture());
    }
}
