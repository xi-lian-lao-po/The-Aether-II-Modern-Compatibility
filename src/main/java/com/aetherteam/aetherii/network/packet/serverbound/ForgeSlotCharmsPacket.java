package com.aetherteam.aetherii.network.packet.serverbound;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.inventory.menu.ArkeniumForgeMenu;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;

public record ForgeSlotCharmsPacket() {
    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "forge_slot_charms");

    public static final StreamCodec<FriendlyByteBuf, ForgeSlotCharmsPacket> STREAM_CODEC = StreamCodec.of((buf, packet) -> {}, buf -> new ForgeSlotCharmsPacket());

    public static void execute(ForgeSlotCharmsPacket payload, NetworkEvent.Context context) {
        Player playerEntity = context.getSender();
        if (playerEntity.containerMenu instanceof ArkeniumForgeMenu menu) {
            if (menu.stillValid(playerEntity)) {
                menu.slotCharms(playerEntity);
            }
        }
    }
}
