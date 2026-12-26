package com.aetherteam.aetherii.compat.cumulus;

import com.aetherteam.aetherii.compat.cumulus.api.*;
import com.aetherteam.aetherii.compat.cumulus.client.gui.screen.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.ScreenEvent;

public final class MenuEvents {
    private static TitleScreen fallback;
    private static Menu active;

    public static Menu activeMenu() { return active; }

    @SubscribeEvent
    public static void open(ScreenEvent.Opening event) {
        if (!(event.getNewScreen() instanceof TitleScreen title)) return;
        if (!CumulusConfig.CLIENT.enable_menu_api.get()) {
            active = null;
            return;
        }
        var menus = Menus.getMenus();
        if (menus.size() == 1) return;
        if (title != Menus.MINECRAFT.screen() && (title.getClass() == TitleScreen.class
                || menus.stream().noneMatch(m -> m.screen().getClass() == title.getClass())))
            fallback = title;
        Menu next = Menus.get(ResourceLocation.tryParse(CumulusConfig.CLIENT.active_menu.get()));
        if (active != next) {
            active = next;
            next.apply().run();
            var manager = Minecraft.getInstance().getMusicManager();
            if (next.music() != null && !manager.isPlayingMusic(next.music())) manager.stopPlaying();
        }
        event.setNewScreen(next == Menus.MINECRAFT && fallback != null ? fallback : next.screen());
    }

    @SubscribeEvent
    public static void buttons(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof TitleScreen title) || Menus.getMenus().size() < 2) return;
        var button = new DynamicMenuButton(Button.builder(Component.translatable("gui.cumulus_menus.button.menu_list"),
                pressed -> Minecraft.getInstance().setScreen(new MenuSelectionScreen(title)))
                .bounds(title.width - 62, 4, 58, 20));
        button.setDisplayConfigs(CumulusConfig.CLIENT.enable_menu_api, CumulusConfig.CLIENT.enable_menu_list_button);
        event.addListener(button);
    }

    @SubscribeEvent
    public static void refresh(ScreenEvent.Render.Pre event) {
        if (event.getScreen() instanceof TitleScreen title)
            for (var child : title.children()) if (child instanceof DynamicMenuButton button) button.refresh();
    }
}
