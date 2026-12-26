package com.aetherteam.aetherii.network.packet.clientbound;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.client.event.hooks.BiomeHooks;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraftforge.network.NetworkEvent;

import java.util.Map;

public record GrassTintSyncPacket(Map<ResourceKey<Biome>, Integer> types) {

    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "sync_grass_tint");

    public static final StreamCodec<FriendlyByteBuf, GrassTintSyncPacket> STREAM_CODEC = StreamCodec.of((buf, packet) -> packet.write(buf),
            GrassTintSyncPacket::decode);

    public void write(FriendlyByteBuf buf) {
        buf.writeMap(types, FriendlyByteBuf::writeResourceKey, FriendlyByteBuf::writeInt);
    }

    public static GrassTintSyncPacket decode(FriendlyByteBuf buf) {
        Map<ResourceKey<Biome>, Integer> map = buf.readMap(b1 -> b1.readResourceKey(Registries.BIOME), FriendlyByteBuf::readInt);
        return new GrassTintSyncPacket(map);
    }

    public static void execute(GrassTintSyncPacket packet, NetworkEvent.Context context) {
        ClientHandler.execute(packet, context);
    }

    private static final class ClientHandler {
        private static void execute(GrassTintSyncPacket packet, NetworkEvent.Context context) {
            if (Minecraft.getInstance().level != null) {
                BiomeHooks.acceptColors(Minecraft.getInstance().level.registryAccess().lookupOrThrow(Registries.BIOME), packet.types);
            }
        }
    }

}
