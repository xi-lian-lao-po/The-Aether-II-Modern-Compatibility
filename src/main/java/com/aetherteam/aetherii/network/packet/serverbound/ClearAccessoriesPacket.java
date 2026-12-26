package com.aetherteam.aetherii.network.packet.serverbound;
import com.aetherteam.aetherii.compat.forge.AetherIIAttachments;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.attachment.AetherIIDataAttachments;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;

public record ClearAccessoriesPacket() {
    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "clear_accessories");

    public static final StreamCodec<FriendlyByteBuf, ClearAccessoriesPacket> STREAM_CODEC = StreamCodec.of((buf, packet) -> {}, buf -> new ClearAccessoriesPacket());

    public static void execute(ClearAccessoriesPacket payload, NetworkEvent.Context context) {
        Player playerEntity = context.getSender();
        if (playerEntity != null && playerEntity.level().getServer() != null && playerEntity instanceof ServerPlayer serverPlayer) {
            AetherIIAttachments.get(serverPlayer, AetherIIDataAttachments.ACCESSORIES).clearContent();
        }
    }
}
