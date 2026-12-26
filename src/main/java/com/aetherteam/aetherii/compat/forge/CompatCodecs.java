package com.aetherteam.aetherii.compat.forge;

import com.mojang.serialization.*;
import java.util.*;
import java.util.function.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public final class CompatCodecs {
    public static final Codec<Component> COMPONENT = Codec.STRING.xmap(
            s -> Objects.requireNonNull(Component.Serializer.fromJson(s)), Component.Serializer::toJson);
    public static ResourceLocation id(String value) { return ResourceLocation.parse(value); }
    public static ResourceLocation id(String namespace, String path) { return ResourceLocation.fromNamespaceAndPath(namespace, path); }
    public static <T> T require(DataResult<T> result) {
        return result.getOrThrow(false, error -> { throw new IllegalArgumentException(error); });
    }

    public interface StreamCodec<B extends FriendlyByteBuf, T> {
        void encode(B buffer, T value);
        T decode(B buffer);

        static <B extends FriendlyByteBuf, T> StreamCodec<B,T> of(BiConsumer<B,T> encoder, Function<B,T> decoder) {
            return new StreamCodec<>() {
                public void encode(B buf, T value) { encoder.accept(buf, value); }
                public T decode(B buf) { return decoder.apply(buf); }
            };
        }

        default <U> StreamCodec<B,U> map(Function<T,U> read, Function<U,T> write) {
            return of((b,v) -> encode(b,write.apply(v)), b -> read.apply(decode(b)));
        }
    }

    public static final StreamCodec<FriendlyByteBuf,net.minecraft.world.item.ItemStack> ITEM_STACK =
            StreamCodec.of((buf,stack) -> {
                buf.writeItem(stack);
                buf.writeNbt(AetherIIItemData.transientData(stack));
            },buf -> {
                var stack = buf.readItem();
                var data = buf.readNbt();
                if (!stack.isEmpty() && data != null) AetherIIItemData.readTransientData(stack,data);
                return stack;
            });
    public static final StreamCodec<FriendlyByteBuf,ResourceLocation> RESOURCE_LOCATION =
            StreamCodec.of(FriendlyByteBuf::writeResourceLocation, FriendlyByteBuf::readResourceLocation);
    public static final StreamCodec<FriendlyByteBuf,String> STRING_UTF8 =
            StreamCodec.of(FriendlyByteBuf::writeUtf, FriendlyByteBuf::readUtf);
    public static final StreamCodec<FriendlyByteBuf,Integer> VAR_INT =
            StreamCodec.of(FriendlyByteBuf::writeVarInt, FriendlyByteBuf::readVarInt);
    public static final StreamCodec<FriendlyByteBuf,Boolean> BOOL =
            StreamCodec.of(FriendlyByteBuf::writeBoolean, FriendlyByteBuf::readBoolean);
    public static <T> StreamCodec<FriendlyByteBuf,T> fromCodec(Codec<T> codec) {
        return StreamCodec.of((b,v) -> b.writeJsonWithCodec(codec,v), b -> b.readJsonWithCodec(codec));
    }
    public static <T> StreamCodec<FriendlyByteBuf,Optional<T>> optional(StreamCodec<FriendlyByteBuf,T> codec) {
        return StreamCodec.of((b,v) -> b.writeOptional(v,codec::encode), b -> b.readOptional(codec::decode));
    }
    public static <T> StreamCodec<FriendlyByteBuf,List<T>> list(StreamCodec<FriendlyByteBuf,T> codec) {
        return StreamCodec.of((b,v) -> b.writeCollection(v,codec::encode), b -> b.readList(codec::decode));
    }
}
