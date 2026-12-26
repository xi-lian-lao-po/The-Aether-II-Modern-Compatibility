package com.aetherteam.aetherii.blockentity;

import com.aetherteam.aetherii.compat.forge.AetherIIItemData;
import com.aetherteam.aetherii.compat.forge.CompatCodecs;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import com.aetherteam.aetherii.client.AetherIIClientProxy;
import com.aetherteam.aetherii.item.components.AetherIIDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.data.ModelProperty;

public abstract class CopyBlockEntity extends BlockEntity {
    protected BlockState copyState;

    public CopyBlockEntity(BlockEntityType<? extends CopyBlockEntity> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
    }

    public BlockState getCopyState() {
        return this.copyState;
    }

    public void setCopyState(BlockState copyState) {
        this.copyState = copyState;
    }

    @Override
    protected void saveAdditional(CompoundTag output) {
        super.saveAdditional(output);
        if (this.copyState != null) {
            output.put("copy_state", CompatCodecs.require(BlockState.CODEC.encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, this.copyState)));
        }
        if (this.copyState == null) return;
        net.minecraft.nbt.CompoundTag values = output.getCompound(AetherIIItemData.ROOT);
            values.put(AetherIIDataComponents.BLOCK_STATE.id().toString(), CompatCodecs.require(AetherIIDataComponents.BLOCK_STATE.codec().encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, this.copyState)));
            output.put(AetherIIItemData.ROOT, values);
    }

    @Override
    public void load(CompoundTag input) {
        super.load(input);
        this.copyState = input.contains("copy_state") ? BlockState.CODEC.parse(net.minecraft.nbt.NbtOps.INSTANCE, input.get("copy_state")).result().orElse(null) : null;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        this.setChanged();
        this.getLevel().blockEvent(this.getBlockPos(), this.getBlockState().getBlock(), 1, 0);
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (this.level != null) {
            BlockPos pos = this.getBlockPos();
            this.level.getLightEngine().checkBlock(pos);
            this.requestModelDataUpdate();
            if (this.level.isClientSide()) {
                AetherIIClientProxy.setSectionDirty(SectionPos.of(pos));
            }
        }
    }

    @Override
    public boolean triggerEvent(int id, int type) {
        if (id == 1) {
            this.setChanged();
            return true;
        } else {
            return super.triggerEvent(id, type);
        }
    }

    @Override
    public void handleUpdateTag(CompoundTag input) {
        super.handleUpdateTag(input);
        this.requestModelDataUpdate();
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket packet) {
        super.onDataPacket(net, packet);
        this.requestModelDataUpdate();
        this.getLevel().sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), Block.UPDATE_ALL);
    }

    @Override
    public CompoundTag getUpdateTag() {
        return this.saveWithoutMetadata();
    }

    @Override
    public ModelData getModelData() {
        if (this.copyState != null) {
            return ModelData.builder().with(CopyData.PROPERTY, new CopyData(this.copyState)).build();
        }
        return super.getModelData();
    }

    public BlockState open(Level level, BlockPos pos) {
        return null;
    }

    public BlockState close(Level level, BlockPos pos) {
        return null;
    }

    public BlockState destroy(Level level, BlockPos pos) {
        return null;
    }

    public abstract ItemStack getItem();

    public record CopyData(BlockState state) {
        public static final ModelProperty<CopyData> PROPERTY = new ModelProperty<>();
    }
}
