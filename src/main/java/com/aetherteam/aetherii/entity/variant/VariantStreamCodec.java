package com.aetherteam.aetherii.entity.variant;

import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;

import java.util.Objects;

final class VariantStreamCodec {
    private VariantStreamCodec() {}

    // 实体同步只在客户端解码。引用按注册键同步，内联变体按完整数据同步。
    static <T> StreamCodec<FriendlyByteBuf, Holder<T>> holder(ResourceKey<Registry<T>> registry, StreamCodec<FriendlyByteBuf, T> direct) {
        return StreamCodec.of((buf, holder) -> {
            var key = holder.unwrapKey();
            buf.writeBoolean(key.isPresent());
            if (key.isPresent()) buf.writeResourceKey(key.get());
            else direct.encode(buf, holder.value());
        }, buf -> buf.readBoolean() ? Client.resolve(registry, buf.readResourceKey(registry)) : Holder.direct(direct.decode(buf)));
    }

    private static final class Client {
        static <T> Holder<T> resolve(ResourceKey<Registry<T>> registry, ResourceKey<T> key) {
            var connection = Objects.requireNonNull(Minecraft.getInstance().getConnection());
            return connection.registryAccess().registryOrThrow(registry).getHolderOrThrow(key);
        }
    }
}
