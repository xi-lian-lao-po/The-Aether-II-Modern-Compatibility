package com.aetherteam.aetherii.client.renderer.blockentity;

import com.aetherteam.aetherii.block.utility.ArkeniumForgeBlock;
import com.aetherteam.aetherii.blockentity.ArkeniumForgeBlockEntity;
import com.aetherteam.aetherii.client.renderer.blockentity.state.ArkeniumForgeRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;

public class ArkeniumForgeRenderer implements BlockEntityRenderer<ArkeniumForgeBlockEntity> {
    private final ItemRenderer itemRenderer;

    public ArkeniumForgeRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(ArkeniumForgeBlockEntity blockEntity, float partial, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        ArkeniumForgeRenderState frame = createRenderState();
        frame.lightCoords = light;
        frame.overlay = overlay;
        extractRenderState(blockEntity, frame, partial);
        poseStack.pushPose();
        renderFrame(frame, poseStack, buffers);
        poseStack.popPose();
    }

    public void renderFrame(ArkeniumForgeRenderState arkeniumForgeRenderState, PoseStack poseStack, MultiBufferSource buffers) {
        Direction direction = arkeniumForgeRenderState.facing;

            poseStack.pushPose();
            float rotation;
            switch (direction) {
                case NORTH -> rotation = 135.0F;
                case SOUTH -> rotation = -45.0F;
                case EAST -> rotation = 45.0F;
                default -> rotation = -135.0F;
            }
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            poseStack.translate(0.5F, 0.5F, -1.01725F);
            poseStack.mulPose(Axis.ZN.rotationDegrees(rotation));

        if (!arkeniumForgeRenderState.item.isEmpty()) {
                poseStack.scale(0.5F, 0.5F, 0.5F);
            itemRenderer.renderStatic(arkeniumForgeRenderState.item, ItemDisplayContext.FIXED, arkeniumForgeRenderState.lightCoords, arkeniumForgeRenderState.overlay, poseStack, buffers, arkeniumForgeRenderState.level, arkeniumForgeRenderState.seed);
            }
            poseStack.popPose();

    }

    public ArkeniumForgeRenderState createRenderState() {
        return new ArkeniumForgeRenderState();
    }

    private void extractRenderState(ArkeniumForgeBlockEntity blockEntity, ArkeniumForgeRenderState arkeniumForgeRenderState, float p_446851_) {
        arkeniumForgeRenderState.facing = blockEntity.getBlockState().getValue(ArkeniumForgeBlock.FACING);
        int i = (int) blockEntity.getBlockPos().asLong();

        arkeniumForgeRenderState.item = blockEntity.getItem(0);
        arkeniumForgeRenderState.level = blockEntity.getLevel();
        arkeniumForgeRenderState.seed = i;

    }
}
