package com.aetherteam.aetherii.network.packet.clientbound;
import com.aetherteam.aetherii.network.AetherIIPacketHandler;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.client.event.hooks.RenderHooks;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;

/** 同步首领血条。 */
public abstract class BossInfoPacket {
    protected final UUID bossEvent;
    protected final int entityID;

    public BossInfoPacket(UUID bossEvent, int entityID) {
        this.bossEvent = bossEvent;
        this.entityID = entityID;
    }

    /** 在客户端添加血条。 */
    public static class Display extends BossInfoPacket {
        public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "add_custom_bossbar");

        public static final StreamCodec<FriendlyByteBuf, Display> STREAM_CODEC = StreamCodec.of((b, v) -> {
            AetherIIPacketHandler.UUID_CODEC.encode(b, v.getBossEvent());
            AetherIIPacketHandler.INT.encode(b, v.getEntityID());
        }, b -> new Display(AetherIIPacketHandler.UUID_CODEC.decode(b), AetherIIPacketHandler.INT.decode(b)));

        public Display(UUID bossEvent, int entityID) {
            super(bossEvent, entityID);
        }

        public static void execute(Display payload, NetworkEvent.Context context) {
            ClientHandler.execute(payload, context);
        }

        private static final class ClientHandler {
            private static void execute(Display payload, NetworkEvent.Context context) {
                RenderHooks.BOSS_EVENTS.put(payload.bossEvent, payload.entityID);
            }
        }
    }

    /** 在客户端移除血条。 */
    public static class Remove extends BossInfoPacket {
        public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "remove_custom_bossbar");

        public static final StreamCodec<FriendlyByteBuf, Remove> STREAM_CODEC = StreamCodec.of((b, v) -> {
            AetherIIPacketHandler.UUID_CODEC.encode(b, v.getBossEvent());
            AetherIIPacketHandler.INT.encode(b, v.getEntityID());
        }, b -> new Remove(AetherIIPacketHandler.UUID_CODEC.decode(b), AetherIIPacketHandler.INT.decode(b)));

        public Remove(UUID bossEvent, int entityID) {
            super(bossEvent, entityID);
        }

        public static void execute(Remove payload, NetworkEvent.Context context) {
            ClientHandler.execute(payload, context);
        }

        private static final class ClientHandler {
            private static void execute(Remove payload, NetworkEvent.Context context) {
                RenderHooks.BOSS_EVENTS.remove(payload.bossEvent);
            }
        }
    }

    public UUID getBossEvent() {
        return this.bossEvent;
    }

    public int getEntityID() {
        return this.entityID;
    }
}
