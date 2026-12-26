package com.aetherteam.aetherii.network.packet.serverbound;
import com.aetherteam.aetherii.compat.forge.AetherIIAttachments;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.attachment.AetherIIDataAttachments;
import com.aetherteam.aetherii.attachment.player.AetherIIPlayerAttachment;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;

public record MovementDataPacket(boolean isJumping, boolean isMovingHorizontally, boolean isMovingOverall) {
    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "movement_data");

    public static final StreamCodec<FriendlyByteBuf, MovementDataPacket> STREAM_CODEC = StreamCodec.of((b, v) -> {
        CompatCodecs.BOOL.encode(b, v.isJumping());
        CompatCodecs.BOOL.encode(b, v.isMovingHorizontally());
        CompatCodecs.BOOL.encode(b, v.isMovingOverall());
    }, b -> new MovementDataPacket(CompatCodecs.BOOL.decode(b), CompatCodecs.BOOL.decode(b), CompatCodecs.BOOL.decode(b)));

    public static void execute(MovementDataPacket payload, NetworkEvent.Context context) {
        Player playerEntity = context.getSender();
        if (playerEntity != null && playerEntity.level().getServer() != null && playerEntity instanceof ServerPlayer serverPlayer) {
            AetherIIPlayerAttachment attachment = AetherIIAttachments.get(serverPlayer, AetherIIDataAttachments.PLAYER);
            attachment.setJumping(payload.isJumping());
            attachment.setMovingHorizontally(payload.isMovingHorizontally());
            attachment.setMovingOverall(payload.isMovingOverall());
        }
    }
}
