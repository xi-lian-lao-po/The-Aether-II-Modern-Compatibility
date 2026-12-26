package com.aetherteam.aetherii.network.packet.serverbound;
import com.aetherteam.aetherii.network.AetherIIPacketHandler;
import com.aetherteam.aetherii.compat.forge.AetherIIAttachments;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.attachment.AetherIIDataAttachments;
import com.aetherteam.aetherii.item.components.AetherIIDataComponents;
import com.aetherteam.aetherii.item.miscellaneous.CompanionItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

public record DiscardCompanionPacket(int entityID, ItemStack carriedStack) {
    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "discard_companion");

    public static final StreamCodec<FriendlyByteBuf, DiscardCompanionPacket> STREAM_CODEC = StreamCodec.of((b, v) -> {
        AetherIIPacketHandler.INT.encode(b, v.entityID());
        CompatCodecs.ITEM_STACK.encode(b, v.carriedStack());
    }, b -> new DiscardCompanionPacket(AetherIIPacketHandler.INT.decode(b), CompatCodecs.ITEM_STACK.decode(b)));

    public static void execute(DiscardCompanionPacket payload, NetworkEvent.Context context) {
        Player playerEntity = context.getSender();
        if (playerEntity != null && playerEntity.level().getServer() != null && playerEntity.level().getEntity(payload.entityID()) instanceof LivingEntity companion) {
            if (companion instanceof OwnableEntity owned && owned.getOwner() instanceof Player owner && AetherIIAttachments.get(companion, AetherIIDataAttachments.COMPANION)) {
                if (owner == playerEntity && owner.getAbilities().instabuild) {
                    if (owner.containerMenu instanceof InventoryMenu) {
                        if (CompanionItem.UUIDsMatch(payload.carriedStack(), companion)) {
                            CompoundTag tag = CompanionItem.removeCompanion(companion, owner);
                            com.aetherteam.aetherii.compat.forge.AetherIIItemData.set(payload.carriedStack(), AetherIIDataComponents.COMPANION_NBT, tag);
                        }
                    }
                }
            }
        }
    }
}
