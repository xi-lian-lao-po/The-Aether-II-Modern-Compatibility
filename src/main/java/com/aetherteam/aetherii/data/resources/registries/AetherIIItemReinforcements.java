package com.aetherteam.aetherii.data.resources.registries;

import com.aetherteam.aetherii.api.ItemReinforcement;
import com.aetherteam.aetherii.api.registries.AetherIIRegistries;
import com.aetherteam.aetherii.entity.attributes.AetherIIAttributes;
import com.aetherteam.aetherii.item.AetherIIItems;
import com.aetherteam.aetherii.item.components.AetherIIDataComponents;
import com.aetherteam.aetherii.item.components.Charms;
import com.aetherteam.aetherii.item.components.ReinforcementTier;
import com.aetherteam.aetherii.item.equipment.weapons.TieredHammerItem;
import com.aetherteam.aetherii.item.equipment.weapons.TieredPikeItem;
import com.aetherteam.aetherii.item.equipment.weapons.TieredShortswordItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredItem;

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
        return new ItemReinforcement.Add(DataComponents.MAX_DAMAGE, amount);
    }

    private static ItemReinforcement.Set toolComponent(HolderSet<Block> incorrectBlocksForDrops, HolderSet<Block> minesEfficiently, float speed) {
        return new ItemReinforcement.Set(DataComponents.TOOL, new Tool(List.of(
                new Tool.Rule(incorrectBlocksForDrops, java.util.Optional.empty(), java.util.Optional.of(false)),
                new Tool.Rule(minesEfficiently, java.util.Optional.of(speed), java.util.Optional.of(true))
        ), 1.0F, 1));
    }

    private static ItemReinforcement.Set toolAttributesComponent(float attackDamageBaseline, float attackDamageBonus, float attackSpeedBaseline) {
        return new ItemReinforcement.Set(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, attackDamageBaseline + attackDamageBonus, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, attackSpeedBaseline, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .build()
        );
    }

    private static ItemReinforcement.Set shortswordAttributesComponent(float attackDamageBaseline, float attackDamageBonus, float attackSpeedBaseline) {
        return new ItemReinforcement.Set(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.builder()
                .add(AetherIIAttributes.SLASH_DAMAGE, new AttributeModifier(AetherIIItems.BASE_SLASH_DAMAGE_ID, attackDamageBaseline + attackDamageBonus, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, attackDamageBaseline + attackDamageBonus, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, attackSpeedBaseline, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(AetherIIAttributes.SWEEP_RANGE, new AttributeModifier(TieredShortswordItem.BASE_SWEEP_RANGE_ID, 2.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .build()
        );
    }

    private static ItemReinforcement.Set hammerAttributesComponent(float attackDamageBaseline, float attackDamageBonus, float attackSpeedBaseline) {
        return new ItemReinforcement.Set(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.builder()
                .add(AetherIIAttributes.IMPACT_DAMAGE, new AttributeModifier(AetherIIItems.BASE_PIERCE_DAMAGE_ID, attackDamageBaseline + attackDamageBonus, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, attackDamageBaseline + attackDamageBonus, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, attackSpeedBaseline, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(AetherIIAttributes.SHOCK_RANGE, new AttributeModifier(TieredHammerItem.BASE_SHOCK_RANGE_ID, 2.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .build()
        );
    }

    private static ItemReinforcement.Set pikeAttributesComponent(float attackDamageBaseline, float attackDamageBonus, float attackSpeedBaseline) {
        return new ItemReinforcement.Set(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.builder()
                .add(AetherIIAttributes.PIERCE_DAMAGE, new AttributeModifier(AetherIIItems.BASE_PIERCE_DAMAGE_ID, attackDamageBaseline + attackDamageBonus, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, attackDamageBaseline + attackDamageBonus, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, attackSpeedBaseline, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(AetherIIAttributes.STAB_RADIUS, new AttributeModifier(TieredPikeItem.BASE_STAB_RADIUS_ID, 1.5, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(AetherIIAttributes.STAB_DISTANCE, new AttributeModifier(TieredPikeItem.BASE_STAB_DISTANCE_ID, 5.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .build()
        );
    }

    private static ItemReinforcement.Set armorAttributesComponent(ArmorItem.Type type, double defense, double toughness) {
        EquipmentSlotGroup slotGroup = EquipmentSlotGroup.bySlot(type.getSlot());
        ResourceLocation modifierId = ResourceLocation.withDefaultNamespace("armor." + type.getName());
        return new ItemReinforcement.Set(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.builder()
                .add(Attributes.ARMOR, new AttributeModifier(modifierId, defense, AttributeModifier.Operation.ADD_VALUE), slotGroup)
                .add(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(modifierId, toughness, AttributeModifier.Operation.ADD_VALUE), slotGroup)
                .build()
        );
    }

    private static ItemReinforcement.Set charmsComponent(Charms.CharmHolder charmHolder) {
        return new ItemReinforcement.Set(AetherIIDataComponents.CHARMS.get(), new Charms(charmHolder));
    }

    private static ItemReinforcement.Set rarityComponent() {
        return new ItemReinforcement.Set(DataComponents.RARITY, AetherIIItems.AETHER_II_UPGRADED);
    }

    private static ItemReinforcement.Set tierComponent(ReinforcementTier tier) {
        return new ItemReinforcement.Set(AetherIIDataComponents.REINFORCEMENT_TIER.get(), tier);
    }

    public static void register(BootstrapContext<ItemReinforcement> context, DeferredItem<?> key, ItemReinforcement itemReinforcement) {
        ItemReinforcement design = itemReinforcement;
        context.register(ResourceKey.create(AetherIIRegistries.ITEM_REINFORCEMENT, key.getId()), design);
    }

    public static Registry<ItemReinforcement> getRegistry(RegistryAccess registryAccess) {
        return registryAccess.registryOrThrow(AetherIIRegistries.ITEM_REINFORCEMENT);
    }

    public static ItemReinforcement get(RegistryAccess registryAccess, ItemStack stack) {
        return getRegistry(registryAccess).getOptional(stack.getItemHolder().getKey().location()).orElse(null);
    }
}
