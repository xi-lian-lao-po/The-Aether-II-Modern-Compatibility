package com.aetherteam.aetherii.client.renderer.blockentity;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.block.AetherIIBlocks;
import com.aetherteam.aetherii.block.dungeon.AbandonedBagBlock;
import com.aetherteam.aetherii.blockentity.AbandonedBagBlockEntity;
import com.aetherteam.aetherii.client.renderer.AetherIIModelLayers;
import com.aetherteam.aetherii.client.renderer.blockentity.model.AbandonedBagModel;
import com.aetherteam.aetherii.client.renderer.blockentity.state.AbandonedBagRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;

public class AbandonedBagRenderer implements BlockEntityRenderer<AbandonedBagBlockEntity> {
    private static final ResourceLocation ABANDONED_BAG_LOCATION = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/abandoned_bag/abandoned_bag.png");
    private final AbandonedBagModel model;

    public AbandonedBagRenderer(BlockEntityRendererProvider.Context context) {
        this(context.getModelSet());
    }

    public AbandonedBagRenderer(EntityModelSet modelSet) {
        this.model = new AbandonedBagModel(modelSet.bakeLayer(AetherIIModelLayers.ABANDONED_BAG));
    }

    @Override
    public void render(AbandonedBagBlockEntity blockEntity, float partial, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        AbandonedBagRenderState frame = createRenderState();
        frame.lightCoords = light;
        frame.overlay = overlay;
        extractRenderState(blockEntity, frame, partial);
        poseStack.pushPose();
        renderFrame(frame, poseStack, buffers);
        poseStack.popPose();
    }

    public void renderFrame(AbandonedBagRenderState state, PoseStack poseStack, MultiBufferSource buffers) {
        float yRot = state.angle;
        float openNess = state.open;
        openNess = 1.0F - openNess;
        openNess = 1.0F - openNess * openNess * openNess;
        this.render(poseStack, buffers, state, state.lightCoords, yRot, openNess);
    }

    public void render(PoseStack poseStack, MultiBufferSource collector, AbandonedBagRenderState state, int packedLight, float yRot, float openness) {
        poseStack.pushPose();
        poseStack.translate(0.5F, 1.5F, 0.5F);
        poseStack.mulPose(Axis.XP.rotationDegrees(180));
        poseStack.mulPose(Axis.YP.rotationDegrees(yRot));

        this.model.setupAnim(openness);
        this.model.renderToBuffer(poseStack, collector.getBuffer(RenderType.entityCutout(ABANDONED_BAG_LOCATION)), packedLight, state.overlay, 1F, 1F, 1F, 1F);

        poseStack.popPose();
    }

    public AbandonedBagRenderState createRenderState() {
        return new AbandonedBagRenderState();
    }

    private void extractRenderState(AbandonedBagBlockEntity blockEntity, AbandonedBagRenderState state, float p_446851_) {
        boolean flag = blockEntity.getLevel() != null;
        BlockState blockstate = flag ? blockEntity.getBlockState() : AetherIIBlocks.ABANDONED_BAG.get().defaultBlockState().setValue(AbandonedBagBlock.FACING, Direction.SOUTH);
        state.angle = blockstate.getValue(AbandonedBagBlock.FACING).toYRot();
        state.open = blockEntity.getOpenNess(p_446851_);

    }
}
