package com.aetherteam.aetherii.advancement.trigger;
import net.minecraft.advancements.critereon.*;
import net.minecraft.resources.ResourceLocation;
import com.google.gson.JsonObject;

import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

public class ForgingCharmTrigger extends SimpleCriterionTrigger<ForgingCharmTrigger.Instance> {
    private static final ResourceLocation ID = com.aetherteam.aetherii.AetherII.id("forging_charm");

    @Override
    public ResourceLocation getId() { return ID; }

    @Override
    protected Instance createInstance(JsonObject json, ContextAwarePredicate player, DeserializationContext context) {
        return new Instance(Optional.of(player),
                json.has("item") ? Optional.ofNullable(ItemPredicate.fromJson(json.get("item"))) : Optional.empty());
    }

    public void trigger(ServerPlayer player, ItemStack stack) {
        this.trigger(player, (instance) -> instance.test(stack));
    }

    public static final class Instance extends AbstractCriterionTriggerInstance {
        private final Optional<ContextAwarePredicate> player;
        public Optional<ContextAwarePredicate> player() { return player; }
        private final Optional<ItemPredicate> item;
        public Optional<ItemPredicate> item() { return item; }

        public Instance(Optional<ContextAwarePredicate> player, Optional<ItemPredicate> item) {
            super(ID, player.orElse(ContextAwarePredicate.ANY));
            this.player = player;
            this.item = item;
        }

        @Override
        public JsonObject serializeToJson(SerializationContext context) {
            JsonObject json = super.serializeToJson(context);
            item.ifPresent(value -> json.add("item", value.serializeToJson()));
            return json;
        }

        public static Criterion charm() {
            return new Criterion(new ForgingCharmTrigger.Instance(Optional.empty(), Optional.empty()));
        }

        public static Criterion charmItem(ItemPredicate item) {
            return new Criterion(new ForgingCharmTrigger.Instance(Optional.empty(), Optional.of(item)));
        }

        public boolean test(ItemStack stack) {
            return this.item.isEmpty() || this.item.get().matches(stack);
        }
    }
}
