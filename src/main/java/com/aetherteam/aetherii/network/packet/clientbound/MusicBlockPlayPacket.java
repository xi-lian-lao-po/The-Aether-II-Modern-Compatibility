package com.aetherteam.aetherii.network.packet.clientbound;
import com.aetherteam.aetherii.network.AetherIIPacketHandler;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.client.AetherIIClientProxy;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;

import net.minecraft.resources.ResourceLocation;

import net.minecraftforge.network.NetworkEvent;

public record MusicBlockPlayPacket(net.minecraft.world.item.RecordItem songHolder, BlockPos pos) {
    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "music_block_play");

    public static final StreamCodec<FriendlyByteBuf, MusicBlockPlayPacket> STREAM_CODEC = StreamCodec.of((b, v) -> {
        AetherIIPacketHandler.RECORD.encode(b, v.songHolder());
        AetherIIPacketHandler.POS.encode(b, v.pos());
    }, b -> new MusicBlockPlayPacket(AetherIIPacketHandler.RECORD.decode(b), AetherIIPacketHandler.POS.decode(b)));

    public static void execute(MusicBlockPlayPacket payload, NetworkEvent.Context context) {
        ClientHandler.execute(payload, context);
    }

    private static final class ClientHandler {
        private static void execute(MusicBlockPlayPacket payload, NetworkEvent.Context context) {
            if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null) {
                AetherIIClientProxy.playMusicBlock(payload.songHolder(), payload.pos());
            }
        }
    }
}
