package com.aetherteam.aetherii.item;

import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import java.util.*;
import com.google.common.collect.*;

public record ItemAttributeModifiers(List<Entry> modifiers, boolean showInTooltip) {
    public enum EquipmentSlotGroup {
        MAINHAND, OFFHAND, HAND, ARMOR, HEAD, CHEST, LEGS, FEET;
        public static EquipmentSlotGroup bySlot(EquipmentSlot slot) { return valueOf(slot.name()); }
        public boolean matches(EquipmentSlot slot) {
            return this == bySlot(slot) || this == HAND && slot.getType() == EquipmentSlot.Type.HAND
                    || this == ARMOR && slot.getType() == EquipmentSlot.Type.ARMOR;
        }
    }
    public record Entry(Attribute attribute, AttributeModifier modifier, EquipmentSlotGroup slot) {
        public boolean matches(Attribute other, UUID id) { return other == attribute && modifier.getId().equals(id); }
    }
    public static UUID id(ResourceLocation name) {
        return UUID.nameUUIDFromBytes(name.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }
    public static AttributeModifier modifier(ResourceLocation name, double amount, AttributeModifier.Operation op) {
        return new AttributeModifier(id(name), name.toString(), amount, op);
    }
    public static final class Builder {
        private final List<Entry> values = new ArrayList<>();
        public Builder add(Attribute attribute, AttributeModifier modifier, EquipmentSlotGroup group) {
            values.add(new Entry(attribute, modifier, group));
            return this;
        }
        public ItemAttributeModifiers build() { return new ItemAttributeModifiers(List.copyOf(values), true); }
    }
    public static Builder builder() { return new Builder(); }

    public void forEach(EquipmentSlotGroup group, java.util.function.BiConsumer<Attribute, AttributeModifier> consumer) {
        for (var value : modifiers) if (value.slot.matches(EquipmentSlot.valueOf(group.name()))) consumer.accept(value.attribute, value.modifier);
    }
    public Multimap<Attribute, AttributeModifier> forSlot(EquipmentSlot slot) {
        var out = ImmutableMultimap.<Attribute, AttributeModifier>builder();
        for (var value : modifiers) if (value.slot.matches(slot)) out.put(value.attribute, value.modifier);
        return out.build();
    }
    private static final Map<Item.Properties, java.util.function.Supplier<ItemAttributeModifiers>> pending = new IdentityHashMap<>();
    public static Item.Properties apply(Item.Properties props, java.util.function.Supplier<ItemAttributeModifiers> attributes) {
        pending.put(props, com.google.common.base.Suppliers.memoize(attributes::get));
        return props;
    }
    public static java.util.function.Supplier<ItemAttributeModifiers> take(Item.Properties props) {
        return Objects.requireNonNull(pending.remove(props));
    }
}
