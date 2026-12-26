package com.aetherteam.aetherii.item.miscellaneous;

import com.aetherteam.aetherii.item.ItemDefaults;
import com.aetherteam.aetherii.compat.forge.AetherIIAttachments;
import com.aetherteam.aetherii.api.guidebook.GuidebookEntry;
import com.aetherteam.aetherii.api.guidebook.MutableEntry;
import com.aetherteam.aetherii.api.registries.AetherIIRegistries;
import com.aetherteam.aetherii.attachment.AetherIIDataAttachments;
import com.aetherteam.aetherii.attachment.player.GuidebookDiscoveryAttachment;
import com.aetherteam.aetherii.network.packet.clientbound.GuidebookNotification;
import com.aetherteam.aetherii.item.components.GuidebookEntryData;
import com.aetherteam.aetherii.network.packet.clientbound.GuidebookToastPacket;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import com.aetherteam.aetherii.compat.forge.AetherIINetwork;
import java.util.List;

public class GuidebookPageItem extends Item {
    public GuidebookPageItem(Properties properties) {
        super(properties);
    }

    @Override
    public net.minecraft.world.InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        RandomSource random = player.getRandom();
        ItemStack stack = player.getItemInHand(usedHand);
        if (player instanceof ServerPlayer serverPlayer) {
            GuidebookDiscoveryAttachment attachment = AetherIIAttachments.get(serverPlayer, AetherIIDataAttachments.GUIDEBOOK_DISCOVERY);
            List<GuidebookEntryData> dataList = ItemDefaults.get(stack, ItemDefaults.GUIDEBOOK_ENTRY_DATA);
            if (dataList != null) {
                for (GuidebookEntryData data : dataList) {
                    if (data.registry().toString().equals(AetherIIRegistries.BESTIARY_ENTRY.location().toString())) {
                        return new net.minecraft.world.InteractionResultHolder<>(this.unlockEntries(serverPlayer, stack, attachment, data, attachment.getBestiaryEntries()), stack);
                    } else if (data.registry().toString().equals(AetherIIRegistries.EFFECTS_ENTRY.location().toString())) {
                        return new net.minecraft.world.InteractionResultHolder<>(this.unlockEntries(serverPlayer, stack, attachment, data, attachment.getEffectsEntries()), stack);
                    } else if (data.registry().toString().equals(AetherIIRegistries.EXPLORATION_ENTRY.location().toString())) {
                        return new net.minecraft.world.InteractionResultHolder<>(this.unlockEntries(serverPlayer, stack, attachment, data, attachment.getExplorationEntries()), stack);
                    }
                }
            } else {
                List<? extends MutableEntry> entries = random.nextBoolean() ? attachment.getBestiaryEntries() : random.nextBoolean() ? attachment.getEffectsEntries() : attachment.getExplorationEntries();
                MutableEntry entry = entries.get(serverPlayer.getRandom().nextInt(entries.size()));
                GuidebookNotification.Icons icon = null;
                for (String name : entry.getClientValues().keySet()) {
                    entry.getClientValues().get(name).reveal();
                    icon = attachment.getIconForEntry(entry);
                }
                if (icon != null) {
                    AetherIINetwork.sendToPlayer(serverPlayer, new GuidebookToastPacket(GuidebookNotification.Type.DISCOVERY, icon));
                    if (!player.getAbilities().instabuild) {
                        stack.shrink(1);
                    }
                    return net.minecraft.world.InteractionResultHolder.consume(player.getItemInHand(usedHand));
                }
            }
        }
        return net.minecraft.world.InteractionResultHolder.pass(player.getItemInHand(usedHand));
    }

    private InteractionResult unlockEntries(ServerPlayer serverPlayer, ItemStack stack, GuidebookDiscoveryAttachment attachment, GuidebookEntryData data, List<? extends MutableEntry> entries) {
        if (entries != null) {
            for (MutableEntry entry : entries) {
                GuidebookNotification.Icons icon = null;
                if (entry instanceof GuidebookEntry guidebookEntry) {
                    if (guidebookEntry.getId().toString().equals(data.name())) {
                        for (String name : entry.getClientValues().keySet()) {
                            if (data.values().isEmpty() || data.values().contains(name)) {
                                if (!entry.getClientValues().get(name).isVisible()) {
                                    entry.getClientValues().get(name).reveal();
                                    icon = attachment.getIconForEntry(entry);
                                }
                            }
                        }
                    }
                }
                if (icon != null) {
                    AetherIINetwork.sendToPlayer(serverPlayer, new GuidebookToastPacket(GuidebookNotification.Type.DISCOVERY, icon));
                    if (!serverPlayer.getAbilities().instabuild) {
                        stack.shrink(1);
                    }
                    return InteractionResult.CONSUME;
                }
            }
        }
        return InteractionResult.PASS;
    }

    @Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level context, java.util.List<Component> tooltipAdder, TooltipFlag flag) {
        List<GuidebookEntryData> dataList = ItemDefaults.get(stack, ItemDefaults.GUIDEBOOK_ENTRY_DATA);
        if (dataList != null) {
            for (GuidebookEntryData data : dataList) {
                ResourceKey registryKey = ResourceKey.createRegistryKey(data.registry());
                ResourceKey resourceKey = ResourceKey.create(registryKey, ResourceLocation.parse(data.name()));
                context.registryAccess().lookupOrThrow(registryKey).get(resourceKey).ifPresent((object) -> {
                    if (object instanceof Holder holder && holder.value() instanceof GuidebookEntry guidebookEntry) {
                        tooltipAdder.add(Component.translatable(guidebookEntry.getName()).withStyle(ChatFormatting.GRAY).withStyle(ChatFormatting.ITALIC));
                    }
                });
            }
        } else {
            tooltipAdder.add(Component.literal("Random").withStyle(ChatFormatting.GRAY).withStyle(ChatFormatting.ITALIC));
        }
    }
}
