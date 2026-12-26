package com.hp.compat.aether_ii_modern_compat.pack.convert;

import com.google.gson.*;
import com.hp.compat.aether_ii_modern_compat.pack.AetherIIArchivePack;
import java.util.List;
import static java.nio.charset.StandardCharsets.UTF_8;

final class ModelTemplates {
    private static final String ROOT = "assets/minecraft/models/";

    static void install(AetherIIArchivePack pack) {
        // 铁栏杆六套几何逐面匹配，由子模型提供栏杆与边缘材质。
        for (String part : List.of("cap", "cap_alt", "post", "post_ends", "side", "side_alt")) {
            pack.generate(ROOT + "block/template_bars_" + part + ".json", () -> {
                var model = parent("minecraft:block/iron_bars_" + part);
                model.addProperty("ambientocclusion", false);
                var textures = new JsonObject();
                textures.addProperty("particle", "#bars");
                model.add("textures", textures);
                return bytes(model);
            });
        }
        for (String part : List.of("body", "inventory", "left", "right", "center", "unconnected", "unpowered"))
            pack.generate(ROOT + "block/template_shelf_" + part + ".json", () -> bytes(shelf(part)));
        for (String part : List.of("back", "front"))
            pack.generate(ROOT + "item/template_bundle_open_" + part + ".json", () -> {
                var model = parent("minecraft:item/generated");
                var display = new JsonObject();
                var gui = new JsonObject();
                gui.add("translation", vector(0, 0, part.equals("front") ? 16 : -16));
                display.add("gui", gui);
                model.add("display", display);
                return bytes(model);
            });
        pack.generate(ROOT + "item/template_chest.json", () -> bytes(parent("minecraft:item/chest")));
    }

    private static byte[] bytes(JsonObject model) { return model.toString().getBytes(UTF_8); }
    private static JsonObject parent(String id) {
        var model = new JsonObject();
        model.addProperty("parent", id);
        return model;
    }

    private static JsonArray vector(double... values) {
        var array = new JsonArray();
        for (double value : values) array.add(value);
        return array;
    }

    private static JsonObject box(JsonArray elements, int y, int z, int top, int back) {
        var element = new JsonObject();
        element.add("from", vector(0, y, z));
        element.add("to", vector(16, top, back));
        var faces = new JsonObject();
        element.add("faces", faces);
        elements.add(element);
        return faces;
    }

    private static void face(JsonObject faces, String side, boolean cull, double... uv) {
        var face = new JsonObject();
        face.add("uv", vector(uv));
        face.addProperty("texture", "#all");
        if (cull) face.addProperty("cullface", side);
        faces.add(side, face);
    }

    private static void pose(JsonObject display, String slot, int pitch, int yaw, double x, double y, double z, double scale) {
        var pose = new JsonObject();
        pose.add("rotation", vector(pitch, yaw, 0));
        pose.add("translation", vector(x, y, z));
        pose.add("scale", vector(scale, scale, scale));
        display.add(slot, pose);
    }

    private static JsonObject shelf(String part) {
        var model = parent("minecraft:block/block");
        var elements = new JsonArray();
        model.add("elements", elements);
        boolean inventory = part.equals("inventory");
        if (!inventory && !part.equals("body")) {
            int u = part.equals("right") || part.equals("unconnected") ? 8 : 0;
            int v = switch (part) {
                case "unpowered" -> 2;
                case "left", "right" -> 8;
                case "center", "unconnected" -> 12;
                default -> throw new IllegalArgumentException(part);
            };
            face(box(elements, 4, 13, 12, 13), "north", false, u, v, u + 8, v + 4);
            return model;
        }
        var display = new JsonObject();
        model.add("display", display);
        pose(display, "gui", 30, 225, 2.5, -1.5, 0, 0.625);
        pose(display, "fixed", 0, 0, 0, 0, -4, 0.5);
        var panel = box(elements, 0, 13, 16, 16);
        if (inventory) {
            pose(display, "on_shelf", 0, 180, 0, 0, 4, 1);
            pose(display, "firstperson_righthand", 0, 135, 0, -2, 0, 0.5);
            pose(display, "thirdperson_righthand", 75, 135, -3, 1, 0, 0.4);
            face(panel, "north", false, 0, 2, 8, 6);
        }
        face(panel, "east", true, 8, 0, 9.5, 8);
        face(panel, "south", true, 8, 0, 16, 8);
        face(panel, "west", true, 14.5, 0, 16, 8);
        face(panel, "up", !inventory, 16, 5, 8, 3.5);
        face(panel, "down", true, 16, 6, 8, 4.5);
        for (int y : new int[]{0, 12}) {
            int v = (12 - y) / 2;
            var lip = box(elements, y, 11, y + 4, 13);
            face(lip, "north", false, 0, v, 8, v + 2);
            face(lip, "east", true, 1.5, v, 2.5, v + 2);
            face(lip, "west", true, 5.5, v, 6.5, v + 2);
            if (inventory) face(lip, "south", true, 0, 0, 8, 1);
            if (y == 0) {
                face(lip, "up", false, 8, 3.5, 16, 4.5);
                face(lip, "down", true, 16, 4.5, 8, 3.5);
            } else {
                face(lip, "up", true, 16, 6, 8, 5);
                face(lip, "down", false, 8, 5, 16, 6);
            }
        }
        return model;
    }
}
