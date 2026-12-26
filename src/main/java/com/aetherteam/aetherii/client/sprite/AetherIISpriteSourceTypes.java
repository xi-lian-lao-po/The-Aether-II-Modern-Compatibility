package com.aetherteam.aetherii.client.sprite;

import com.aetherteam.aetherii.AetherII;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.texture.atlas.SpriteSources;
import net.minecraft.client.renderer.texture.atlas.SpriteSourceType;

public class AetherIISpriteSourceTypes {
    public static void registerSpriteSourceTypes() {
        java.util.Map<ResourceLocation, SpriteSourceType> types =
                net.minecraftforge.fml.util.ObfuscationReflectionHelper.getPrivateValue(SpriteSources.class, null, "f_260548_");
        types.put(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "additive"), Additive.TYPE);
        types.put(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "subtractive"), Subtractive.TYPE);
        types.put(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "squares"), Squares.TYPE);
    }
}
