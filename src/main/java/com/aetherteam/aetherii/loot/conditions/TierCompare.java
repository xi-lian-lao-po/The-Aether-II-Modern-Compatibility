package com.aetherteam.aetherii.loot.conditions;
import net.minecraftforge.common.ToolActions;
import net.minecraft.world.item.TieredItem;
import com.google.gson.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.Set;

public record TierCompare(HolderSet<Item> items) implements LootItemCondition {
    public static final class Serializer implements net.minecraft.world.level.storage.loot.Serializer<TierCompare> {
        @Override
        public void serialize(JsonObject json, TierCompare value, JsonSerializationContext context) {
            value.items.unwrapKey().ifPresentOrElse(tag -> json.addProperty("tag", tag.location().toString()), () -> {
                var items = new JsonArray();
                value.items.forEach(item -> items.add(BuiltInRegistries.ITEM.getKey(item.value()).toString()));
                json.add("items", items);
            });
        }

        @Override
        public TierCompare deserialize(JsonObject json, JsonDeserializationContext context) {
            if (json.has("tag")) {
                var name = ResourceLocation.parse(json.get("tag").getAsString());
                return new TierCompare(BuiltInRegistries.ITEM.getOrCreateTag(net.minecraft.tags.TagKey.create(Registries.ITEM, name)));
            }
            var items = new java.util.ArrayList<Holder<Item>>();
            for (var element : json.getAsJsonArray("items")) {
                var name = ResourceLocation.parse(element.getAsString());
                items.add(BuiltInRegistries.ITEM.getHolderOrThrow(net.minecraft.resources.ResourceKey.create(Registries.ITEM, name)));
            }
            return new TierCompare(HolderSet.direct(items));
        }
    }

    @Override
    public Set<LootContextParam<?>> getReferencedContextParams() {
        return Set.of(LootContextParams.TOOL);
    }

    @Override
    public boolean test(LootContext context) {
        ItemStack stack = context.getParamOrNull(LootContextParams.TOOL);
        if (stack != null) {
            return compareStack(stack, this.items());
        }
        return false;
    }

    private record Rule(String blocks, float speed, int tier) {}

    private static Rule rules(ItemStack stack) {
        if (!(stack.getItem() instanceof TieredItem item)) return null;
        var tool = stack.getTagElement("AetherTool");
        if (tool != null) {
            String blocks = "";
            int tier = item.getTier().getLevel();
            float speed = 1.0F;
            for (var raw : tool.getList("rules", 10)) {
                var rule = (net.minecraft.nbt.CompoundTag) raw;
                if (rule.getBoolean("correct_for_drops")) {
                    blocks = rule.getString("blocks");
                    speed = rule.getFloat("speed");
                } else {
                    tier = switch (rule.getString("blocks")) {
                        case "#minecraft:incorrect_for_stone_tool" -> 1;
                        case "#minecraft:incorrect_for_iron_tool" -> 2;
                        case "#minecraft:incorrect_for_diamond_tool" -> 3;
                        case "#minecraft:incorrect_for_netherite_tool" -> 4;
                        default -> tier;
                    };
                }
            }
            return new Rule(blocks, speed, tier);
        }
        String type;
        if (stack.canPerformAction(ToolActions.AXE_DIG)) type = "axe";
        else if (stack.canPerformAction(ToolActions.PICKAXE_DIG)) type = "pickaxe";
        else if (stack.canPerformAction(ToolActions.HOE_DIG)) type = "hoe";
        else if (stack.canPerformAction(ToolActions.SHOVEL_DIG)) type = "shovel";
        else if (stack.canPerformAction(ToolActions.SWORD_DIG)) type = "sword";
        else return null;
        return new Rule("#minecraft:mineable/" + type, item.getTier().getSpeed(), item.getTier().getLevel());
    }

    public static boolean compareStack(ItemStack stack, HolderSet<Item> items) {
        Rule current = rules(stack);
        if (current == null) return false;
        for (Holder<Item> holder : items) {
            if (current.equals(rules(holder.value().getDefaultInstance()))) return true;
        }
        return false;
    }

    @Override
    public LootItemConditionType getType() {
        return AetherIILootConditions.TIER_COMPARE.get();
    }
}
