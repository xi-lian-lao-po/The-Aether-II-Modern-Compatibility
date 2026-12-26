package com.aetherteam.aetherii.network.packet.serverbound;
import net.minecraftforge.network.NetworkEvent;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.api.entity.CustomPickItemEntity;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;

import net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public record PickEntityPacket(int entityId, boolean includeData) {
    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "pick_entity");
    public static final StreamCodec<FriendlyByteBuf, PickEntityPacket> STREAM_CODEC = StreamCodec.of((b, v) -> {
        CompatCodecs.VAR_INT.encode(b, v.entityId());
        CompatCodecs.BOOL.encode(b, v.includeData());
    }, b -> new PickEntityPacket(CompatCodecs.VAR_INT.decode(b), CompatCodecs.BOOL.decode(b)));

    public static void execute(PickEntityPacket packet, NetworkEvent.Context context) {
        ServerPlayer player = context.getSender();
        if (player == null || !player.isCreative()) return;
        var target = player.serverLevel().getEntity(packet.entityId());
        if (!(target instanceof CustomPickItemEntity pickable) || !target.isPickable()
                || !player.canReach(target, 0) || !player.hasLineOfSight(target)) return;
        var stack = pickable.getPickResult(player, packet.includeData());
        if (stack == null || stack.isEmpty()) return;
        player.getInventory().setPickedItem(stack);
        player.inventoryMenu.broadcastChanges();
        player.connection.send(new ClientboundSetCarriedItemPacket(player.getInventory().selected));
    }
}
