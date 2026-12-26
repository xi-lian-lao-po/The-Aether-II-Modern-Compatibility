package com.aetherteam.aetherii.item.equipment.weapons;

import com.aetherteam.aetherii.item.ItemAttributeModifiers;
import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.entity.attributes.AetherIIAttributes;
import com.aetherteam.aetherii.integration.AccessoryUtil;
import com.google.common.collect.Multimap;
import com.google.common.collect.Multimaps;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.event.entity.living.LivingEvent.LivingTickEvent;
import java.util.List;
import java.util.Map;

public class TieredShieldItem extends ShieldItem {
    public static final ResourceLocation BASE_SHIELD_BLOCKING_STRENGTH_ID = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "base_shield_blocking_strength");

    private final double strength;

    public TieredShieldItem(Tier tier, double strength, Properties properties) {
        super(properties.durability(tier.getUses()));
        this.tier = tier;
        this.strength = strength;
    }

    private final Tier tier;

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack ingredient) {
        return tier.getRepairIngredient().test(ingredient);
    }

    @Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level context, java.util.List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        Multimap<Attribute, AttributeModifier> modifiers = Multimaps.forMap(Map.of(
                AetherIIAttributes.BLOCKING_STRENGTH.get(), ItemAttributeModifiers.modifier(BASE_SHIELD_BLOCKING_STRENGTH_ID, this.getStrength(), AttributeModifier.Operation.ADDITION)
        ));
        AccessoryUtil.addAttributeTooltips(stack, tooltipComponents::add, tooltipFlag, modifiers, "blocking");
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }

    public double getStrength() {
        return this.strength;
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }

    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment enchantment) {
        return false;
    }

    public static void updatePlayerAttributes(LivingTickEvent event) {
        {
            LivingEntity livingEntity = event.getEntity();
            AttributeInstance blockingStrength = livingEntity.getAttribute(AetherIIAttributes.BLOCKING_STRENGTH.get());

            ItemStack useItem = livingEntity.getUseItem();
            if (livingEntity.isBlocking() && useItem.getItem() instanceof TieredShieldItem tieredShieldItem) {
                if (blockingStrength != null && !(blockingStrength.getModifier(ItemAttributeModifiers.id(BASE_SHIELD_BLOCKING_STRENGTH_ID)) != null)) {
                    blockingStrength.addTransientModifier(ItemAttributeModifiers.modifier(BASE_SHIELD_BLOCKING_STRENGTH_ID, tieredShieldItem.getStrength(), AttributeModifier.Operation.ADDITION));
                }
            } else {
                if (blockingStrength != null && (blockingStrength.getModifier(ItemAttributeModifiers.id(BASE_SHIELD_BLOCKING_STRENGTH_ID)) != null)) {
                    blockingStrength.removeModifier(ItemAttributeModifiers.id(BASE_SHIELD_BLOCKING_STRENGTH_ID));
                }
            }
        }
    }

    @Override
    public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientItemExtensions> consumer) {
        com.aetherteam.aetherii.client.AetherIIClientExtensions.initializeItem(com.aetherteam.aetherii.item.ItemDefaults.registrationPath(), consumer);
    }
}
