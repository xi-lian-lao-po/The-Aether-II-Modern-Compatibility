package com.aetherteam.aetherii.compat.cumulus;

import com.aetherteam.aetherii.compat.cumulus.api.MenuInitializer;
import com.aetherteam.aetherii.compat.cumulus.api.Menus;
import com.hp.compat.aether_ii_modern_compat.AetherIIModernCompat;
import java.util.ArrayList;
import java.util.List;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;

public final class CumulusCompat {
    public static final String ASSET_MODID = "cumulus_menus";
    public static final String MODID = AetherIIModernCompat.MOD_ID;
    private static final List<MenuInitializer> INITIALIZERS = new ArrayList<>();

    private CumulusCompat() {}

    public static void registerInitializer(MenuInitializer initializer) {
        INITIALIZERS.add(initializer);
    }

    public static List<MenuInitializer> getInitializers() {
        return List.copyOf(INITIALIZERS);
    }

    public static void initClient(FMLJavaModLoadingContext context) {
        context.registerConfig(ModConfig.Type.CLIENT, CumulusConfig.CLIENT_SPEC, "aether_ii_modern_compat_menus-client.toml");
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(MenuEvents.class);
    }
}
