package com.aetherteam.aetherii.network.packet.serverbound;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.inventory.menu.ArkeniumForgeMenu;
import com.aetherteam.aetherii.item.components.ReinforcementTier;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;

public record ForgeUpgradePacket(ReinforcementTier tier) {
    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "forge_upgrade");

    public static final StreamCodec<FriendlyByteBuf, ForgeUpgradePacket> STREAM_CODEC = StreamCodec.of((b, v) -> {
        ReinforcementTier.STREAM_CODEC.encode(b, v.tier());
    }, b -> new ForgeUpgradePacket(ReinforcementTier.STREAM_CODEC.decode(b)));

    public static void execute(ForgeUpgradePacket payload, NetworkEvent.Context context) {
        Player playerEntity = context.getSender();
        if (playerEntity.containerMenu instanceof ArkeniumForgeMenu menu) {
            if (menu.stillValid(playerEntity)) {
                menu.upgradeItem(playerEntity.level().registryAccess(), payload.tier());
            }
        }
    }
}
