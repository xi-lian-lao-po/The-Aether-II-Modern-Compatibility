package com.hp.compat.aether_ii_modern_compat.pack.convert;

import com.google.gson.*;
import com.hp.compat.aether_ii_modern_compat.pack.AetherIIArchivePack;
import java.io.IOException;
import java.util.List;
import java.awt.image.BufferedImage;
import java.util.regex.Pattern;
import static java.nio.charset.StandardCharsets.UTF_8;

final class ShaderPrograms {
    private static final String ROOT = "assets/aether_ii/shaders/core/";
    private static final String FLAGS = "#define PER_FACE_LIGHTING\n#define ALPHA_CUTOUT 0.1\n";
    private static final String SHARED = """
            in vec3 Position;
            in vec4 Color;
            uniform mat4 ModelViewMat;
            uniform mat4 ProjMat;
            """;
    private static final String CLOUD = """
            out vec4 vertexColor;
            void main() {
                gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
                vertexColor = Color;
            }
            """;
    private static final String ENTITY = """
            #moj_import <light.glsl>
            in vec2 UV0;
            in ivec2 UV1;
            in ivec2 UV2;
            in vec3 Normal;
            uniform sampler2D Sampler1;
            uniform sampler2D Sampler2;
            uniform vec3 Light0_Direction;
            uniform vec3 Light1_Direction;
            out float sphericalVertexDistance;
            out float cylindricalVertexDistance;
            out vec2 texCoord0;
            #ifdef PER_FACE_LIGHTING
            out vec4 vertexPerFaceColorBack;
            out vec4 vertexPerFaceColorFront;
            #else
            out vec4 vertexColor;
            #endif
            #ifndef NO_OVERLAY
            out vec4 overlayColor;
            #endif
            #ifndef EMISSIVE
            out vec4 lightMapColor;
            #endif
            void main() {
                gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
                sphericalVertexDistance = length(Position);
                cylindricalVertexDistance = max(length(Position.xz), abs(Position.y));
                texCoord0 = UV0;
            #ifdef PER_FACE_LIGHTING
                vertexPerFaceColorBack = minecraft_mix_light(Light0_Direction, Light1_Direction, -Normal, Color);
                vertexPerFaceColorFront = minecraft_mix_light(Light0_Direction, Light1_Direction, Normal, Color);
            #elif defined(NO_CARDINAL_LIGHTING)
                vertexColor = Color;
            #else
                vertexColor = minecraft_mix_light(Light0_Direction, Light1_Direction, Normal, Color);
            #endif
            #ifndef NO_OVERLAY
                overlayColor = texelFetch(Sampler1, UV1, 0);
            #endif
            #ifndef EMISSIVE
                lightMapColor = minecraft_sample_lightmap(Sampler2, UV2);
            #endif
            }
            """;
    private static final String FOG = """
            uniform float FogStart;
            uniform float FogEnd;
            uniform vec4 FogColor;
            uniform float FogRenderDistanceStart;
            uniform float FogRenderDistanceEnd;
            float density(float d, float a, float b) {
                return d <= a ? 0.0 : (d >= b ? 1.0 : (d-a)/(b-a));
            }
            vec4 apply_fog(vec4 color, float sphere, float cylinder, float a, float b, float c, float d, vec4 fog) {
                if (d <= c) { c = a; d = b; }
                float amount = max(density(sphere,a,b), density(cylinder,c,d));
                return vec4(mix(color.rgb, fog.rgb, fog.a * amount), color.a);
            }
            """;

    private static final Pattern THRESHOLD = Pattern.compile("if \\(index == (\\d+)\\) limit = ([0-9.]+);");

    private static String fragment(AetherIIArchivePack pack, String path) throws IOException {
        try (var input = pack.archive().stream(path)) {
            return new String(input.readAllBytes(), UTF_8);
        }
    }

    // 上游只提供了着色器中的有序抖动表。将每一项编码为遮罩透明度，采样后还原为精确的六十四分位。
    private static byte[] dissolveMask(AetherIIArchivePack pack) throws IOException {
        var image = new BufferedImage(8, 8, BufferedImage.TYPE_INT_ARGB);
        var matcher = THRESHOLD.matcher(fragment(pack, ROOT + "entity_dither.fsh"));
        int index = 0;
        while (matcher.find()) {
            if (Integer.parseInt(matcher.group(1)) != index) throw new IOException("Unexpected dither index");
            int alpha = Math.round(Float.parseFloat(matcher.group(2)) * 255F);
            image.setRGB(index % 8, index / 8, (alpha << 24) | 0xFFFFFF);
            index++;
        }
        if (index != 64) throw new IOException("Incomplete dither matrix");
        return ClientAssetConverter.png(image);
    }

