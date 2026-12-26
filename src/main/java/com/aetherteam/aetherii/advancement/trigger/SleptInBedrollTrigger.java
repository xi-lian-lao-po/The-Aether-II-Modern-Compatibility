package com.aetherteam.aetherii.advancement.trigger;
import net.minecraft.advancements.critereon.*;
import net.minecraft.resources.ResourceLocation;
import com.google.gson.JsonObject;

import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;

public class SleptInBedrollTrigger  extends SimpleCriterionTrigger<SleptInBedrollTrigger.Instance> {
    private static final ResourceLocation ID = com.aetherteam.aetherii.AetherII.id("slept_in_bedroll");

    @Override
    public ResourceLocation getId() { return ID; }

    @Override
    protected Instance createInstance(JsonObject json, ContextAwarePredicate player, DeserializationContext context) {
        return new Instance(Optional.of(player));
    }

    public void trigger(ServerPlayer player) {
        this.trigger(player, (p_222625_) -> true);
    }

    public static final class Instance extends AbstractCriterionTriggerInstance {
        private final Optional<ContextAwarePredicate> player;
        public Optional<ContextAwarePredicate> player() { return player; }

        public Instance(Optional<ContextAwarePredicate> player) {
            super(ID, player.orElse(ContextAwarePredicate.ANY));
            this.player = player;
        }

        public static Criterion sleptInBedroll() {
            return new Criterion(new Instance(Optional.empty()));
        }
    }
}
