package com.aetherteam.aetherii.client.renderer.entity.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.texture.OverlayTexture;

public final class DartGeometry {
    public static void render(PoseStack pose, VertexConsumer vertexconsumer, int light, int color) {
        pose.pushPose();
        pose.mulPose(Axis.XP.rotationDegrees(45.0F));
        pose.scale(0.05625F, 0.05625F, 0.05625F);
        pose.translate(-4.0F, 0.0F, 0.0F);
        PoseStack.Pose last = pose.last();
        vertex(last, vertexconsumer, -7, -2, -2, 0.0F, 0.15625F, -1, 0, 0, light, color);
        vertex(last, vertexconsumer, -7, -2, 2, 0.15625F, 0.15625F, -1, 0, 0, light, color);
        vertex(last, vertexconsumer, -7, 2, 2, 0.15625F, 0.3125F, -1, 0, 0, light, color);
        vertex(last, vertexconsumer, -7, 2, -2, 0.0F, 0.3125F, -1, 0, 0, light, color);
        vertex(last, vertexconsumer, -7, 2, -2, 0.0F, 0.15625F, 1, 0, 0, light, color);
        vertex(last, vertexconsumer, -7, 2, 2, 0.15625F, 0.15625F, 1, 0, 0, light, color);
        vertex(last, vertexconsumer, -7, -2, 2, 0.15625F, 0.3125F, 1, 0, 0, light, color);
        vertex(last, vertexconsumer, -7, -2, -2, 0.0F, 0.3125F, 1, 0, 0, light, color);
        for (int j = 0; j < 4; j++) {
            pose.mulPose(Axis.XP.rotationDegrees(90.0F));
            vertex(last, vertexconsumer, -8, -2, 0, 0.0F, 0.0F, 0, 1, 0, light, color);
            vertex(last, vertexconsumer, 8, -2, 0, 0.5F, 0.0F, 0, 1, 0, light, color);
            vertex(last, vertexconsumer, 8, 2, 0, 0.5F, 0.15625F, 0, 1, 0, light, color);
            vertex(last, vertexconsumer, -8, 2, 0, 0.0F, 0.15625F, 0, 1, 0, light, color);
        }
        pose.popPose();
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer out, int x, int y, int z, float u, float v,
                               int nx, int nz, int ny, int light, int color) {
        out.vertex(pose.pose(), x, y, z).color(color).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(light).normal(pose.normal(), nx, ny, nz).endVertex();
    }
}
