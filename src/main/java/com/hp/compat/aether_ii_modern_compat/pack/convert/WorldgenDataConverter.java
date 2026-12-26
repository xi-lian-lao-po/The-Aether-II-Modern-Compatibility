package com.hp.compat.aether_ii_modern_compat.pack.convert;

import com.google.gson.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public final class WorldgenDataConverter {
    // 时钟、床规则、光照、云层及天气仍须供后续维度效果和游戏事件使用。
    private final Map<String, JsonObject> environments = new ConcurrentHashMap<>();

    public Map<String, JsonObject> environments() { return Collections.unmodifiableMap(environments); }

    public JsonObject convert(String path, JsonObject root) {
        if (path.contains("/dimension_type/")) dimension(path, root);
        if (path.contains("/worldgen/biome/")) biome(path, root);
        if (path.contains("/worldgen/noise_settings/")) surface(root.getAsJsonObject("noise_router"));
        rewrite(root);
        return root;
    }

    private void dimension(String path, JsonObject root) {
        JsonObject environment = new JsonObject();
        for (String key : List.of("attributes", "default_clock", "timelines", "has_ender_dragon_fight"))
            if (root.has(key)) environment.add(key, root.remove(key));
        environments.put(path, environment);
        var attributes = environment.getAsJsonObject("attributes");
        var bed = attributes.getAsJsonObject("minecraft:gameplay/bed_rule");
        root.addProperty("bed_works", !"never".equals(bed.get("can_set_spawn").getAsString()));
        root.add("respawn_anchor_works", attributes.get("minecraft:gameplay/respawn_anchor_works"));
        root.addProperty("ultrawarm", false);
        root.addProperty("natural", true);
        root.addProperty("piglin_safe", false);
        root.addProperty("has_raids", true);
        root.addProperty("effects", "aether_ii:aether_holy_isles");
    }

    private void biome(String path, JsonObject root) {
        // 只转换刷怪分类。组内实体和群系本身沿用原内容命名空间。
        JsonObject spawners = root.getAsJsonObject("spawners");
        for (String key : List.copyOf(spawners.keySet())) {
            if (key.startsWith("aether_ii:aether_")) {
                String mapped = "aether_ii_modern_compat:" + key.substring("aether_ii:".length());
                if (spawners.has(mapped)) throw new IllegalArgumentException("Duplicate spawn category in " + path + ": " + mapped);
                spawners.add(mapped, spawners.remove(key));
            }
        }
        var attrs = root.remove("attributes").getAsJsonObject();
        environments.put(path, attrs);
        var effects = root.getAsJsonObject("effects");
        for (String key : List.of("sky_color", "fog_color", "water_fog_color"))
            effects.add(key, attrs.get("minecraft:visual/" + key));
        for (String key : List.of("sky_color", "fog_color", "water_fog_color", "water_color", "grass_color", "foliage_color")) {
            if (effects.has(key) && effects.get(key).getAsString().startsWith("#"))
                effects.addProperty(key, Integer.parseUnsignedInt(effects.get(key).getAsString().substring(1), 16));
        }
        var music = attrs.getAsJsonObject("minecraft:audio/background_music").getAsJsonObject("default").deepCopy();
        if (!music.has("replace_current_music")) music.addProperty("replace_current_music", false);
        effects.add("music", music);
        if (attrs.has("minecraft:visual/ambient_particles")) {
            var particles = attrs.getAsJsonArray("minecraft:visual/ambient_particles");
            if (particles.size() != 1) throw new JsonParseException("Unexpected particle count: " + path);
            var particle = particles.get(0).getAsJsonObject().deepCopy();
            particle.add("options", particle.remove("particle"));
            effects.add("particle", particle);
        }
        var original = root.remove("carvers");
        var air = new JsonArray();
        if (original.isJsonArray()) air.addAll(original.getAsJsonArray());
        else air.add(original);
        var stages = new JsonObject();
        stages.add("air", air);
        root.add("carvers", stages);
    }

    private static void surface(JsonObject router) {
        var level = router.get("preliminary_surface_level");
        if (!level.isJsonPrimitive() || level.getAsDouble() != 0.0)
            throw new JsonParseException("Unexpected preliminary surface: " + level);
        // 原版从高向低以单元格高度搜索首个大于 0.390625 的点。圣岛源值固定为零，
        // 用一格高的梯度令所有正高度不命中，恰好在零高度命中。
        var gradient = new JsonObject();
        gradient.addProperty("type", "minecraft:y_clamped_gradient");
        gradient.addProperty("from_y", 0);
        gradient.addProperty("to_y", 1);
        gradient.addProperty("from_value", 1.0);
        gradient.addProperty("to_value", 0.0);
        router.add("initial_density_without_jaggedness", gradient);
    }

    private static void rewrite(JsonElement element) {
        if (element.isJsonArray()) element.getAsJsonArray().forEach(WorldgenDataConverter::rewrite);
        if (!element.isJsonObject()) return;
        var obj = element.getAsJsonObject();
        if (obj.has("below_trunk_provider")) obj.add("dirt_provider", obj.remove("below_trunk_provider"));
        if (obj.has("type") && obj.get("type").isJsonPrimitive()) {
            switch (obj.get("type").getAsString()) {
                case "minecraft:find_top_surface" -> obj.addProperty("type", "aether_ii:find_top_surface");
                case "minecraft:trapezoid" -> {
                    // 高度提供器与整数提供器同名，保留带高度锚点的对象。
                    if (obj.has("min") && obj.has("max") && !obj.has("min_inclusive") && !obj.has("max_inclusive"))
                        obj.addProperty("type", "aether_ii:trapezoid");
                }
                case "minecraft:disk" -> {
                    if (obj.has("config") && obj.get("config").isJsonObject()) {
                        var config = obj.getAsJsonObject("config");
                        if (config.get("state_provider") instanceof JsonObject provider
                                && !provider.has("fallback") && !provider.has("rules")) {
                            var wrapped = new JsonObject();
                            wrapped.add("fallback", provider);
                            wrapped.add("rules", new JsonArray());
                            config.add("state_provider", wrapped);
                        }
                    }
                }
            }
        }
        obj.entrySet().forEach(e -> rewrite(e.getValue()));
    }
}
