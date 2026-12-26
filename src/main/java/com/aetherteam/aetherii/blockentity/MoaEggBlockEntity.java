package com.aetherteam.aetherii.blockentity;

import com.aetherteam.aetherii.item.ItemDefaults;
import com.aetherteam.aetherii.compat.forge.AetherIIItemData;
import com.aetherteam.aetherii.compat.forge.CompatCodecs;
import net.minecraft.nbt.CompoundTag;
import com.aetherteam.aetherii.block.miscellaneous.MoaEggBlock;
import com.aetherteam.aetherii.item.components.MoaEggType;
import net.minecraft.core.BlockPos;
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
    public void load(CompoundTag input) {
        super.load(input);
        this.placedBy = input.hasUUID("PlacedBy") ? input.getUUID("PlacedBy") : null;
    }

    @Override
    protected void saveAdditional(CompoundTag output) {
        super.saveAdditional(output);
        if (this.placedBy != null) {
            output.putUUID("PlacedBy", this.placedBy);
        }
        var state = this.getBlockState();
        net.minecraft.nbt.CompoundTag values = output.getCompound(AetherIIItemData.ROOT);
            values.put(ItemDefaults.MOA_EGG_TYPE.id().toString(), CompatCodecs.require(ItemDefaults.MOA_EGG_TYPE.codec().encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, new MoaEggType(state.getValue(MoaEggBlock.KERATIN), state.getValue(MoaEggBlock.EYES), state.getValue(MoaEggBlock.FEATHERS), this.getBlockState().getValue(MoaEggBlock.FEATHER_SHAPE)))));
            output.put(AetherIIItemData.ROOT, values);
    }
}
