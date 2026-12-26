package com.hp.compat.aether_ii_modern_compat;

import com.aetherteam.aetherii.client.AetherIIClient;
import com.aetherteam.aetherii.compat.cumulus.CumulusCompat;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModContainer;

final class ClientBridge {
    static void init(net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext context) {
        IEventBus bus = context.getModEventBus();
        ModContainer container = context.getContainer();
        com.aetherteam.aetherii.AetherIIEnumExtensions.initClient();
        bus.addListener(com.aetherteam.aetherii.compat.forge.GuiSpriteHelper::register);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingOut event) -> {
                    if (!net.minecraft.client.Minecraft.getInstance().hasSingleplayerServer())
                        com.aetherteam.aetherii.compat.forge.AetherIIDataMaps.clear();
                });
        CumulusCompat.initClient(context);
        AetherIIClient.init(bus, container);
    }
}
