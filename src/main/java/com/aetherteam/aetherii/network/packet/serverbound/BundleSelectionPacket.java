package com.aetherteam.aetherii.network.packet.serverbound;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.item.BeastPeltBundleItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.component.BundleContents;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record BundleSelectionPacket(int container, int slot, int index) implements CustomPacketPayload {
    public static final Type<BundleSelectionPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "bundle_selection"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BundleSelectionPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, BundleSelectionPacket::container,
            ByteBufCodecs.VAR_INT, BundleSelectionPacket::slot,
            ByteBufCodecs.VAR_INT, BundleSelectionPacket::index, BundleSelectionPacket::new);

    @Override
    public Type<BundleSelectionPacket> type() {
        return TYPE;
    }

    public static void execute(BundleSelectionPacket packet, IPayloadContext context) {
        var player = context.player();
        var menu = player.containerMenu;
        if (player.isSpectator() || menu.containerId != packet.container || !menu.stillValid(player)
                || packet.slot < 0 || packet.slot >= menu.slots.size()) return;
        var slot = menu.getSlot(packet.slot);
        var stack = slot.getItem();
        if (!(stack.getItem() instanceof BeastPeltBundleItem) || !slot.isActive() || !slot.allowModification(player)) return;
        var contents = stack.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
        if (packet.index < -1 || packet.index >= BeastPeltBundleItem.visibleCount(contents)) return;
        BeastPeltBundleItem.select(stack, packet.index);
        menu.broadcastChanges();
    }
}
