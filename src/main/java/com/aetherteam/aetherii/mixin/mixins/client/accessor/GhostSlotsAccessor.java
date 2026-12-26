package com.aetherteam.aetherii.mixin.mixins.client.accessor;

import java.util.List;
import net.minecraft.client.gui.screens.recipebook.GhostRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GhostRecipe.class)
public interface GhostSlotsAccessor {
    @Accessor("ingredients")
    List<GhostRecipe.GhostIngredient> aether_ii$getIngredients();
}
