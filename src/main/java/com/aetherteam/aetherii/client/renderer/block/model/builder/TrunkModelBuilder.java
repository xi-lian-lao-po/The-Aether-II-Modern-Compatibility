package com.aetherteam.aetherii.client.renderer.block.model.builder;

import com.aetherteam.aetherii.client.renderer.block.model.blockstate.TrunkModel;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;

public record TrunkModelBuilder(ResourceLocation corner, ResourceLocation cornerTall) {
    public TrunkModel.Unbaked toUnbaked() {
        return new TrunkModel.Unbaked(corner, cornerTall);
    }

    public JsonObject geometry() {
        JsonObject json = new JsonObject();
        json.addProperty("loader", TrunkModel.Unbaked.ID.toString());
        json.addProperty("corner", corner.toString());
        json.addProperty("corner_tall", cornerTall.toString());
        return json;
    }

    public static JsonObject blockState(String base) {
        var root = new JsonObject();
        var parts = new JsonArray();
        root.add("multipart", parts);
        append(parts, base + "_corners", null, null, -1);
        append(parts, base + "_center", "tall", "false", -1);
        append(parts, base + "_center_tall", "tall", "true", -1);
        String[] sides = {"north", "east", "south", "west"};
        for (String height : new String[]{"low", "tall"}) {
            for (int i = 0; i < sides.length; i++) {
                append(parts, base + (height.equals("low") ? "_side" : "_side_tall"),
                        sides[i] + "_connection", height, i * 90);
            }
        }
        return root;
    }

    private static void append(JsonArray parts, String model, String property, String value, int rotation) {
        var part = new JsonObject();
        var apply = new JsonObject();
        apply.addProperty("model", model);
        if (rotation >= 0) apply.addProperty("uvlock", true);
        if (rotation > 0) apply.addProperty("y", rotation);
        part.add("apply", apply);
        if (property != null) {
            var when = new JsonObject();
            when.addProperty(property, value);
            part.add("when", when);
        }
        parts.add(part);
    }
}
