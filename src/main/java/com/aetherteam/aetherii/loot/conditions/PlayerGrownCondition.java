package com.aetherteam.aetherii.loot.conditions;
import com.google.gson.*;

import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

import com.aetherteam.aetherii.entity.PlantCuttingMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public record PlayerGrownCondition() implements LootItemCondition {
    public static final class Serializer implements net.minecraft.world.level.storage.loot.Serializer<PlayerGrownCondition> {
        @Override
        public void serialize(JsonObject json, PlayerGrownCondition value, JsonSerializationContext context) {}

        @Override
        public PlayerGrownCondition deserialize(JsonObject json, JsonDeserializationContext context) {
            return new PlayerGrownCondition();
        }
    }

    @Override
    public boolean test(LootContext context) {
        Entity entity = context.getParamOrNull(LootContextParams.THIS_ENTITY);
        if (entity instanceof PlantCuttingMob plantCuttingMob) {
            return plantCuttingMob.isPlayerGrown();
        }
        return false;
    }

    @Override
    public LootItemConditionType getType() {
        return AetherIILootConditions.PLAYER_GROWN.get();
    }
}
