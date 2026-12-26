package com.aetherteam.aetherii.effect;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.compat.forge.RegistryCompat;
import com.aetherteam.aetherii.effect.beneficial.*;
import com.aetherteam.aetherii.effect.harmful.*;
import com.aetherteam.aetherii.entity.attributes.AetherIIAttributes;
import com.aetherteam.aetherii.entity.attributes.EffectAttributeHooks;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

public class AetherIIMobEffects {
    public static final DeferredRegister<MobEffect> EFFECTS = RegistryCompat.create(Registries.MOB_EFFECT);

    // 有益效果
    public static final RegistryObject<MobEffect> SATURATION_BOOST = EFFECTS.register("saturation_boost", SaturationBoostEffect::new);

    public static final RegistryObject<MobEffect> NATURAL_CAMOUFLAGE = EFFECTS.register("natural_camouflage", NaturalCamouflageEffect::new);
    public static final RegistryObject<MobEffect> HEALING_OVERFLOW = EFFECTS.register("healing_overflow", HealingOverflowEffect::new);

    // 有害效果
    public static final RegistryObject<MobEffect> VULNERABILITY = EFFECTS.register("vulnerability", VulnerabilityEffect::new);
    public static final RegistryObject<MobEffect> WOUND = EFFECTS.register("wound", WoundEffect::new);
    public static final RegistryObject<MobEffect> STUN = EFFECTS.register("stun", StunEffect::new);
    public static final RegistryObject<MobEffect> FRACTURE = EFFECTS.register("fracture", FractureEffect::new);
    public static final RegistryObject<MobEffect> AMBROSIUM_POISONING = EFFECTS.register("ambrosium_poisoning", AmbrosiumPoisoningEffect::new);
    public static final RegistryObject<MobEffect> TOXIN = EFFECTS.register("toxin", ToxinEffect::new);
    public static final RegistryObject<MobEffect> VENOM = EFFECTS.register("venom", VenomEffect::new);
    public static final RegistryObject<MobEffect> CHARGED = EFFECTS.register("charged", ChargedEffect::new);
    public static final RegistryObject<MobEffect> WEBBED = EFFECTS.register("webbed", WebbedEffect::new);
    public static final RegistryObject<MobEffect> IMMOLATION = EFFECTS.register("immolation", ImmolationEffect::new);
    public static final RegistryObject<MobEffect> FROSTBITE = EFFECTS.register("frostbite", FrostbiteEffect::new);
    public static final RegistryObject<MobEffect> FUNGAL_ROT = EFFECTS.register("fungal_rot", FungalRotEffect::new);
    public static final RegistryObject<MobEffect> CRYSTALLIZED = EFFECTS.register("crystallized", CrystallizedEffect::new);

    public static final RegistryObject<MobEffect> ELECTRIC_SHOCK = EFFECTS.register("electric_shock", ElectricShockEffect::new);
    public static final RegistryObject<MobEffect> CARRION_TRAP = EFFECTS.register("carrion_trap", CarrionPullEffect::new);
    public static final RegistryObject<MobEffect> GRAVITATIONAL_PULL = EFFECTS.register("gravitational_pull", GravitationalPullEffect::new);

    public static void registerUniqueBehaviors(IEventBus bus) {
        bus.addListener(AmbrosiumPoisoningEffect::preventHealing);
        bus.addListener(EffectAttributeHooks::jump);
        bus.addListener(EffectAttributeHooks::fall);

        bus.addListener(EventPriority.LOW, FractureEffect::onEntityPostTick);

        bus.addListener(EventPriority.LOW, FrostbiteEffect::onEntityPostTick);

        bus.addListener(EventPriority.LOW, ImmolationEffect::onEntityPostTick);

        bus.addListener(EventPriority.LOW, StunEffect::onEntityPostTick);
        bus.addListener(StunEffect::disableAttacks);
        bus.addListener(StunEffect::disableDamage);
        bus.addListener(StunEffect::disableEntityInteractSpecific);
        bus.addListener(StunEffect::disableEntityInteract);
        bus.addListener(StunEffect::disableRightClickBlock);
        bus.addListener(StunEffect::disableRightClickItem);
        bus.addListener(StunEffect::disableLeftClickBlock);

        bus.addListener(EventPriority.LOW, WebbedEffect::onEntityPostTick);
        bus.addListener(WebbedEffect::reduceByJumping);

        bus.addListener(EventPriority.LOW, NaturalCamouflageEffect::onEntityPostTick);
        bus.addListener(NaturalCamouflageEffect::adjustVisibilityModifier);
    }

