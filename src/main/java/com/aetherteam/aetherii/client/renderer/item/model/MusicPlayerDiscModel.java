package com.aetherteam.aetherii.client.renderer.item.model;

import com.aetherteam.aetherii.client.AetherIIClientExtensions.ClientComponents;

import com.aetherteam.aetherii.client.AetherIIClientProxy;
import com.aetherteam.aetherii.client.renderer.item.properties.AetherIIItemModelProperties;
import com.aetherteam.aetherii.item.components.StoredMusic;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

final class MusicPlayerDiscModel {
    static void render(ItemSpecialRenderer.Draw d, ItemDisplayContext context) {
        StoredMusic music = ClientComponents.get(d.stack(), ClientComponents.STORED_MUSIC);
        if (music == null) return;
        ItemStack disc = music.item().value().getDefaultInstance();
        if (disc.isEmpty()) return;
        var mc = Minecraft.getInstance();
        var renderer = mc.getItemRenderer();
        var model = renderer.getModel(disc, mc.level, null, 0);
        if (AetherIIClientProxy.isMusicPlayerActive(music.getSoundEvent().value())) {
            var id = BuiltInRegistries.ITEM.getKey(disc.getItem());
            var animated = AetherIIItemModelProperties.model(id.withPrefix("item/_orig/").withSuffix("_animated").toString());
            if (animated == null) animated = AetherIIItemModelProperties.model(id.withPrefix("item/").withSuffix("_animated").toString());
            if (animated != null) model = animated;
        }
        d.pose().pushPose();
        d.pose().translate(.5F, .5F, .5F);
        renderer.render(disc, context, false, d.pose(), d.buffers(), d.light(), d.overlay(), model);
        d.pose().popPose();
    }
}
