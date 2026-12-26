package com.aetherteam.aetherii.client.gui.screen.inventory.recipebook;

import com.aetherteam.aetherii.AetherIITags;
import com.aetherteam.aetherii.compat.forge.AetherIIDataMaps;
import com.aetherteam.aetherii.item.AetherIIItems;
import com.aetherteam.aetherii.recipe.recipes.item.*;
import java.util.List;
import net.minecraft.client.gui.screens.recipebook.GhostRecipe;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;

final class AltarGhostSlots {
    private static void add(GhostRecipe ghost, Slot slot, Ingredient ingredient) {
        if (!ingredient.isEmpty()) ghost.addIngredient(ingredient, slot.x, slot.y);
    }

    static void fill(GhostRecipe ghost, Recipe<?> holder, List<Slot> slots) {
        ghost.clear();
        ghost.setRecipe(holder);
        if (holder instanceof AltarEnchantingRecipe altar) {
            add(ghost, slots.get(9), Ingredient.of(altar.result()));
            add(ghost, slots.get(0), altar.input());
            for (int i = 1; i <= altar.fuelCount(); ++i) {
                if (!slots.get(i).hasItem()) add(ghost, slots.get(i), Ingredient.of(AetherIITags.Items.ALTAR_FUEL));
            }
        } else if (holder instanceof HourglassRestoringRecipe hourglass) {
            var results = hourglass.results();
            add(ghost, slots.get(2), Ingredient.of(results.output1().list().stream()));
            add(ghost, slots.get(3), Ingredient.of(results.output2().list().stream()));
            add(ghost, slots.get(4), Ingredient.of(results.output3().list().stream()));
            add(ghost, slots.get(0), hourglass.ingredient());
            if (!slots.get(1).hasItem()) {
                var fuels = BuiltInRegistries.ITEM.stream().map(ItemStack::new)
                        .filter(stack -> AetherIIDataMaps.amberHourglassFuel(stack) > 0);
                add(ghost, slots.get(1), Ingredient.of(fuels));
            }
        } else if (holder instanceof AlkahestPurificationRecipe purifier) {
            add(ghost, slots.get(5), Ingredient.of(purifier.results().list().stream()));
            add(ghost, slots.get(0), purifier.ingredient());
            add(ghost, slots.get(1), Ingredient.of(AetherIIItems.ARKENIUM_ALKAHEST_CANISTER.get()));
            add(ghost, slots.get(6), Ingredient.of(purifier.byproducts().list().stream()));
        } else {
            throw new IllegalArgumentException(holder.getId().toString());
        }
    }
}
