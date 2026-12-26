package com.aetherteam.aetherii.item.equipment.armor.abilities;

import com.aetherteam.aetherii.item.ItemAttributeModifiers;
import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.AetherIITags;
import com.aetherteam.aetherii.entity.attributes.AetherIIAttributes;
import com.aetherteam.aetherii.item.equipment.EquipmentUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;

public interface BurrukaiPlateArmor {
    ResourceLocation BURRUKAI_PLATE_KNOCKBACK_RESISTANCE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "armor_set.ability.burrukai_plate.knockback_resistance");
    ResourceLocation BURRUKAI_PLATE_STUN_RESISTANCE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "armor_set.ability.burrukai_plate.stun_resistance");

    static void updatePlayerAttributes(PlayerTickEvent event) {
        if (event.phase != net.minecraftforge.event.TickEvent.Phase.START) return;
        Player player = event.player;
        AttributeInstance knockbackResistanceAttribute = player.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
        AttributeInstance stunResistanceAttribute = player.getAttribute(AetherIIAttributes.STUN_EFFECT_RESISTANCE.get());

        if (EquipmentUtil.hasArmorAbility(player, AetherIITags.Items.BURRUKAI_PLATE_ARMOR)) {
            if (knockbackResistanceAttribute != null && !(knockbackResistanceAttribute.getModifier(ItemAttributeModifiers.id(BURRUKAI_PLATE_KNOCKBACK_RESISTANCE)) != null)) {
                knockbackResistanceAttribute.addTransientModifier(ItemAttributeModifiers.modifier(BURRUKAI_PLATE_KNOCKBACK_RESISTANCE, 0.2, AttributeModifier.Operation.ADDITION));
            }
            if (stunResistanceAttribute != null && !(stunResistanceAttribute.getModifier(ItemAttributeModifiers.id(BURRUKAI_PLATE_STUN_RESISTANCE)) != null)) {
                stunResistanceAttribute.addTransientModifier(ItemAttributeModifiers.modifier(BURRUKAI_PLATE_STUN_RESISTANCE, 0.5, AttributeModifier.Operation.ADDITION));
            }
        } else {
            if (knockbackResistanceAttribute != null && (knockbackResistanceAttribute.getModifier(ItemAttributeModifiers.id(BURRUKAI_PLATE_KNOCKBACK_RESISTANCE)) != null)) {
                knockbackResistanceAttribute.removeModifier(ItemAttributeModifiers.id(BURRUKAI_PLATE_KNOCKBACK_RESISTANCE));
            }
            if (stunResistanceAttribute != null && (stunResistanceAttribute.getModifier(ItemAttributeModifiers.id(BURRUKAI_PLATE_STUN_RESISTANCE)) != null)) {
                stunResistanceAttribute.removeModifier(ItemAttributeModifiers.id(BURRUKAI_PLATE_STUN_RESISTANCE));
            }
        }
    }
}
