package com.aetherteam.aetherii.network.packet.clientbound;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.client.AetherIIKeyMappings;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;

public record AerbunnyMessagePacket() {
    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "aerbunny_message");

    public static final StreamCodec<FriendlyByteBuf, AerbunnyMessagePacket> STREAM_CODEC = StreamCodec.of((buf, packet) -> {}, buf -> new AerbunnyMessagePacket());

    public static void execute(AerbunnyMessagePacket payload, NetworkEvent.Context context) {
        ClientHandler.execute(payload, context);
    }

    private static final class ClientHandler {
        private static void execute(AerbunnyMessagePacket payload, NetworkEvent.Context context) {
            if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null) {
                Component component = Component.translatable("aether_ii.message.passenger.onboard", AetherIIKeyMappings.ALLOW_DISMOUNTING_PASSENGER.getTranslatedKeyMessage(), Minecraft.getInstance().options.keyUse.getTranslatedKeyMessage());
                Minecraft.getInstance().gui.setOverlayMessage(component, false);
                Minecraft.getInstance().getNarrator().sayNow(component);
            }
        }
    }
}
