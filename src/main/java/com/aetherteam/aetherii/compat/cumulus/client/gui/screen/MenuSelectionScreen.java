package com.aetherteam.aetherii.compat.cumulus.client.gui.screen;

import com.aetherteam.aetherii.compat.cumulus.CumulusConfig;
import com.aetherteam.aetherii.compat.cumulus.api.Menus;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public final class MenuSelectionScreen extends Screen {
    private final Screen parent;
    private int page;
    private int rows;

    public MenuSelectionScreen(Screen parent) {
        super(Component.translatable("gui.cumulus_menus.title.menu_selection"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        rows = Math.max(1, (height - 84) / 24);
        var menus = Menus.getMenus();
        page = Math.min(page, (menus.size() - 1) / rows);
        for (int i = 0; i < rows && page * rows + i < menus.size(); i++) {
            var menu = menus.get(page * rows + i);
            addRenderableWidget(Button.builder(menu.name(), b -> {
                CumulusConfig.CLIENT.active_menu.set(menu.getId().toString());
                CumulusConfig.CLIENT_SPEC.save();
                minecraft.setScreen(menu.screen());
            }).bounds(width / 2 - 90, 40 + i * 24, 190, 20).build());
        }
        if (page > 0) addRenderableWidget(Button.builder(Component.literal("<"), b -> {
            page--;
            rebuildWidgets();
        }).bounds(width / 2 - 100, height - 30, 20, 20).build());
        if ((page + 1) * rows < menus.size()) addRenderableWidget(Button.builder(Component.literal(">"), b -> {
            page++;
            rebuildWidgets();
        }).bounds(width / 2 + 80, height - 30, 20, 20).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, b -> onClose())
                .bounds(width / 2 - 74, height - 30, 148, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partial) {
        super.render(graphics, mouseX, mouseY, partial);
        graphics.drawCenteredString(font, title, width / 2, 16, 0xffffff);
        var menus = Menus.getMenus();
        for (int i = 0; i < rows && page * rows + i < menus.size(); i++)
            graphics.blit(menus.get(page * rows + i).icon(), width / 2 - 110, 42 + i * 24, 0f, 0f, 16, 16, 16, 16);
    }

    @Override
    public void onClose() { minecraft.setScreen(parent); }
}