    private static String modifierId(String path) {
        return UUID.nameUUIDFromBytes(AetherII.id(path).toString().getBytes(StandardCharsets.UTF_8)).toString();
    }

    // 效果比属性先注册，等属性修改事件再解析注册对象。
    public static void bindAttributeModifiers() {
        SATURATION_BOOST.get()
            .addAttributeModifier(AetherIIAttributes.SATURATION_BOOST.get(), modifierId("effect.saturation_boost.double_saturation"), 1.0F, AttributeModifier.Operation.MULTIPLY_TOTAL);
        HEALING_OVERFLOW.get()
            .addAttributeModifier(AetherIIAttributes.MAX_ABSORPTION.get(), modifierId("effect.healing_overflow.bonus_absorption"), 8.0F, AttributeModifier.Operation.ADDITION);
        VULNERABILITY.get()
            .addAttributeModifier(AetherIIAttributes.SLASH_RESISTANCE.get(), modifierId("effect.vulnerability.slash_weakness"), -1.0F, AttributeModifier.Operation.ADDITION)
            .addAttributeModifier(AetherIIAttributes.IMPACT_RESISTANCE.get(), modifierId("effect.vulnerability.impact_weakness"), -1.0F, AttributeModifier.Operation.ADDITION)
            .addAttributeModifier(AetherIIAttributes.PIERCE_RESISTANCE.get(), modifierId("effect.vulnerability.pierce_weakness"), -1.0F, AttributeModifier.Operation.ADDITION);
        FRACTURE.get()
            .addAttributeModifier(AetherIIAttributes.JUMP_STRENGTH.get(), modifierId("effect.fracture.jump_hinder"), -0.2F, AttributeModifier.Operation.MULTIPLY_TOTAL)
            .addAttributeModifier(AetherIIAttributes.SAFE_FALL_DISTANCE.get(), modifierId("effect.fracture.fall_increase"), -2.0F, AttributeModifier.Operation.ADDITION)
            .addAttributeModifier(AetherIIAttributes.SLASH_RESISTANCE.get(), modifierId("effect.fracture.slash_weakness"), 0.5F, AttributeModifier.Operation.MULTIPLY_BASE)
            .addAttributeModifier(AetherIIAttributes.IMPACT_RESISTANCE.get(), modifierId("effect.fracture.impact_weakness"), 0.5F, AttributeModifier.Operation.MULTIPLY_BASE)
            .addAttributeModifier(AetherIIAttributes.PIERCE_RESISTANCE.get(), modifierId("effect.fracture.pierce_weakness"), 0.5F, AttributeModifier.Operation.MULTIPLY_BASE);
        WEBBED.get()
            .addAttributeModifier(AetherIIAttributes.JUMP_STRENGTH.get(), modifierId("effect.webbed.jump_hinder"), -0.9F, AttributeModifier.Operation.MULTIPLY_TOTAL);
        FROSTBITE.get()
            .addAttributeModifier(AetherIIAttributes.JUMP_STRENGTH.get(), modifierId("effect.frostbite.jump_hinder"), -0.1F, AttributeModifier.Operation.MULTIPLY_TOTAL)
            .addAttributeModifier(Attributes.ATTACK_SPEED, modifierId("effect.frostbite.mining_fatigue"), -0.2F, AttributeModifier.Operation.MULTIPLY_TOTAL);
        CARRION_TRAP.get()
            .addAttributeModifier(Attributes.MOVEMENT_SPEED, modifierId("effect.carrion_pull.slowness"), -0.8F, AttributeModifier.Operation.MULTIPLY_TOTAL)
            .addAttributeModifier(AetherIIAttributes.JUMP_STRENGTH.get(), modifierId("effect.carrion_pull.jump_hinder"), -0.8F, AttributeModifier.Operation.MULTIPLY_TOTAL)
            .addAttributeModifier(Attributes.KNOCKBACK_RESISTANCE, modifierId("effect.carrion_pull.knockback_resistance"), 1.0F, AttributeModifier.Operation.ADDITION);
        GRAVITATIONAL_PULL.get()
            .addAttributeModifier(ForgeMod.ENTITY_GRAVITY.get(), modifierId("effect.gravitational_pull.gravity"), 2.0F, AttributeModifier.Operation.ADDITION)
            .addAttributeModifier(Attributes.MOVEMENT_SPEED, modifierId("effect.gravitational_pull.slowness"), -0.375F, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }
}
