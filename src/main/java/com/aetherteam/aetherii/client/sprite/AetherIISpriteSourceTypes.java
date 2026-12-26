package com.aetherteam.aetherii.client.sprite;

import com.aetherteam.aetherii.AetherII;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RegisterSpriteSourceTypesEvent;

public class AetherIISpriteSourceTypes {
    public static void registerSpriteSourceTypes(RegisterSpriteSourceTypesEvent event) {
        event.register(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "additive"), Additive.TYPE);
        event.register(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "subtractive"), Subtractive.TYPE);
        event.register(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "squares"), Squares.TYPE);
    }
}