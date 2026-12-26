package com.aetherteam.aetherii.recipe.recipes.item.special;

import net.minecraft.world.inventory.CraftingContainer;
import com.aetherteam.aetherii.item.ItemDefaults;
import com.aetherteam.aetherii.item.AetherIIItems;
import com.aetherteam.aetherii.item.components.BrokenStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import java.util.HashMap;
import java.util.Map;

public class LootRepairRecipe extends CustomRecipe {
    private LootRepairRecipe(net.minecraft.resources.ResourceLocation id, net.minecraft.world.item.crafting.CraftingBookCategory category) {
        super(id, category);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 9;
    }

    public static final LootRepairRecipe INSTANCE = new LootRepairRecipe(com.aetherteam.aetherii.AetherII.id("loot_repair"), net.minecraft.world.item.crafting.CraftingBookCategory.MISC);
    public static final RecipeSerializer<LootRepairRecipe> SERIALIZER = new net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer<>(LootRepairRecipe::new);

    private Map<Item, Item> materials;

    private Map<Item, Item> getMaterials() {
        if (this.materials == null) {
            this.materials = new HashMap<>(Map.of(
                    AetherIIItems.HAMMER_OF_DEMOLITION.get(), AetherIIItems.SENTRY_SERVO.get(),
                    AetherIIItems.SENTRY_BOOTS.get(), AetherIIItems.SENTRY_SERVO.get(),
                    AetherIIItems.NEPTUNE_BOOTS.get(), AetherIIItems.NEPTUNE_SCALE.get(),
                    AetherIIItems.NEPTUNE_LEGGINGS.get(), AetherIIItems.NEPTUNE_SCALE.get(),
                    AetherIIItems.NEPTUNE_CHESTPLATE.get(), AetherIIItems.NEPTUNE_SCALE.get(),
                    AetherIIItems.NEPTUNE_HELMET.get(), AetherIIItems.NEPTUNE_SCALE.get(),
                    AetherIIItems.NEPTUNE_GLOVES.get(), AetherIIItems.NEPTUNE_SCALE.get()
            ));
        }
        return this.materials;
    }

    @Override
    public boolean matches(CraftingContainer craftingInput, Level level) {
        Map<Item, Item> repairMaterials = this.getMaterials();
        int materialCount = 0;
        ItemStack input = ItemStack.EMPTY;

        for (int i = 0; i < craftingInput.getContainerSize(); ++i) {
            ItemStack item = craftingInput.getItem(i);
            if (item.is(AetherIIItems.BROKEN_ITEM.get())) {
                BrokenStack brokenStack = ItemDefaults.get(item, ItemDefaults.BROKEN_STACK);
                if (brokenStack != null && repairMaterials.containsKey(brokenStack.stack().getItem())) {
                    input = brokenStack.stack();
                }
            }
        }
        for (int i = 0; i < craftingInput.getContainerSize(); ++i) {
            ItemStack item = craftingInput.getItem(i);
            if (item.getItem() == repairMaterials.get(input.getItem())) {
                materialCount++;
            }
        }

        return materialCount == 8 && !input.isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingContainer craftingInput, net.minecraft.core.RegistryAccess registries) {
        Map<Item, Item> repairMaterials = this.getMaterials();
        ItemStack result = ItemStack.EMPTY;
        for (int i = 0; i < craftingInput.getContainerSize(); ++i) {
            ItemStack item = craftingInput.getItem(i);
            if (item.is(AetherIIItems.BROKEN_ITEM.get())) {
                BrokenStack brokenStack = ItemDefaults.get(item, ItemDefaults.BROKEN_STACK);
                if (brokenStack != null && repairMaterials.containsKey(brokenStack.stack().getItem())) {
                    result = brokenStack.stack().copy();
                    result.setDamageValue(0);
                }
            }
        }
        return result;
    }

    @Override
    public RecipeSerializer<LootRepairRecipe> getSerializer() {
        return SERIALIZER;
    }
}
