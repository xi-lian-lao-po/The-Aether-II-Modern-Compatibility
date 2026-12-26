package com.aetherteam.aetherii.item.equipment.tools.abilities;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.item.equipment.ZaniteBuff;
import net.minecraft.resources.ResourceLocation;
import com.aetherteam.aetherii.item.ItemAttributeModifiers.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import com.aetherteam.aetherii.item.ItemAttributeModifiers;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

public interface ZaniteTool extends ZaniteBuff {
    ResourceLocation MINING_EFFICIENCY_MODIFIER_ID = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "zanite_modified_mining_efficiency");

    static void updateToolAttributes(ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        if (event.getSlotType() != net.minecraft.world.entity.EquipmentSlot.MAINHAND) return;
        var builder = ItemAttributeModifiers.builder();
        event.getOriginalModifiers().forEach((attribute, modifier) -> builder.add(attribute, modifier, EquipmentSlotGroup.MAINHAND));
        ItemAttributeModifiers defaultModifiers = builder.build();
        List<ItemAttributeModifiers.Entry> modifiers = event.getModifiers().entries().stream()
                .map(entry -> new ItemAttributeModifiers.Entry(entry.getKey(), entry.getValue(), EquipmentSlotGroup.MAINHAND)).toList();

        if (stack.getItem() instanceof ZaniteTool zaniteTool) {
            ItemAttributeModifiers.Entry updatedEntry = null;
            ItemAttributeModifiers.Entry newEntry = zaniteTool.increaseSpeed(defaultModifiers, stack, 6.0F);
            double newAmount = newEntry.modifier().getAmount();
            boolean flag = true;
            for (ItemAttributeModifiers.Entry oldEntry : modifiers) {
                double oldAmount = oldEntry.modifier().getAmount();
                if (oldEntry.matches(newEntry.attribute(), newEntry.modifier().getId())) {
                    if (oldAmount != newAmount) {
                        updatedEntry = newEntry;
                    }
                    flag = false;
                }
            }
            if (flag) {
                updatedEntry = newEntry;
            }
            if (updatedEntry != null) {
                for (var existing : modifiers) {
                    if (existing.matches(updatedEntry.attribute(), updatedEntry.modifier().getId())) {
                        event.removeModifier(existing.attribute(), existing.modifier());
                    }
                }
                event.addModifier(updatedEntry.attribute(), updatedEntry.modifier());
            }
        }
    }

    default ItemAttributeModifiers.Entry increaseSpeed(ItemAttributeModifiers modifiers, ItemStack stack, double baseValue) {
        return new ItemAttributeModifiers.Entry(com.aetherteam.aetherii.item.EquipmentAttributes.MINING_EFFICIENCY.get(), ItemAttributeModifiers.modifier(MINING_EFFICIENCY_MODIFIER_ID, this.calculateSpeedIncrease(com.aetherteam.aetherii.item.EquipmentAttributes.MINING_EFFICIENCY.get(), baseValue, MINING_EFFICIENCY_MODIFIER_ID, modifiers, stack), AttributeModifier.Operation.ADDITION), EquipmentSlotGroup.MAINHAND);
    }

    default double calculateSpeedIncrease(Attribute base, double baseValue, ResourceLocation bonusModifier, ItemAttributeModifiers modifiers, ItemStack stack) {
        AtomicReference<Double> baseStat = new AtomicReference<>(baseValue);
        modifiers.forEach(EquipmentSlotGroup.MAINHAND, (attribute, modifier) -> {
            if (attribute == base && !modifier.getId().equals(ItemAttributeModifiers.id(bonusModifier))) {
                baseStat.updateAndGet(v -> v + modifier.getAmount());
            }
        });
        return this.calculateZaniteBuff(stack, baseStat.get()) - baseStat.get();
    }
}
