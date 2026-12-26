package com.aetherteam.aetherii.advancement.trigger;
import net.minecraft.advancements.critereon.*;
import net.minecraft.resources.ResourceLocation;
import com.google.gson.JsonObject;

import com.mojang.serialization.Codec;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.HolderSetCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;

import java.util.Optional;

public class EffectBuildupTrigger extends SimpleCriterionTrigger<EffectBuildupTrigger.Instance> {
    private static final com.mojang.serialization.DynamicOps<com.google.gson.JsonElement> OPS =
            net.minecraft.resources.RegistryOps.create(com.mojang.serialization.JsonOps.INSTANCE,
                    net.minecraft.core.RegistryAccess.fromRegistryOfRegistries(net.minecraft.core.registries.BuiltInRegistries.REGISTRY));
    private static final Codec<HolderSet<MobEffect>> EFFECTS = HolderSetCodec.create(Registries.MOB_EFFECT,
            net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.holderByNameCodec(), false);
    private static final ResourceLocation ID = com.aetherteam.aetherii.AetherII.id("effect_buildup");

    @Override
    public ResourceLocation getId() { return ID; }

    @Override
    protected Instance createInstance(JsonObject json, ContextAwarePredicate player, DeserializationContext context) {
        return new Instance(Optional.of(player),
                json.has("direct_source") ? Optional.ofNullable(EntityPredicate.fromJson(json.get("direct_source"))) : Optional.empty(),
                json.has("target") ? Optional.ofNullable(EntityPredicate.fromJson(json.get("target"))) : Optional.empty(),
                parseEffects(json.get("mob_effects")),
                net.minecraft.util.GsonHelper.getAsBoolean(json, "triggered"));
    }

    // 1.20.1 进度反序列化早于标签绑定，使用 getOrCreateTag 延迟解析药水效果标签。
    private static HolderSet<MobEffect> parseEffects(com.google.gson.JsonElement element) {
        if (element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()) {
            String raw = element.getAsString();
            if (raw.startsWith("#")) {
                var key = net.minecraft.tags.TagKey.create(Registries.MOB_EFFECT, ResourceLocation.parse(raw.substring(1)));
                return net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.getOrCreateTag(key);
            }
        }
        return com.aetherteam.aetherii.compat.forge.CompatCodecs.require(EFFECTS.parse(OPS, element));
    }

    public void trigger(ServerPlayer player, Entity source, Entity target, Holder<MobEffect> effect, boolean triggered) {
        this.trigger(player, (instance) -> instance.test(player, source, target, effect, triggered));
    }

    public static final class Instance extends AbstractCriterionTriggerInstance {
        private final Optional<ContextAwarePredicate> player;
        public Optional<ContextAwarePredicate> player() { return player; }
        private final Optional<EntityPredicate> directSource;
        public Optional<EntityPredicate> directSource() { return directSource; }
        private final Optional<EntityPredicate> target;
        public Optional<EntityPredicate> target() { return target; }
        private final HolderSet<MobEffect> mobEffects;
        public HolderSet<MobEffect> mobEffects() { return mobEffects; }
        private final boolean triggered;
        public boolean triggered() { return triggered; }

        public Instance(Optional<ContextAwarePredicate> player, Optional<EntityPredicate> directSource, Optional<EntityPredicate> target, HolderSet<MobEffect> mobEffects, boolean triggered) {
            super(ID, player.orElse(ContextAwarePredicate.ANY));
            this.player = player;
            this.directSource = directSource;
            this.target = target;
            this.mobEffects = mobEffects;
            this.triggered = triggered;
        }

        @Override
        public JsonObject serializeToJson(SerializationContext context) {
            JsonObject json = super.serializeToJson(context);
            directSource.ifPresent(value -> json.add("direct_source", value.serializeToJson()));
            target.ifPresent(value -> json.add("target", value.serializeToJson()));
            json.add("mob_effects", mobEffects.unwrapKey()
                    .map(key -> (com.google.gson.JsonElement) new com.google.gson.JsonPrimitive("#" + key.location()))
                    .orElseGet(() -> com.aetherteam.aetherii.compat.forge.CompatCodecs.require(EFFECTS.encodeStart(OPS, mobEffects))));
            json.addProperty("triggered", triggered);
            return json;
        }

        public static Criterion effect(Optional<EntityPredicate> directSource, Optional<EntityPredicate> target, HolderSet<MobEffect> mobEffects, boolean triggered) {
            return new Criterion(new EffectBuildupTrigger.Instance(Optional.empty(), directSource, target, mobEffects, triggered));
        }

        public boolean test(ServerPlayer serverPlayer, Entity directSource, Entity target, Holder<MobEffect> effect, boolean triggered) {
            if (this.directSource().isPresent() && !this.directSource().get().matches(serverPlayer, directSource)) {
                return false;
            }
            if (this.target().isPresent() && !this.target().get().matches(serverPlayer, target)) {
                return false;
            }
            if (!this.mobEffects().contains(effect)) {
                return false;
            }
            return this.triggered() == triggered;
        }
    }
}
