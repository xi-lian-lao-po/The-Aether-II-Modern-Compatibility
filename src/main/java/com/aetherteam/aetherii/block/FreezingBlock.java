package com.aetherteam.aetherii.block;

import com.aetherteam.aetherii.event.AetherEventDispatch;
import com.aetherteam.aetherii.event.FreezeEvent;
import com.aetherteam.aetherii.recipe.recipes.AetherIIRecipeTypes;
import com.aetherteam.aetherii.recipe.recipes.block.IcestoneFreezableRecipe;
import net.minecraft.commands.CacheableFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.FluidState;

import java.util.*;

public interface FreezingBlock extends FreezingBehavior<BlockState> {
    /** 早期版本以欧氏距离八格为球形边界 */
    float SQRT_8 = Mth.sqrt(8);

    List<Block> cachedBlocks = new ArrayList<>();
    List<Block> cachedResults = new ArrayList<>();

    /** 按冰石冻结配方替换方块 */
    @Override
    default int freezeFromRecipe(Level level, BlockPos pos, BlockPos origin, BlockState source, int flag) {
        if (level instanceof ServerLevel serverLevel) {
            BlockState oldBlockState = level.getBlockState(pos);
            FluidState fluidState = level.getFluidState(pos);
            boolean shouldDestroy = false;
            if (!fluidState.isEmpty() && !oldBlockState.is(fluidState.createLegacyBlock().getBlock()) && !oldBlockState.hasProperty(BlockStateProperties.WATERLOGGED)) { // 先破坏默认含有流体的方块，保留流体供冻结
                oldBlockState = fluidState.createLegacyBlock();
                shouldDestroy = true;
            }
            if (shouldDestroy) {
                level.destroyBlock(pos, true);
            }
            BlockState finalOldBlockState = oldBlockState;

            IcestoneFreezableRecipe freezableRecipe = null;

            for (RecipeHolder<IcestoneFreezableRecipe> holder : serverLevel.getRecipeManager().getAllRecipesFor(AetherIIRecipeTypes.ICESTONE_FREEZABLE.get())) {
                if (freezableRecipe == null || (freezableRecipe.getBiome().isEmpty() && holder.value().getBiome().isPresent())) {
                    if (holder.value().matches(level, pos, finalOldBlockState)) {
                        freezableRecipe = holder.value();
                    }
                }
            }
            if (freezableRecipe != null) {
                BlockState newBlockState = freezableRecipe.getResultState(oldBlockState);
                Optional<CacheableFunction> function = freezableRecipe.getFunction();
                return this.freezeBlockAt(level, pos, origin, oldBlockState, newBlockState, function, source, flag);
            }
        }
        return 0;
    }

    @Override
    default FreezeEvent onFreeze(LevelAccessor level, BlockPos pos, BlockPos origin, BlockState oldBlockState, BlockState newBlockState, BlockState source) {
        return AetherEventDispatch.onBlockFreezeFluid(level, pos, origin, oldBlockState, newBlockState, source);
    }
}