package com.aetherteam.aetherii.event;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.player.PlayerEvent;

import javax.annotation.Nullable;

/** 使用物品后、方块转化前触发，未取消时转化并消耗物品 */
@net.minecraftforge.eventbus.api.Cancelable
public class ItemUseConvertEvent extends PlayerEvent {
    private final LevelAccessor level;
    private final BlockPos pos;
    @Nullable
    private final ItemStack itemStack;
    private final RecipeType<?> recipeType;
    private final BlockState oldBlockState;
    private BlockState newBlockState;

    public ItemUseConvertEvent(@Nullable Player player, LevelAccessor level, BlockPos pos, @Nullable ItemStack itemStack, BlockState oldBlockState, BlockState newBlockState, RecipeType<?> recipe) {
        super(player);
        this.level = level;
        this.pos = pos;
        this.itemStack = itemStack;
        this.oldBlockState = oldBlockState;
        this.newBlockState = newBlockState;
        this.recipeType = recipe;
    }

    /** 转化发生的世界 */
    public LevelAccessor getLevel() {
        return this.level;
    }

    /** 转化位置 */
    public BlockPos getPos() {
        return this.pos;
    }

    /** 触发转化的物品栈 */
    @Nullable
    public ItemStack getItemStack() {
        return this.itemStack;
    }

    /** 配方类型 */
    public RecipeType<?> getRecipeType() {
        return this.recipeType;
    }

    /** 转化前的方块状态 */
    public BlockState getOldBlockState() {
        return this.oldBlockState;
    }

    /** 转化结果 */
    public BlockState getNewBlockState() {
        return this.newBlockState;
    }

    /** 替换转化结果 */
    public void setNewBlockState(BlockState newBlockState) {
        this.newBlockState = newBlockState;
    }
}
