package com.aetherteam.aetherii.network.packet.clientbound;
import com.aetherteam.aetherii.compat.forge.CompatCodecs;

import com.aetherteam.aetherii.AetherII;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

public record ClientGrabItemPacket(ItemStack carryStack) {
    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "grab_from_inventory");

    public static final StreamCodec<FriendlyByteBuf, ClientGrabItemPacket> STREAM_CODEC = StreamCodec.of((b, v) -> {
        CompatCodecs.ITEM_STACK.encode(b, v.carryStack());
    }, b -> new ClientGrabItemPacket(CompatCodecs.ITEM_STACK.decode(b)));

    public static void execute(ClientGrabItemPacket payload, NetworkEvent.Context context) {
        ClientHandler.execute(payload, context);
    }

    private static final class ClientHandler {
        private static void execute(ClientGrabItemPacket payload, NetworkEvent.Context context) {
            if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null) {
                Minecraft.getInstance().player.containerMenu.setCarried(payload.carryStack());
            }
        }
    }
}
