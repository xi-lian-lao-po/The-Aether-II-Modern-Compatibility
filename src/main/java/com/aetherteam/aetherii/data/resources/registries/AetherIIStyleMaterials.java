package com.aetherteam.aetherii.data.resources.registries;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.api.registries.AetherIIRegistries;
import com.aetherteam.aetherii.api.styles.StyleMaterial;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

public class AetherIIStyleMaterials {
    public static final ResourceKey<StyleMaterial> BEAST_PELT = createKey("beast_pelt");
    public static final ResourceKey<StyleMaterial> BURRUKAI_PLATE = createKey("burrukai_plate");
    public static final ResourceKey<StyleMaterial> ZANITE = createKey("zanite");
    public static final ResourceKey<StyleMaterial> ARKENIUM = createKey("arkenium");
    public static final ResourceKey<StyleMaterial> GRAVITITE = createKey("gravitite");

    private static ResourceKey<StyleMaterial> createKey(String name) {
        return ResourceKey.create(AetherIIRegistries.STYLE_MATERIAL, ResourceLocation.fromNamespaceAndPath(AetherII.MODID, name));
    }

    public static void register(BootstrapContext<StyleMaterial> context, Item item, ResourceKey<StyleMaterial> key) {
        StyleMaterial design = new StyleMaterial(key.location(), BuiltInRegistries.ITEM.wrapAsHolder(item), Component.empty());
        context.register(key, design);
    }

    public static Registry<StyleMaterial> getRegistry(RegistryAccess registryAccess) {
        return registryAccess.registryOrThrow(AetherIIRegistries.STYLE_MATERIAL);
    }
}
