package com.hp.compat.aether_ii_modern_compat;

import com.aetherteam.aetherii.AetherII;
import com.hp.compat.aether_ii_modern_compat.pack.LocalPack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod(AetherIIModernCompat.MOD_ID)
public final class AetherIIModernCompat {
    public static final String MOD_ID = "aether_ii_modern_compat";
    public static final String CONTENT_ID = "aether_ii";

    public AetherIIModernCompat(IEventBus bus, ModContainer container) {
        if (ModList.get().isLoaded(CONTENT_ID))
            throw new IllegalStateException("Original module already active: " + CONTENT_ID);
        bus.addListener(LocalPack::install);
        AetherII.init(bus, container);
        if (FMLEnvironment.dist.isClient()) ClientBridge.init(bus, container);
    }
}
