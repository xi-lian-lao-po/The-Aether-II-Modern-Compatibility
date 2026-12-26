package com.aetherteam.aetherii.recipe.input;

import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;

public final class SingleRecipeInputWithRandom extends net.minecraft.world.SimpleContainer {
    private final RandomSource random;
    public SingleRecipeInputWithRandom(ItemStack item, RandomSource randomSource) {
        super(item);
        this.random = randomSource;
    }
    public ItemStack item() { return getItem(0); }
    public RandomSource randomSource() { return random; }
}
