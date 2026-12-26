package com.aetherteam.aetherii.client;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModContainer;

public final class AetherIIClient {
    public static void init(IEventBus bus, ModContainer container) {
        AetherIIClientEventListeners.init(bus);
    }
}
