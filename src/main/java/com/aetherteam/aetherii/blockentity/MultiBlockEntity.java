package com.aetherteam.aetherii.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class MultiBlockEntity extends BlockEntity {
    private BlockPos levelOriginPos;

    public MultiBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
    }

    @Override
    public void load(CompoundTag input) {
        super.load(input);
        int[] positions = input.getIntArray("origin");
        if (positions.length == 3) {
            this.levelOriginPos = new BlockPos(positions[0], positions[1], positions[2]);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag output) {
        super.saveAdditional(output);
        if (this.levelOriginPos != null) {
            output.putIntArray("origin", new int[]{this.levelOriginPos.getX(), this.levelOriginPos.getY(), this.levelOriginPos.getZ()});
        }
    }

    @Override
    public void handleUpdateTag(CompoundTag input) {
        this.load(input);
    }

    @Override
    public CompoundTag getUpdateTag() {
        return this.saveWithoutMetadata();
    }

    public void setLevelOriginPos(BlockPos levelOriginPos) {
        this.levelOriginPos = levelOriginPos;
    }

    public BlockPos getLevelOriginPos() {
        return this.levelOriginPos;
    }

    public boolean isOrigin() {
        return this.getLevelOriginPos() == this.getBlockPos();
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
