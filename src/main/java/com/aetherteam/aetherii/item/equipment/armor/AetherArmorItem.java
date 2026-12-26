package com.aetherteam.aetherii.item.equipment.armor;

import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import com.aetherteam.aetherii.item.equipment.armor.abilities.SentryArmor;

import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

public class AetherArmorItem extends ArmorItem {
    public AetherArmorItem(Holder<ArmorMaterial> material, Type type, Properties properties) {
        super(material, type, properties.durability(type.getDurability(AetherIIArmorMaterials.durability(material))));
    }

    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers() {
        ItemAttributeModifiers modifiers = super.getDefaultAttributeModifiers();
        if (this.getMaterial() == AetherIIArmorMaterials.SENTRY && this.getType() == Type.BOOTS) {
            return modifiers.withModifierAdded(Attributes.FALL_DAMAGE_MULTIPLIER, new AttributeModifier(SentryArmor.SENTRY_FALL_DAMAGE_SUPPRESSION, -0.75, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), EquipmentSlotGroup.FEET);
        }
        return modifiers;
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }

    @Override
    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        return false;
    }
}
