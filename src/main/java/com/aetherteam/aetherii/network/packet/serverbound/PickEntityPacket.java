package com.aetherteam.aetherii.network.packet.serverbound;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.api.entity.CustomPickItemEntity;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@EventBusSubscriber(modid = "aether_ii_modern_compat")
public record PickEntityPacket(int entityId, boolean includeData) implements CustomPacketPayload {
    public static final Type<PickEntityPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "pick_entity"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PickEntityPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, PickEntityPacket::entityId,
            ByteBufCodecs.BOOL, PickEntityPacket::includeData,
            PickEntityPacket::new);

    @Override
    public Type<PickEntityPacket> type() { return TYPE; }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar(AetherII.MODID).versioned("1.0.0").optional().playToServer(TYPE, STREAM_CODEC, (packet, context) -> {
            if (!(context.player() instanceof ServerPlayer player) || !player.isCreative()) return;
            var target = player.serverLevel().getEntity(packet.entityId());
            if (!(target instanceof CustomPickItemEntity pickable) || !target.isPickable()
                    || !player.canInteractWithEntity(target, 0) || !player.hasLineOfSight(target)) return;
            var stack = pickable.getPickResult(player, packet.includeData());
            if (stack == null || stack.isEmpty()) return;
            player.getInventory().setPickedItem(stack);
            player.inventoryMenu.broadcastChanges();
            player.connection.send(new ClientboundSetCarriedItemPacket(player.getInventory().selected));
        });
    }
}
