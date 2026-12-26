package com.aetherteam.aetherii.advancement.trigger;
import net.minecraft.resources.ResourceLocation;
import com.google.gson.JsonObject;

import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LocationCheck;
import net.minecraft.world.level.storage.loot.predicates.MatchTool;

import java.util.Optional;

public class ItemBreakBlockTrigger extends SimpleCriterionTrigger<ItemBreakBlockTrigger.Instance> {
    private static final ResourceLocation ID = com.aetherteam.aetherii.AetherII.id("item_break_block");

    @Override
    public ResourceLocation getId() { return ID; }

    @Override
    protected Instance createInstance(JsonObject json, ContextAwarePredicate player, DeserializationContext context) {
        return new Instance(Optional.of(player),
                json.has("location") ? Optional.ofNullable(ContextAwarePredicate.fromElement("location", context, json.get("location"), LootContextParamSets.ADVANCEMENT_LOCATION)) : Optional.empty());
    }

    public void trigger(ServerPlayer player, BlockPos pos, ItemStack stack) {
        ServerLevel level = player.serverLevel();
        BlockState state = level.getBlockState(pos);
        LootParams parameters = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, pos.getCenter())
                .withParameter(LootContextParams.THIS_ENTITY, player)
                .withParameter(LootContextParams.BLOCK_STATE, state)
                .withParameter(LootContextParams.TOOL, stack)
                .create(LootContextParamSets.ADVANCEMENT_LOCATION);
        LootContext context = new LootContext.Builder(parameters).create(null);
        this.trigger(player, (instance) -> instance.matches(context));
    }

    public static final class Instance extends AbstractCriterionTriggerInstance {
        private final Optional<ContextAwarePredicate> player;
        public Optional<ContextAwarePredicate> player() { return player; }
        private final Optional<ContextAwarePredicate> location;
        public Optional<ContextAwarePredicate> location() { return location; }

        public Instance(Optional<ContextAwarePredicate> player, Optional<ContextAwarePredicate> location) {
            super(ID, player.orElse(ContextAwarePredicate.ANY));
            this.player = player;
            this.location = location;
        }

        @Override
        public JsonObject serializeToJson(SerializationContext context) {
            JsonObject json = super.serializeToJson(context);
            location.ifPresent(value -> json.add("location", value.toJson(context)));
            return json;
        }

        public static Criterion itemBrokeBlock(LocationPredicate.Builder location, ItemPredicate.Builder tool) {
            ContextAwarePredicate contextawarepredicate = ContextAwarePredicate.create(LocationCheck.checkLocation(location).build(), MatchTool.toolMatches(tool).build());
            Instance instance = new Instance(Optional.empty(), Optional.of(contextawarepredicate));
            return new Criterion(instance);
        }

        public boolean matches(LootContext context) {
            return this.location.isEmpty() || this.location.get().matches(context);
        }

    }
}
