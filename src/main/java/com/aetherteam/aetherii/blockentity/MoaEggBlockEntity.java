package com.aetherteam.aetherii.blockentity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;

import com.aetherteam.aetherii.block.miscellaneous.MoaEggBlock;
import com.aetherteam.aetherii.item.components.AetherIIDataComponents;
import com.aetherteam.aetherii.item.components.MoaEggType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

public class MoaEggBlockEntity extends BlockEntity {
    @Nullable
    private java.util.UUID placedBy;
    public int tickCount;

    public MoaEggBlockEntity(BlockPos pos, BlockState state) {
        super(AetherIIBlockEntityTypes.MOA_EGG.get(), pos, state);
    }

    @Nullable
    public java.util.UUID getPlacedBy() {
        return placedBy;
    }

    public void setPlacedBy(@Nullable java.util.UUID placedBy) {
        this.placedBy = placedBy;
        this.setChanged();
    }

    public void setPlacedBy(@Nullable Player placedBy) {
        this.placedBy = placedBy == null ? null : placedBy.getUUID();
        this.setChanged();
    }

    public static void tick(Level level, BlockPos blockPos, BlockState blockState, MoaEggBlockEntity moaEggBlockEntity) {
        moaEggBlockEntity.tickCount++;
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        var state = this.getBlockState();
        components.set(AetherIIDataComponents.MOA_EGG_TYPE, new MoaEggType(state.getValue(MoaEggBlock.KERATIN), state.getValue(MoaEggBlock.EYES), state.getValue(MoaEggBlock.FEATHERS), this.getBlockState().getValue(MoaEggBlock.FEATHER_SHAPE)));
    }

    @Override
    protected void loadAdditional(CompoundTag input, HolderLookup.Provider registries) {
        super.loadAdditional(input, registries);
        this.placedBy = input.hasUUID("PlacedBy") ? input.getUUID("PlacedBy") : null;
    }

    @Override
    protected void saveAdditional(CompoundTag output, HolderLookup.Provider registries) {
        super.saveAdditional(output, registries);
        if (this.placedBy != null) {
            output.putUUID("PlacedBy", this.placedBy);
        }
    }
}