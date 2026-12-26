package com.aetherteam.aetherii.compat.forge;

import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;
import java.util.*;
import java.util.function.BiConsumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;

public final class AetherIINetwork {
    public static final String VERSION = "1.0.0";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            ResourceLocation.parse("aether_ii_modern_compat:main"), () -> VERSION, VERSION::equals, VERSION::equals);
    private static final Set<Integer> IDS = new HashSet<>();

    public record SyncAttachmentPacket(ResourceLocation dimension, int entityId, UUID uuid, CompoundTag data) {}
    public record SyncDataMapsPacket(String json) {}

    public static void init() {
        register(0,SyncAttachmentPacket.class,NetworkDirection.PLAY_TO_CLIENT,StreamCodec.of((buf,p) -> {
            buf.writeResourceLocation(p.dimension);
            buf.writeInt(p.entityId);
            buf.writeUUID(p.uuid);
            buf.writeNbt(p.data);
        }, buf -> new SyncAttachmentPacket(buf.readResourceLocation(),buf.readInt(),buf.readUUID(),
                Objects.requireNonNull(buf.readNbt()))), (p,ctx) -> Client.receive(p));
        register(1,SyncDataMapsPacket.class,NetworkDirection.PLAY_TO_CLIENT,
                StreamCodec.of((buf,p) -> buf.writeUtf(p.json,524288),buf -> new SyncDataMapsPacket(buf.readUtf(524288))),
                (p,ctx) -> AetherIIDataMaps.receive(p.json));
    }

    public static <T> void register(int id, Class<T> type, NetworkDirection direction,
                                    StreamCodec<FriendlyByteBuf,T> codec, BiConsumer<T,NetworkEvent.Context> handler) {
        if (!IDS.add(id)) throw new IllegalArgumentException("Duplicate packet " + id);
        CHANNEL.registerMessage(id,type,(value,buf) -> codec.encode(buf,value),codec::decode,(value,ctx) -> {
            var context = ctx.get();
            context.enqueueWork(() -> handler.accept(value,context));
            context.setPacketHandled(true);
        },Optional.of(direction));
    }

    public static void sendToServer(Object packet) { CHANNEL.sendToServer(packet); }
    public static void sendToPlayer(ServerPlayer player, Object packet) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),packet);
    }
    public static void sendToTracking(Entity entity, Object packet) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> entity),packet);
    }
    public static void sendToTrackingAndSelf(Entity entity, Object packet) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> entity),packet);
    }
    public static void sendToDimension(Level level, Object packet) {
        CHANNEL.send(PacketDistributor.DIMENSION.with(level::dimension),packet);
    }
    public static void sendToAll(Object packet) { CHANNEL.send(PacketDistributor.ALL.noArg(),packet); }

    private static final class Client {
        static void receive(SyncAttachmentPacket packet) {
            Level level = net.minecraft.client.Minecraft.getInstance().level;
            if (level == null || !level.dimension().location().equals(packet.dimension)) return;
            if (packet.entityId == -1) AetherIIAttachments.receive(level,packet.data);
            else {
                Entity entity = level.getEntity(packet.entityId);
                if (entity != null && entity.getUUID().equals(packet.uuid)) AetherIIAttachments.receive(entity,packet.data);
            }
        }
    }
}
