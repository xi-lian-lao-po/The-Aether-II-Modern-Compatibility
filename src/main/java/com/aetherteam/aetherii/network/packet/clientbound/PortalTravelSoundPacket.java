package com.aetherteam.aetherii.network.packet.clientbound;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.block.portal.PortalClientUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;

public record PortalTravelSoundPacket() {
    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "play_portal_travel_sound");

    public static final StreamCodec<FriendlyByteBuf, PortalTravelSoundPacket> STREAM_CODEC = StreamCodec.of((buf, packet) -> {}, buf -> new PortalTravelSoundPacket());

    public static void execute(PortalTravelSoundPacket payload, NetworkEvent.Context context) {
        ClientHandler.execute(payload, context);
    }

    private static final class ClientHandler {
        private static void execute(PortalTravelSoundPacket payload, NetworkEvent.Context context) {
            if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null) {
                PortalClientUtil.playTravelSound();
            }
        }
    }
}
