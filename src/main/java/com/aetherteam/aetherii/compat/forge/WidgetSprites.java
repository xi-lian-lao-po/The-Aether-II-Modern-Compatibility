package com.aetherteam.aetherii.compat.forge;

import net.minecraft.resources.ResourceLocation;

public record WidgetSprites(ResourceLocation enabled, ResourceLocation disabled,
                            ResourceLocation enabledFocused, ResourceLocation disabledFocused) {
    public WidgetSprites(ResourceLocation normal, ResourceLocation focused) {
        this(normal,normal,focused,focused);
    }
    public WidgetSprites(ResourceLocation normal, ResourceLocation disabled, ResourceLocation focused) {
        this(normal,disabled,focused,disabled);
    }
    public ResourceLocation get(boolean active, boolean focused) {
        return active ? (focused ? enabledFocused : enabled) : (focused ? disabledFocused : disabled);
    }
}
