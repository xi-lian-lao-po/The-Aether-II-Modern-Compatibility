package com.aetherteam.aetherii.client.renderer.blockentity;

import com.aetherteam.aetherii.block.dungeon.SageChestBlock;
import com.aetherteam.aetherii.blockentity.SageChestBlockEntity;
import com.aetherteam.aetherii.client.AetherIIAtlases;
import com.aetherteam.aetherii.client.renderer.AetherIIModelLayers;
import com.aetherteam.aetherii.client.renderer.blockentity.model.SageChestModel;
import com.aetherteam.aetherii.client.renderer.blockentity.state.SageChestRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import it.unimi.dsi.fastutil.floats.Float2FloatFunction;
import java.util.Map;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BrightnessCombiner;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.AABB;

public class SageChestRenderer implements BlockEntityRenderer<SageChestBlockEntity> {

    private final java.util.Map<ChestType, SageChestModel> models;

    public SageChestRenderer(BlockEntityRendererProvider.Context context) {
        this.models = new java.util.EnumMap<>(ChestType.class);
        models.put(ChestType.SINGLE, new SageChestModel(context.bakeLayer(AetherIIModelLayers.SAGE_CHEST)));
        models.put(ChestType.LEFT, new SageChestModel(context.bakeLayer(AetherIIModelLayers.DOUBLE_SAGE_CHEST_LEFT)));
        models.put(ChestType.RIGHT, new SageChestModel(context.bakeLayer(AetherIIModelLayers.DOUBLE_SAGE_CHEST_RIGHT)));
    }

    public SageChestRenderState createRenderState() {
        return new SageChestRenderState();
    }

    private void extractRenderState(SageChestBlockEntity blockEntity, SageChestRenderState state, float partialTicks) {
        DoubleBlockCombiner.NeighborCombineResult<? extends ChestBlockEntity> combineResult = DoubleBlockCombiner.Combiner::acceptNone;
        boolean hasLevel = blockEntity.getLevel() != null;
        BlockState blockState = hasLevel ? blockEntity.getBlockState() : (BlockState) Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH);
        state.type = blockState.hasProperty(ChestBlock.TYPE) ? (ChestType)blockState.getValue(ChestBlock.TYPE) : ChestType.SINGLE;
        state.facing = (Direction) blockState.getValue(ChestBlock.FACING);
        if (hasLevel) {
            if (blockState.getBlock() instanceof SageChestBlock sageChestBlock) {
                combineResult = sageChestBlock.combine(blockState, blockEntity.getLevel(), blockEntity.getBlockPos(), true);
            }
        }
        state.open = ((Float2FloatFunction) combineResult.apply(SageChestBlock.opennessCombiner(blockEntity))).get(partialTicks);
        if (state.type != ChestType.SINGLE) {
            state.lightCoords = combineResult.apply(new BrightnessCombiner<>()).get(state.lightCoords);
        }
    }

    @Override
    public void render(SageChestBlockEntity blockEntity, float partial, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        SageChestRenderState frame = createRenderState();
        frame.lightCoords = light;
        frame.overlay = overlay;
        extractRenderState(blockEntity, frame, partial);
        poseStack.pushPose();
        renderFrame(frame, poseStack, buffers);
        poseStack.popPose();
    }

    public void renderFrame(SageChestRenderState state, PoseStack poseStack, MultiBufferSource buffers) {
        poseStack.pushPose();
        poseStack.translate(0.5F, 1.5F, 0.5F);
        poseStack.mulPose(Axis.XP.rotationDegrees(180));
        poseStack.mulPose(Axis.YP.rotationDegrees(state.facing.toYRot()));
        float open = state.open;
        open = 1.0F - open;
        open = 1.0F - open * open * open;
        var textures = AetherIIAtlases.SAGE_CHEST_RESOURCES_SPRITE;
        Material spriteId = switch (state.type) {
            case LEFT -> textures.left();
            case RIGHT -> textures.right();
            case SINGLE -> textures.single();
        };
        SageChestModel model = this.models.get(state.type);
        model.setupAnim(open);
        model.renderToBuffer(poseStack, spriteId.buffer(buffers, model::renderType), state.lightCoords, state.overlay);
        poseStack.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(SageChestBlockEntity blockEntity) {
        BlockPos pos = blockEntity.getBlockPos();
        return AABB.encapsulatingFullBlocks(pos.offset(-1, 0, -1), pos.offset(1, 1, 1));
    }
}
