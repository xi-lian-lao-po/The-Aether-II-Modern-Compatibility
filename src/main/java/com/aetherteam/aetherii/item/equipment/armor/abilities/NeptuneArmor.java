package com.aetherteam.aetherii.item.equipment.armor.abilities;

import com.aetherteam.aetherii.item.ItemAttributeModifiers;
import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.AetherIITags;
import com.aetherteam.aetherii.item.equipment.EquipmentUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;

public interface NeptuneArmor {
    ResourceLocation NEPTUNE_SWIM_SPEED_BOOST = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "armor_set.ability.neptune.swim_speed_boost");
    ResourceLocation NEPTUNE_OXYGEN_BONUS = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "armor_set.ability.neptune.oxygen_bonus");

    static void updatePlayerAttributes(PlayerTickEvent event) {
        if (event.phase != net.minecraftforge.event.TickEvent.Phase.START) return;
        Player player = event.player;
        AttributeInstance fallDamageMultiplierAttribute = player.getAttribute(net.minecraftforge.common.ForgeMod.SWIM_SPEED.get());
        AttributeInstance oxygenBonusAttribute = player.getAttribute(com.aetherteam.aetherii.item.EquipmentAttributes.OXYGEN_BONUS.get());

        if (EquipmentUtil.hasArmorAbility(player, AetherIITags.Items.NEPTUNE_ARMOR)) {
            if (fallDamageMultiplierAttribute != null && !(fallDamageMultiplierAttribute.getModifier(ItemAttributeModifiers.id(NEPTUNE_SWIM_SPEED_BOOST)) != null)) {
                fallDamageMultiplierAttribute.addTransientModifier(ItemAttributeModifiers.modifier(NEPTUNE_SWIM_SPEED_BOOST, 2.0, AttributeModifier.Operation.ADDITION));
            }
            if (oxygenBonusAttribute != null && !(oxygenBonusAttribute.getModifier(ItemAttributeModifiers.id(NEPTUNE_OXYGEN_BONUS)) != null)) {
                oxygenBonusAttribute.addTransientModifier(ItemAttributeModifiers.modifier(NEPTUNE_OXYGEN_BONUS, 1.5, AttributeModifier.Operation.ADDITION));
            }
        } else {
            if (fallDamageMultiplierAttribute != null && (fallDamageMultiplierAttribute.getModifier(ItemAttributeModifiers.id(NEPTUNE_SWIM_SPEED_BOOST)) != null)) {
                fallDamageMultiplierAttribute.removeModifier(ItemAttributeModifiers.id(NEPTUNE_SWIM_SPEED_BOOST));
            }
            if (oxygenBonusAttribute != null && (oxygenBonusAttribute.getModifier(ItemAttributeModifiers.id(NEPTUNE_OXYGEN_BONUS)) != null)) {
                oxygenBonusAttribute.removeModifier(ItemAttributeModifiers.id(NEPTUNE_OXYGEN_BONUS));
            }
        }
    }
}
