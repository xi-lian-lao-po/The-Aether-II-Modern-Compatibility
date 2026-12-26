package com.aetherteam.aetherii.network.packet.clientbound;
import com.aetherteam.aetherii.network.AetherIIPacketHandler;

import com.aetherteam.aetherii.AetherII;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

public record BreakItemPacket(int entityId, ItemStack stack) {
    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "break_item");

    public static final StreamCodec<FriendlyByteBuf, BreakItemPacket> STREAM_CODEC = StreamCodec.of((b, v) -> {
        AetherIIPacketHandler.INT.encode(b, v.entityId());
        CompatCodecs.ITEM_STACK.encode(b, v.stack());
    }, b -> new BreakItemPacket(AetherIIPacketHandler.INT.decode(b), CompatCodecs.ITEM_STACK.decode(b)));

    public static void execute(BreakItemPacket payload, NetworkEvent.Context context) {
        ClientHandler.execute(payload, context);
    }

    private static final class ClientHandler {
        private static void execute(BreakItemPacket payload, NetworkEvent.Context context) {
            if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null) {
                if (Minecraft.getInstance().level.getEntity(payload.entityId()) instanceof LivingEntity livingEntity) {
                    ItemStack itemStack = payload.stack();
                    if (!itemStack.isEmpty()) {
                        ((com.aetherteam.aetherii.mixin.mixins.common.accessor.LivingEntityAccessor) livingEntity)
                                .aether_ii$breakItem(itemStack);
                    }
                }
            }
        }
    }
}
