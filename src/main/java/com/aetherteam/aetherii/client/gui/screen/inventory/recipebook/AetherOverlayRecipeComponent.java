package com.aetherteam.aetherii.client.gui.screen.inventory.recipebook;

import com.aetherteam.aetherii.AetherII;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

public class AetherOverlayRecipeComponent extends OverlayRecipeComponent {
    private static final ResourceLocation OVERLAY_RECIPE_SPRITE = ResourceLocation.withDefaultNamespace("recipe_book/overlay_recipe");
    private final List<OverlaySingleRecipeButton> recipeButtons = new ArrayList<>();
    private boolean isVisible;
    private int x;
    private int y;
    private float time;
    private RecipeCollection collection;
    private RecipeHolder<?> lastRecipeClicked;

    @Override
    public void init(Minecraft p_100195_, RecipeCollection p_100196_, int p_100197_, int p_100198_, int p_100199_, int p_100200_, float p_100201_) {
        this.collection = p_100196_;
        boolean flag = p_100195_.player.getRecipeBook().isFiltering((RecipeBookMenu<?, ?>)p_100195_.player.containerMenu);
        List<RecipeHolder<?>> list = p_100196_.getDisplayRecipes(true);
        List<RecipeHolder<?>> list1 = flag ? Collections.emptyList() : p_100196_.getDisplayRecipes(false);
        int i = list.size();
        int j = i + list1.size();
        int k = j <= 16 ? 4 : 5;
        int l = (int)Math.ceil((double)((float)j / (float)k));
        this.x = p_100197_;
        this.y = p_100198_;
        float f = (float)(this.x + Math.min(j, k) * 25);
        float f1 = (float)(p_100199_ + 50);
        if (f > f1) {
            this.x = (int)((float)this.x - p_100201_ * (float)((int)((f - f1) / p_100201_)));
        }

        float f2 = (float)(this.y + l * 25);
        float f3 = (float)(p_100200_ + 50);
        if (f2 > f3) {
            this.y = (int)((float)this.y - p_100201_ * (float)Mth.ceil((f2 - f3) / p_100201_));
        }

        float f4 = (float)this.y;
        float f5 = (float)(p_100200_ - 100);
        if (f4 < f5) {
            this.y = (int)((float)this.y - p_100201_ * (float)Mth.ceil((f4 - f5) / p_100201_));
        }

        this.isVisible = true;
        this.recipeButtons.clear();

        for (int i1 = 0; i1 < j; i1++) {
            boolean flag1 = i1 < i;
            RecipeHolder<?> recipeholder = flag1 ? list.get(i1) : list1.get(i1 - i);
            int j1 = this.x + 4 + 25 * (i1 % k);
            int k1 = this.y + 5 + 25 * (i1 / k);
            this.recipeButtons.add(new OverlaySingleRecipeButton(j1, k1, recipeholder, flag1));
        }
        this.lastRecipeClicked = null;
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (button != 0) return false;
        for (var widget : recipeButtons) {
            if (widget.mouseClicked(x, y, button)) {
                lastRecipeClicked = widget.recipe;
                return true;
            }
        }
        return false;
    }

    @Override
    public RecipeCollection getRecipeCollection() {
        return this.collection;
    }

    @Override
    public RecipeHolder<?> getLastRecipeClicked() {
        return this.lastRecipeClicked;
    }

    @Override
    public void render(GuiGraphics p_281618_, int p_282646_, int p_283687_, float p_283147_) {
        if (this.isVisible) {
            this.time += p_283147_;
            RenderSystem.enableBlend();
            p_281618_.pose().pushPose();
            p_281618_.pose().translate(0.0F, 0.0F, 1000.0F);
            int i = this.recipeButtons.size() <= 16 ? 4 : 5;
            int j = Math.min(this.recipeButtons.size(), i);
            int k = Mth.ceil((float)this.recipeButtons.size() / (float)i);
            int l = 4;
            p_281618_.blitSprite(OVERLAY_RECIPE_SPRITE, this.x, this.y, j * 25 + 8, k * 25 + 8);
            RenderSystem.disableBlend();

            for (OverlaySingleRecipeButton overlayrecipecomponent$overlayrecipebutton : this.recipeButtons) {
                overlayrecipecomponent$overlayrecipebutton.render(p_281618_, p_282646_, p_283687_, p_283147_);
            }

            p_281618_.pose().popPose();
        }
    }

    @Override
    public void setVisible(boolean p_100205_) {
        this.isVisible = p_100205_;
    }

    @Override
    public boolean isVisible() {
        return this.isVisible;
    }

    private class OverlaySingleRecipeButton extends Button {
        private static final ResourceLocation ENABLED_SPRITE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "recipe_book/single_overlay");
        private static final ResourceLocation HIGHLIGHTED_ENABLED_SPRITE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "recipe_book/single_overlay_highlighted");
        private static final ResourceLocation DISABLED_SPRITE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "recipe_book/single_overlay_disabled");
        private static final ResourceLocation HIGHLIGHTED_DISABLED_SPRITE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "recipe_book/single_overlay_disabled_highlighted");

        private final boolean isCraftable;
        private final RecipeHolder<?> recipe;
        private final ItemStack[] ingredients;

        OverlaySingleRecipeButton(int x, int y, RecipeHolder<?> recipe, boolean craftable) {
            super(x, y, 24, 24, net.minecraft.network.chat.Component.empty(), button -> {}, DEFAULT_NARRATION);
            this.recipe = recipe;
            this.isCraftable = craftable;
            ingredients = recipe.value().getIngredients().getFirst().getItems();
        }

        @Override
        public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partial) {
            graphics.blitSprite(getSprite(isCraftable), getX(), getY(), width, height);
            if (ingredients.length == 0) return;
            var item = ingredients[Mth.floor(time / 30F) % ingredients.length];
            graphics.renderItem(item, getX() + 4, getY() + 4);
            graphics.renderItemDecorations(Minecraft.getInstance().font, item, getX() + 4, getY() + 4);
        }

        protected ResourceLocation getSprite(boolean highlight) {
            if (highlight) {
                return this.isHoveredOrFocused() ? HIGHLIGHTED_ENABLED_SPRITE : ENABLED_SPRITE;
            } else {
                return this.isHoveredOrFocused() ? HIGHLIGHTED_DISABLED_SPRITE : DISABLED_SPRITE;
            }
        }
    }

}
