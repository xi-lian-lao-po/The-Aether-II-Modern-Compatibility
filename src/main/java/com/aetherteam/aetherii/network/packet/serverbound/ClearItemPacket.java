package com.aetherteam.aetherii.network.packet.serverbound;

import com.aetherteam.aetherii.AetherII;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

public record ClearItemPacket() {
    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "clear_items");

    public static final StreamCodec<FriendlyByteBuf, ClearItemPacket> STREAM_CODEC = StreamCodec.of((buf, packet) -> packet.write(buf), ClearItemPacket::decode);

    public void write(FriendlyByteBuf buf) { }

    public static ClearItemPacket decode(FriendlyByteBuf buf) {
        return new ClearItemPacket();
    }

    public static void execute(ClearItemPacket payload, NetworkEvent.Context context) {
        Player playerEntity = context.getSender();
        if (playerEntity != null && playerEntity.level().getServer() != null && playerEntity instanceof ServerPlayer serverPlayer) {
            serverPlayer.containerMenu.setCarried(ItemStack.EMPTY);
        }
    }
}
