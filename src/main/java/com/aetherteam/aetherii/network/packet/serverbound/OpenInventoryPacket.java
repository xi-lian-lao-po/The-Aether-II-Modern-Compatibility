package com.aetherteam.aetherii.network.packet.serverbound;
import com.aetherteam.aetherii.compat.forge.CompatCodecs;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.network.packet.clientbound.ClientGrabItemPacket;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import com.aetherteam.aetherii.compat.forge.AetherIINetwork;
import net.minecraftforge.network.NetworkEvent;

public record OpenInventoryPacket(ItemStack carryStack) {
    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "open_inventory");

    public static final StreamCodec<FriendlyByteBuf, OpenInventoryPacket> STREAM_CODEC = StreamCodec.of((b, v) -> {
        CompatCodecs.ITEM_STACK.encode(b, v.carryStack());
    }, b -> new OpenInventoryPacket(CompatCodecs.ITEM_STACK.decode(b)));

    public static void execute(OpenInventoryPacket payload, NetworkEvent.Context context) {
        Player playerEntity = context.getSender();
        if (playerEntity != null && playerEntity.level().getServer() != null && playerEntity instanceof ServerPlayer serverPlayer) {
            ItemStack itemStack = serverPlayer.isCreative() ? payload.carryStack() : serverPlayer.containerMenu.getCarried();
            serverPlayer.containerMenu.setCarried(ItemStack.EMPTY);
            serverPlayer.doCloseContainer();
            if (!itemStack.isEmpty()) {
                if (!serverPlayer.isCreative()) {
                    serverPlayer.containerMenu.setCarried(itemStack);
                    AetherIINetwork.sendToPlayer(serverPlayer, new ClientGrabItemPacket(itemStack));
                }
            }
        }
    }
}
