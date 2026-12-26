package com.aetherteam.aetherii.advancement.trigger;
import net.minecraft.resources.ResourceLocation;
import com.google.gson.JsonObject;

import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;

import java.util.Optional;

public class FeedMoaTrigger extends SimpleCriterionTrigger<FeedMoaTrigger.Instance> {
    private static final ResourceLocation ID = com.aetherteam.aetherii.AetherII.id("feed_moa");

    @Override
    public ResourceLocation getId() { return ID; }

    @Override
    protected Instance createInstance(JsonObject json, ContextAwarePredicate player, DeserializationContext context) {
        return new Instance(Optional.of(player),
                json.has("item") ? Optional.ofNullable(ItemPredicate.fromJson(json.get("item"))) : Optional.empty(),
                json.has("entity") ? Optional.ofNullable(EntityPredicate.fromJson(json, "entity", context)) : Optional.empty());
    }

    public void trigger(ServerPlayer player, ItemStack item, Entity entity) {
        LootContext lootcontext = EntityPredicate.createContext(player, entity);
        this.trigger(player, (instance) -> instance.matches(item, lootcontext));
    }

    public static final class Instance extends AbstractCriterionTriggerInstance {
        private final Optional<ContextAwarePredicate> player;
        public Optional<ContextAwarePredicate> player() { return player; }
        private final Optional<ItemPredicate> item;
        public Optional<ItemPredicate> item() { return item; }
        private final Optional<ContextAwarePredicate> entity;
        public Optional<ContextAwarePredicate> entity() { return entity; }

        public Instance(Optional<ContextAwarePredicate> player, Optional<ItemPredicate> item, Optional<ContextAwarePredicate> entity) {
            super(ID, player.orElse(ContextAwarePredicate.ANY));
            this.player = player;
            this.item = item;
            this.entity = entity;
        }

        @Override
        public JsonObject serializeToJson(SerializationContext context) {
            JsonObject json = super.serializeToJson(context);
            item.ifPresent(value -> json.add("item", value.serializeToJson()));
            entity.ifPresent(value -> json.add("entity", value.toJson(context)));
            return json;
        }

        public static Criterion itemUsedOnEntity(Optional<ContextAwarePredicate> player, ItemPredicate.Builder item, Optional<ContextAwarePredicate> entity) {
            return new Criterion(new Instance(player, Optional.of(item.build()), entity));
        }

        public static Criterion itemUsedOnEntity(ItemPredicate.Builder item, Optional<ContextAwarePredicate> entity) {
            return itemUsedOnEntity(Optional.empty(), item, entity);
        }

        public static Criterion itemUsedOnEntity(ItemPredicate.Builder item) {
            return itemUsedOnEntity(Optional.empty(), item, Optional.empty());
        }

        public boolean matches(ItemStack item, LootContext lootContext) {
            return (this.item.isEmpty() || this.item.get().matches(item)) && (this.entity.isEmpty() || this.entity.get().matches(lootContext));
        }

    }
}
