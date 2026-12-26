package com.aetherteam.aetherii.item.equipment.weapons.abilities;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.entity.attributes.AetherIIAttributes;
import com.aetherteam.aetherii.item.equipment.ZaniteBuff;
import net.minecraft.resources.ResourceLocation;
import com.aetherteam.aetherii.item.ItemAttributeModifiers.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import com.aetherteam.aetherii.item.ItemAttributeModifiers;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

public interface ZaniteWeapon extends ZaniteBuff {
    ResourceLocation DAMAGE_MODIFIER_ID = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "zanite_modified_attack_damage");
    ResourceLocation SLASH_DAMAGE_MODIFIER_ID = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "zanite_modified_slash_attack_damage");
    ResourceLocation IMPACT_DAMAGE_MODIFIER_ID = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "zanite_modified_impact_attack_damage");
    ResourceLocation PIERCE_DAMAGE_MODIFIER_ID = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "zanite_modified_pierce_attack_damage");

    java.util.function.Supplier<Map<Attribute, ResourceLocation>> DAMAGE_TYPES = com.google.common.base.Suppliers.memoize(() -> Map.ofEntries(
            Map.entry(AetherIIAttributes.SLASH_DAMAGE.get(), SLASH_DAMAGE_MODIFIER_ID),
            Map.entry(AetherIIAttributes.IMPACT_DAMAGE.get(), IMPACT_DAMAGE_MODIFIER_ID),
            Map.entry(AetherIIAttributes.PIERCE_DAMAGE.get(), PIERCE_DAMAGE_MODIFIER_ID)
    ));

    static void updateWeaponAttributes(ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        if (event.getSlotType() != net.minecraft.world.entity.EquipmentSlot.MAINHAND) return;
        var builder = ItemAttributeModifiers.builder();
        event.getOriginalModifiers().forEach((attribute, modifier) -> builder.add(attribute, modifier, EquipmentSlotGroup.MAINHAND));
        ItemAttributeModifiers defaultModifiers = builder.build();
        List<ItemAttributeModifiers.Entry> modifiers = event.getModifiers().entries().stream()
                .map(entry -> new ItemAttributeModifiers.Entry(entry.getKey(), entry.getValue(), EquipmentSlotGroup.MAINHAND)).toList();

        if (stack.getItem() instanceof ZaniteWeapon zaniteWeapon) {
            Set<ItemAttributeModifiers.Entry> updatedEntries = new HashSet<>();
            Set<ItemAttributeModifiers.Entry> newEntries = new HashSet<>(zaniteWeapon.increaseDamage(zaniteWeapon.getDamageType(), defaultModifiers, stack));
            for (ItemAttributeModifiers.Entry newEntry : newEntries) {
                boolean flag = true;
                for (ItemAttributeModifiers.Entry oldEntry : modifiers) {
                    double newAmount = newEntry.modifier().getAmount();
                    double oldAmount = oldEntry.modifier().getAmount();
                    if (oldEntry.matches(newEntry.attribute(), newEntry.modifier().getId())) {
                        if (oldAmount != newAmount) {
                            updatedEntries.add(newEntry);
                            flag = false;
                        }
                    }
                }
                if (flag) {
                    updatedEntries.add(newEntry);
                }
            }
            for (ItemAttributeModifiers.Entry updatedEntry : updatedEntries) {
                for (var existing : modifiers) {
                    if (existing.matches(updatedEntry.attribute(), updatedEntry.modifier().getId())) {
                        event.removeModifier(existing.attribute(), existing.modifier());
                    }
                }
                event.addModifier(updatedEntry.attribute(), updatedEntry.modifier());
            }
        }
    }

    default List<ItemAttributeModifiers.Entry> increaseDamage(Attribute typeAttribute, ItemAttributeModifiers modifiers, ItemStack stack) {
        List<ItemAttributeModifiers.Entry> modifierEntryList = new ArrayList<>();

        modifierEntryList.add(new ItemAttributeModifiers.Entry(typeAttribute, ItemAttributeModifiers.modifier(DAMAGE_TYPES.get().get(typeAttribute), this.calculateDamageIncrease(typeAttribute, DAMAGE_TYPES.get().get(typeAttribute), modifiers, stack), AttributeModifier.Operation.ADDITION), EquipmentSlotGroup.MAINHAND));
        modifierEntryList.add(new ItemAttributeModifiers.Entry(Attributes.ATTACK_DAMAGE, ItemAttributeModifiers.modifier(DAMAGE_MODIFIER_ID, this.calculateDamageIncrease(Attributes.ATTACK_DAMAGE, DAMAGE_MODIFIER_ID, modifiers, stack), AttributeModifier.Operation.ADDITION), EquipmentSlotGroup.MAINHAND));

        return modifierEntryList;
    }

     default int calculateDamageIncrease(Attribute base, ResourceLocation bonusModifier, ItemAttributeModifiers modifiers, ItemStack stack) {
        AtomicReference<Double> baseStat = new AtomicReference<>(0.0);
        modifiers.forEach(EquipmentSlotGroup.MAINHAND, (attribute, modifier) -> {
            if (attribute == base && !modifier.getId().equals(ItemAttributeModifiers.id(bonusModifier))) {
                baseStat.updateAndGet(v -> v + modifier.getAmount());
            }
        });
        return this.calculateDamageIncrease(stack, baseStat.get());
    }

    default int calculateDamageIncrease(ItemStack stack, double baseDamage) {
        double boostedDamage = this.calculateZaniteBuff(stack, baseDamage);
        boostedDamage -= baseDamage;
        if (boostedDamage < 0.0) {
            boostedDamage = 0.0;
        }
        return (int) Math.round(boostedDamage);
    }

    Attribute getDamageType();
}
