package com.aetherteam.aetherii.client.renderer.entity.model;

import net.minecraft.client.animation.*;
import net.minecraft.server.packs.resources.ResourceManager;
import com.google.gson.JsonParser;
import com.google.gson.JsonObject;
import org.joml.Vector3f;

import com.aetherteam.aetherii.client.AetherIIColorResolvers.ARGB;

import com.aetherteam.aetherii.client.renderer.entity.state.EntityFrame;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

public abstract class FrameModel<T extends Entity, S extends EntityFrame> extends HierarchicalModel<T> {
    private final ModelPart base;
    private final ModelPart[] parts;
    private final Map<String, Optional<ModelPart>> bones = new HashMap<>();
    private S frame;
    private int tint = -1;

    protected FrameModel(ModelPart root) {
        this(root, RenderType::entityCutoutNoCull);
    }

    protected FrameModel(ModelPart root, Function<ResourceLocation, RenderType> type) {
        super(type);
        this.base = root;
        this.parts = root.getAllParts().toArray(ModelPart[]::new);
    }

    public final ModelPart root() {
        return base;
    }

    @Override
    public Optional<ModelPart> getAnyDescendantWithName(String name) {
        return bones.computeIfAbsent(name, super::getAnyDescendantWithName);
    }

    public final S frame() {
        return frame;
    }

    public final void bind(S frame, int tint) {
        this.frame = frame;
        this.tint = tint;
    }

    @Override
    public final void setupAnim(T entity, float swing, float amount, float age, float yaw, float pitch) {
        frame.walkAnimationPos = swing;
        frame.walkAnimationSpeed = amount;
        frame.yRot = yaw;
        frame.xRot = pitch;
        frame.ageInTicks = age;
        setupAnim(frame);
    }

    public void setupAnim(S state) {
        for (ModelPart part : parts) part.resetPose();
    }

    @Override
    public void renderToBuffer(PoseStack stack, VertexConsumer out, int light, int overlay, float r, float g, float b, float a) {
        base.render(stack, out, light, overlay, r * ARGB.redFloat(tint), g * ARGB.greenFloat(tint), b * ARGB.blueFloat(tint), a * ARGB.alphaFloat(tint));
    }

    // 模型跨资源重载复用，读取整批替换后的动画表。
    private static volatile Map<ResourceLocation, AnimationDefinition> animations = Map.of();
    private static final AnimationDefinition EMPTY = AnimationDefinition.Builder.withLength(0).build();

    public record AnimationHolder(ResourceLocation id) {
        public boolean isBound() { return animations.containsKey(id); }
        public AnimationDefinition get() { return animations.getOrDefault(id, EMPTY); }
    }

    protected static AnimationHolder getAnimation(ResourceLocation id) {
        return new AnimationHolder(id);
    }

    public static void reloadAnimations(ResourceManager resources) {
        String directory = "neoforge/animations/entity";
        Map<ResourceLocation, AnimationDefinition> next = new HashMap<>();
        resources.listResources(directory, path -> path.getNamespace().equals("aether_ii") && path.getPath().endsWith(".json"))
                .forEach((file, resource) -> {
                    String path = file.getPath();
                    var key = new ResourceLocation(file.getNamespace(), path.substring(directory.length() + 1, path.length() - 5));
                    try (var reader = resource.openAsReader()) {
                        next.put(key, decodeAnimation(JsonParser.parseReader(reader).getAsJsonObject()));
                    } catch (java.io.IOException | RuntimeException ex) {
                        com.mojang.logging.LogUtils.getLogger().error("Failed to load entity animation {}", file, ex);
                    }
                });
        animations = Map.copyOf(next);
    }

    private static AnimationDefinition decodeAnimation(JsonObject json) {
        var builder = AnimationDefinition.Builder.withLength(json.get("length").getAsFloat());
        if (json.has("loop") && json.get("loop").getAsBoolean()) builder.looping();
        for (var element : json.getAsJsonArray("animations")) {
            var channel = element.getAsJsonObject();
            var target = switch (channel.get("target").getAsString()) {
                case "rotation" -> AnimationChannel.Targets.ROTATION;
                case "position" -> AnimationChannel.Targets.POSITION;
                case "scale" -> AnimationChannel.Targets.SCALE;
                default -> throw new IllegalArgumentException(channel.toString());
            };
            var entries = channel.getAsJsonArray("keyframes");
            Keyframe[] frames = new Keyframe[entries.size()];
            for (int index = 0; index < frames.length; index++) {
                var frame = entries.get(index).getAsJsonObject();
                var xyz = frame.getAsJsonArray("target");
                float x = xyz.get(0).getAsFloat(), y = xyz.get(1).getAsFloat(), z = xyz.get(2).getAsFloat();
                Vector3f vector = target == AnimationChannel.Targets.ROTATION ? KeyframeAnimations.degreeVec(x, y, z)
                        : target == AnimationChannel.Targets.POSITION ? KeyframeAnimations.posVec(x, y, z)
                        : KeyframeAnimations.scaleVec(x, y, z);
                var interpolation = switch (frame.get("interpolation").getAsString()) {
                    case "linear" -> AnimationChannel.Interpolations.LINEAR;
                    case "catmullrom" -> AnimationChannel.Interpolations.CATMULLROM;
                    default -> throw new IllegalArgumentException(frame.toString());
                };
                frames[index] = new Keyframe(frame.get("timestamp").getAsFloat(), vector, interpolation);
            }
            builder.addAnimation(channel.get("bone").getAsString(), new AnimationChannel(target, frames));
        }
        return builder.build();
    }
}
