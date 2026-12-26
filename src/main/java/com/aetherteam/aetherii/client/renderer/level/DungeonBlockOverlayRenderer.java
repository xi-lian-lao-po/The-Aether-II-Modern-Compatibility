package com.aetherteam.aetherii.client.renderer.level;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.block.AetherIIBlocks;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class DungeonBlockOverlayRenderer {
    private static final HashMap<Integer, List<BlockPos>> positionsForTypes = new HashMap<>();

    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) return;
        Minecraft minecraft = Minecraft.getInstance();
        var buffers = minecraft.renderBuffers().bufferSource();
        submitDungeonBlockOverlays(event.getPoseStack(), buffers, event.getCamera().getPosition(), event.getFrustum(), minecraft);
        buffers.endBatch(Sheets.cutoutBlockSheet());
    }

    public static void submitDungeonBlockOverlays(PoseStack poseStack, MultiBufferSource buffers, Vec3 cameraPos, Frustum frustum, Minecraft minecraft) {
        if (minecraft.level != null) {
            LocalPlayer player = minecraft.player;
            ClientLevel level = minecraft.level;
            RenderBuffers renderBuffers = minecraft.renderBuffers();
            int range = 32; // 叠层的渲染范围
            if (player != null && player.isCreative()) {
                BlockPos playerPos = player.blockPosition();
                ItemStack stack = player.getMainHandItem();
                int type = idForItem(stack); // 获取手持地牢方块对应的编号
                if (type != -1) {
                    updatePositions(playerPos, level, stack, range, type, false); // 查找待添加的叠层
                }
                for (int i = 0; i < positionsForTypes.size(); i++) {
                    submitOverlays(poseStack, buffers, level, cameraPos, frustum, i); // 绘制已记录位置的叠层
                    updatePositions(playerPos, level, stack, range, i, true); // 移除失效叠层
                }
            }
        }
    }

    private static void updatePositions(BlockPos playerPos, ClientLevel level, ItemStack stack, int range, int type, boolean depopulate) {
        // 初始化各类方块的位置集合
        positionsForTypes.putIfAbsent(0, new ArrayList<>());
        positionsForTypes.putIfAbsent(1, new ArrayList<>());
        positionsForTypes.putIfAbsent(2, new ArrayList<>());
        positionsForTypes.putIfAbsent(3, new ArrayList<>());
        // 随机抽取附近位置，检查是否应显示叠层。
        for (int c = 0; c < 667; ++c) {
            int x = playerPos.getX() + level.getRandom().nextInt(range) - level.getRandom().nextInt(range);
            int y = playerPos.getY() + level.getRandom().nextInt(range) - level.getRandom().nextInt(range);
            int z = playerPos.getZ() + level.getRandom().nextInt(range) - level.getRandom().nextInt(range);
            if (!depopulate) { // 检查新增位置
                BlockPos pos = new BlockPos(x, y, z);
                BlockEntity blockEntity = level.getBlockEntity(pos);
                if (stack.is(level.getBlockState(pos).getBlock().asItem()) && blockEntity != null && (blockEntity instanceof com.aetherteam.aetherii.blockentity.CopyBlockEntity copy && copy.getCopyState() != null)) { // 手持匹配的地牢方块时添加叠层。
                    if (!positionsForTypes.get(type).contains(pos)) {
                        positionsForTypes.get(type).add(pos);
                    }
                }
            } else { // 检查失效位置
                List<BlockPos> positions = positionsForTypes.get(type);
                if (!positions.isEmpty() && level.getRandom().nextInt(100) == 0) {
                    BlockPos pos = positions.get(level.getRandom().nextInt(positions.size()));
                    BlockEntity blockEntity = level.getBlockEntity(pos);
                    if (!stack.is(level.getBlockState(pos).getBlock().asItem()) || blockEntity == null || !(blockEntity instanceof com.aetherteam.aetherii.blockentity.CopyBlockEntity copy && copy.getCopyState() != null)) { // 手持物不再匹配或方块失效时移除叠层。
                        positions.remove(pos);
                        positionsForTypes.put(type, positions);
                    }
                }
            }
        }
    }

    private static void submitOverlays(PoseStack poseStack, MultiBufferSource buffers, ClientLevel level, Vec3 cameraPos, Frustum frustum, int type) {
        for (BlockPos blockPos : positionsForTypes.get(type)) {
            if (frustum.isVisible(new AABB(blockPos)) && level.getBlockState(blockPos).getRenderShape() != RenderShape.INVISIBLE) {
                submitSurfaces(poseStack.last(), buffers.getBuffer(Sheets.cutoutBlockSheet()), cameraPos, blockPos,
                        (float) (blockPos.getX() - cameraPos.x()) - 0.001F,
                        (float) (blockPos.getZ() - cameraPos.z()) - 0.001F,
                        (float) (blockPos.getX() - cameraPos.x()) + 1.001F,
                        (float) (blockPos.getZ() - cameraPos.z()) + 1.001F,
                        (float) (blockPos.getY() - cameraPos.y()) - 0.001F,
                        (float) (blockPos.getY() - cameraPos.y()) + 1.001F,
                        type);
            }
        }
    }

    private static void submitSurfaces(PoseStack.Pose pose, VertexConsumer vertexConsumer, Vec3 cameraPos, BlockPos blockPos, float startX, float startZ, float endX, float endZ, float botY, float topY, int type) {
        TextureAtlasSprite sprite = spriteForId(type);
        if (sprite == null) return;

                float minU = sprite.getU1();
                float maxU = sprite.getU0();
                float minV = sprite.getV1();
                float maxV = sprite.getV0();

                if (sprite != null) {
                    // 从下方观察时绘制底面。
                    if (cameraPos.y() < blockPos.getY() + botY) {
                        buildVertex(vertexConsumer, pose, startX, botY, startZ, minU, minV, 0, -1, 0);
                        buildVertex(vertexConsumer, pose, endX, botY, startZ, maxU, minV, 0, -1, 0);
                        buildVertex(vertexConsumer, pose, endX, botY, endZ, maxU, maxV, 0, -1, 0);
                        buildVertex(vertexConsumer, pose, startX, botY, endZ, minU, maxV, 0, -1, 0);
                    }

                    // 从上方观察时绘制顶面。
                    if (cameraPos.y() > blockPos.getY() + topY) {
                        buildVertex(vertexConsumer, pose, endX, topY, startZ, minU, minV, 0, 1, 0);
                        buildVertex(vertexConsumer, pose, startX, topY, startZ, maxU, minV, 0, 1, 0);
                        buildVertex(vertexConsumer, pose, startX, topY, endZ, maxU, maxV, 0, 1, 0);
                        buildVertex(vertexConsumer, pose, endX, topY, endZ, minU, maxV, 0, 1, 0);
                    }

                    // 从北侧观察时绘制北面。
                    if (cameraPos.z() < blockPos.getZ() + startZ) {
                        buildVertex(vertexConsumer, pose, startX, botY, startZ, minU, minV, 0, 0, -1);
                        buildVertex(vertexConsumer, pose, startX, topY, startZ, minU, maxV, 0, 0, -1);
                        buildVertex(vertexConsumer, pose, endX, topY, startZ, maxU, maxV, 0, 0, -1);
                        buildVertex(vertexConsumer, pose, endX, botY, startZ, maxU, minV, 0, 0, -1);
                    }

                    // 从南侧观察时绘制南面。
                    if (cameraPos.z() > blockPos.getZ() + endZ) {
                        buildVertex(vertexConsumer, pose, endX, botY, endZ, minU, minV, 0, 0, 1);
                        buildVertex(vertexConsumer, pose, endX, topY, endZ, minU, maxV, 0, 0, 1);
                        buildVertex(vertexConsumer, pose, startX, topY, endZ, maxU, maxV, 0, 0, 1);
                        buildVertex(vertexConsumer, pose, startX, botY, endZ, maxU, minV, 0, 0, 1);
                    }

                    // 从西侧观察时绘制西面。
                    if (cameraPos.x() < blockPos.getX() + startX) {
                        buildVertex(vertexConsumer, pose, startX, botY, endZ, minU, minV, -1, 0, 0);
                        buildVertex(vertexConsumer, pose, startX, topY, endZ, minU, maxV, -1, 0, 0);
                        buildVertex(vertexConsumer, pose, startX, topY, startZ, maxU, maxV, -1, 0, 0);
                        buildVertex(vertexConsumer, pose, startX, botY, startZ, maxU, minV, -1, 0, 0);
                    }

                    // 从东侧观察时绘制东面。
                    if (cameraPos.x() > blockPos.getX() + endX) {
                        buildVertex(vertexConsumer, pose, endX, botY, startZ, minU, minV, 1, 0, 0);
                        buildVertex(vertexConsumer, pose, endX, topY, startZ, minU, maxV, 1, 0, 0);
                        buildVertex(vertexConsumer, pose, endX, topY, endZ, maxU, maxV, 1, 0, 0);
                        buildVertex(vertexConsumer, pose, endX, botY, endZ, maxU, minV, 1, 0, 0);
                    }
                }
    }

    private static void buildVertex(VertexConsumer builder, PoseStack.Pose pose, float x, float y, float z, float u, float v, float normalX, float normalY, float normalZ) {
        builder.vertex(pose.pose(), x, y, z).color(0xFF, 0xFF, 0xFF, 0xAA).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(240).normal(pose.normal(), normalX, normalY, normalZ).endVertex();
    }

    @Nullable
    private static TextureAtlasSprite spriteForId(int id) {
        switch (id) {
            case 0 -> {
                return Minecraft.getInstance().getTextureAtlas(net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS).apply(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "dungeon_lock"));
            }
            case 1 -> {
                return Minecraft.getInstance().getTextureAtlas(net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS).apply(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "dungeon_doorway"));
            }
            case 2 -> {
                return Minecraft.getInstance().getTextureAtlas(net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS).apply(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "dungeon_treasure"));
            }
            default -> {
                return null;
            }
        }
    }

    private static int idForItem(ItemStack stack) {
        if (stack.is(AetherIIBlocks.LOCKED_BLOCK.get().asItem())) {
            return 0;
        } else if (stack.is(AetherIIBlocks.BOSS_DOORWAY_BLOCK.get().asItem())) {
            return 1;
        } else if (stack.is(AetherIIBlocks.TREASURE_DOORWAY_BLOCK.get().asItem())) {
            return 2;
        } else {
            return -1;
        }
    }
}
