package com.aetherteam.aetherii.network.packet.serverbound;
import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.inventory.menu.GuidebookEquipmentMenu;
import com.aetherteam.aetherii.network.packet.clientbound.ClientGrabItemPacket;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import com.aetherteam.aetherii.compat.forge.CompatCodecs;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import com.aetherteam.aetherii.compat.forge.AetherIINetwork;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkHooks;

public record OpenGuidebookPacket(ItemStack carryStack) {
    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "open_guidebook");

    public static final StreamCodec<FriendlyByteBuf, OpenGuidebookPacket> STREAM_CODEC = StreamCodec.of((b, v) -> {
        CompatCodecs.ITEM_STACK.encode(b, v.carryStack());
    }, b -> new OpenGuidebookPacket(CompatCodecs.ITEM_STACK.decode(b)));

    public static void execute(OpenGuidebookPacket payload, NetworkEvent.Context context) {
        Player playerEntity = context.getSender();
        if (playerEntity != null && playerEntity.level().getServer() != null && playerEntity instanceof ServerPlayer serverPlayer) {
            ItemStack itemStack = serverPlayer.isCreative() ? payload.carryStack() : serverPlayer.containerMenu.getCarried();
            serverPlayer.containerMenu.setCarried(ItemStack.EMPTY);
            NetworkHooks.openScreen(serverPlayer, new SimpleMenuProvider(
                    (id, inventory, user) -> new GuidebookEquipmentMenu(id, inventory),
                    Component.translatable("gui.aether_ii.guidebook.equipment.title")),
                    buffer -> buffer.writeInt(-1));
            if (!itemStack.isEmpty()) {
                serverPlayer.containerMenu.setCarried(itemStack);
                AetherIINetwork.sendToPlayer(serverPlayer, new ClientGrabItemPacket(itemStack));
            }
        }
    }
}
