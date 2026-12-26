package com.aetherteam.aetherii.event;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.fml.LogicalSide;

/** 冻结配方生效前触发 */
public abstract class FreezeEvent extends Event implements ICancellableEvent {
    private final LevelAccessor level;
    private final BlockPos pos;
    private final BlockState priorBlock;
    private BlockState frozenBlock;

     
    public FreezeEvent(LevelAccessor level, BlockPos pos, BlockState priorBlock, BlockState frozenBlock) {
        this.level = level;
        this.pos = pos;
        this.priorBlock = priorBlock;
        this.frozenBlock = frozenBlock;
    }

    /** 冻结发生的世界 */
    public LevelAccessor getLevel() {
        return this.level;
    }

    /** 冻结位置 */
    public BlockPos getPos() {
        return this.pos;
    }

    /** 冻结前的方块状态 */
    public BlockState getPriorBlock() {
        return this.priorBlock;
    }

    /** 冻结后的方块状态 */
    public BlockState getFrozenBlock() {
        return this.frozenBlock;
    }

    /** 替换冻结结果 */
    public void setFrozenBlock(BlockState frozenBlock) {
        this.frozenBlock = frozenBlock;
    }

    /** 方块触发冻结配方时调用 */
    public static class FreezeFromBlock extends FreezeEvent implements ICancellableEvent {
        private final BlockPos sourcePos;
        private final BlockState sourceBlock;

         
        public FreezeFromBlock(LevelAccessor level, BlockPos pos, BlockPos sourcePos, BlockState priorBlock, BlockState frozenBlock, BlockState sourceBlock) {
            super(level, pos, priorBlock, frozenBlock);
            this.sourcePos = sourcePos;
            this.sourceBlock = sourceBlock;
        }

        /** 触发冻结的方块状态 */
        public BlockState getSourceBlock() {
            return this.sourceBlock;
        }

        /** 触发冻结的源方块位置 */
        public BlockPos getSourcePos() {
            return this.sourcePos;
        }
    }

    /** 物品触发冻结配方时调用 */
    public static class FreezeFromItem extends FreezeEvent implements ICancellableEvent {
        private final ItemStack sourceStack;

         
        public FreezeFromItem(LevelAccessor level, BlockPos pos, BlockState priorBlock, BlockState frozenBlock, ItemStack sourceStack) {
            super(level, pos, priorBlock, frozenBlock);
            this.sourceStack = sourceStack;
        }

        /** 触发冻结的物品栈 */
        public ItemStack getSourceStack() {
            return this.sourceStack;
        }
    }
}
