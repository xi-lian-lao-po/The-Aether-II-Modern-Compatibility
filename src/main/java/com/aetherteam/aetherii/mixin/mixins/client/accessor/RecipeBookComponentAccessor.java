package com.aetherteam.aetherii.mixin.mixins.client.accessor;

import net.minecraft.client.gui.screens.recipebook.GhostRecipe;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeBookPage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RecipeBookComponent.class)
public interface RecipeBookComponentAccessor {
    @Mutable
    @Accessor("ghostRecipe")
    void aether_ii$setGhostSlots(GhostRecipe ghostSlots);

    @Mutable
    @Accessor("recipeBookPage")
    void aether_ii$setRecipeBookPage(RecipeBookPage recipeBookPage);
}
