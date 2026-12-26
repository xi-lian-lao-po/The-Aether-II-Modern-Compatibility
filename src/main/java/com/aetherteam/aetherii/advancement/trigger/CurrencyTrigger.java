package com.aetherteam.aetherii.advancement.trigger;
import net.minecraft.advancements.critereon.*;
import net.minecraft.resources.ResourceLocation;
import com.google.gson.JsonObject;

import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;

public class CurrencyTrigger extends SimpleCriterionTrigger<CurrencyTrigger.Instance> {
    private static final ResourceLocation ID = com.aetherteam.aetherii.AetherII.id("currency");

    @Override
    public ResourceLocation getId() { return ID; }

    @Override
    protected Instance createInstance(JsonObject json, ContextAwarePredicate player, DeserializationContext context) {
        return new Instance(Optional.of(player),
                net.minecraft.util.GsonHelper.getAsInt(json, "amount"));
    }

    public void trigger(ServerPlayer player, int amount) {
        this.trigger(player, (instance) -> amount >= instance.amount());
    }

    public static final class Instance extends AbstractCriterionTriggerInstance {
        private final Optional<ContextAwarePredicate> player;
        public Optional<ContextAwarePredicate> player() { return player; }
        private final int amount;
        public int amount() { return amount; }

        public Instance(Optional<ContextAwarePredicate> player, int amount) {
            super(ID, player.orElse(ContextAwarePredicate.ANY));
            this.player = player;
            this.amount = amount;
        }

        @Override
        public JsonObject serializeToJson(SerializationContext context) {
            JsonObject json = super.serializeToJson(context);
            json.addProperty("amount", amount);
            return json;
        }

        public static Criterion forValue(int amount) {
            return new Criterion(new CurrencyTrigger.Instance(Optional.empty(), amount));
        }
    }
}
