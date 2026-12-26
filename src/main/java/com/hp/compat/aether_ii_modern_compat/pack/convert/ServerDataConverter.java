package com.hp.compat.aether_ii_modern_compat.pack.convert;

import com.google.gson.*;
import com.aetherteam.aetherii.compat.forge.ItemComponentsCompat;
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
        Map<String,List<String>> mirrors = new LinkedHashMap<>();
        for (String path : pack.archive().entries().keySet()) {
            String name = target(path);
            if (path.endsWith(".nbt")) {
                pack.generate(name, () -> {
                    try (var stream = pack.archive().stream(path)) { return structures.convert(stream); }
                });
            } else if (path.endsWith(".json")) {
                pack.generate(name, () -> bytes(convert(path,pack.json(path))));
                if (path.startsWith("data/c/tags/")) {
                    String mirror = name.replace("data/c/", "data/forge/");
                    mirrors.computeIfAbsent(mirror,k -> new ArrayList<>()).add(path);
                    String[] parts = mirror.split("/",5);
                    String mapped = common(parts[4].substring(0,parts[4].length()-5)) + ".json";
                    if (!mapped.equals(parts[4])) {
                        mirrors.computeIfAbsent("data/forge/tags/" + parts[3] + "/" + mapped,k -> new ArrayList<>()).add(path);
                    }
                }
            } else pack.alias(name,path);
        }
        // 两个工具标签落到同一名称时，合并所有来源，独立保留通用标签别名。
        mirrors.forEach((name,sources) -> pack.generate(name, () -> {
            JsonObject result = null;
            for (String source : sources) {
                var tag = convert(source,pack.json(source));
                if (result == null) result = tag;
                else result.getAsJsonArray("values").addAll(tag.getAsJsonArray("values"));
            }
            return bytes(result);
        }));
        pack.generate("data/forge/loot_modifiers/global_loot_modifiers.json",
                () -> "{\"replace\":false,\"entries\":[\"aether_ii:double_drops\"]}".getBytes(UTF_8));
        // 该名称在目标加载器里没有内置定义。提供可由其他数据包继续追加的空基表。
        pack.generate("data/forge/tags/blocks/relocation_not_supported.json",
                () -> "{\"replace\":false,\"values\":[]}".getBytes(UTF_8));
        pack.generate("data/minecraft/tags/blocks/sword_instantly_mines.json",
                () -> "{\"replace\":false,\"values\":[\"minecraft:cobweb\"]}".getBytes(UTF_8));
        pack.generate("data/minecraft/tags/items/dyes.json", () -> {
            var values = new JsonArray();
            for (String color : List.of("white","orange","magenta","light_blue","yellow","lime","pink","gray",
                    "light_gray","cyan","purple","blue","brown","green","red","black")) values.add("minecraft:" + color + "_dye");
            var tag = new JsonObject();
            tag.add("values", values);
            return tag.toString().getBytes(UTF_8);
        });
    }

    private static byte[] bytes(JsonObject root) { return GSON.toJson(root).getBytes(UTF_8); }

    public static String target(String path) {
        String[] parts = path.split("/",4);
        if (parts[2].equals("data_maps"))
            return "data/aether_ii/aether_ii_data_maps/" + path.substring(path.lastIndexOf('/')+1);
        if (parts[1].equals("neoforge")) parts[1] = "forge";
        switch (parts[2]) {
            case "recipe","loot_table","structure","advancement" -> parts[2] += "s";
            case "tags" -> parts[3] = parts[3].replaceFirst("^(block|item|entity_type|fluid)/","$1s/");
        }
        return String.join("/",parts);
    }

    private static String common(String path) {
        return switch (path) {
            case "tools/shear" -> "shears";
            case "stones" -> "stone";
            case "tools/mining_tool" -> "tools";
            default -> path;
        };
    }

    private static String mapped(String value) {
        if (value.startsWith("#c:")) return "#forge:" + common(value.substring(3));
        if (value.startsWith("c:")) return "forge:" + common(value.substring(2));
        return value.startsWith("neoforge:") ? "forge:" + value.substring(9) : value;
    }

    private static JsonElement references(JsonElement value) {
        if (value instanceof JsonArray arr) {
            for (int i=0; i<arr.size(); i++) arr.set(i,references(arr.get(i)));
        } else if (value instanceof JsonObject obj) {
            for (String key : List.copyOf(obj.keySet())) {
                String name = mapped(key);
                JsonElement updated = references(obj.get(key));
                if (!name.equals(key)) obj.remove(key);
                obj.add(name,updated);
            }
        } else if (value instanceof JsonPrimitive p && p.isString()) {
            String text = p.getAsString();
            String replacement = mapped(text);
            if (!replacement.equals(text)) return new JsonPrimitive(replacement);
        }
        return value;
    }

    public JsonObject convert(String path, JsonObject root) {
        if (path.startsWith("data/aether_ii/worldgen/") || path.contains("/dimension/") || path.contains("/dimension_type/"))
            worldgen.convert(path, root);
        if (path.startsWith("data/aether_ii/recipe/")) recipe(root);
        if (path.contains("/advancement/") && root.has("display")) {
            var display = root.getAsJsonObject("display");
            if (display.has("icon")) result(display.getAsJsonObject("icon"));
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
        if (path.contains("/loot_table/") || path.contains("/advancement/") || path.contains("/loot_modifiers/"))
            predicates(root);
        references(root);
        components(root);
        return root;
    }

    private static void recipe(JsonObject recipe) {
        if (recipe.get("type").getAsString().equals("minecraft:crafting_dye"))
            recipe.addProperty("type", "aether_ii:crafting_dye");
        if (recipe.get("result") instanceof JsonObject output && output.has("id")) {
            switch (recipe.get("type").getAsString()) {
                case "minecraft:stonecutting" -> {
                    recipe.add("result",output.get("id"));
                    recipe.addProperty("count",output.has("count") ? output.get("count").getAsInt() : 1);
                }
                case "minecraft:smelting","minecraft:blasting","minecraft:smoking","minecraft:campfire_cooking" ->
                        recipe.add("result",output.get("id"));
                default -> result(output);
            }
        }
        if (recipe.has("results")) outputEntries(recipe.get("results"));
        if (recipe.has("byproducts")) outputEntries(recipe.get("byproducts"));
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
            if ("neoforge:components".equals(string(obj,"type"))) {
                obj.addProperty("type","forge:partial_nbt");
                if (obj.get("items").isJsonPrimitive()) obj.add("item",obj.remove("items"));
                obj.addProperty("nbt",ItemComponentsCompat.toTag(obj.remove("components").getAsJsonObject()).toString());
            }
            return obj;
        }
        var item = new JsonObject();
        String id = value.getAsString();
        if (id.startsWith("#")) item.addProperty("tag", id.substring(1));
        else item.addProperty("item", id);
        return item;
    }

    private static String string(JsonObject obj, String key) {
        return obj.get(key) instanceof JsonPrimitive p ? p.getAsString() : "";
    }

    private static void result(JsonObject obj) {
        if (obj.has("id")) obj.add("item",obj.remove("id"));
        if (obj.has("components"))
            obj.addProperty("nbt",ItemComponentsCompat.toTag(obj.remove("components").getAsJsonObject()).toString());
    }

    // 转换琥珀沙漏与炼金液净化器 OutputEntry 中的物品输出字段（id -> item，components -> nbt）。
    private static void outputEntries(JsonElement node) {
        if (node instanceof JsonArray array) array.forEach(ServerDataConverter::outputEntries);
        if (!(node instanceof JsonObject obj)) return;
        if ("item".equals(string(obj, "type")) && obj.get("value") instanceof JsonObject stack) {
            result(stack);
            return;
        }
        for (var entry : obj.entrySet()) outputEntries(entry.getValue());
    }

    private static void predicates(JsonElement node) {
        if (node instanceof JsonArray array) array.forEach(ServerDataConverter::predicates);
        if (!(node instanceof JsonObject obj)) return;
        switch (string(obj,"type")) {
            case "minecraft:loot_table" -> obj.add("name",obj.remove("value"));
            case "minecraft:shearing" -> obj.addProperty("type","minecraft:gift");
        }
        switch (string(obj,"condition")) {
            case "neoforge:can_item_perform_ability" -> {
                obj.addProperty("condition","forge:can_tool_perform_action");
                obj.add("action",obj.remove("ability"));
            }
            case "minecraft:random_chance_with_enchanted_bonus" -> {
                var bonus = obj.remove("enchanted_chance").getAsJsonObject();
                double chance = obj.get("unenchanted_chance").getAsDouble();
                double step = bonus.get("per_level_above_first").getAsDouble();
                if (Math.abs(bonus.get("base").getAsDouble()-chance-step)>1e-6
                        || !"minecraft:looting".equals(string(obj,"enchantment")))
                    throw new JsonParseException("Unexpected looting curve");
                obj.remove("enchantment");
                obj.addProperty("condition","minecraft:random_chance_with_looting");
                obj.add("chance",obj.remove("unenchanted_chance"));
                obj.addProperty("looting_multiplier",step);
            }
        }
        switch (string(obj,"function")) {
            case "minecraft:enchanted_count_increase" -> {
                obj.addProperty("function","minecraft:looting_enchant");
                obj.remove("enchantment");
            }
            case "minecraft:set_components" -> {
                obj.addProperty("function","minecraft:set_nbt");
                obj.addProperty("tag",ItemComponentsCompat.toTag(obj.remove("components").getAsJsonObject()).toString());
            }
            case "minecraft:copy_components" -> {
                obj.addProperty("function","minecraft:copy_nbt");
                JsonArray ops = new JsonArray();
                for (var key : obj.remove("include").getAsJsonArray()) {
                    String path = "aether_ii_components.\"" + key.getAsString() + "\"";
                    JsonObject op = new JsonObject();
                    op.addProperty("source",path);
                    op.addProperty("target",path);
                    op.addProperty("op","replace");
                    ops.add(op);
                }
                obj.add("ops",ops);
            }
        }
        if (obj.remove("predicates") instanceof JsonObject tests) {
            if (tests.remove("minecraft:enchantments") instanceof JsonArray enchants) {
                for (var e : enchants) {
                    var enchant = e.getAsJsonObject();
                    enchant.add("enchantment",enchant.remove("enchantments"));
                }
                obj.add("enchantments",enchants);
            }
            if (tests.size()>0) obj.add("components",tests);
        }
        if (obj.has("components")) result(obj);
        for (String key : List.of("items","blocks")) {
            if (obj.get(key) instanceof JsonPrimitive p) {
                String id = p.getAsString();
                if (id.startsWith("#")) {
                    obj.remove(key);
                    obj.addProperty("tag",id.substring(1));
                } else {
                    JsonArray ids = new JsonArray();
                    ids.add(id);
                    obj.add(key,ids);
                }
            }
        }
        if (obj.get("type_specific") instanceof JsonObject specific
                && "minecraft:player".equals(string(specific, "type"))) {
            specific.addProperty("type", "player");
        }
        if (obj.has("biomes")) obj.add("biome",obj.remove("biomes"));
        if (obj.has("structures")) obj.add("structure",obj.remove("structures"));
        obj.entrySet().forEach(e -> predicates(e.getValue()));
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
