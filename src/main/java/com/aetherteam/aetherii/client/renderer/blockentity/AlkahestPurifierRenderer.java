package com.aetherteam.aetherii.client.renderer.blockentity;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.block.AetherIIBlocks;
import com.aetherteam.aetherii.block.utility.AlkahestPurifierBlock;
import com.aetherteam.aetherii.blockentity.AlkahestPurifierBlockEntity;
import com.aetherteam.aetherii.client.AetherIIAtlases;
import com.aetherteam.aetherii.client.renderer.AetherIIModelLayers;
import com.aetherteam.aetherii.client.renderer.blockentity.model.AlkahestPurifierModel;
import com.aetherteam.aetherii.client.renderer.blockentity.state.AlkahestPurifierRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;

public class AlkahestPurifierRenderer implements BlockEntityRenderer<AlkahestPurifierBlockEntity> {
    public static final Material ALKAHEST_PURIFIER_0 = AetherIIAtlases.ALKAHEST_PURIFIER_MAPPER.apply(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "alkahest_purifier_0"));
    public static final Material ALKAHEST_PURIFIER_1 = AetherIIAtlases.ALKAHEST_PURIFIER_MAPPER.apply(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "alkahest_purifier_1"));
    public static final Material ALKAHEST_PURIFIER_2 = AetherIIAtlases.ALKAHEST_PURIFIER_MAPPER.apply(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "alkahest_purifier_2"));
    public static final Material ALKAHEST_PURIFIER_3 = AetherIIAtlases.ALKAHEST_PURIFIER_MAPPER.apply(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "alkahest_purifier_3"));
    public static final Material ALKAHEST_PURIFIER_4 = AetherIIAtlases.ALKAHEST_PURIFIER_MAPPER.apply(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "alkahest_purifier_4"));
    private final AlkahestPurifierModel model;

    public AlkahestPurifierRenderer(BlockEntityRendererProvider.Context context) {
        this(context.getModelSet());
    }

    public AlkahestPurifierRenderer(EntityModelSet modelSet) {
        this.model = new AlkahestPurifierModel(modelSet.bakeLayer(AetherIIModelLayers.ALKAHEST_PURIFIER));
    }

    @Override
    public void render(AlkahestPurifierBlockEntity blockEntity, float partial, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        AlkahestPurifierRenderState frame = createRenderState();
        frame.lightCoords = light;
        frame.overlay = overlay;
        extractRenderState(blockEntity, frame, partial);
        poseStack.pushPose();
        renderFrame(frame, poseStack, buffers);
        poseStack.popPose();
    }

    public void renderFrame(AlkahestPurifierRenderState state, PoseStack poseStack, MultiBufferSource buffers) {
        float yRot = state.angle;
        int alkahestLevel = state.level;
        float openNess = state.open;
        openNess = 1.0F - openNess;
        openNess = 1.0F - openNess * openNess * openNess;
        this.render(poseStack, buffers, state, state.lightCoords, yRot, alkahestLevel, openNess);
    }

    public void render(PoseStack poseStack, MultiBufferSource collector, AlkahestPurifierRenderState state, int packedLight, float yRot, int alkahestLevel, float openness) {
        poseStack.pushPose();
        poseStack.translate(0.5F, 1.5F, 0.5F);
        poseStack.mulPose(Axis.XP.rotationDegrees(180));
        poseStack.mulPose(Axis.YP.rotationDegrees(yRot));

        Material spriteId = getTextureForLevel(state.level);
        this.model.setupAnim(openness);
        this.model.renderToBuffer(poseStack, spriteId.sprite().wrap(collector.getBuffer(spriteId.renderType(this.model::renderType))), packedLight, state.overlay, 1F, 1F, 1F, 1F);

        poseStack.popPose();
    }

    public Material getTextureForLevel(int alkahestLevel) {
        return switch(alkahestLevel) {
            case 1 -> ALKAHEST_PURIFIER_1;
            case 2 -> ALKAHEST_PURIFIER_2;
            case 3 -> ALKAHEST_PURIFIER_3;
            case 4 -> ALKAHEST_PURIFIER_4;
            default -> ALKAHEST_PURIFIER_0;
        };
    }

    public AlkahestPurifierRenderState createRenderState() {
        return new AlkahestPurifierRenderState();
    }

    private void extractRenderState(AlkahestPurifierBlockEntity blockEntity, AlkahestPurifierRenderState state, float p_446851_) {
        boolean flag = blockEntity.getLevel() != null;
        BlockState blockstate = flag ? blockEntity.getBlockState() : AetherIIBlocks.ALKAHEST_PURIFIER.get().defaultBlockState().setValue(AlkahestPurifierBlock.FACING, Direction.SOUTH);
        state.angle = blockstate.getValue(AlkahestPurifierBlock.FACING).toYRot();
        state.level = blockstate.getValue(AlkahestPurifierBlock.LEVEL);
        state.open = blockEntity.getOpenNess(p_446851_);

    }

}
