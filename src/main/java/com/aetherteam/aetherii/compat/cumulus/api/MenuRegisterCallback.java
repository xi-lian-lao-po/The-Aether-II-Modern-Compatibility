package com.aetherteam.aetherii.compat.cumulus.api;

import net.minecraft.resources.ResourceLocation;

@FunctionalInterface
public interface MenuRegisterCallback {
    void registerMenu(ResourceLocation id, Menu menu);
}
