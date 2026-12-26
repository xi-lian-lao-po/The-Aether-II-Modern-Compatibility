package com.aetherteam.aetherii.compat.cumulus.api;

import com.aetherteam.aetherii.compat.cumulus.CumulusCompat;
import com.mojang.logging.LogUtils;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

public final class Menus {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final ResourceLocation MINECRAFT_ICON = ResourceLocation.withDefaultNamespace("textures/block/grass_block_side.png");
    public static final Component MINECRAFT_NAME = Component.translatable("cumulus_menus.menu_title.minecraft");
    private static Map<ResourceLocation, Menu> MENUS = new LinkedHashMap<>();
    public static Menu MINECRAFT;

    private Menus() {}

    public static void init() {
        Map<ResourceLocation, Menu> menus = new LinkedHashMap<>();
        MINECRAFT = new Menu(MINECRAFT_ICON, MINECRAFT_NAME, new TitleScreen(true));
        menus.put(ResourceLocation.withDefaultNamespace("minecraft"), MINECRAFT);
        for (MenuInitializer initializer : CumulusCompat.getInitializers()) {
            initializer.registerMenus((location, menu) -> {
                if (menus.containsKey(location)) {
                    LOGGER.error("Duplicate Cumulus menu registration skipped: {}", location);
                    return;
                }
                menus.put(location, menu);
            });
        }
        MENUS = menus;
    }

    @Nullable
    public static ResourceLocation getKey(Menu menu) {
        for (Map.Entry<ResourceLocation, Menu> entry : MENUS.entrySet()) {
            if (entry.getValue().equals(menu)) {
                return entry.getKey();
            }
        }
        return null;
    }

    public static Menu get(ResourceLocation type) {
        if (MINECRAFT == null) {
            init();
        }
        return MENUS.getOrDefault(type, MINECRAFT);
    }

    public static List<Menu> getMenus() {
        if (MINECRAFT == null) {
            init();
        }
        return List.copyOf(MENUS.values());
    }

    public static List<Screen> getMenuScreens() {
        return getMenus().stream().map(Menu::screen).collect(Collectors.toList());
    }
}
