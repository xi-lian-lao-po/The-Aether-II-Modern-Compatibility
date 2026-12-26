package com.aetherteam.aetherii.compat.nitrogen.recipe.input;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.Container;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public record BlockStateRecipeInput(BlockPos pos, BlockState state) implements Container {
    public BlockStateRecipeInput() { this(null, null); }

    @Override
    public ItemStack getItem(int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean isEmpty() { return true; }
    @Override public ItemStack removeItem(int index, int amount) { return ItemStack.EMPTY; }
    @Override public ItemStack removeItemNoUpdate(int index) { return ItemStack.EMPTY; }
    @Override public void setItem(int index, ItemStack stack) { throw new UnsupportedOperationException(); }
    @Override public void setChanged() {}
    @Override public boolean stillValid(net.minecraft.world.entity.player.Player player) { return true; }
    @Override public void clearContent() {}
    @Override public int getContainerSize() {
        return 0;
    }
}
