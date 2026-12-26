package com.aetherteam.aetherii.item.consumeeffect;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public interface ConsumeEffect {
    record Type<T extends ConsumeEffect>(MapCodec<T> codec, StreamCodec<FriendlyByteBuf, T> streamCodec) {}

    Type<?> getType();
    boolean apply(Level level, ItemStack stack, LivingEntity entity);
}
