package com.aetherteam.aetherii.client.renderer.blockentity.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.function.Function;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

public class BlockPartModel<S> extends Model {
    private final ModelPart root;

    public BlockPartModel(ModelPart root, Function<ResourceLocation, RenderType> type) {
        super(type);
        this.root = root;
    }

    public ModelPart root() {
        return root;
    }

    public void setupAnim(S state) {
        root.getAllParts().forEach(ModelPart::resetPose);
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer consumer, int light, int overlay, float r, float g, float b, float a) {
        root.render(pose, consumer, light, overlay, r, g, b, a);
    }
}
