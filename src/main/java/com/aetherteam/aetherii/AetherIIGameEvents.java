package com.aetherteam.aetherii;

import com.aetherteam.aetherii.compat.forge.RegistryCompat;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public class AetherIIGameEvents {
    public static final DeferredRegister<GameEvent> GAME_EVENTS = RegistryCompat.create(net.minecraft.core.registries.Registries.GAME_EVENT);

    public static final RegistryObject<GameEvent> ICESTONE_FREEZABLE_UPDATE = GAME_EVENTS.register("icestone_freezable_update", () -> new GameEvent("icestone_freezable_update", 4));
    public static final RegistryObject<GameEvent> UNEQUIP = GAME_EVENTS.register("unequip", () -> new GameEvent("unequip", 16));
}
