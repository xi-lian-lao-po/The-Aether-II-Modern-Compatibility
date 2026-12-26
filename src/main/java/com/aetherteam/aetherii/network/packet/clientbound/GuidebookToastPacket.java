package com.aetherteam.aetherii.network.packet.clientbound;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.client.gui.GuidebookUtil;

import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;

public record GuidebookToastPacket(GuidebookNotification.Type toastType, GuidebookNotification.Icons toastIcon) {
    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "guidebook_toast");

    public static final StreamCodec<FriendlyByteBuf, GuidebookToastPacket> STREAM_CODEC = StreamCodec.of((b, v) -> {
        GuidebookNotification.Type.STREAM_CODEC.encode(b, v.toastType());
        GuidebookNotification.Icons.STREAM_CODEC.encode(b, v.toastIcon());
    }, b -> new GuidebookToastPacket(GuidebookNotification.Type.STREAM_CODEC.decode(b), GuidebookNotification.Icons.STREAM_CODEC.decode(b)));

    public static void execute(GuidebookToastPacket payload, NetworkEvent.Context context) {
        ClientHandler.execute(payload, context);
    }

    private static final class ClientHandler {
        private static void execute(GuidebookToastPacket payload, NetworkEvent.Context context) {
            if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null) {
                GuidebookUtil.addGuidebookToast(payload.toastType(), payload.toastIcon());
            }
        }
    }
}
