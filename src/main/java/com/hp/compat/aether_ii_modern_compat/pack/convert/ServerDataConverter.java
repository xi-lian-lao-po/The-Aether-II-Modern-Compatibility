package com.hp.compat.aether_ii_modern_compat.pack.convert;

import com.google.gson.*;
import com.hp.compat.aether_ii_modern_compat.pack.AetherIIArchivePack;
import java.io.*;
import java.util.*;
import static java.nio.charset.StandardCharsets.UTF_8;

public final class ServerDataConverter {
    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();
    private static final Set<String> ATTRIBUTES = Set.of("minecraft:attack_damage", "minecraft:attack_speed",
            "minecraft:armor", "minecraft:armor_toughness");
    private static final Set<String> TORCHES = Set.of("minecraft:copper_torch", "minecraft:copper_wall_torch");
    private final WorldgenDataConverter worldgen = new WorldgenDataConverter();
    private final StructureNbtConverter structures = new StructureNbtConverter();

    public WorldgenDataConverter worldgen() { return worldgen; }
    public StructureNbtConverter structures() { return structures; }

    public ServerDataConverter(AetherIIArchivePack pack) {
        for (String path : pack.archive().entries().keySet()) {
            if (path.endsWith(".nbt")) {
                pack.generate(path, () -> {
                    try (var stream = pack.archive().stream(path)) { return structures.convert(stream); }
                });
            } else if (path.endsWith(".json")) {
                pack.generate(path, () -> convert(path, pack.json(path)).toString().getBytes(UTF_8));
            }
        }
        pack.generate("data/neoforge/loot_modifiers/global_loot_modifiers.json",
                () -> "{\"replace\":false,\"entries\":[\"aether_ii:double_drops\"]}".getBytes(UTF_8));
        pack.generate("data/minecraft/tags/block/sword_instantly_mines.json",
                () -> "{\"replace\":false,\"values\":[\"minecraft:cobweb\"]}".getBytes(UTF_8));
        pack.generate("data/minecraft/tags/item/dyes.json", () -> {
            var values = new JsonArray();
            for (String color : List.of("white","orange","magenta","light_blue","yellow","lime","pink","gray",
                    "light_gray","cyan","purple","blue","brown","green","red","black")) values.add("minecraft:" + color + "_dye");
            var tag = new JsonObject();
            tag.add("values", values);
            return tag.toString().getBytes(UTF_8);
        });
    }

    public JsonObject convert(String path, JsonObject root) {
        if (path.startsWith("data/aether_ii/worldgen/") || path.contains("/dimension/") || path.contains("/dimension_type/"))
            worldgen.convert(path, root);
        if (path.startsWith("data/aether_ii/recipe/")) recipe(root);
        if (path.contains("/advancement/") && root.has("display")) {
            var display = root.getAsJsonObject("display");
            if (display.has("background")) {
                String id = display.get("background").getAsString();
                if (!id.endsWith(".png")) display.addProperty("background", id.replace(":", ":textures/") + ".png");
            }
        }
        if (path.contains("/tags/") || path.contains("/data_maps/")) {
            if (root.has("values") && root.get("values").isJsonArray()) {
                var values = root.getAsJsonArray("values");
                for (int i = 0; i < values.size(); i++) {
                    var value = values.get(i);
                    if (value.isJsonPrimitive() && TORCHES.contains(value.getAsString())) {
                        var member = new JsonObject();
                        member.add("id", value);
                        member.addProperty("required", false);
                        values.set(i, member);
                    }
                }
                if (path.equals("data/minecraft/tags/block/grass_blocks.json")) values.add("minecraft:grass_block");
            }
        }
        // 战利品嵌套表、进度谓词、战利品函数与奖励使用目标版已支持的原键。
        components(root);
        return root;
    }

    private static void recipe(JsonObject recipe) {
        if (recipe.get("type").getAsString().equals("minecraft:crafting_dye"))
            recipe.addProperty("type", "aether_ii:crafting_dye");
        if (recipe.has("key")) for (var e : recipe.getAsJsonObject("key").entrySet())
            e.setValue(ingredient(e.getValue()));
        if (recipe.has("ingredients")) {
            var slots = recipe.getAsJsonArray("ingredients");
            for (int i = 0; i < slots.size(); i++) slots.set(i, ingredient(slots.get(i)));
        }
        for (String field : List.of("ingredient", "target", "dye"))
            if (recipe.has(field)) recipe.add(field, ingredient(recipe.get(field)));
    }

    private static JsonElement ingredient(JsonElement value) {
        if (value.isJsonArray()) {
            var choices = new JsonArray();
            for (var choice : value.getAsJsonArray()) choices.add(ingredient(choice));
            return choices;
        }
        if (value.isJsonObject()) {
            var obj = value.getAsJsonObject();
            if (obj.has("neoforge:ingredient_type")) obj.add("type", obj.remove("neoforge:ingredient_type"));
            return obj;
        }
        var item = new JsonObject();
        String id = value.getAsString();
        if (id.startsWith("#")) item.addProperty("tag", id.substring(1));
        else item.addProperty("item", id);
        return item;
    }

    private static void components(JsonElement element) {
        if (element.isJsonArray()) element.getAsJsonArray().forEach(ServerDataConverter::components);
        if (!element.isJsonObject()) return;
        var object = element.getAsJsonObject();
        remapRarity(object, "minecraft:rarity");
        if (object.has("type") && object.get("type").isJsonPrimitive()) {
            String type = object.get("type").getAsString();
            if (type.equals("minecraft:rarity")) remapRarity(object, "value");
            if (ATTRIBUTES.contains(type)) object.addProperty("type", type.replace("minecraft:", "minecraft:generic."));
            if (type.equals("minecraft:attribute_modifiers") && object.has("value"))
                wrapModifiers(object, "value");
        }
        if (object.has("minecraft:attribute_modifiers")) wrapModifiers(object, "minecraft:attribute_modifiers");
        object.entrySet().forEach(e -> components(e.getValue()));
        // 先处理嵌套物品，再将文本组件编码为目标版本要求的字符串。
        if (object.get("components") instanceof JsonObject values) {
            for (String key : List.of("minecraft:item_name", "minecraft:custom_name")) {
                if (values.has(key)) values.add(key, encodeText(values.get(key)));
            }
            if (values.get("minecraft:lore") instanceof JsonArray lore) {
                for (int i = 0; i < lore.size(); i++) lore.set(i, encodeText(lore.get(i)));
            }
        }
    }

    private static JsonElement encodeText(JsonElement value) {
        return value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()
                ? value : new JsonPrimitive(GSON.toJson(value));
    }

    private static void remapRarity(JsonObject object, String key) {
        var value = object.get(key);
        if (value == null || !value.isJsonPrimitive()) return;
        String id = value.getAsString();
        switch (id) {
            case "aether_ii:upgraded", "aether_ii:currency", "aether_ii:treasure" ->
                    object.addProperty(key, "aether_ii_modern_compat:" + id.substring("aether_ii:".length()));
        }
    }

    private static void wrapModifiers(JsonObject object, String key) {
        if (object.get(key).isJsonArray()) {
            var component = new JsonObject();
            component.add("modifiers", object.get(key));
            component.addProperty("show_in_tooltip", true);
            object.add(key, component);
        }
    }
}
