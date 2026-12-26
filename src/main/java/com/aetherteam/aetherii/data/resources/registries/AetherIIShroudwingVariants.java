package com.aetherteam.aetherii.data.resources.registries;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.api.registries.AetherIIRegistries;
import com.aetherteam.aetherii.entity.variant.ShroudwingVariant;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;


public class AetherIIShroudwingVariants {
    public static final ResourceKey<ShroudwingVariant> SCARAB = createKey("scarab");
    public static final ResourceKey<ShroudwingVariant> PURPLE = createKey("purple");
    public static final ResourceKey<ShroudwingVariant> FIRE = createKey("fire");
    public static final ResourceKey<ShroudwingVariant> ORE = createKey("ore");
    public static final ResourceKey<ShroudwingVariant> ARCTIC = createKey("arctic");
    public static final ResourceKey<ShroudwingVariant> MOSS = createKey("moss");

    private static ResourceKey<ShroudwingVariant> createKey(String name) {
        return ResourceKey.create(AetherIIRegistries.SHROUDWING_VARIANT, ResourceLocation.fromNamespaceAndPath(AetherII.MODID, name));
    }

}
