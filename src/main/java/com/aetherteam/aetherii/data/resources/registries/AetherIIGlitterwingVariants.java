package com.aetherteam.aetherii.data.resources.registries;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.api.registries.AetherIIRegistries;
import com.aetherteam.aetherii.entity.variant.GlitterwingVariant;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;


public class AetherIIGlitterwingVariants {
    public static final ResourceKey<GlitterwingVariant> ORANGE_MIMIC = createKey("orange_mimic");
    public static final ResourceKey<GlitterwingVariant> DRAGONFLY = createKey("dragonfly");
    public static final ResourceKey<GlitterwingVariant> DRAPEWING = createKey("drapewing");
    public static final ResourceKey<GlitterwingVariant> INDIGO = createKey("indigo");
    public static final ResourceKey<GlitterwingVariant> SPOTTED = createKey("spotted");
    public static final ResourceKey<GlitterwingVariant> SUNSET_DRAGONFLY = createKey("sunset_dragonfly");
    public static final ResourceKey<GlitterwingVariant> QUICKSOIL_MOTH = createKey("quicksoil_moth");
    public static final ResourceKey<GlitterwingVariant> AMBER_MOTH = createKey("amber_moth");
    public static final ResourceKey<GlitterwingVariant> PHANTOMFLY = createKey("phantomfly");
    public static final ResourceKey<GlitterwingVariant> BLIGHTFLY = createKey("blightfly");
    public static final ResourceKey<GlitterwingVariant> LEAF_INSECT = createKey("leaf_insect");

    private static ResourceKey<GlitterwingVariant> createKey(String name) {
        return ResourceKey.create(AetherIIRegistries.GLITTERWING_VARIANT, ResourceLocation.fromNamespaceAndPath(AetherII.MODID, name));
    }

}
