package com.hp.compat.aether_ii_modern_compat.pack.convert;

import com.google.gson.*;
import com.hp.compat.aether_ii_modern_compat.pack.AetherIIArchivePack;
import java.awt.image.BufferedImage;
import java.io.*;
import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;
import javax.imageio.stream.MemoryCacheImageOutputStream;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;
import java.util.*;
import static java.nio.charset.StandardCharsets.UTF_8;

public final class ClientAssetConverter {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String ROOT = "assets/aether_ii/";
    private static final String ITEMS = ROOT + "items/";
    private static final String MODELS = ROOT + "models/item/";
    private static final String ARMOR = ROOT + "textures/entity/equipment/";
    private static final String ATLAS = "assets/minecraft/atlases/";
    private static final String SLOTS = ROOT + "textures/gui/sprites/";
    private static final String ENTITY = ROOT + "textures/entity/";
    private final Set<String> relocated = new HashSet<>();
    private final Map<String, ItemDefinitionCompiler.Definition> items = new TreeMap<>();
    private final Map<String, JsonObject> equipment = new TreeMap<>();

    public Map<String, ItemDefinitionCompiler.Definition> items() { return Collections.unmodifiableMap(items); }
    public Map<String, JsonObject> equipment() { return Collections.unmodifiableMap(equipment); }

    public ClientAssetConverter(AetherIIArchivePack pack) throws IOException {
        var paths = pack.archive().entries().keySet();
        for (String path : paths) if (path.startsWith(ITEMS)) {
            String file = path.substring(ITEMS.length());
            if (paths.contains(MODELS + file)) relocated.add(file.substring(0, file.length() - 5));
        }
        var slots = new TreeSet<String>();
        var compiler = new ItemDefinitionCompiler(this::redirect);
        for (String path : paths) {
            if (path.startsWith(ITEMS)) {
                String id = path.substring(ITEMS.length(), path.length() - 5);
                var definition = compiler.compile(pack.json(path));
                items.put("aether_ii:" + id, definition);
                pack.generate(MODELS + id + ".json", () -> bytes(definition.modelJson()));
            } else if (path.equals(ROOT + "textures/block/amberoot_door_end.png")) {
                // 门端面的纹理坐标只使用前六行，按其他四种门的布局补齐透明区域。
                pack.generate(path, () -> {
                    try (var in = pack.archive().stream(path)) {
                        var end = ImageIO.read(new MemoryCacheImageInputStream(in));
                        var tile = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
                        tile.setRGB(0, 0, 16, 6, end.getRGB(0, 0, 16, 6, null, 0, 16), 0, 16);
                        return png(tile);
                    }
                });
            } else if (path.startsWith(SLOTS) && path.endsWith(".png") && path.contains("/slot_")) {
                slots.add(path.substring(SLOTS.length(), path.length() - 4));
            } else if (path.startsWith(ENTITY) && path.endsWith(".png") && isEmission(path)) {
                pack.generate(path, () -> cleanEmission(pack, path));
            } else if (path.equals(ROOT + "models/block/mural.json")) {
                // 使用原包保留的壁画顶面和侧面模型，朝向面由壁画模型按分片替换。
                pack.generate(path, () -> bytes(convertModel(pack.json(path + ".disabled"))));
            } else if (path.equals(ROOT + "models/block/music_block.json")) {
                pack.generate(path, () -> {
                    var model = pack.json(path);
                    model.addProperty("parent", "minecraft:block/cube_top");
                    var textures = model.getAsJsonObject("textures");
                    textures.remove("all");
                    textures.addProperty("side", "minecraft:block/jukebox_side");
                    textures.addProperty("top", "minecraft:block/jukebox_top");
                    textures.addProperty("particle", "#side");
                    return bytes(model);
                });
            } else if (path.contains("/models/") && path.endsWith(".json")) {
                String target = path;
                if (path.startsWith(MODELS) && relocated.contains(path.substring(MODELS.length(), path.length() - 5)))
                    target = MODELS + "_orig/" + path.substring(MODELS.length());
                pack.generate(target, () -> bytes(convertModel(pack.json(path))));
            } else if (path.startsWith(ROOT + "equipment/")) {
                equipment.put("aether_ii:" + path.substring((ROOT + "equipment/").length(), path.length() - 5), pack.json(path));
            } else if (path.startsWith(ARMOR)) {
                String[] parts = path.substring(ARMOR.length()).split("/", 2);
                String suffix = switch (parts[0]) {
                    case "humanoid" -> "_layer_1";
                    case "humanoid_leggings" -> "_layer_2";
                    case "humanoid_baby" -> "_baby_layer_1";
                    case "humanoid_gloves", "accessory" -> "";
                    default -> throw new IOException("Unknown equipment layer " + path);
                };
                pack.alias(ROOT + "textures/models/armor/" + parts[1].replace(".png", suffix + ".png"), path);
            }
        }
        pack.generate(ROOT + "sounds.json", () -> {
            var sounds = pack.json(ROOT + "sounds.json");
            // 原包没有自爆哨兵的待机音，沿用同系哨兵的机械声，避免与倒计时混淆。
            var ambient = sounds.getAsJsonObject("entity.sentry_golem.say").deepCopy();
            ambient.addProperty("subtitle", "subtitles.aether_ii.entity.detonation_sentry.ambient");
            sounds.add("entity.detonation_sentry.ambient", ambient);
            return bytes(sounds);
        });
        pack.generate(ROOT + "lang/en_us.json", () -> {
            var lang = pack.json(ROOT + "lang/en_us.json");
            lang.addProperty("subtitles.block.generic.fall", "Block falls");
            lang.addProperty("subtitles.aether_ii.entity.detonation_sentry.ambient", "Detonation Sentry creaks");
            return bytes(lang);
        });
        pack.generate(ATLAS + "blocks.json", () -> {
            var blocks = pack.json(ATLAS + "blocks.json");
            var sources = blocks.getAsJsonArray("sources");
            sources.addAll(pack.json(ATLAS + "items.json").getAsJsonArray("sources"));
            // 仅删除原版物品目录扫描产生的独立精灵，调色板置换仍可直接读取原文件。
            sources.add(JsonParser.parseString("""
                    {"type":"minecraft:filter","pattern":{"namespace":"aether_ii","path":"item/color_palettes/.*"}}
                    """));
            for (String slot : slots) {
                var single = new JsonObject();
                single.addProperty("type", "minecraft:single");
                single.addProperty("resource", "aether_ii:gui/sprites/" + slot);
                single.addProperty("sprite", "aether_ii:" + slot);
                sources.add(single);
            }
            LOGGER.debug("Mapped {} empty slot sprites into the block atlas", slots.size());
            return bytes(blocks);
        });
        ModelTemplates.install(pack);
        ShaderPrograms.install(pack);
    }

