package com.aetherteam.aetherii.client.gui.screen.inventory;

import com.aetherteam.aetherii.client.gui.screen.inventory.recipebook.SkyrootCraftingTableRecipeBookComponent;
import com.aetherteam.aetherii.inventory.menu.SkyrootCraftingMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenPosition;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class SkyrootCraftingScreen extends AbstractRecipeBookScreen<SkyrootCraftingMenu> {
    private static final ResourceLocation CRAFTING_TABLE_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/container/crafting_table.png");

    public SkyrootCraftingScreen(SkyrootCraftingMenu menu, Inventory playerInventory, Component title) {
        super(menu, new SkyrootCraftingTableRecipeBookComponent(), playerInventory, title);
    }

    protected void init() {
        super.init();
        this.titleLabelX = 29;
    }

    protected ScreenPosition getRecipeBookButtonPosition() {
        return new ScreenPosition(this.leftPos + 5, this.height / 2 - 49);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int i = this.leftPos;
        int j = (this.height - this.imageHeight) / 2;
        guiGraphics.blit(CRAFTING_TABLE_LOCATION, i, j, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
    }
}
