package com.aetherteam.aetherii.client.renderer.blockentity;

import com.aetherteam.aetherii.block.AetherIIBlocks;
import com.aetherteam.aetherii.block.dungeon.SentryCrateBlock;
import com.aetherteam.aetherii.blockentity.SentryCrateBlockEntity;
import com.aetherteam.aetherii.client.AetherIIAtlases;
import com.aetherteam.aetherii.client.renderer.AetherIIModelLayers;
import com.aetherteam.aetherii.client.renderer.blockentity.model.SentryCrateModel;
import com.aetherteam.aetherii.client.renderer.blockentity.state.SentryCrateRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.ArrayList;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BrightnessCombiner;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;

public class SentryCrateRenderer implements BlockEntityRenderer<SentryCrateBlockEntity> {

    private final SentryCrateModel singleModel;
    private final SentryCrateModel doubleLeftModel;
    private final SentryCrateModel doubleRightModel;

    public SentryCrateRenderer(BlockEntityRendererProvider.Context context) {

        this.singleModel = new SentryCrateModel(context.bakeLayer(AetherIIModelLayers.SENTRY_CRATE));
        this.doubleLeftModel = new SentryCrateModel(context.bakeLayer(AetherIIModelLayers.DOUBLE_SENTRY_CRATE_LEFT));
        this.doubleRightModel = new SentryCrateModel(context.bakeLayer(AetherIIModelLayers.DOUBLE_SENTRY_CRATE_RIGHT));
    }

    @Override
    public void render(SentryCrateBlockEntity blockEntity, float partial, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        SentryCrateRenderState frame = createRenderState();
        frame.lightCoords = light;
        frame.overlay = overlay;
        extractRenderState(blockEntity, frame, partial);
        poseStack.pushPose();
        renderFrame(frame, poseStack, buffers);
        poseStack.popPose();
    }

    public void renderFrame(SentryCrateRenderState sentryCrateRenderState, PoseStack poseStack, MultiBufferSource buffers) {
        ChestType type = sentryCrateRenderState.type;
        boolean doubleChest = type != ChestType.SINGLE;
        poseStack.pushPose();
        float yRot = sentryCrateRenderState.facing.toYRot();
            poseStack.translate(0.5F, 0.5F, 0.5F);
            poseStack.mulPose(Axis.YP.rotationDegrees(-yRot));
            poseStack.translate(-0.5F, -0.5F, -0.5F);

        int frame = Math.max(0, (int) Math.ceil(sentryCrateRenderState.open * 4) - 1);
            Material spriteId = new ArrayList<>(AetherIIAtlases.SENTRY_CRATE_MATERIALS.get(type)).get(frame);
            Material emissiveId = chooseMaterial(type, AetherIIAtlases.SENTRY_CRATE_SINGLE_EMISSIVE_LOCATION, AetherIIAtlases.SENTRY_CRATE_LEFT_EMISSIVE_LOCATION, AetherIIAtlases.SENTRY_CRATE_RIGHT_EMISSIVE_LOCATION);

        if (doubleChest) {
                if (type == ChestType.LEFT) {
                    this.renderModel(this.doubleLeftModel, sentryCrateRenderState, poseStack, buffers, spriteId, emissiveId, sentryCrateRenderState.lightCoords);
                } else {
                    this.renderModel(this.doubleRightModel, sentryCrateRenderState, poseStack, buffers, spriteId, emissiveId, sentryCrateRenderState.lightCoords);
                }
            } else {
            this.renderModel(this.singleModel, sentryCrateRenderState, poseStack, buffers, spriteId, emissiveId, sentryCrateRenderState.lightCoords);
            }
            poseStack.popPose();

    }

    private void renderModel(SentryCrateModel model, SentryCrateRenderState state, PoseStack poseStack, MultiBufferSource buffers, Material spriteId, Material emissiveId, int i) {
        RenderType renderType = spriteId.renderType(RenderType::entityCutout);
        RenderType emissiveRenderType = emissiveId.renderType(RenderType::entityCutout);

        model.renderToBuffer(poseStack, spriteId.sprite().wrap(buffers.getBuffer(renderType)), i, state.overlay, 1F, 1F, 1F, 1F);

        if (state.open > 0) {
            model.renderToBuffer(poseStack, emissiveId.sprite().wrap(buffers.getBuffer(emissiveRenderType)), 15728880, state.overlay, 1F, 1F, 1F, 1F);
        }
    }

    private static Material chooseMaterial(ChestType chestType, Material doubleId, Material leftId, Material rightId) {
        return switch (chestType) {
            case LEFT -> leftId;
            case RIGHT -> rightId;
            default -> doubleId;
        };
    }

    public SentryCrateRenderState createRenderState() {
        return new SentryCrateRenderState();
    }

    private void extractRenderState(SentryCrateBlockEntity blockEntity, SentryCrateRenderState state, float p_446851_) {
        boolean flag = blockEntity.getLevel() != null;
        BlockState blockstate = flag ? blockEntity.getBlockState() : AetherIIBlocks.SENTRY_CRATE.get().defaultBlockState().setValue(SentryCrateBlock.FACING, Direction.SOUTH);
        state.facing = blockstate.getValue(SentryCrateBlock.FACING);
        ChestType type = blockstate.hasProperty(SentryCrateBlock.TYPE) ? blockstate.getValue(SentryCrateBlock.TYPE) : ChestType.SINGLE;
        state.type = type;

        DoubleBlockCombiner.NeighborCombineResult<? extends SentryCrateBlockEntity> neighborcombineresult;
        if (flag && blockstate.getBlock() instanceof SentryCrateBlock chestblock) {
            neighborcombineresult = chestblock.combine(blockstate, blockEntity.getLevel(), blockEntity.getBlockPos(), true);
        } else {
            neighborcombineresult = DoubleBlockCombiner.Combiner::acceptNone;
        }

        state.open = blockEntity.chestLidController.getOpenness(p_446851_);

        state.lightCoords = neighborcombineresult.apply(new BrightnessCombiner<>()).applyAsInt(state.lightCoords);

    }

}
