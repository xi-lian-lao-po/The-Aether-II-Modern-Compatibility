package com.aetherteam.aetherii.entity.attributes;

import com.aetherteam.aetherii.compat.forge.RegistryCompat;
import com.aetherteam.aetherii.effect.AetherIIMobEffects;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class AetherIIAttributes {
    public static final DeferredRegister<Attribute> ATTRIBUTES = RegistryCompat.create(Registries.ATTRIBUTE);

    public static final RegistryObject<Attribute> SLASH_DAMAGE = ATTRIBUTES.register("slash_damage", () -> new BaseRangedAttribute("attributes.aether_ii.slash_damage", 0.0, 0.0, 1024.0));
    public static final RegistryObject<Attribute> IMPACT_DAMAGE = ATTRIBUTES.register("impact_damage", () -> new BaseRangedAttribute("attributes.aether_ii.impact_damage", 0.0, 0.0, 1024.0));
    public static final RegistryObject<Attribute> PIERCE_DAMAGE = ATTRIBUTES.register("pierce_damage", () -> new BaseRangedAttribute("attributes.aether_ii.pierce_damage", 0.0, 0.0, 1024.0));

    public static final RegistryObject<Attribute> SLASH_RANGED_DAMAGE = ATTRIBUTES.register("slash_ranged_damage", () -> new BaseRangedAttribute("attributes.aether_ii.slash_ranged_damage", 0.0, 0.0, 1024.0));
    public static final RegistryObject<Attribute> IMPACT_RANGED_DAMAGE = ATTRIBUTES.register("impact_ranged_damage", () -> new BaseRangedAttribute("attributes.aether_ii.impact_ranged_damage", 0.0, 0.0, 1024.0));
    public static final RegistryObject<Attribute> PIERCE_RANGED_DAMAGE = ATTRIBUTES.register("pierce_ranged_damage", () -> new BaseRangedAttribute("attributes.aether_ii.pierce_ranged_damage", 0.0, 0.0, 1024.0));

    public static final RegistryObject<Attribute> SLASH_RESISTANCE = ATTRIBUTES.register("slash_resistance", () -> new RangedAttribute("attributes.aether_ii.slash_resistance", 0.0, -1024.0, 1024.0));
    public static final RegistryObject<Attribute> IMPACT_RESISTANCE = ATTRIBUTES.register("impact_resistance", () -> new RangedAttribute("attributes.aether_ii.impact_resistance", 0.0, -1024.0, 1024.0));
    public static final RegistryObject<Attribute> PIERCE_RESISTANCE = ATTRIBUTES.register("pierce_resistance", () -> new RangedAttribute("attributes.aether_ii.pierce_resistance", 0.0, -1024.0, 1024.0));

    public static final RegistryObject<Attribute> SWEEP_RANGE = ATTRIBUTES.register("sweep_range", () -> new BaseRangedAttribute("attributes.aether_ii.sweep_range", 0.0, 0.0, 1024.0));
    public static final RegistryObject<Attribute> SWEEP_KNOCKBACK = ATTRIBUTES.register("sweep_knockback", () -> new RangedAttribute("attributes.aether_ii.sweep_knockback", 0.0, 0.0, 1024.0));
    public static final RegistryObject<Attribute> SWEEP_DAMAGE = ATTRIBUTES.register("sweep_damage", () -> new RangedAttribute("attributes.aether_ii.sweep_damage", 0.0, 0.0, 1024.0));

    public static final RegistryObject<Attribute> SHOCK_RANGE = ATTRIBUTES.register("shock_range", () -> new BaseRangedAttribute("attributes.aether_ii.shock_range", 0.0, 0.0, 1024.0));
    public static final RegistryObject<Attribute> SHOCK_KNOCKBACK = ATTRIBUTES.register("shock_knockback", () -> new RangedAttribute("attributes.aether_ii.shock_knockback", 0.0, 0.0, 1024.0));
    public static final RegistryObject<Attribute> SHOCK_DAMAGE = ATTRIBUTES.register("shock_damage", () -> new RangedAttribute("attributes.aether_ii.shock_damage", 0.0, 0.0, 1024.0));

    public static final RegistryObject<Attribute> STAB_RADIUS = ATTRIBUTES.register("stab_radius", () -> new BaseRangedAttribute("attributes.aether_ii.stab_radius", 0.0, 0.0, 1024.0));
    public static final RegistryObject<Attribute> STAB_DISTANCE = ATTRIBUTES.register("stab_distance", () -> new BaseRangedAttribute("attributes.aether_ii.stab_distance", 0.0, 0.0, 1024.0));
    public static final RegistryObject<Attribute> STAB_KNOCKBACK = ATTRIBUTES.register("stab_knockback", () -> new RangedAttribute("attributes.aether_ii.stab_knockback", 0.0, 0.0, 1024.0));
    public static final RegistryObject<Attribute> STAB_DAMAGE = ATTRIBUTES.register("stab_damage", () -> new RangedAttribute("attributes.aether_ii.stab_damage", 0.0, 0.0, 1024.0));

    public static final RegistryObject<Attribute> MAXIMUM_ENDURANCE = ATTRIBUTES.register("maximum_endurance", () -> new PercentageAttribute("attributes.aether_ii.maximum_endurance", 100.0, 100.0, 1000.0).setSyncable(true));
    public static final RegistryObject<Attribute> ENDURANCE_RECOVERY = ATTRIBUTES.register("endurance_recovery", () -> new PercentageAttribute("attributes.aether_ii.endurance_recovery", 0.3, 0.3, 500.0).setSyncable(true));

    public static final RegistryObject<Attribute> BLOCKING_STRENGTH = ATTRIBUTES.register("blocking_strength", () -> new PercentageAttribute("attributes.aether_ii.blocking_strength", 0.0, 0.0, 1.0).setSyncable(true));

    public static final RegistryObject<Attribute> WOUND_EFFECT_RESISTANCE = ATTRIBUTES.register("wound_effect_resistance", () -> new EffectResistanceAttribute(AetherIIMobEffects.WOUND, "attributes.aether_ii.wound_effect_resistance", 0.0, -10.0, 10.0));
    public static final RegistryObject<Attribute> STUN_EFFECT_RESISTANCE = ATTRIBUTES.register("stun_effect_resistance", () -> new EffectResistanceAttribute(AetherIIMobEffects.STUN, "attributes.aether_ii.stun_effect_resistance", 0.0, -10.0, 10.0));
    public static final RegistryObject<Attribute> FRACTURE_EFFECT_RESISTANCE = ATTRIBUTES.register("fracture_effect_resistance", () -> new EffectResistanceAttribute(AetherIIMobEffects.FRACTURE, "attributes.aether_ii.fracture_effect_resistance", 0.0, -10.0, 10.0));
    public static final RegistryObject<Attribute> AMBROSIUM_POISONING_EFFECT_RESISTANCE = ATTRIBUTES.register("ambrosium_poisoning_effect_resistance", () -> new EffectResistanceAttribute(AetherIIMobEffects.AMBROSIUM_POISONING, "attributes.aether_ii.ambrosium_poisoning_effect_resistance", 0.0, -10.0, 10.0));
    public static final RegistryObject<Attribute> TOXIN_EFFECT_RESISTANCE = ATTRIBUTES.register("toxin_effect_resistance", () -> new EffectResistanceAttribute(AetherIIMobEffects.TOXIN, "attributes.aether_ii.toxin_effect_resistance", 0.0, -10.0, 10.0));
    public static final RegistryObject<Attribute> VENOM_EFFECT_RESISTANCE = ATTRIBUTES.register("venom_effect_resistance", () -> new EffectResistanceAttribute(AetherIIMobEffects.VENOM, "attributes.aether_ii.venom_effect_resistance", 0.0, -10.0, 10.0));
    public static final RegistryObject<Attribute> CHARGED_EFFECT_RESISTANCE = ATTRIBUTES.register("charged_effect_resistance", () -> new EffectResistanceAttribute(AetherIIMobEffects.CHARGED, "attributes.aether_ii.charged_effect_resistance", 0.0, -10.0, 10.0));
    public static final RegistryObject<Attribute> WEBBED_EFFECT_RESISTANCE = ATTRIBUTES.register("webbed_effect_resistance", () -> new EffectResistanceAttribute(AetherIIMobEffects.WEBBED, "attributes.aether_ii.webbed_effect_resistance", 0.0, -10.0, 10.0));
    public static final RegistryObject<Attribute> IMMOLATION_EFFECT_RESISTANCE = ATTRIBUTES.register("immolation_effect_resistance", () -> new EffectResistanceAttribute(AetherIIMobEffects.IMMOLATION, "attributes.aether_ii.immolation_effect_resistance", 0.0, -10.0, 10.0));
    public static final RegistryObject<Attribute> FROSTBITE_EFFECT_RESISTANCE = ATTRIBUTES.register("frostbite_effect_resistance", () -> new EffectResistanceAttribute(AetherIIMobEffects.FROSTBITE, "attributes.aether_ii.frostbite_effect_resistance", 0.0, -10.0, 10.0));
    public static final RegistryObject<Attribute> FUNGAL_ROT_EFFECT_RESISTANCE = ATTRIBUTES.register("fungal_rot_effect_resistance", () -> new EffectResistanceAttribute(AetherIIMobEffects.FUNGAL_ROT, "attributes.aether_ii.fungal_rot_resistance", 0.0, -10.0, 10.0));
    public static final RegistryObject<Attribute> CRYSTALLIZED_EFFECT_RESISTANCE = ATTRIBUTES.register("crystallized_effect_resistance", () -> new EffectResistanceAttribute(AetherIIMobEffects.CRYSTALLIZED, "attributes.aether_ii.crystallized_resistance", 0.0, -10.0, 10.0));

    public static final RegistryObject<Attribute> SATURATION_BOOST = ATTRIBUTES.register("saturation_boost", () -> new BaseRangedAttribute("attributes.aether_ii.saturation_boost", 1.0, 0.0, 1024.0));
    public static final RegistryObject<Attribute> MOA_STAMINA = ATTRIBUTES.register("moa_stamina", () -> new BaseRangedAttribute("attributes.aether_ii.moa_stamina", 5.0, 3.0, 1024.0));
    public static final RegistryObject<Attribute> MOA_STRENGTH = ATTRIBUTES.register("moa_strength", () -> new BaseRangedAttribute("attributes.aether_ii.moa_strength", 1.0, 1.0, 1024.0));
    public static final RegistryObject<Attribute> MOA_SPEED = ATTRIBUTES.register("moa_speed", () -> new BaseRangedAttribute("attributes.aether_ii.moa_speed", 1.0, 0.0, 1024.0));

    public static final RegistryObject<Attribute> MAX_ABSORPTION = ATTRIBUTES.register("max_absorption", () -> new RangedAttribute("attribute.name.generic.max_absorption", 0.0, 0.0, 2048.0).setSyncable(true));
    public static final RegistryObject<Attribute> JUMP_STRENGTH = ATTRIBUTES.register("jump_strength", () -> new RangedAttribute("attribute.name.generic.jump_strength", 0.42, 0.0, 32.0).setSyncable(true));

    public static final RegistryObject<Attribute> SAFE_FALL_DISTANCE = ATTRIBUTES.register("safe_fall_distance", () -> new RangedAttribute("attribute.name.generic.safe_fall_distance", 3.0, -1024.0, 1024.0).setSyncable(true));

    public static void registerEntityAttributes(EntityAttributeModificationEvent event) {
        AetherIIMobEffects.bindAttributeModifiers();
        for (var type : event.getTypes()) {
            event.add(type, SAFE_FALL_DISTANCE.get());
            event.add(type, JUMP_STRENGTH.get());
            event.add(type, MAX_ABSORPTION.get());
        }

        event.add(EntityType.PLAYER, SLASH_DAMAGE.get(), 0.0);
        event.add(EntityType.PLAYER, IMPACT_DAMAGE.get(), 0.0);
        event.add(EntityType.PLAYER, PIERCE_DAMAGE.get(), 0.0);

        event.add(EntityType.PLAYER, SLASH_RANGED_DAMAGE.get(), 0.0);
        event.add(EntityType.PLAYER, IMPACT_RANGED_DAMAGE.get(), 0.0);
        event.add(EntityType.PLAYER, PIERCE_RANGED_DAMAGE.get(), 0.0);

        event.add(EntityType.PLAYER, SWEEP_RANGE.get(), 0.0);
        event.add(EntityType.PLAYER, SWEEP_KNOCKBACK.get(), 0.4);
        event.add(EntityType.PLAYER, SWEEP_DAMAGE.get(), 1.0);

        event.add(EntityType.PLAYER, SHOCK_RANGE.get(), 0.0);
        event.add(EntityType.PLAYER, SHOCK_KNOCKBACK.get(), 1.0);
        event.add(EntityType.PLAYER, SHOCK_DAMAGE.get(), 0.1);

        event.add(EntityType.PLAYER, STAB_RADIUS.get(), 0.0);
        event.add(EntityType.PLAYER, STAB_DISTANCE.get(), 0.0);
        event.add(EntityType.PLAYER, STAB_KNOCKBACK.get(), 0.2);
        event.add(EntityType.PLAYER, STAB_DAMAGE.get(), 2.0);

        event.add(EntityType.PLAYER, MAXIMUM_ENDURANCE.get(), 100.0);
        event.add(EntityType.PLAYER, ENDURANCE_RECOVERY.get(), 0.3);
        event.add(EntityType.PLAYER, BLOCKING_STRENGTH.get(), 0.0);

        event.add(EntityType.PLAYER, WOUND_EFFECT_RESISTANCE.get(), 0.0);
        event.add(EntityType.PLAYER, STUN_EFFECT_RESISTANCE.get(), 0.0);
        event.add(EntityType.PLAYER, FRACTURE_EFFECT_RESISTANCE.get(), 0.0);
        event.add(EntityType.PLAYER, AMBROSIUM_POISONING_EFFECT_RESISTANCE.get(), 0.0);
        event.add(EntityType.PLAYER, TOXIN_EFFECT_RESISTANCE.get(), 0.0);
        event.add(EntityType.PLAYER, VENOM_EFFECT_RESISTANCE.get(), 0.0);
        event.add(EntityType.PLAYER, CHARGED_EFFECT_RESISTANCE.get(), 0.0);
        event.add(EntityType.PLAYER, WEBBED_EFFECT_RESISTANCE.get(), 0.0);
        event.add(EntityType.PLAYER, IMMOLATION_EFFECT_RESISTANCE.get(), 0.0);
        event.add(EntityType.PLAYER, FROSTBITE_EFFECT_RESISTANCE.get(), 0.0);
        event.add(EntityType.PLAYER, FUNGAL_ROT_EFFECT_RESISTANCE.get(), 0.0);
        event.add(EntityType.PLAYER, CRYSTALLIZED_EFFECT_RESISTANCE.get(), 0.0);

        event.add(EntityType.PLAYER, SATURATION_BOOST.get(), 1.0);
    }

    public static int getMaxEndurance(LivingEntity entity) {
        if (entity.getAttribute(MAXIMUM_ENDURANCE.get()) != null) {
            return (int) entity.getAttributeValue(MAXIMUM_ENDURANCE.get());
        } else {
            return (int) MAXIMUM_ENDURANCE.get().getDefaultValue();
        }
    }
}
