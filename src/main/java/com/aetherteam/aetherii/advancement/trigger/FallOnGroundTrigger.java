package com.aetherteam.aetherii.advancement.trigger;
import net.minecraft.advancements.critereon.*;
import net.minecraft.resources.ResourceLocation;
import com.google.gson.JsonObject;

import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;

public class FallOnGroundTrigger extends SimpleCriterionTrigger<FallOnGroundTrigger.Instance> {
    private static final ResourceLocation ID = com.aetherteam.aetherii.AetherII.id("fall_on_ground");

    @Override
    public ResourceLocation getId() { return ID; }

    @Override
    protected Instance createInstance(JsonObject json, ContextAwarePredicate player, DeserializationContext context) {
        return new Instance(Optional.of(player),
                MinMaxBounds.Doubles.fromJson(json.get("distance")),
                MinMaxBounds.Doubles.fromJson(json.get("remaining_health")));
    }

    public void trigger(ServerPlayer player, double distance, double remainingHealth) {
        this.trigger(player, (instance) -> instance.distance().matches(distance) && instance.remainingHealth().matches(remainingHealth));
    }

    public static final class Instance extends AbstractCriterionTriggerInstance {
        private final Optional<ContextAwarePredicate> player;
        public Optional<ContextAwarePredicate> player() { return player; }
        private final MinMaxBounds.Doubles distance;
        public MinMaxBounds.Doubles distance() { return distance; }
        private final MinMaxBounds.Doubles remainingHealth;
        public MinMaxBounds.Doubles remainingHealth() { return remainingHealth; }

        public Instance(Optional<ContextAwarePredicate> player, MinMaxBounds.Doubles distance, MinMaxBounds.Doubles remainingHealth) {
            super(ID, player.orElse(ContextAwarePredicate.ANY));
            this.player = player;
            this.distance = distance;
            this.remainingHealth = remainingHealth;
        }

        @Override
        public JsonObject serializeToJson(SerializationContext context) {
            JsonObject json = super.serializeToJson(context);
            json.add("distance", distance.serializeToJson());
            json.add("remaining_health", remainingHealth.serializeToJson());
            return json;
        }

        public static Criterion forValue(MinMaxBounds.Doubles distance, MinMaxBounds.Doubles remainingHealth) {
            return new Criterion(new FallOnGroundTrigger.Instance(Optional.empty(), distance, remainingHealth));
        }

        public static Criterion forValue(EntityPredicate.Builder player, MinMaxBounds.Doubles distance, MinMaxBounds.Doubles remainingHealth) {
            return new Criterion(new FallOnGroundTrigger.Instance(Optional.of(EntityPredicate.wrap(player.build())), distance, remainingHealth));
        }
    }
}
