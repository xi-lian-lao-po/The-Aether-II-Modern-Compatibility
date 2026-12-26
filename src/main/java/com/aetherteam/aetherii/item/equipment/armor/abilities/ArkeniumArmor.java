package com.aetherteam.aetherii.item.equipment.armor.abilities;

import com.aetherteam.aetherii.item.ItemAttributeModifiers;
import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.AetherIITags;
import com.aetherteam.aetherii.item.equipment.EquipmentUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;

public interface ArkeniumArmor {
    ResourceLocation ARKENIUM_BLAST_RESISTANCE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "armor_set.ability.arkenium.blast_resistance");

    static void updatePlayerAttributes(PlayerTickEvent event) {
        if (event.phase != net.minecraftforge.event.TickEvent.Phase.START) return;
        Player player = event.player;
        AttributeInstance blastResistanceAttribute = player.getAttribute(com.aetherteam.aetherii.item.EquipmentAttributes.EXPLOSION_KNOCKBACK_RESISTANCE.get());

        if (EquipmentUtil.hasArmorAbility(player, AetherIITags.Items.ARKENIUM_ARMOR)) {
            if (blastResistanceAttribute != null && !(blastResistanceAttribute.getModifier(ItemAttributeModifiers.id(ARKENIUM_BLAST_RESISTANCE)) != null)) {
                blastResistanceAttribute.addTransientModifier(ItemAttributeModifiers.modifier(ARKENIUM_BLAST_RESISTANCE, 0.3F, AttributeModifier.Operation.ADDITION));
            }
        } else {
            if (blastResistanceAttribute != null && (blastResistanceAttribute.getModifier(ItemAttributeModifiers.id(ARKENIUM_BLAST_RESISTANCE)) != null)) {
                blastResistanceAttribute.removeModifier(ItemAttributeModifiers.id(ARKENIUM_BLAST_RESISTANCE));
            }
        }
    }

    static void modifyIncomingDamage(LivingHurtEvent event) {
        DamageSource damageSource = event.getSource();
        LivingEntity entity = event.getEntity();
        if (EquipmentUtil.hasArmorAbility(entity, AetherIITags.Items.ARKENIUM_ARMOR)) {
            if (damageSource.is(DamageTypeTags.IS_EXPLOSION) && !damageSource.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
                event.setAmount(event.getAmount() * (1.0F - Mth.clamp(4.0F, 0.0F, 20.0F) / 25.0F));
            }
        }
    }
}
