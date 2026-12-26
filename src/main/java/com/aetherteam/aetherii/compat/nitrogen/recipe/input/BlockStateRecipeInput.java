package com.aetherteam.aetherii.compat.nitrogen.recipe.input;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public record BlockStateRecipeInput(BlockPos pos, BlockState state) implements RecipeInput {
    public BlockStateRecipeInput() { this(null, null); }

    @Override
    public ItemStack getItem(int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public int size() {
        return 0;
    }
}
