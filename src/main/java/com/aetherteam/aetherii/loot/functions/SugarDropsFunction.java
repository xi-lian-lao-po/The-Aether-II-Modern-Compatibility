package com.aetherteam.aetherii.loot.functions;
import com.google.gson.*;

import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;

import com.aetherteam.aetherii.entity.monster.Swet;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;

import java.util.Set;

public class SugarDropsFunction  extends LootItemConditionalFunction {
    public static final class Serializer extends LootItemConditionalFunction.Serializer<SugarDropsFunction> {
        @Override
        public void serialize(JsonObject json, SugarDropsFunction value, JsonSerializationContext context) {
            super.serialize(json, value, context);
            json.add("count", context.serialize(value.value, NumberProvider.class));
        }

        @Override
        public SugarDropsFunction deserialize(JsonObject json, JsonDeserializationContext context, LootItemCondition[] conditions) {
            return new SugarDropsFunction(conditions, context.deserialize(json.get("count"), NumberProvider.class));
        }
    }
    private final NumberProvider value;

    private SugarDropsFunction(LootItemCondition[] conditions, NumberProvider value) {
        super(conditions);
        this.value = value;
    }

    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        Entity entity = context.getParamOrNull(LootContextParams.THIS_ENTITY);
        if (entity instanceof Swet swet) {
            if (swet.isWaterDamaged() || swet.getSwetScale() > 0.95F) {
                stack.setCount(stack.getCount() + this.value.getInt(context));
            }
        }
        return stack;
    }

    public static LootItemConditionalFunction.Builder<?> extra(NumberProvider countValue) {
        return simpleBuilder((conditions) -> new SugarDropsFunction(conditions, countValue));
    }

    @Override
    public Set<LootContextParam<?>> getReferencedContextParams() {
        return this.value.getReferencedContextParams();
    }

    @Override
    public LootItemFunctionType getType() {
        return AetherIILootFunctions.SUGAR_DROPS.get();
    }

}
