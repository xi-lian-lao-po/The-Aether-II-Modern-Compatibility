package com.aetherteam.aetherii.client.renderer.blockentity;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.blockentity.FungalCacheBlockEntity;
import com.aetherteam.aetherii.client.renderer.AetherIIModelLayers;
import com.aetherteam.aetherii.client.renderer.blockentity.model.FungalCacheModel;
import com.aetherteam.aetherii.client.renderer.blockentity.state.FungalCacheRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class FungalCacheRenderer implements BlockEntityRenderer<FungalCacheBlockEntity> {
    private static final ResourceLocation FUNGAL_CACHE_LOCATION = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/fungal_cache/fungal_cache.png");
    private final FungalCacheModel model;

    public FungalCacheRenderer(BlockEntityRendererProvider.Context context) {
        this(context.getModelSet());
    }

    public FungalCacheRenderer(EntityModelSet modelSet) {
        this.model = new FungalCacheModel(modelSet.bakeLayer(AetherIIModelLayers.FUNGAL_CACHE));
    }

    @Override
    public void render(FungalCacheBlockEntity blockEntity, float partial, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        FungalCacheRenderState frame = createRenderState();
        frame.lightCoords = light;
        frame.overlay = overlay;
        extractRenderState(blockEntity, frame, partial);
        poseStack.pushPose();
        renderFrame(frame, poseStack, buffers);
        poseStack.popPose();
    }

    public void renderFrame(FungalCacheRenderState state, PoseStack poseStack, MultiBufferSource buffers) {
        float openNess = state.open;
        openNess = 1.0F - openNess;
        openNess = 1.0F - openNess * openNess * openNess;
        this.render(poseStack, buffers, state, state.lightCoords, openNess);
    }

    public void render(PoseStack poseStack, MultiBufferSource collector, FungalCacheRenderState state, int packedLight, float openness) {
        poseStack.pushPose();
        poseStack.translate(0.5F, 1.5F, 0.5F);
        poseStack.mulPose(Axis.XP.rotationDegrees(180));
        this.model.setupAnim(openness);
        this.model.renderToBuffer(poseStack, collector.getBuffer(RenderType.entityCutout(FUNGAL_CACHE_LOCATION)), packedLight, state.overlay, 1F, 1F, 1F, 1F);

        poseStack.popPose();
    }

    public FungalCacheRenderState createRenderState() {
        return new FungalCacheRenderState();
    }

    private void extractRenderState(FungalCacheBlockEntity blockEntity, FungalCacheRenderState state, float p_446851_) {
        state.open = blockEntity.getOpenNess(p_446851_);
    }
}
