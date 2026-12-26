package com.hp.compat.aether_ii_modern_compat;

import com.aetherteam.aetherii.client.AetherIIClient;
import com.aetherteam.aetherii.compat.cumulus.CumulusCompat;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

final class ClientBridge {
    static void init(IEventBus bus, ModContainer container) {
        CumulusCompat.initClient(container);
        AetherIIClient.init(bus, container);
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }
}
