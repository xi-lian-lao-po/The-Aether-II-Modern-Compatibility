package com.aetherteam.aetherii.compat.nitrogen.recipe.recipes;

import com.aetherteam.aetherii.compat.nitrogen.recipe.BlockPropertyPair;
import com.aetherteam.aetherii.compat.nitrogen.recipe.BlockStateIngredient;
import com.aetherteam.aetherii.compat.nitrogen.recipe.input.BlockStateRecipeInput;
import net.minecraft.commands.CommandFunction.CacheableFunction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.crafting.Recipe;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;

public interface BlockStateRecipe extends Recipe<BlockStateRecipeInput> {
    BlockStateIngredient getIngredient();

    BlockPropertyPair getResult();

    BlockState getResultState(BlockState originalState);

    boolean matches(Level level, BlockPos pos, BlockState state);

    Optional<CacheableFunction> getFunction();

    Optional<ResourceLocation> getFunctionId();

    // 方块原地转换通过世界坐标执行，不接受工作台容器。
    @Override
    default boolean matches(BlockStateRecipeInput input, Level level) {
        return input.state() != null && input.pos() != null && matches(level, input.pos(), input.state());
    }

    @Override
    default ItemStack assemble(BlockStateRecipeInput input, net.minecraft.core.RegistryAccess registries) {
        return ItemStack.EMPTY;
    }

    @Override
    default ItemStack getResultItem(net.minecraft.core.RegistryAccess registries) {
        return new ItemStack(getResult().block());
    }

    @Override
    default boolean isSpecial() { return true; }

    @Override
    default boolean canCraftInDimensions(int width, int height) { return false; }
}
