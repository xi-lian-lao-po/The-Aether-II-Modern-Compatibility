package com.aetherteam.aetherii.network.packet.serverbound;
import com.aetherteam.aetherii.compat.forge.AetherIIAttachments;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.attachment.AetherIIDataAttachments;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;

public record OutpostRespawnPacket() {
    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "outpost_respawn");

    public static final StreamCodec<FriendlyByteBuf, OutpostRespawnPacket> STREAM_CODEC = StreamCodec.of((buf, packet) -> packet.write(buf),
            OutpostRespawnPacket::decode);

    public void write(FriendlyByteBuf buf) {

    }

    public static OutpostRespawnPacket decode(FriendlyByteBuf buf) {
        return new OutpostRespawnPacket();
    }

    public static void execute(OutpostRespawnPacket payload, NetworkEvent.Context context) {
        Player playerEntity = context.getSender();
        if (playerEntity != null && playerEntity.level().getServer() != null && playerEntity.isDeadOrDying() && !AetherIIAttachments.get(playerEntity, AetherIIDataAttachments.OUTPOST_TRACKER).getCampfirePositions().isEmpty()) {
            AetherIIAttachments.get(playerEntity, AetherIIDataAttachments.OUTPOST_TRACKER).setShouldRespawnAtOutpost(true);
        }
    }
}
