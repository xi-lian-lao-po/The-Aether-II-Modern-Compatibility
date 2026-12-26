package com.aetherteam.aetherii.compat.forge;

import com.mojang.serialization.Codec;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import java.util.*;
import java.util.function.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.INBTSerializable;
import com.aetherteam.aetherii.compat.forge.AetherIINetwork.SyncAttachmentPacket;

public final class AetherIIAttachments {
    private static final Map<String,Key<?>> KEYS = new LinkedHashMap<>();

    public static final class Key<T> {
        private final String id;
        private final Function<ICapabilityProvider,T> factory;
        private final BiFunction<ICapabilityProvider,T,Tag> encoder;
        private final BiFunction<ICapabilityProvider,Tag,T> decoder;
        private final boolean copyOnDeath, synced;
        private StreamCodec<FriendlyByteBuf,T> stream;

        // 例如玩家身上的投射物只在网络传输，存档编解码器不包含这个字段。
        public Key<T> network(StreamCodec<FriendlyByteBuf,T> codec) {
            if (!synced || stream != null) throw new IllegalStateException(id);
            stream = Objects.requireNonNull(codec);
            return this;
        }

        private Key(String name, Function<ICapabilityProvider,T> factory, BiFunction<ICapabilityProvider,T,Tag> encoder,
                    BiFunction<ICapabilityProvider,Tag,T> decoder, boolean copyOnDeath, boolean synced) {
            this.id = ResourceLocation.fromNamespaceAndPath("aether_ii",name).toString();
            this.factory = factory;
            this.encoder = encoder;
            this.decoder = decoder;
            this.copyOnDeath = copyOnDeath;
            this.synced = synced;
            if (KEYS.putIfAbsent(id,this) != null) throw new IllegalArgumentException("Duplicate attachment " + id);
        }
        public String id() { return id; }
    }

    private static RegistryOps<Tag> ops(ICapabilityProvider owner) {
        return RegistryOps.create(NbtOps.INSTANCE,level(owner).registryAccess());
    }
    public static <T> Key<T> register(String name, Supplier<T> factory, Codec<T> codec, boolean copyOnDeath, boolean synced) {
        return register(name,o -> factory.get(),codec,copyOnDeath,synced);
    }
    public static <T> Key<T> register(String name, Function<ICapabilityProvider,T> factory, Codec<T> codec,
                                       boolean copyOnDeath, boolean synced) {
        return new Key<>(name,factory,(o,value) -> CompatCodecs.require(codec.encodeStart(ops(o),value)),
                (o,tag) -> CompatCodecs.require(codec.parse(ops(o),tag)),copyOnDeath,synced);
    }
    public static <N extends Tag,T extends INBTSerializable<N>> Key<T> serializable(
            String name, Function<ICapabilityProvider,T> factory, boolean copyOnDeath, boolean synced) {
        return new Key<>(name,factory,(o,value) -> value.serializeNBT(),(o,tag) -> {
            T value = factory.apply(o);
            @SuppressWarnings("unchecked") N typed = (N)tag;
            value.deserializeNBT(typed);
            return value;
        },copyOnDeath,synced);
    }
    public static <T> Key<T> transientKey(String name, Function<ICapabilityProvider,T> factory) {
        return new Key<>(name,factory,null,null,false,false);
    }

    public abstract static class Data implements INBTSerializable<CompoundTag> {
        private final ICapabilityProvider owner;
        private final Map<Key<?>,Object> values = new HashMap<>();
        private CompoundTag pending = new CompoundTag();

        protected Data(ICapabilityProvider owner) { this.owner = owner; }

        @SuppressWarnings("unchecked")
        private <T> T get(Key<T> key) {
            if (!values.containsKey(key)) {
                T value = pending.contains(key.id) && key.decoder != null
                        ? key.decoder.apply(owner,pending.get(key.id)) : key.factory.apply(owner);
                values.put(key,Objects.requireNonNull(value));
                pending.remove(key.id);
            }
            return (T)values.get(key);
        }

