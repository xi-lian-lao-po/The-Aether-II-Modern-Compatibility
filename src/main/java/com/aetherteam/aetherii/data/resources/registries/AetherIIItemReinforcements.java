package com.aetherteam.aetherii.data.resources.registries;

import com.aetherteam.aetherii.item.ItemDefaults;
import com.aetherteam.aetherii.api.ItemReinforcement;
import com.aetherteam.aetherii.api.registries.AetherIIRegistries;
import com.aetherteam.aetherii.entity.attributes.AetherIIAttributes;
import com.aetherteam.aetherii.item.AetherIIItems;
import com.aetherteam.aetherii.item.components.Charms;
import com.aetherteam.aetherii.item.components.ReinforcementTier;
import com.aetherteam.aetherii.item.equipment.weapons.TieredHammerItem;
import com.aetherteam.aetherii.item.equipment.weapons.TieredPikeItem;
import com.aetherteam.aetherii.item.equipment.weapons.TieredShortswordItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import com.aetherteam.aetherii.item.ItemAttributeModifiers.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import com.aetherteam.aetherii.item.ItemAttributeModifiers;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.RegistryObject;
import java.util.List;

public class AetherIIItemReinforcements {

    private static MutableComponent toolTierTooltip() {
        return CommonComponents.SPACE.copy().append(Component.translatable("gui.aether_ii.arkenium_forge.tooltip.tier").withStyle(ChatFormatting.GRAY));
    }

    public static MutableComponent charmTooltip(int amount, Charms.Tier tier) {
        if (amount > 1) {
            return CommonComponents.SPACE.copy().append(Component.translatable("gui.aether_ii.arkenium_forge.tooltip.charms", Component.literal(String.valueOf(amount)), Charms.createCharmTierComponent(tier)).withStyle(ChatFormatting.GRAY));
        } else {
            return CommonComponents.SPACE.copy().append(Component.translatable("gui.aether_ii.arkenium_forge.tooltip.charm", Component.literal(String.valueOf(amount)), Charms.createCharmTierComponent(tier)).withStyle(ChatFormatting.GRAY));
        }
    }

    public static MutableComponent durabilityTooltip(int value) {
        return Component.translatable("gui.aether_ii.arkenium_forge.tooltip.durability", Component.literal(String.valueOf(value))).withStyle(ChatFormatting.GRAY);
    }

    private static ItemReinforcement.Add durabilityComponent(int amount) {
        return new ItemReinforcement.Add(new ResourceLocation("max_damage"), amount);
    }

    private static ItemReinforcement.Set toolComponent(HolderSet<Block> incorrectBlocksForDrops, HolderSet<Block> minesEfficiently, float speed) {
        var tool = new com.google.gson.JsonObject();
        var rules = new com.google.gson.JsonArray();
        for (var blocks : List.of(incorrectBlocksForDrops, minesEfficiently)) {
            var rule = new com.google.gson.JsonObject();
            if (blocks.unwrapKey().isPresent()) {
                rule.addProperty("blocks", "#" + blocks.unwrapKey().get().location());
            } else {
                var ids = new com.google.gson.JsonArray();
                blocks.forEach(holder -> ids.add(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(holder.value()).toString()));
                rule.add("blocks", ids);
            }
            if (blocks == minesEfficiently) rule.addProperty("speed", speed);
            rule.addProperty("correct_for_drops", blocks == minesEfficiently);
            rules.add(rule);
        }
        tool.add("rules", rules);
        tool.addProperty("default_mining_speed", 1);
        tool.addProperty("damage_per_block", 1);
        return new ItemReinforcement.Set<>(new ResourceLocation("tool"), tool);
    }

