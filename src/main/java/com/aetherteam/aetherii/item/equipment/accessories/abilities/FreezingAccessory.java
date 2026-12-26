package com.aetherteam.aetherii.item.equipment.accessories.abilities;

import com.aetherteam.aetherii.block.FreezingBehavior;
import com.aetherteam.aetherii.event.AetherEventDispatch;
import com.aetherteam.aetherii.event.FreezeEvent;
import com.aetherteam.aetherii.integration.AccessoryUtil;
import com.aetherteam.aetherii.item.AetherIIItems;
import com.aetherteam.aetherii.recipe.recipes.AetherIIRecipeTypes;
import com.aetherteam.aetherii.recipe.recipes.block.AccessoryFreezableRecipe;
import net.minecraft.commands.CacheableFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.FluidState;

import java.util.Optional;

public interface FreezingAccessory extends FreezingBehavior<ItemStack> {
    /** 非飞行、非旁观时冻结周围半径一点九格内的方块，每四格消耗一点耐久 */
    default void freezeTick(LivingEntity wearer, ItemStack stack) {
        if (wearer instanceof Player player && (player.getAbilities().flying || player.isSpectator())) {
            return;
        }

        int damage = this.freezeBlocks(wearer.level(), wearer.blockPosition(), stack, 1.9F);

        if (!(wearer.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!stack.is(AetherIIItems.ICESTONE_PENDANT)) {
            return;
        }
        if (!(wearer instanceof ServerPlayer serverPlayer)) {
            return;
        }

        ItemStack copyStack = stack.copy();
        stack.hurtAndBreak(damage / 3, serverLevel, wearer, item -> AccessoryUtil.breakAccessory(item, copyStack, serverPlayer));
    }

    /** 按饰品冻结配方替换方块 */
    @Override
    default int freezeFromRecipe(Level level, BlockPos pos, BlockPos origin, ItemStack source, int flag) {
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

            AccessoryFreezableRecipe freezableRecipe = null;

            for (RecipeHolder<AccessoryFreezableRecipe> holder : serverLevel.getRecipeManager().getAllRecipesFor(AetherIIRecipeTypes.ACCESSORY_FREEZABLE.get())) {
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
    default FreezeEvent onFreeze(LevelAccessor level, BlockPos pos, BlockPos origin, BlockState oldBlockState, BlockState newBlockState, ItemStack source) {
        return AetherEventDispatch.onItemFreezeFluid(level, pos, oldBlockState, newBlockState, source);
    }
}