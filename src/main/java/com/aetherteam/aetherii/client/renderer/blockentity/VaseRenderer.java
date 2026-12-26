package com.aetherteam.aetherii.client.renderer.blockentity;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.blockentity.VaseBlockEntity;
import com.aetherteam.aetherii.client.renderer.AetherIIModelLayers;
import com.aetherteam.aetherii.client.renderer.blockentity.model.VaseModel;
import com.aetherteam.aetherii.client.renderer.blockentity.state.VaseRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.Objects;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

public class VaseRenderer implements BlockEntityRenderer<VaseBlockEntity> {

    private final ModelPart vaseModel;
    private static final float WOBBLE_AMPLITUDE = 0.1F;

    public VaseRenderer(BlockEntityRendererProvider.Context context) {
        this.vaseModel = new VaseModel(context.getModelSet().bakeLayer(AetherIIModelLayers.VASE)).root();
    }

    public VaseRenderState createRenderState() {
        return new VaseRenderState();
    }

    private void extractRenderState(VaseBlockEntity blockEntity, VaseRenderState renderState, float p_447091_) {
        renderState.direction = blockEntity.getDirection();
        VaseBlockEntity.WobbleStyle wobblestyle = blockEntity.lastWobbleStyle;
        renderState.wobbleStyle = wobblestyle;
        if (wobblestyle != null && blockEntity.getLevel() != null) {
            renderState.wobbleProgress = ((float)(blockEntity.getLevel().getGameTime() - blockEntity.wobbleStartedAtTick) + p_447091_)
                / wobblestyle.duration;
        } else {
            renderState.wobbleProgress = 0.0F;
        }
        renderState.vaseTexture = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/vases/" + Objects.requireNonNull(blockEntity.getBlockState().getBlock().builtInRegistryHolder().getKey()).location().getPath() + ".png");
    }

    @Override
    public void render(VaseBlockEntity blockEntity, float partial, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        VaseRenderState frame = createRenderState();
        frame.lightCoords = light;
        frame.overlay = overlay;
        extractRenderState(blockEntity, frame, partial);
        renderFrame(frame, poseStack, buffers);
    }

    public void renderFrame(VaseRenderState renderState, PoseStack poseStack, MultiBufferSource nodeCollector) {
        poseStack.pushPose();
        poseStack.translate(0.5F, 1.5F, 0.5F);
        Direction direction = renderState.direction;
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - direction.toYRot()));
        poseStack.mulPose(Axis.XP.rotationDegrees(180));
        if (renderState.wobbleProgress >= 0.0F && renderState.wobbleProgress <= 1.0F) {
            if (renderState.wobbleStyle == VaseBlockEntity.WobbleStyle.POSITIVE) {
                float f = 0.015625F;
                float f1 = renderState.wobbleProgress * (float) (Math.PI * 2);
                float f2 = -1.5F * (Mth.cos(f1) + 0.5F) * Mth.sin(f1 / 2.0F);
                poseStack.rotateAround(Axis.XP.rotation(f2 * f), 0.0F, 0.0F, 0.0F);
                float f3 = Mth.sin(f1);
                poseStack.rotateAround(Axis.ZP.rotation(f3 * f), 0.0F, 0.0F, 0.0F);
            } else {
                float f4 = Mth.sin(-renderState.wobbleProgress * 3.0F * (float) Math.PI) * WOBBLE_AMPLITUDE;
                float f5 = 1.0F - renderState.wobbleProgress;
                poseStack.rotateAround(Axis.YP.rotation(f4 * f5), 0.0F, 0.0F, 0.0F);
            }
        }
        this.vaseModel.render(poseStack, nodeCollector.getBuffer(RenderType.entityCutout(renderState.vaseTexture)), renderState.lightCoords, renderState.overlay);
        poseStack.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(VaseBlockEntity blockEntity) {
        BlockPos pos = blockEntity.getBlockPos();
        return new AABB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1.0, pos.getY() + 1.3, pos.getZ() + 1.0);
    }
}