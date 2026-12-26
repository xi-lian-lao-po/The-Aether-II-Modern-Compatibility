package com.aetherteam.aetherii.blockentity;

import com.aetherteam.aetherii.item.ItemDefaults;
import com.aetherteam.aetherii.compat.forge.AetherIIItemData;
import com.aetherteam.aetherii.compat.forge.CompatCodecs;
import java.util.Optional;
import javax.annotation.Nullable;
import com.aetherteam.aetherii.api.Mural;
import com.aetherteam.aetherii.block.AetherIIBlocks;
import com.aetherteam.aetherii.block.dungeon.MuralBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.data.ModelProperty;

public class MuralBlockEntity extends BlockEntity {
    @Nullable
    private Holder<Mural> mural;

    public MuralBlockEntity(BlockPos pos, BlockState state) {
        super(AetherIIBlockEntityTypes.MURAL.get(), pos, state);
    }

    @Override
    protected void saveAdditional(CompoundTag output) {
        super.saveAdditional(output);
        if (this.mural != null) {
            output.put("mural", CompatCodecs.require(Mural.CODEC.encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, this.mural)));
        }
        if (this.mural != null) {
            var blockState = this.getBlockState();
            int offsetX = blockState.getValue(MuralBlock.X_OFFSET);
            int offsetY = blockState.getValue(MuralBlock.Y_OFFSET);
            var mural = this.mural.value();
            net.minecraft.nbt.CompoundTag values = output.getCompound(AetherIIItemData.ROOT);
            values.put(ItemDefaults.MURAL_SECTION.id().toString(), CompatCodecs.require(ItemDefaults.MURAL_SECTION.codec().encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, new MuralSection(this.mural, Math.min(offsetX, mural.width() - 1), Math.min(offsetY, mural.height() - 1)))));
            output.put(AetherIIItemData.ROOT, values);
        }
    }

    @Override
    public void load(CompoundTag input) {
        super.load(input);
        this.mural = input.contains("mural") ? Mural.CODEC.parse(net.minecraft.nbt.NbtOps.INSTANCE, input.get("mural")).result().orElse(null) : null;
    }

    public static ItemStack createMuralItem(@Nullable Holder<Mural> muralHolder, int offsetX, int offsetY) {
        ItemStack itemstack = AetherIIBlocks.MURAL.get().asItem().getDefaultInstance();
        if (muralHolder != null) {
            var mural = muralHolder.value();
            AetherIIItemData.set(itemstack, ItemDefaults.MURAL_SECTION, new MuralSection(muralHolder, net.minecraft.util.Mth.clamp(offsetX, 0, mural.width() - 1), net.minecraft.util.Mth.clamp(offsetY, 0, mural.height() - 1)));
        } else {
            AetherIIItemData.remove(itemstack, ItemDefaults.MURAL_SECTION);
        }
        return itemstack;
    }

    public Direction getDirection() {
        return this.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);
    }

    public Optional<Holder<Mural>> getMural() {
        return Optional.ofNullable(this.mural);
    }

    public void setMural(Optional<Holder<Mural>> mural) {
        this.setMural(mural.orElse(null));
    }

    public void setMural(@Nullable Holder<Mural> mural) {
        this.mural = mural == null ? null : mural;
    }

    public int getMuralOffsetX() {
        return this.getBlockState().getValue(MuralBlock.X_OFFSET);
    }

    public int getMuralOffsetY() {
        return this.getBlockState().getValue(MuralBlock.Y_OFFSET);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @SuppressWarnings("deprecation")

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

    public record MuralData(Direction facing, MuralSection section) {
        public static final ModelProperty<MuralData> PROPERTY = new ModelProperty<>();
    }

    @Override
    public ModelData getModelData() {
        Holder<Mural> mural = this.getMural().orElse(null);
        BlockState blockState = this.getBlockState();
        if (mural != null) {
            return ModelData.builder().with(MuralData.PROPERTY, new MuralData(this.getDirection(), new MuralSection(mural, blockState.getValue(MuralBlock.X_OFFSET), blockState.getValue(MuralBlock.Y_OFFSET)))).build();
        }
        return super.getModelData();
    }
}