        private <T> void write(CompoundTag tag, Key<T> key) {
            if (values.containsKey(key) && key.encoder != null)
                tag.put(key.id,key.encoder.apply(owner,get(key)).copy());
            else if (pending.contains(key.id)) tag.put(key.id,pending.get(key.id).copy());
        }
        private <T> void writeSync(CompoundTag tag, Key<T> key) {
            if (key.stream == null) { write(tag,key); return; }
            if (!values.containsKey(key) && !pending.contains(key.id)) return;
            var buf = new FriendlyByteBuf(Unpooled.buffer());
            try {
                key.stream.encode(buf,get(key));
                byte[] bytes = new byte[buf.readableBytes()];
                buf.readBytes(bytes);
                tag.putByteArray(key.id,bytes);
            } finally { buf.release(); }
        }
        private <T> void readSync(CompoundTag tag, Key<T> key) {
            values.remove(key);
            pending.remove(key.id);
            if (!tag.contains(key.id)) return;
            if (key.stream == null) {
                pending.put(key.id,tag.get(key.id).copy());
                return;
            }
            var buf = new FriendlyByteBuf(Unpooled.wrappedBuffer(tag.getByteArray(key.id)));
            try { values.put(key,key.stream.decode(buf)); }
            finally { buf.release(); }
        }
        CompoundTag snapshot(Predicate<Key<?>> filter) {
            CompoundTag result = new CompoundTag();
            for (Key<?> key : KEYS.values()) if (filter.test(key)) write(result,key);
            return result;
        }
        @Override public CompoundTag serializeNBT() {
            var result = pending.copy();
            for (var key : values.keySet()) write(result,key);
            return result;
        }
        @Override public void deserializeNBT(CompoundTag nbt) {
            values.clear();
            pending = nbt.copy();
        }
        void merge(CompoundTag nbt) {
            for (String id : nbt.getAllKeys()) {
                Key<?> key = KEYS.get(id);
                if (key == null) continue;
                values.remove(key);
                pending.put(id,nbt.get(id).copy());
            }
        }
    }

    private static Level level(ICapabilityProvider owner) {
        return owner instanceof Level level ? level : ((Entity)owner).level();
    }
    public static <T> T get(ICapabilityProvider owner, Key<T> key) { return AetherIICapabilities.data(owner).get(key); }
    public static boolean has(ICapabilityProvider owner, Key<?> key) {
        Data data = AetherIICapabilities.dataOrNull(owner);
        return data != null && (data.values.containsKey(key) || data.pending.contains(key.id));
    }
    public static <T> void set(ICapabilityProvider owner, Key<T> key, T value) {
        Data data = AetherIICapabilities.dataOrNull(owner);
        if (data == null) return;
        data.pending.remove(key.id);
        data.values.put(key,Objects.requireNonNull(value));
        if (key.synced) sync(owner,key);
    }
    public static void remove(ICapabilityProvider owner, Key<?> key) {
        Data data = AetherIICapabilities.dataOrNull(owner);
        if (data == null) return;
        data.pending.remove(key.id);
        data.values.remove(key);
        if (key.synced) sync(owner,key);
    }

    private static SyncAttachmentPacket packet(ICapabilityProvider owner, CompoundTag tag) {
        Entity entity = owner instanceof Entity e ? e : null;
        return new SyncAttachmentPacket(level(owner).dimension().location(),entity == null ? -1 : entity.getId(),
                entity == null ? new UUID(0,0) : entity.getUUID(),tag);
    }
    public static void sync(ICapabilityProvider owner, Key<?> key) {
        if (!key.synced || level(owner).isClientSide()) return;
        Data data = AetherIICapabilities.dataOrNull(owner);
        if (data == null) return;
        CompoundTag tag = new CompoundTag();
        data.writeSync(tag,key);
        tag.putString("key",key.id);
        var message = packet(owner,tag);
        if (owner instanceof Entity entity) AetherIINetwork.sendToTrackingAndSelf(entity,message);
        else AetherIINetwork.sendToDimension(level(owner),message);
    }
    public static void syncTo(ICapabilityProvider owner, ServerPlayer player) {
        Data data = AetherIICapabilities.dataOrNull(owner);
        if (data == null) return;
        CompoundTag tag = new CompoundTag();
        for (Key<?> key : KEYS.values()) if (key.synced) data.writeSync(tag,key);
        if (!tag.isEmpty() || owner instanceof ServerPlayer || owner instanceof Level)
            AetherIINetwork.sendToPlayer(player,packet(owner,tag));
    }
    static void receive(ICapabilityProvider owner, CompoundTag tag) {
        Data data = AetherIICapabilities.dataOrNull(owner);
        if (data == null) return;
        for (Key<?> key : KEYS.values()) {
            if (!key.synced || tag.contains("key") && !key.id.equals(tag.getString("key"))) continue;
            data.readSync(tag,key);
        }
    }
    static void clonePlayer(Entity old, Entity next, boolean death) {
        Data from = AetherIICapabilities.data(old);
        AetherIICapabilities.data(next).merge(from.snapshot(key -> !death || key.copyOnDeath));
    }
}
