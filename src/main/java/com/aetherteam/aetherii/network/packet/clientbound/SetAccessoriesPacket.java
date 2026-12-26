package com.aetherteam.aetherii.network.packet.clientbound;
import com.aetherteam.aetherii.compat.forge.CompatCodecs;
import com.aetherteam.aetherii.compat.forge.AetherIIAttachments;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.attachment.AetherIIDataAttachments;
import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Pair;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.List;

public record SetAccessoriesPacket(int entityId, List<Pair<Integer, ItemStack>> list) {
    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "set_accessories");

    public static final StreamCodec<FriendlyByteBuf, SetAccessoriesPacket> STREAM_CODEC = StreamCodec.of(SetAccessoriesPacket::toNetwork, SetAccessoriesPacket::fromNetwork);

    public static SetAccessoriesPacket fromNetwork(FriendlyByteBuf buffer) {
        List<Pair<Integer, ItemStack>> newList = Lists.newArrayList();
        int entityId = buffer.readVarInt();
        int i;
        do {
            i = buffer.readByte();
            int slot = i & 127;
            ItemStack itemstack = CompatCodecs.ITEM_STACK.decode(buffer);
            newList.add(Pair.of(slot, itemstack));
        } while((i & -128) != 0);
        return new SetAccessoriesPacket(entityId, newList);
    }

    public static void toNetwork(FriendlyByteBuf buffer, SetAccessoriesPacket packet) {
        buffer.writeVarInt(packet.entityId());
        int i = packet.list().size();
        for (int j = 0; j < i; ++j) {
            Pair<Integer, ItemStack> pair = packet.list().get(j);
            int slot = pair.getFirst();
            boolean flag = j != i - 1;
            buffer.writeByte(flag ? slot | -128 : slot);
            CompatCodecs.ITEM_STACK.encode(buffer, pair.getSecond());
        }
    }

    public static void execute(SetAccessoriesPacket payload, NetworkEvent.Context context) {
        ClientHandler.execute(payload, context);
    }

    private static final class ClientHandler {
        private static void execute(SetAccessoriesPacket payload, NetworkEvent.Context context) {
            if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null) {
                if (Minecraft.getInstance().level.getEntity(payload.entityId()) instanceof LivingEntity livingEntity) {
                    payload.list().forEach((pair) -> AetherIIAttachments.get(livingEntity, AetherIIDataAttachments.ACCESSORIES).setItemWithEquip(livingEntity, pair.getFirst(), pair.getSecond()));
                }
            }
        }
    }
}
