package com.aetherteam.aetherii.advancement.trigger;
import net.minecraft.advancements.critereon.*;
import net.minecraft.resources.ResourceLocation;
import com.google.gson.JsonObject;

import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import java.util.Optional;

public class IncubationTrigger extends SimpleCriterionTrigger<IncubationTrigger.Instance> {
    private static final ResourceLocation ID = com.aetherteam.aetherii.AetherII.id("incubation");

    @Override
    public ResourceLocation getId() { return ID; }

    @Override
    protected Instance createInstance(JsonObject json, ContextAwarePredicate player, DeserializationContext context) {
        return new Instance(Optional.of(player),
                json.has("entity") ? Optional.ofNullable(EntityPredicate.fromJson(json.get("entity"))) : Optional.empty());
    }

    public void trigger(ServerPlayer player, Entity entity) {
        this.trigger(player, (instance) -> instance.test(player, entity));
    }

    public static final class Instance extends AbstractCriterionTriggerInstance {
        private final Optional<ContextAwarePredicate> player;
        public Optional<ContextAwarePredicate> player() { return player; }
        private final Optional<EntityPredicate> entity;
        public Optional<EntityPredicate> entity() { return entity; }

        public Instance(Optional<ContextAwarePredicate> player, Optional<EntityPredicate> entity) {
            super(ID, player.orElse(ContextAwarePredicate.ANY));
            this.player = player;
            this.entity = entity;
        }

        @Override
        public JsonObject serializeToJson(SerializationContext context) {
            JsonObject json = super.serializeToJson(context);
            entity.ifPresent(value -> json.add("entity", value.serializeToJson()));
            return json;
        }

        public static Criterion incubate() {
            return new Criterion(new IncubationTrigger.Instance(Optional.empty(), Optional.empty()));
        }

        public static Criterion incubateEntity(EntityPredicate entity) {
            return new Criterion(new IncubationTrigger.Instance(Optional.empty(), Optional.of(entity)));
        }

        public boolean test(ServerPlayer serverPlayer, Entity entity) {
            if (this.entity.isPresent()) {
                return this.entity().get().matches(serverPlayer, entity);
            }
            return true;
        }
    }
}
