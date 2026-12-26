package com.aetherteam.aetherii.integration;

import com.aetherteam.aetherii.attachment.AetherIIDataAttachments;
import com.aetherteam.aetherii.compat.forge.AetherIIAttachments;
import com.aetherteam.aetherii.compat.forge.AetherIINetwork;
import com.aetherteam.aetherii.inventory.container.AccessoryContainer;
import com.aetherteam.aetherii.network.packet.clientbound.BreakItemPacket;
import com.google.common.collect.Multimap;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.eventbus.api.Cancelable;
import net.minecraftforge.eventbus.api.Event;

public class AccessoryUtil {
    public static Optional<ItemStack> getFirst(LivingEntity livingEntity, AccessoryContainer.SlotType slot) {
        return get(livingEntity, slot, 0);
    }

    public static Optional<ItemStack> get(LivingEntity livingEntity, AccessoryContainer.SlotType slot, int index) {
        List<ItemStack> itemStacks = get(livingEntity, slot);
        return itemStacks.isEmpty() ? Optional.empty() : Optional.of(itemStacks.get(index));
    }

    public static List<ItemStack> get(LivingEntity livingEntity, AccessoryContainer.SlotType slot) {
        List<ItemStack> items = new ArrayList<>();
        if (!(livingEntity instanceof FakePlayer)) {
            AccessoryContainer container = AetherIIAttachments.get(livingEntity, AetherIIDataAttachments.ACCESSORIES);
            for (int i : slot.getIndex()) {
                ItemStack itemStack = container.getItem(i);
                if (!itemStack.isEmpty()) {
                    items.add(itemStack);
                }
            }
        }
        return items;
    }

    public static InteractionResultHolder<ItemStack> equip(Player player, ItemStack stack, AccessoryContainer.SlotType slot) {
        AccessoryContainer container = AetherIIAttachments.get(player, AetherIIDataAttachments.ACCESSORIES);
        int index = getValidSlot(player, stack,  slot);
        if (index < 0) return InteractionResultHolder.fail(stack);
        ItemStack itemstack = container.getItem(index);
        if ((!EnchantmentHelper.hasBindingCurse(itemstack) || player.isCreative()) && !ItemStack.isSameItemSameTags(stack, itemstack)) {
            if (!player.level().isClientSide()) {
                player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
            }
            if (stack.getCount() <= 1) {
                ItemStack resultStack = itemstack.isEmpty() ? stack : itemstack.copyAndClear();
                ItemStack insertedStack = player.isCreative() ? stack.copy() : stack.copyAndClear();
                container.setItemWithEquip(player, index, insertedStack);
                return InteractionResultHolder.success(resultStack);
            } else {
                ItemStack copiedStack = itemstack.copyAndClear();
                ItemStack insertedStack = player.isCreative() ? stack.copyWithCount(1) : stack.split(1);
                container.setItemWithEquip(player, index, insertedStack);
                if (!player.getInventory().add(copiedStack)) {
                    player.drop(copiedStack, false);
                }
                return InteractionResultHolder.success(stack);
            }
        } else {
            return InteractionResultHolder.fail(stack);
        }
    }

    private static int getValidSlot(Player player, ItemStack stack, AccessoryContainer.SlotType slot) {
        AccessoryContainer container = AetherIIAttachments.get(player, AetherIIDataAttachments.ACCESSORIES);
        int firstEmptyIndex = -1;
        int firstFullIndex = -1;
        for (int i : slot.getIndex()) {
            if (firstEmptyIndex < 0 && container.getItem(i).isEmpty() && !container.hasAnyMatching((otherStack) -> otherStack.getItem() == stack.getItem())) {
                firstEmptyIndex = i;
            }
            if (firstFullIndex < 0 && !container.getItem(i).isEmpty()) {
                firstFullIndex = i;
            }
        }
        if (firstEmptyIndex >= 0) {
            return firstEmptyIndex;
        } else {
            return firstFullIndex;
        }
    }

    // 允许监听者隐藏本组或按修饰符标识过滤，与原版隐藏属性标志共同生效。
    @Cancelable
    public static final class GatherAccessoryTooltips extends Event {
        public final ItemStack stack;
        public final TooltipFlag flags;
        public final String group;
        public final Set<UUID> skipped = new HashSet<>();

        public GatherAccessoryTooltips(ItemStack stack, TooltipFlag flags, String group) {
            this.stack = stack;
            this.flags = flags;
            this.group = group;
        }
    }

    public static void addAttributeTooltips(ItemStack stack, Consumer<Component> tooltip,
            TooltipFlag flags, Multimap<?, AttributeModifier> modifiers, String group) {
        int hide = stack.hasTag() && stack.getTag().contains("HideFlags", 99)
                ? stack.getTag().getInt("HideFlags") : stack.getItem().getDefaultTooltipHideFlags(stack);
        if ((hide & ItemStack.TooltipPart.MODIFIERS.getMask()) != 0) return;
        var event = new GatherAccessoryTooltips(stack, flags, group);
        if (MinecraftForge.EVENT_BUS.post(event)) return;
        boolean started = false;
        for (var entry : modifiers.entries()) {
            var modifier = entry.getValue();
            if (event.skipped.contains(modifier.getId())) continue;
            Object key = entry.getKey();
            if (key instanceof Holder<?> holder) key = holder.value();
            if (!(key instanceof Attribute attribute)) continue;
            double amount = modifier.getAmount();
            if (amount == 0) continue;
            if (!started) {
                started = true;
                tooltip.accept(Component.empty());
                tooltip.accept(Component.translatable("aether_ii.tooltip.item.modifiers." + group).withStyle(ChatFormatting.GRAY));
            }
            var operation = modifier.getOperation();
            if (operation != AttributeModifier.Operation.ADDITION) amount *= 100;
            else if (attribute == Attributes.KNOCKBACK_RESISTANCE) amount *= 10;
            String prefix = amount > 0 ? "attribute.modifier.plus." : "attribute.modifier.take.";
            tooltip.accept(Component.translatable(prefix + operation.toValue(),
                    ItemStack.ATTRIBUTE_MODIFIER_FORMAT.format(Math.abs(amount)),
                    Component.translatable(attribute.getDescriptionId())).withStyle(amount > 0 ? ChatFormatting.BLUE : ChatFormatting.RED));
        }
    }

    public static void breakAccessory(Item item, ItemStack stack, ServerPlayer wearer) {
        AetherIINetwork.sendToAll(new BreakItemPacket(wearer.getId(), stack.copy()));
    }
}