    private static String withMask(String source) {
        int start = source.indexOf("float dither8x8(");
        int end = source.indexOf("void main()", start);
        // 默认遮罩沿用屏幕坐标与原透明度。资源包提供其他尺寸的溶解遮罩时走上游模型纹理坐标分支。
        return source.substring(0, start) + """
                float dither8x8(vec2 position, float brightness) {
                    float threshold = texelFetch(DissolveMaskSampler, ivec2(mod(position, 8.0)), 0).a;
                    return brightness < round(threshold * 64.0) / 64.0 ? 0.0 : 1.0;
                }
                """ + source.substring(end)
                .replace("#ifdef DISSOLVE", "if (any(notEqual(textureSize(DissolveMaskSampler, 0), ivec2(8)))) {")
                .replace("faceVertexColor.a = 1.0;\n    #endif", "faceVertexColor.a = 1.0;\n    }");
    }

    static void install(AetherIIArchivePack pack) {
        pack.generate("assets/aether_ii/textures/misc/dissolve_mask.png", () -> dissolveMask(pack));
        for (String name : List.of("cloud_cover", "entity_dither")) {
            boolean entity = name.equals("entity_dither");
            String base = ROOT + name;
            pack.generate(base + ".json", () -> program(name, entity).toString().getBytes(UTF_8));
            pack.generate(base + ".vsh", () -> ("#version 150\n" + (entity ? FLAGS : "") + SHARED
                    + (entity ? ENTITY : CLOUD)).getBytes(UTF_8));
            pack.generate(base + ".fsh", () -> {
                String source = fragment(pack, base + ".fsh");
                if (entity) source = withMask(source).replace("#version 150", "#version 150\n#define DISSOLVE");
                return source.replace("#moj_import <minecraft:dynamictransforms.glsl>", "uniform vec4 ColorModulator;")
                            .replace("#moj_import <minecraft:fog.glsl>", FLAGS + FOG)
                            .replace("FogEnvironmentalStart", "FogStart").replace("FogEnvironmentalEnd", "FogEnd")
                            .getBytes(UTF_8);
            });
        }
    }

    private static JsonObject program(String name, boolean entity) {
        var program = new JsonObject();
        program.addProperty("vertex", "aether_ii:" + name);
        program.addProperty("fragment", "aether_ii:" + name);
        var samplers = new JsonArray();
        var uniforms = new JsonArray();
        JsonArray attributes = new JsonArray();
        for (String attribute : entity ? List.of("Position","Color","UV0","UV1","UV2","Normal") : List.of("Position","Color"))
            attributes.add(attribute);
        program.add("attributes",attributes);
        program.add("samplers", samplers);
        program.add("uniforms", uniforms);
        for (String mat : List.of("ModelViewMat", "ProjMat"))
            uniform(uniforms, mat, 1,0,0,0, 0,1,0,0, 0,0,1,0, 0,0,0,1);
        uniform(uniforms, "ColorModulator", 1,1,1,1);
        if (entity) {
            for (String id : List.of("Sampler0", "Sampler1", "Sampler2", "DissolveMaskSampler")) {
                var sampler = new JsonObject();
                sampler.addProperty("name", id);
                samplers.add(sampler);
            }
            uniform(uniforms, "Light0_Direction", 0,0,0);
            uniform(uniforms, "Light1_Direction", 0,0,0);
            uniform(uniforms, "FogStart", 0);
            uniform(uniforms, "FogEnd", 1);
            uniform(uniforms, "FogColor", 0,0,0,0);
            uniform(uniforms, "FogRenderDistanceStart", 0);
            uniform(uniforms, "FogRenderDistanceEnd", 0);
        } else {
            program.add("blend", JsonParser.parseString("{\"func\":\"add\",\"srcrgb\":\"srcalpha\",\"dstrgb\":\"1-srcalpha\"}"));
        }
        return program;
    }

    private static void uniform(JsonArray uniforms, String name, int... values) {
        var entry = new JsonObject();
        entry.addProperty("name", name);
        entry.addProperty("type", values.length == 16 ? "matrix4x4" : "float");
        entry.addProperty("count", values.length);
        var array = new JsonArray();
        for (int value : values) array.add(value);
        entry.add("values", array);
        uniforms.add(entry);
    }
}
