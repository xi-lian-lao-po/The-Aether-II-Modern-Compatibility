package com.aetherteam.aetherii.client.renderer.entity.model;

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
import net.minecraft.util.FastColor;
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
    public void renderToBuffer(PoseStack stack, VertexConsumer out, int light, int overlay, int color) {
        base.render(stack, out, light, overlay, FastColor.ARGB32.multiply(color, tint));
    }
}
