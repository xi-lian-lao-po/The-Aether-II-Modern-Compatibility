package com.aetherteam.aetherii.client.renderer.item.model;

import com.aetherteam.aetherii.client.AetherIIClientExtensions.ClientComponents;

import com.aetherteam.aetherii.blockentity.CopyBlockEntity.CopyData;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

final class CopyBlockSpecialRenderer {
    static void render(ItemSpecialRenderer.Draw d) {
        var state = ClientComponents.get(d.stack(), ClientComponents.BLOCK_STATE);
        if (state == null) return;
        var mc = Minecraft.getInstance();
        var block = BuiltInRegistries.BLOCK.get(ResourceLocation.parse(d.data().get("block").getAsString()));
        var copy = ModelData.builder().with(CopyData.PROPERTY, new CopyData(state)).build();
        mc.getBlockRenderer().renderSingleBlock(block.defaultBlockState(), d.pose(), d.buffers(), d.light(), d.overlay(), copy, null);
        var sprite = mc.getTextureAtlas(TextureAtlas.LOCATION_BLOCKS).apply(ResourceLocation.parse(d.data().get("overlay").getAsString()));
        submitSurfaces(d.pose().last(), d.buffers().getBuffer(Sheets.cutoutBlockSheet()), sprite, -.001F, -.001F, 1.001F, 1.001F, -.001F, 1.001F);
    }

    private static void submitSurfaces(PoseStack.Pose pose, VertexConsumer vertexConsumer, TextureAtlasSprite sprite, float startX, float startZ, float endX, float endZ, float botY, float topY) {
        float minU = sprite.getU1();
        float maxU = sprite.getU0();
        float minV = sprite.getV1();
        float maxV = sprite.getV0();

        buildVertex(vertexConsumer, pose, startX, botY, startZ, minU, minV, 0, -1, 0);
        buildVertex(vertexConsumer, pose, endX, botY, startZ, maxU, minV, 0, -1, 0);
        buildVertex(vertexConsumer, pose, endX, botY, endZ, maxU, maxV, 0, -1, 0);
        buildVertex(vertexConsumer, pose, startX, botY, endZ, minU, maxV, 0, -1, 0);

        buildVertex(vertexConsumer, pose, endX, topY, startZ, minU, minV, 0, 1, 0);
        buildVertex(vertexConsumer, pose, startX, topY, startZ, maxU, minV, 0, 1, 0);
        buildVertex(vertexConsumer, pose, startX, topY, endZ, maxU, maxV, 0, 1, 0);
        buildVertex(vertexConsumer, pose, endX, topY, endZ, minU, maxV, 0, 1, 0);

        buildVertex(vertexConsumer, pose, startX, botY, startZ, minU, minV, 0, 0, -1);
        buildVertex(vertexConsumer, pose, startX, topY, startZ, minU, maxV, 0, 0, -1);
        buildVertex(vertexConsumer, pose, endX, topY, startZ, maxU, maxV, 0, 0, -1);
        buildVertex(vertexConsumer, pose, endX, botY, startZ, maxU, minV, 0, 0, -1);

        buildVertex(vertexConsumer, pose, endX, botY, endZ, minU, minV, 0, 0, 1);
        buildVertex(vertexConsumer, pose, endX, topY, endZ, minU, maxV, 0, 0, 1);
        buildVertex(vertexConsumer, pose, startX, topY, endZ, maxU, maxV, 0, 0, 1);
        buildVertex(vertexConsumer, pose, startX, botY, endZ, maxU, minV, 0, 0, 1);

        buildVertex(vertexConsumer, pose, startX, botY, endZ, minU, minV, -1, 0, 0);
        buildVertex(vertexConsumer, pose, startX, topY, endZ, minU, maxV, -1, 0, 0);
        buildVertex(vertexConsumer, pose, startX, topY, startZ, maxU, maxV, -1, 0, 0);
        buildVertex(vertexConsumer, pose, startX, botY, startZ, maxU, minV, -1, 0, 0);

        buildVertex(vertexConsumer, pose, endX, botY, startZ, minU, minV, 1, 0, 0);
        buildVertex(vertexConsumer, pose, endX, topY, startZ, minU, maxV, 1, 0, 0);
        buildVertex(vertexConsumer, pose, endX, topY, endZ, maxU, maxV, 1, 0, 0);
        buildVertex(vertexConsumer, pose, endX, botY, endZ, maxU, minV, 1, 0, 0);
    }

    private static void buildVertex(VertexConsumer builder, PoseStack.Pose pose, float x, float y, float z, float u, float v, float normalX, float normalY, float normalZ) {
        builder.vertex(pose.pose(), x, y, z).color(0xFF, 0xFF, 0xFF, 0xAA).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(240).normal(pose.normal(), normalX, normalY, normalZ).endVertex();
    }
}
