package com.aetherteam.aetherii.item.components;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;
import net.minecraft.world.item.ItemStack;
import java.util.Objects;

public record BrokenStack(ItemStack stack) {
    public static final Codec<BrokenStack> CODEC = RecordCodecBuilder.create((builder) -> builder.group(
            net.minecraft.nbt.CompoundTag.CODEC.xmap(tag -> tag.isEmpty() ? ItemStack.EMPTY : ItemStack.of(tag), (ItemStack item) -> item.isEmpty() ? new net.minecraft.nbt.CompoundTag() : item.save(new net.minecraft.nbt.CompoundTag())).fieldOf("stack").forGetter(BrokenStack::stack)
    ).apply(builder, BrokenStack::new));
    public static final StreamCodec<FriendlyByteBuf, BrokenStack> STREAM_CODEC = com.aetherteam.aetherii.compat.forge.CompatCodecs.fromCodec(CODEC);

    @Override
    public int hashCode() {
        return Objects.hashCode(this.stack());
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        } else {
            if (other instanceof BrokenStack otherValue) {
            ItemStack otherStack = otherValue.stack();
                return ItemStack.matches(otherStack, this.stack());
            } else {
                return false;
            }
        }
    }
}
