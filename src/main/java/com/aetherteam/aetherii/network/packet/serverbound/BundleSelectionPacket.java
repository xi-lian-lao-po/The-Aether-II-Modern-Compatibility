package com.aetherteam.aetherii.network.packet.serverbound;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.item.BeastPeltBundleItem;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;

public record BundleSelectionPacket(int container, int slot, int index) {
    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "bundle_selection");
    public static final StreamCodec<FriendlyByteBuf, BundleSelectionPacket> STREAM_CODEC = StreamCodec.of((b, v) -> {
        CompatCodecs.VAR_INT.encode(b, v.container());
        CompatCodecs.VAR_INT.encode(b, v.slot());
        CompatCodecs.VAR_INT.encode(b, v.index());
    }, b -> new BundleSelectionPacket(CompatCodecs.VAR_INT.decode(b), CompatCodecs.VAR_INT.decode(b), CompatCodecs.VAR_INT.decode(b)));

    public static void execute(BundleSelectionPacket packet, NetworkEvent.Context context) {
        var player = context.getSender();
        var menu = player.containerMenu;
        if (player.isSpectator() || menu.containerId != packet.container || !menu.stillValid(player)
                || packet.slot < 0 || packet.slot >= menu.slots.size()) return;
        var slot = menu.getSlot(packet.slot);
        var stack = slot.getItem();
        if (!(stack.getItem() instanceof BeastPeltBundleItem) || !slot.isActive() || !slot.allowModification(player)) return;
        int visible = BeastPeltBundleItem.visibleCount(BeastPeltBundleItem.contents(stack));
        if (packet.index < -1 || packet.index >= visible) return;
        BeastPeltBundleItem.select(stack, packet.index);
        menu.broadcastChanges();
    }
}
