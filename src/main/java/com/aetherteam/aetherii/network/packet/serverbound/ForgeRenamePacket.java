package com.aetherteam.aetherii.network.packet.serverbound;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.inventory.menu.ArkeniumForgeMenu;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;

public record ForgeRenamePacket(String name) {
    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "forge_rename");

    public static final StreamCodec<FriendlyByteBuf, ForgeRenamePacket> STREAM_CODEC = StreamCodec.of((b, v) -> {
        CompatCodecs.STRING_UTF8.encode(b, v.name());
    }, b -> new ForgeRenamePacket(CompatCodecs.STRING_UTF8.decode(b)));

    public static void execute(ForgeRenamePacket payload, NetworkEvent.Context context) {
        Player playerEntity = context.getSender();
        if (playerEntity.containerMenu instanceof ArkeniumForgeMenu menu) {
            if (menu.stillValid(playerEntity)) {
                menu.setItemName(payload.name());
            }
        }
    }
}
