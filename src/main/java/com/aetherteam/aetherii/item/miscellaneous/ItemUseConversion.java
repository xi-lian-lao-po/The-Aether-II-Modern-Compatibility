package com.aetherteam.aetherii.item.miscellaneous;

import com.aetherteam.aetherii.recipe.recipes.block.MatchEventRecipe;
import com.aetherteam.aetherii.compat.nitrogen.recipe.recipes.BlockStateRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public interface ItemUseConversion<R extends MatchEventRecipe & BlockStateRecipe> {
    default <T extends R> InteractionResult convertBlock(com.aetherteam.aetherii.recipe.set.AetherIIRecipePropertySets propertySet, RecipeType<T> recipeType, UseOnContext context) {
        Player player = context.getPlayer();
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        ItemStack heldItem = context.getItemInHand();
        BlockState oldBlockState = level.getBlockState(pos);

        if (propertySet.test(level.getRecipeManager(), oldBlockState.getBlock().asItem().getDefaultInstance())) {
            if (level instanceof ServerLevel serverLevel) {
                for (RecipeHolder<T> recipe : serverLevel.getRecipeManager().getAllRecipesFor(recipeType)) { // 获取指定类型的配方
                    if (recipe != null) {
                        BlockState newState = recipe.value().getResultState(oldBlockState); // 将原方块属性传给结果方块
                        if (recipe.value().matches(player, level, pos, heldItem, oldBlockState, newState, recipeType)) { // 检查配方匹配和事件取消状态
                            if (recipe.value().convert(level, pos, newState, recipe.value().getFunction())) { // 在服务端按配方转化方块
                                if (player != null && !player.getAbilities().instabuild) { // 按条件消耗转化物品
                                    heldItem.shrink(1);
                                }
                                return InteractionResult.CONSUME;
                            }
                        }
                    }
                }
            } else {
                return InteractionResult.SUCCESS;
            }
        }

        return InteractionResult.PASS;
    }

    default <T extends R> boolean convertBlockWithoutContext(RecipeType<T> recipeType, ServerLevel level, BlockPos pos, ItemStack stack) {
        if (!level.isClientSide()) {
            BlockState oldBlockState = level.getBlockState(pos);
            for (RecipeHolder<T> recipe : level.getRecipeManager().getAllRecipesFor(recipeType)) {
                if (recipe != null) {
                    BlockState newState = recipe.value().getResultState(oldBlockState);
                    if (recipe.value().matches(null, level, pos, null, oldBlockState, newState, recipeType)) {
                        if (recipe.value().convert(level, pos, newState, recipe.value().getFunction())) {
                            stack.shrink(1);
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }
}