    public static boolean isItemPalette(String path) {
        return path.startsWith(ROOT + "textures/item/color_palettes/");
    }

    private static boolean isEmission(String path) {
        String file = path.substring(path.lastIndexOf('/') + 1);
        return file.endsWith("_eyes.png") || file.contains("_emissive") || file.contains("_glow");
    }

    private static byte[] cleanEmission(AetherIIArchivePack pack, String path) throws IOException {
        byte[] original;
        try (var in = pack.archive().stream(path)) {
            original = in.readAllBytes();
        }
        var image = ImageIO.read(new MemoryCacheImageInputStream(new ByteArrayInputStream(original)));
        if (image == null) throw new IOException("Invalid emissive texture: " + path);
        int width = image.getWidth(), height = image.getHeight();
        int[] pixels = image.getRGB(0, 0, width, height, null, 0, width);
        int changed = 0;
        // 加法混合会累加全透明像素的颜色，保留所有非零透明度像素的原值。
        for (int i = 0; i < pixels.length; i++) {
            if ((pixels[i] >>> 24) == 0 && pixels[i] != 0) {
                pixels[i] = 0;
                changed++;
            }
        }
        if (changed == 0) return original;
        var cleaned = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        cleaned.setRGB(0, 0, width, height, pixels, 0, width);
        LOGGER.debug("Cleared {} transparent emissive pixels in {}", changed, path);
        return png(cleaned);
    }

    static byte[] png(BufferedImage image) throws IOException {
        var output = new ByteArrayOutputStream();
        try (var stream = new MemoryCacheImageOutputStream(output)) {
            if (!ImageIO.write(image, "png", stream)) throw new IOException("PNG encoder unavailable");
        }
        return output.toByteArray();
    }

    private static byte[] bytes(JsonObject value) { return value.toString().getBytes(UTF_8); }

    private String redirect(String model) {
        String prefix = "aether_ii:item/";
        if (!model.startsWith(prefix)) return model;
        String id = model.substring(prefix.length());
        return relocated.contains(id) ? prefix + "_orig/" + id : model;
    }

    private JsonObject convertModel(JsonObject model) {
        if (model.has("parent")) model.addProperty("parent", redirect(model.get("parent").getAsString()));
        if (model.has("elements")) for (var part : model.getAsJsonArray("elements")) {
            var element = part.getAsJsonObject();
            if (element.has("light_emission")) {
                var lighting = new JsonObject();
                lighting.add("light_emission", element.remove("light_emission"));
                element.add("neoforge_data", light(lighting));
            }
        }
        if (model.has("textures")) for (var entry : model.getAsJsonObject("textures").entrySet()) {
            if (!entry.getValue().isJsonObject()) continue;
            if (!entry.getKey().matches("layer[0-9]+"))
                throw new JsonParseException("Unknown sprite layer " + entry.getKey());
            var descriptor = entry.getValue().getAsJsonObject();
            entry.setValue(descriptor.get("sprite"));
            model.addProperty("loader", "neoforge:item_layers");
            var data = model.has("neoforge_data") ? model.getAsJsonObject("neoforge_data") : new JsonObject();
            var layers = data.has("layers") ? data.getAsJsonObject("layers") : new JsonObject();
            layers.add(entry.getKey().substring(5), light(descriptor.getAsJsonObject("neoforge_data")));
            data.add("layers", layers);
            model.add("neoforge_data", data);
        }
        if (model.has("children")) {
            for (var child : model.getAsJsonObject("children").entrySet()) {
                if (child.getValue().isJsonPrimitive()) {
                    var nested = new JsonObject();
                    nested.addProperty("parent", redirect(child.getValue().getAsString()));
                    child.setValue(nested);
                } else convertModel(child.getValue().getAsJsonObject());
            }
        }
        if (model.has("overrides")) for (var entry : model.getAsJsonArray("overrides")) {
            var override = entry.getAsJsonObject();
            override.addProperty("model", redirect(override.get("model").getAsString()));
        }
        return model;
    }

    private static JsonObject light(JsonObject data) {
        if (data.has("light_emission")) {
            var intensity = data.remove("light_emission");
            data.add("block_light", intensity);
            data.add("sky_light", intensity);
        }
        return data;
    }
}
