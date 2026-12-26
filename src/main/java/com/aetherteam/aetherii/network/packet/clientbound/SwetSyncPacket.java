package com.aetherteam.aetherii.network.packet.clientbound;
import com.aetherteam.aetherii.network.AetherIIPacketHandler;
import com.aetherteam.aetherii.compat.forge.AetherIIAttachments;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.attachment.AetherIIDataAttachments;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkEvent;

public record SwetSyncPacket(int entityID, CompoundTag compoundTag) {
    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "swet_sync");

    public static final StreamCodec<FriendlyByteBuf, SwetSyncPacket> STREAM_CODEC = StreamCodec.of((b, v) -> {
        AetherIIPacketHandler.INT.encode(b, v.entityID());
        AetherIIPacketHandler.COMPOUND_TAG.encode(b, v.compoundTag());
    }, b -> new SwetSyncPacket(AetherIIPacketHandler.INT.decode(b), AetherIIPacketHandler.COMPOUND_TAG.decode(b)));

    public static void execute(SwetSyncPacket payload, NetworkEvent.Context context) {
        ClientHandler.execute(payload, context);
    }

    private static final class ClientHandler {
        private static void execute(SwetSyncPacket payload, NetworkEvent.Context context) {
            if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null) {
                Level level = Minecraft.getInstance().player.level();
                if (level.getEntity(payload.entityID()) instanceof Player player) {
                    AetherIIAttachments.get(player, AetherIIDataAttachments.SWET_LATCH).deserializeNBT(payload.compoundTag());
                }
            }
        }
    }
}
