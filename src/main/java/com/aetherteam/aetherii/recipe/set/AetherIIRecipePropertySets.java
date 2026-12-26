package com.aetherteam.aetherii.recipe.set;

import com.aetherteam.aetherii.compat.nitrogen.recipe.BlockPropertyPair;
import com.aetherteam.aetherii.compat.nitrogen.recipe.BlockStateIngredient;
import com.aetherteam.aetherii.recipe.recipes.AetherIIRecipeTypes;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.ItemStack;
import java.util.function.BiPredicate;

public enum AetherIIRecipePropertySets implements BiPredicate<RecipeManager, ItemStack> {
    AMBER_HOURGLASS_INPUT, ALTAR_INPUT, ALKAHEST_PURIFIER_INPUT,
    AMBROSIUM_ENCHANTING_STATES, SWET_GEL_CONVERSION_STATES, DUST_IRRADIATION_STATES;

    @Override
    public boolean test(RecipeManager manager, ItemStack stack) {
        return switch (this) {
            case AMBER_HOURGLASS_INPUT -> manager.getAllRecipesFor(AetherIIRecipeTypes.HOURGLASS_RESTORING.get()).stream()
                    .anyMatch(holder -> holder.value().ingredient().test(stack));
            case ALTAR_INPUT -> manager.getAllRecipesFor(AetherIIRecipeTypes.ALTAR_ENCHANTING.get()).stream()
                    .anyMatch(holder -> holder.value().input().test(stack));
            case ALKAHEST_PURIFIER_INPUT -> manager.getAllRecipesFor(AetherIIRecipeTypes.ALKAHEST_PURIFICATION.get()).stream()
                    .anyMatch(holder -> holder.value().ingredient().test(stack));
            case AMBROSIUM_ENCHANTING_STATES -> manager.getAllRecipesFor(AetherIIRecipeTypes.AMBROSIUM_ENCHANTING.get()).stream()
                    .anyMatch(holder -> matchesBlock(holder.value().getIngredient(), stack));
            case SWET_GEL_CONVERSION_STATES -> manager.getAllRecipesFor(AetherIIRecipeTypes.SWET_GEL_CONVERSION.get()).stream()
                    .anyMatch(holder -> matchesBlock(holder.value().getIngredient(), stack));
            case DUST_IRRADIATION_STATES -> manager.getAllRecipesFor(AetherIIRecipeTypes.DUST_IRRADIATION.get()).stream()
                    .anyMatch(holder -> matchesBlock(holder.value().getIngredient(), stack));
        };
    }

    private static boolean matchesBlock(BlockStateIngredient ingredient, ItemStack stack) {
        if (stack.isEmpty()) return false;
        for (BlockPropertyPair pair : ingredient.getPairs()) {
            if (stack.is(pair.block().asItem())) return true;
        }
        return false;
    }
}
