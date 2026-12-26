package com.aetherteam.aetherii.item.equipment.charms;

import com.aetherteam.aetherii.integration.AccessoryUtil;
import com.aetherteam.aetherii.item.components.Charms;
import com.aetherteam.aetherii.item.equipment.EquipmentUtil;
import com.google.common.collect.Multimap;
import com.google.common.collect.Multimaps;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import com.aetherteam.aetherii.item.ItemAttributeModifiers;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class CharmItem extends Item {
    private final Charms.Type type;
    private final Charms.Tier tier;
    private final java.util.function.Supplier<ItemAttributeModifiers.Entry[]> charmAttributes;

    public CharmItem(Properties properties, Charms.Type type, Charms.Tier tier, ItemAttributeModifiers.Entry... charmAttributes) {
        super(properties.stacksTo(1));
        this.type = type;
        this.tier = tier;
        this.charmAttributes = () -> charmAttributes;
    }

    public CharmItem(Properties properties, Charms.Type type, Charms.Tier tier, java.util.function.Supplier<ItemAttributeModifiers.Entry> charm) {
        super(properties.stacksTo(1));
        this.type = type;
        this.tier = tier;
        this.charmAttributes = com.google.common.base.Suppliers.memoize(() -> new ItemAttributeModifiers.Entry[]{charm.get()});
    }

    @Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level context, java.util.List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        tooltipComponents.add(Charms.createCharmTierComponent(this.tier).append(CommonComponents.SPACE).append(Charms.createCharmTypeComponent(this.type)).withStyle(ChatFormatting.GRAY));

        Multimap<Attribute, AttributeModifier> modifiers = Multimaps.newListMultimap(new HashMap<>(), ArrayList::new);
        for (ItemAttributeModifiers.Entry entry : this.getCharmAttributes()) {
            modifiers.put(entry.attribute(), entry.modifier());
        }
        AccessoryUtil.addAttributeTooltips(stack, tooltipComponents::add, tooltipFlag, modifiers, "charms");
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }

    public Charms.Type getType() {
        return this.type;
    }

    public Charms.Tier getTier() {
        return this.tier;
    }

    public ItemAttributeModifiers.Entry[] getCharmAttributes() {
        return this.charmAttributes.get();
    }

    public static void updateItemAttributes(ItemAttributeModifierEvent event) {
        List<Charms.CharmHolder> charmHolders = Charms.getCharmsForItem(event.getItemStack());
        if (charmHolders != null) {
            for (int i = 0; i < charmHolders.size(); i++) {
                Charms.CharmHolder charmHolder = charmHolders.get(i);
                if (charmHolder.getStack().getItem() instanceof CharmItem charmItem) {
                    for (ItemAttributeModifiers.Entry entry : charmItem.getCharmAttributes()) {
                        EquipmentSlot slot = event.getItemStack().getEquipmentSlot();
                        if (entry.slot().matches(event.getSlotType())) event.addModifier(entry.attribute(), ItemAttributeModifiers.modifier(EquipmentUtil.getSlotModifierId(net.minecraft.resources.ResourceLocation.parse(entry.modifier().getName()), event.getItemStack(), i, slot != null ? slot.name() : "default"), entry.modifier().getAmount(), entry.modifier().getOperation()));
                    }
                }
            }
        }
    }
}
