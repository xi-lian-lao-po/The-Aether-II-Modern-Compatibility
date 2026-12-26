package com.aetherteam.aetherii.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.ticks.ContainerSingleItem;
import javax.annotation.Nullable;

public class VaseBlockEntity extends net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity implements ContainerSingleItem {
    public static final String TAG_ITEM = "item";
    public static final int EVENT_POT_WOBBLES = 1;
    public long wobbleStartedAtTick;
    public @Nullable WobbleStyle lastWobbleStyle;
    private net.minecraft.core.NonNullList<ItemStack> contents = net.minecraft.core.NonNullList.withSize(1, ItemStack.EMPTY);

    public VaseBlockEntity(BlockPos pos, BlockState state) {
        super(AetherIIBlockEntityTypes.VASE.get(), pos, state);
        contents.set(0, ItemStack.EMPTY);
    }

    protected void saveAdditional(CompoundTag output) {
        super.saveAdditional(output);
        if (!this.trySaveLootTable(output) && !contents.get(0).isEmpty()) {
            output.put("item", contents.get(0).save(new CompoundTag()));
        }

    }

    public void load(CompoundTag output) {
        super.load(output);
        if (!this.tryLoadLootTable(output)) {
            contents.set(0, ItemStack.of(output.getCompound("item")));
        } else {
            contents.set(0, ItemStack.EMPTY);
        }

    }

    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    public CompoundTag getUpdateTag() {
        return this.saveWithoutMetadata();
    }

    public Direction getDirection() {
        return this.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);
    }

    @Override public int getContainerSize() { return 1; }
    @Override protected net.minecraft.core.NonNullList<ItemStack> getItems() { return contents; }
    @Override protected void setItems(net.minecraft.core.NonNullList<ItemStack> items) { contents = items; }
    @Override protected net.minecraft.network.chat.Component getDefaultName() { return getBlockState().getBlock().getName(); }
    @Override protected net.minecraft.world.inventory.AbstractContainerMenu createMenu(int id, net.minecraft.world.entity.player.Inventory inventory) {
        // 物品仅通过方块交互和容器接口存取，不开启界面。
        return null;
    }

    public ItemStack getTheItem() {
        this.unpackLootTable(null);
        return contents.get(0);
    }

    public ItemStack splitTheItem(int count) {
        this.unpackLootTable(null);
        ItemStack itemstack = contents.get(0).split(count);
        if (contents.get(0).isEmpty()) {
            contents.set(0, ItemStack.EMPTY);
        }

        return itemstack;
    }

    public void setTheItem(ItemStack item) {
        this.unpackLootTable(null);
        contents.set(0, item);
        setChanged();
    }

    public BlockEntity getContainerBlockEntity() {
        return this;
    }

    @Override
    public net.minecraft.world.phys.AABB getRenderBoundingBox() {
        BlockPos pos = this.getBlockPos();
        return new net.minecraft.world.phys.AABB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 1.3, pos.getZ() + 1);
    }

    public void wobble(WobbleStyle wobbleStyle) {
        if (this.level != null && !this.level.isClientSide()) {
            this.level.blockEvent(this.getBlockPos(), this.getBlockState().getBlock(), 1, wobbleStyle.ordinal());
        }

    }

    public boolean triggerEvent(int p_306146_, int p_305858_) {
        if (this.level != null && p_306146_ == 1 && p_305858_ >= 0 && p_305858_ < VaseBlockEntity.WobbleStyle.values().length) {
            this.wobbleStartedAtTick = this.level.getGameTime();
            this.lastWobbleStyle = VaseBlockEntity.WobbleStyle.values()[p_305858_];
            return true;
        } else {
            return super.triggerEvent(p_306146_, p_305858_);
        }
    }

    public enum WobbleStyle {
        POSITIVE(7),
        NEGATIVE(10);

        public final int duration;

        WobbleStyle(int duration) {
            this.duration = duration;
        }
    }
}
