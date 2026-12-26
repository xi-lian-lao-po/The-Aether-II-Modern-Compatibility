package com.aetherteam.aetherii.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.ticks.ContainerSingleItem;

public class GuardianDonationBoxBlockEntity extends net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity implements ContainerSingleItem {
    private net.minecraft.core.NonNullList<ItemStack> contents = net.minecraft.core.NonNullList.withSize(1, ItemStack.EMPTY);

    public GuardianDonationBoxBlockEntity(BlockPos pos, BlockState state) {
        super(AetherIIBlockEntityTypes.GUARDIAN_DONATION_BOX.get(), pos, state);
        contents.set(0, ItemStack.EMPTY);
    }

    @Override
    protected void saveAdditional(CompoundTag output) {
        super.saveAdditional(output);
        if (!this.trySaveLootTable(output) && !contents.get(0).isEmpty()) {
            output.put("item", contents.get(0).save(new CompoundTag()));
        }
    }

    @Override
    public void load(CompoundTag output) {
        super.load(output);
        if (!this.tryLoadLootTable(output)) {
            contents.set(0, ItemStack.of(output.getCompound("item")));
        } else {
            contents.set(0, ItemStack.EMPTY);
        }
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag() {
        return this.saveWithoutMetadata();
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
        ItemStack stack = contents.get(0).split(count);
        if (contents.get(0).isEmpty()) {
            contents.set(0, ItemStack.EMPTY);
        }
        return stack;
    }

    public void setTheItem(ItemStack item) {
        this.unpackLootTable(null);
        contents.set(0, item);
        setChanged();
    }

    public BlockEntity getContainerBlockEntity() {
        return this;
    }
}
