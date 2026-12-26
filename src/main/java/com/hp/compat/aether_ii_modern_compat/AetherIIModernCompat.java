package com.hp.compat.aether_ii_modern_compat;

import com.aetherteam.aetherii.AetherII;
import com.hp.compat.aether_ii_modern_compat.pack.LocalPack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(AetherIIModernCompat.MOD_ID)
public final class AetherIIModernCompat {
    public static final String MOD_ID = "aether_ii_modern_compat";
    public static final String CONTENT_ID = "aether_ii";

    public AetherIIModernCompat(net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext context) {
        IEventBus bus = context.getModEventBus();
        ModContainer container = context.getContainer();
        if (ModList.get().isLoaded(CONTENT_ID))
            throw new IllegalStateException("Original module already active: " + CONTENT_ID);
        bus.addListener(LocalPack::install);
        AetherII.init(bus, container);
        if (FMLEnvironment.dist.isClient()) ClientBridge.init(context);
    }
}
