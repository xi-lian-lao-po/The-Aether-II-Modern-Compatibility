package com.aetherteam.aetherii.client.gui.screen.inventory.recipebook;

import com.aetherteam.aetherii.mixin.mixins.client.accessor.RecipeBookPageAccessor;
import java.util.function.Consumer;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.recipebook.RecipeBookPage;

public class AetherRecipeBookPage extends RecipeBookPage {
    public AetherRecipeBookPage() {
        RecipeBookPageAccessor pageAccessor = (RecipeBookPageAccessor) this;
        pageAccessor.aether_ii$setOverlay(new AetherOverlayRecipeComponent());
    }

    @Override
    public void listButtons(Consumer<AbstractWidget> visitor) {
        super.listButtons(visitor);
    }
}
