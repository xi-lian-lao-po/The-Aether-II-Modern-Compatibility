package com.aetherteam.aetherii.client.gui.screen.inventory;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeUpdateListener;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.inventory.Slot;

public abstract class AbstractRecipeBookScreen<T extends RecipeBookMenu<?>> extends AbstractContainerScreen<T> implements RecipeUpdateListener {
    private final RecipeBookComponent recipeBookComponent;
    private boolean widthTooNarrow;

    protected AbstractRecipeBookScreen(T menu, RecipeBookComponent book, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.recipeBookComponent = book;
    }

    protected abstract ScreenPosition getRecipeBookButtonPosition();

    @Override
    protected void init() {
        super.init();
        this.widthTooNarrow = this.width < 379;
        this.recipeBookComponent.init(this.width, this.height, this.minecraft, this.widthTooNarrow, this.menu);
        this.leftPos = this.recipeBookComponent.updateScreenPosition(this.width, this.imageWidth);
        this.addRenderableWidget(new ImageButton(getRecipeBookButtonPosition().x(), getRecipeBookButtonPosition().y(), 20, 18, 0, 0, 19, ResourceLocation.withDefaultNamespace("textures/gui/recipe_button.png"), p_313433_ -> {
            this.recipeBookComponent.toggleVisibility();
            this.leftPos = this.recipeBookComponent.updateScreenPosition(this.width, this.imageWidth);
            p_313433_.setPosition(getRecipeBookButtonPosition().x(), getRecipeBookButtonPosition().y());
        }));
        this.addWidget(this.recipeBookComponent);
    }

    @Override
    public void containerTick() {
        super.containerTick();
        this.recipeBookComponent.tick();
    }

    @Override
    public void render(GuiGraphics p_282508_, int p_98480_, int p_98481_, float p_98482_) {
        this.renderBackground(p_282508_);
        if (this.recipeBookComponent.isVisible() && this.widthTooNarrow) {
            this.renderBg(p_282508_, p_98482_, p_98480_, p_98481_);
            this.recipeBookComponent.render(p_282508_, p_98480_, p_98481_, p_98482_);
        } else {
            super.render(p_282508_, p_98480_, p_98481_, p_98482_);
            this.recipeBookComponent.render(p_282508_, p_98480_, p_98481_, p_98482_);
            this.recipeBookComponent.renderGhostRecipe(p_282508_, this.leftPos, this.topPos, true, p_98482_);
        }

        this.renderTooltip(p_282508_, p_98480_, p_98481_);
        this.recipeBookComponent.renderTooltip(p_282508_, this.leftPos, this.topPos, p_98480_, p_98481_);
    }

    @Override
    public boolean mouseClicked(double p_98452_, double p_98453_, int p_98454_) {
        if (this.recipeBookComponent.mouseClicked(p_98452_, p_98453_, p_98454_)) {
            this.setFocused(this.recipeBookComponent);
            return true;
        } else {
            return this.widthTooNarrow && this.recipeBookComponent.isVisible() ? true : super.mouseClicked(p_98452_, p_98453_, p_98454_);
        }
    }

    @Override
    protected boolean hasClickedOutside(double p_98456_, double p_98457_, int p_98458_, int p_98459_, int p_98460_) {
        boolean flag = p_98456_ < (double)p_98458_
            || p_98457_ < (double)p_98459_
            || p_98456_ >= (double)(p_98458_ + this.imageWidth)
            || p_98457_ >= (double)(p_98459_ + this.imageHeight);
        return this.recipeBookComponent.hasClickedOutside(p_98456_, p_98457_, this.leftPos, this.topPos, this.imageWidth, this.imageHeight, p_98460_) && flag;
    }

    @Override
    protected void slotClicked(Slot p_98469_, int p_98470_, int p_98471_, ClickType p_98472_) {
        super.slotClicked(p_98469_, p_98470_, p_98471_, p_98472_);
        this.recipeBookComponent.slotClicked(p_98469_);
    }

    @Override
    public void recipesUpdated() {
        this.recipeBookComponent.recipesUpdated();
    }

    @Override
    public RecipeBookComponent getRecipeBookComponent() {
        return this.recipeBookComponent;
    }
}
