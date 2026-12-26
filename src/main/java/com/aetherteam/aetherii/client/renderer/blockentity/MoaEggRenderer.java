package com.aetherteam.aetherii.client.renderer.blockentity;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.block.AetherIIBlocks;
import com.aetherteam.aetherii.block.miscellaneous.MoaEggBlock;
import com.aetherteam.aetherii.blockentity.MoaEggBlockEntity;
import com.aetherteam.aetherii.client.AetherIIAtlases;
import com.aetherteam.aetherii.client.renderer.AetherIIModelLayers;
import com.aetherteam.aetherii.client.renderer.blockentity.state.MoaEggRenderState;
import com.aetherteam.aetherii.client.renderer.entity.model.MoaEggModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;

public class MoaEggRenderer implements BlockEntityRenderer<MoaEggBlockEntity> {
    private final MoaEggModel moaEggModel;

    public MoaEggRenderer(BlockEntityRendererProvider.Context pContext) {
        this.moaEggModel = new MoaEggModel(pContext.getModelSet().bakeLayer(AetherIIModelLayers.MOA_EGG));
    }

    @Override
    public void render(MoaEggBlockEntity blockEntity, float partial, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        MoaEggRenderState frame = createRenderState();
        frame.lightCoords = light;
        frame.overlay = overlay;
        extractRenderState(blockEntity, frame, partial);
        poseStack.pushPose();
        renderFrame(frame, poseStack, buffers);
        poseStack.popPose();
    }

    public void renderFrame(MoaEggRenderState moaEggRenderState, PoseStack poseStack, MultiBufferSource buffers) {
        poseStack.translate(0.5F, 1.5F, 0.5F);
        poseStack.mulPose(Axis.XN.rotationDegrees(180F));

        if (moaEggRenderState.hatch > 0) {
            poseStack.mulPose(Axis.YP.rotationDegrees((float) (Math.cos((double) moaEggRenderState.tick * 3.25) * Math.PI * 0.4F * moaEggRenderState.hatch)));
        }

        TextureAtlasSprite feathersSprite = Minecraft.getInstance().getTextureAtlas(AetherIIAtlases.MOA_FEATHER_SHEET).apply(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "entity/moa_egg/moa_egg_feather_" + moaEggRenderState.featherShape.getSerializedName() + "_" + moaEggRenderState.featherColor.getSerializedName()));

        TextureAtlasSprite eyesSprite = Minecraft.getInstance().getTextureAtlas(AetherIIAtlases.MOA_EYES_SHEET).apply(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "entity/moa_egg/moa_egg_eyes_" + moaEggRenderState.eyeColor.getSerializedName()));
        TextureAtlasSprite keratinSprite = Minecraft.getInstance().getTextureAtlas(AetherIIAtlases.MOA_KERATIN_SHEET).apply(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "entity/moa_egg/moa_egg_keratin_" + moaEggRenderState.keratinColor.getSerializedName()));

        this.moaEggModel.renderToBuffer(poseStack, feathersSprite.wrap(buffers.getBuffer(RenderType.entityCutout(AetherIIAtlases.MOA_FEATHER_SHEET))), moaEggRenderState.lightCoords, moaEggRenderState.overlay, 1F, 1F, 1F, 1F);

        this.moaEggModel.renderToBuffer(poseStack, eyesSprite.wrap(buffers.getBuffer(RenderType.entityCutout(AetherIIAtlases.MOA_EYES_SHEET))), moaEggRenderState.lightCoords, moaEggRenderState.overlay, 1F, 1F, 1F, 1F);

        this.moaEggModel.renderToBuffer(poseStack, keratinSprite.wrap(buffers.getBuffer(RenderType.entityCutout(AetherIIAtlases.MOA_KERATIN_SHEET))), moaEggRenderState.lightCoords, moaEggRenderState.overlay, 1F, 1F, 1F, 1F);

    }

    public MoaEggRenderState createRenderState() {
        return new MoaEggRenderState();
    }

    private void extractRenderState(MoaEggBlockEntity blockEntity, MoaEggRenderState state, float p_446851_) {
        boolean flag = blockEntity.getLevel() != null;
        BlockState blockstate = flag ? blockEntity.getBlockState() : AetherIIBlocks.MOA_EGG.get().defaultBlockState();
        state.tick = blockEntity.tickCount;
        state.hatch = blockstate.getValue(MoaEggBlock.HATCH);
        state.featherShape = blockstate.getValue(MoaEggBlock.FEATHER_SHAPE);
        state.featherColor = blockstate.getValue(MoaEggBlock.FEATHERS);
        state.keratinColor = blockstate.getValue(MoaEggBlock.KERATIN);
        state.eyeColor = blockstate.getValue(MoaEggBlock.EYES);
    }

}
