package com.aetherteam.aetherii.client.renderer.item.color;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.client.renderer.item.properties.AetherIIItemModelProperties;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.component.DyedItemColor;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

public class AetherIIItemTintSources {
    public static void registerTintSources(RegisterColorHandlersEvent.Item event) {
        for (var item : BuiltInRegistries.ITEM) {
            if (!BuiltInRegistries.ITEM.getKey(item).getNamespace().equals(AetherII.MODID)) continue;
            event.register((stack, index) -> {
                for (var layer : AetherIIItemModelProperties.layers(stack, ItemDisplayContext.GUI)) {
                    var tint = layer.tint(index);
                    if (tint == null) continue;
                    return switch (tint.get("type").getAsString()) {
                        case "minecraft:constant" -> tint.get("value").getAsInt();
                        case "minecraft:dye" -> DyedItemColor.getOrDefault(stack, tint.get("default").getAsInt()) | 0xff000000;
                        case "aether_ii:effect_buildup" -> new EffectBuildupColorSource(tint.get("default").getAsInt()).calculate(stack, null, null);
                        case "aether_ii:aether_grass" -> new AetherGrassColorSource(tint.get("tintIndex").getAsInt(),
                                tint.get("defaultColor").getAsInt(), tint.get("darkSaturationOffset").getAsFloat(),
                                tint.get("lightSaturationOffset").getAsFloat()).calculate(stack, null, null);
                        default -> -1;
                    };
                }
                return -1;
            }, item);
        }
    }
}
