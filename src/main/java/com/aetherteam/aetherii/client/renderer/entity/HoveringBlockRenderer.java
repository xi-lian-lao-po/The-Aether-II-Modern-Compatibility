package com.aetherteam.aetherii.client.renderer.entity;

import com.aetherteam.aetherii.client.renderer.entity.state.HoveringBlockEntityRenderState;
import com.aetherteam.aetherii.entity.block.HoveringBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.state.BlockState;

public class HoveringBlockRenderer extends EntityRenderer<HoveringBlockEntity> {
    public HoveringBlockRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.5F;
    }

    @Override
    public void render(HoveringBlockEntity subject, float yaw, float partial, PoseStack poseStack, MultiBufferSource buffers, int light) {
        HoveringBlockEntityRenderState renderState = new HoveringBlockEntityRenderState();
        renderState.capture(subject, partial, light);
        extractRenderState(subject, renderState, partial);

            poseStack.pushPose();
            poseStack.translate(-0.5, 0.0, -0.5);

        var dispatcher = Minecraft.getInstance().getBlockRenderer();
        var state = renderState.blockState;
        var pos = BlockPos.containing(subject.getX(), subject.getBoundingBox().maxY, subject.getZ());
        var model = dispatcher.getBlockModel(state);
        long seed = state.getSeed(subject.getStartPos());
        var data = renderState.blockEntityDummy == null ? net.neoforged.neoforge.client.model.data.ModelData.EMPTY : renderState.blockEntityDummy.getModelData();
        for (var type : model.getRenderTypes(state, net.minecraft.util.RandomSource.create(seed), data)) {
            dispatcher.getModelRenderer().tesselateBlock(subject.level(), model, state, pos, poseStack,
                    buffers.getBuffer(net.neoforged.neoforge.client.RenderTypeHelper.getMovingBlockRenderType(type)),
                    false, net.minecraft.util.RandomSource.create(), seed, 655360, data, type);
        }
        var dummy = renderState.blockEntityDummy;
        if (dummy != null) {
            var renderer = Minecraft.getInstance().getBlockEntityRenderDispatcher().getRenderer(dummy);
            if (renderer != null) renderer.render(dummy, partial, poseStack, buffers, light, 655360);
        }
        poseStack.popPose();
        super.render(subject, yaw, partial, poseStack, buffers, light);

    }

    private void extractRenderState(HoveringBlockEntity floatingBlock, HoveringBlockEntityRenderState renderState, float p_362204_) {
        BlockState blockState = floatingBlock.getBlockState();

        if (blockState.hasBlockEntity() && blockState.getBlock() instanceof BaseEntityBlock baseEntityBlock) {
            renderState.blockEntityDummy = baseEntityBlock.newBlockEntity(BlockPos.ZERO, blockState);
            if (renderState.blockEntityDummy != null) {
                renderState.blockEntityDummy.setLevel(floatingBlock.level());
                if (floatingBlock.getBlockEntityData() != null) {
                    renderState.blockEntityDummy.loadWithComponents(floatingBlock.getBlockEntityData(), floatingBlock.level().registryAccess());
                }
            }
        } else {
            renderState.blockEntityDummy = null;
        }

        renderState.blockState = blockState;
    }

    @Override
    public ResourceLocation getTextureLocation(HoveringBlockEntity entity) {
        return net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS;
    }
}
