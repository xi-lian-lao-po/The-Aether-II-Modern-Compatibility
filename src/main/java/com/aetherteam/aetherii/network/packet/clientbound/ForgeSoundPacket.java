package com.aetherteam.aetherii.network.packet.clientbound;
import com.aetherteam.aetherii.network.AetherIIPacketHandler;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.client.sound.AetherIISoundEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.network.NetworkEvent;

public record ForgeSoundPacket(BlockPos pos) {
    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "forge_sound");

    public static final StreamCodec<FriendlyByteBuf, ForgeSoundPacket> STREAM_CODEC = StreamCodec.of((b, v) -> {
        AetherIIPacketHandler.POS.encode(b, v.pos());
    }, b -> new ForgeSoundPacket(AetherIIPacketHandler.POS.decode(b)));

    public static void execute(ForgeSoundPacket payload, NetworkEvent.Context context) {
        ClientHandler.execute(payload, context);
    }

    private static final class ClientHandler {
        private static void execute(ForgeSoundPacket payload, NetworkEvent.Context context) {
            if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null) {
                Minecraft.getInstance().level.playLocalSound(payload.pos(), AetherIISoundEvents.BLOCK_ARKENIUM_FORGE_USE.get(), SoundSource.BLOCKS, 1.0F, Minecraft.getInstance().level.getRandom().nextFloat() * 0.1F + 0.9F, false);
            }
        }
    }
}
