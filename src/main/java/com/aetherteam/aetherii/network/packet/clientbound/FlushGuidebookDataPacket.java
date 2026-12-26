package com.aetherteam.aetherii.network.packet.clientbound;
import com.aetherteam.aetherii.compat.forge.AetherIIAttachments;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.attachment.AetherIIDataAttachments;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;

public record FlushGuidebookDataPacket() {
    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "flush_guidebook_data");

    public static final StreamCodec<FriendlyByteBuf, FlushGuidebookDataPacket> STREAM_CODEC = StreamCodec.of((buf, packet) -> packet.write(buf), FlushGuidebookDataPacket::decode);

    public void write(FriendlyByteBuf buf) { }

    public static FlushGuidebookDataPacket decode(FriendlyByteBuf buf) {
        return new FlushGuidebookDataPacket();
    }

    public static void execute(FlushGuidebookDataPacket payload, NetworkEvent.Context context) {
        ClientHandler.execute(payload, context);
    }

    private static final class ClientHandler {
        private static void execute(FlushGuidebookDataPacket payload, NetworkEvent.Context context) {
            if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null) {
                AetherIIAttachments.get(Minecraft.getInstance().player, AetherIIDataAttachments.GUIDEBOOK_DISCOVERY).clearEntries();
            }
        }
    }
}