    private static ItemReinforcement.Set toolAttributesComponent(float attackDamageBaseline, float attackDamageBonus, float attackSpeedBaseline) {
        return attributes(ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(java.util.UUID.fromString("CB3F55D3-645C-4F38-A497-9C13A33DB5CF"), "Weapon modifier", attackDamageBaseline + attackDamageBonus, AttributeModifier.Operation.ADDITION), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(java.util.UUID.fromString("FA233E1C-4180-4865-B01B-BCCE9785ACA3"), "Weapon modifier", attackSpeedBaseline, AttributeModifier.Operation.ADDITION), EquipmentSlotGroup.MAINHAND)
                .build()
        );
    }

    private static ItemReinforcement.Set shortswordAttributesComponent(float attackDamageBaseline, float attackDamageBonus, float attackSpeedBaseline) {
        return attributes(ItemAttributeModifiers.builder()
                .add(AetherIIAttributes.SLASH_DAMAGE.get(), ItemAttributeModifiers.modifier(AetherIIItems.BASE_SLASH_DAMAGE_ID, attackDamageBaseline + attackDamageBonus, AttributeModifier.Operation.ADDITION), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(java.util.UUID.fromString("CB3F55D3-645C-4F38-A497-9C13A33DB5CF"), "Weapon modifier", attackDamageBaseline + attackDamageBonus, AttributeModifier.Operation.ADDITION), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(java.util.UUID.fromString("FA233E1C-4180-4865-B01B-BCCE9785ACA3"), "Weapon modifier", attackSpeedBaseline, AttributeModifier.Operation.ADDITION), EquipmentSlotGroup.MAINHAND)
                .add(AetherIIAttributes.SWEEP_RANGE.get(), ItemAttributeModifiers.modifier(TieredShortswordItem.BASE_SWEEP_RANGE_ID, 2.0, AttributeModifier.Operation.ADDITION), EquipmentSlotGroup.MAINHAND)
                .build()
        );
    }

    private static ItemReinforcement.Set hammerAttributesComponent(float attackDamageBaseline, float attackDamageBonus, float attackSpeedBaseline) {
        return attributes(ItemAttributeModifiers.builder()
                .add(AetherIIAttributes.IMPACT_DAMAGE.get(), ItemAttributeModifiers.modifier(AetherIIItems.BASE_PIERCE_DAMAGE_ID, attackDamageBaseline + attackDamageBonus, AttributeModifier.Operation.ADDITION), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(java.util.UUID.fromString("CB3F55D3-645C-4F38-A497-9C13A33DB5CF"), "Weapon modifier", attackDamageBaseline + attackDamageBonus, AttributeModifier.Operation.ADDITION), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(java.util.UUID.fromString("FA233E1C-4180-4865-B01B-BCCE9785ACA3"), "Weapon modifier", attackSpeedBaseline, AttributeModifier.Operation.ADDITION), EquipmentSlotGroup.MAINHAND)
                .add(AetherIIAttributes.SHOCK_RANGE.get(), ItemAttributeModifiers.modifier(TieredHammerItem.BASE_SHOCK_RANGE_ID, 2.0, AttributeModifier.Operation.ADDITION), EquipmentSlotGroup.MAINHAND)
                .build()
        );
    }

    private static ItemReinforcement.Set pikeAttributesComponent(float attackDamageBaseline, float attackDamageBonus, float attackSpeedBaseline) {
        return attributes(ItemAttributeModifiers.builder()
                .add(AetherIIAttributes.PIERCE_DAMAGE.get(), ItemAttributeModifiers.modifier(AetherIIItems.BASE_PIERCE_DAMAGE_ID, attackDamageBaseline + attackDamageBonus, AttributeModifier.Operation.ADDITION), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(java.util.UUID.fromString("CB3F55D3-645C-4F38-A497-9C13A33DB5CF"), "Weapon modifier", attackDamageBaseline + attackDamageBonus, AttributeModifier.Operation.ADDITION), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(java.util.UUID.fromString("FA233E1C-4180-4865-B01B-BCCE9785ACA3"), "Weapon modifier", attackSpeedBaseline, AttributeModifier.Operation.ADDITION), EquipmentSlotGroup.MAINHAND)
                .add(AetherIIAttributes.STAB_RADIUS.get(), ItemAttributeModifiers.modifier(TieredPikeItem.BASE_STAB_RADIUS_ID, 1.5, AttributeModifier.Operation.ADDITION), EquipmentSlotGroup.MAINHAND)
                .add(AetherIIAttributes.STAB_DISTANCE.get(), ItemAttributeModifiers.modifier(TieredPikeItem.BASE_STAB_DISTANCE_ID, 5.0, AttributeModifier.Operation.ADDITION), EquipmentSlotGroup.MAINHAND)
                .build()
        );
    }

    private static ItemReinforcement.Set armorAttributesComponent(ArmorItem.Type type, double defense, double toughness) {
        EquipmentSlotGroup slotGroup = EquipmentSlotGroup.bySlot(type.getSlot());
        ResourceLocation modifierId = ResourceLocation.withDefaultNamespace("armor." + type.getName());
        return attributes(ItemAttributeModifiers.builder()
                .add(Attributes.ARMOR, ItemAttributeModifiers.modifier(modifierId, defense, AttributeModifier.Operation.ADDITION), slotGroup)
                .add(Attributes.ARMOR_TOUGHNESS, ItemAttributeModifiers.modifier(modifierId, toughness, AttributeModifier.Operation.ADDITION), slotGroup)
                .build()
        );
    }

    private static ItemReinforcement.Set charmsComponent(Charms.CharmHolder charmHolder) {
        return component(ItemDefaults.CHARMS.get(), new Charms(charmHolder));
    }

    private static ItemReinforcement.Set rarityComponent() {
        return new ItemReinforcement.Set(new ResourceLocation("rarity"), new com.google.gson.JsonPrimitive("aether_ii:upgraded"));
    }

    private static ItemReinforcement.Set tierComponent(ReinforcementTier tier) {
        return component(ItemDefaults.REINFORCEMENT_TIER.get(), tier);
    }

    public static void register(BootstapContext<ItemReinforcement> context, RegistryObject<?> key, ItemReinforcement itemReinforcement) {
        ItemReinforcement design = itemReinforcement;
        context.register(ResourceKey.create(AetherIIRegistries.ITEM_REINFORCEMENT, key.getId()), design);
    }

    public static Registry<ItemReinforcement> getRegistry(RegistryAccess registryAccess) {
        return registryAccess.registryOrThrow(AetherIIRegistries.ITEM_REINFORCEMENT);
    }

    public static ItemReinforcement get(RegistryAccess registryAccess, ItemStack stack) {
        return getRegistry(registryAccess).getOptional(stack.getItemHolder().unwrapKey().orElseThrow().location()).orElse(null);
    }

    private static <T> ItemReinforcement.Set<?> component(com.aetherteam.aetherii.compat.forge.AetherIIItemData.ComponentKey<T> key, T value) {
        return new ItemReinforcement.Set<>(key.id(), com.aetherteam.aetherii.compat.forge.CompatCodecs.require(
                key.codec().encodeStart(com.mojang.serialization.JsonOps.INSTANCE, value)));
    }

    private static ItemReinforcement.Set<?> attributes(ItemAttributeModifiers modifiers) {
        var entries = new com.google.gson.JsonArray();
        for (var entry : modifiers.modifiers()) {
            var value = new com.google.gson.JsonObject();
            var modifier = entry.modifier();
            value.addProperty("type", net.minecraft.core.registries.BuiltInRegistries.ATTRIBUTE.getKey(entry.attribute()).toString());
            value.addProperty("id", modifier.getName().contains(":") ? modifier.getName() : "minecraft:base_" + (entry.attribute() == Attributes.ATTACK_SPEED ? "attack_speed" : "attack_damage"));
            value.addProperty("amount", modifier.getAmount());
            value.addProperty("operation", "add_value");
            value.addProperty("slot", entry.slot().name().toLowerCase(java.util.Locale.ROOT));
            entries.add(value);
        }
        var data = new com.google.gson.JsonObject();
        data.add("modifiers", entries);
        return new ItemReinforcement.Set<>(new ResourceLocation("attribute_modifiers"), data);
    }
}
