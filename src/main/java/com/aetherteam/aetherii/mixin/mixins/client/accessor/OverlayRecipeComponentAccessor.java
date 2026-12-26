package com.aetherteam.aetherii.mixin.mixins.client.accessor;

import java.util.List;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(OverlayRecipeComponent.class)
public interface OverlayRecipeComponentAccessor {
    @Accessor("recipeButtons")
    List<? extends AbstractWidget> aether_ii$getRecipeButtons();

    @Accessor("x")
    int aether_ii$getX();

    @Accessor("y")
    int aether_ii$getY();
}
