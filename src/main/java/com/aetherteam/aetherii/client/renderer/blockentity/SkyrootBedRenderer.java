package com.aetherteam.aetherii.client.renderer.blockentity;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.block.AetherIIBlocks;
import com.aetherteam.aetherii.block.utility.SkyrootBedBlock;
import com.aetherteam.aetherii.blockentity.AetherIIBlockEntityTypes;
import com.aetherteam.aetherii.blockentity.SkyrootBedBlockEntity;
import com.aetherteam.aetherii.client.renderer.AetherIIModelLayers;
import com.aetherteam.aetherii.client.renderer.blockentity.state.SkyrootBedRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.Arrays;
import java.util.Comparator;
import java.util.function.Consumer;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BrightnessCombiner;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import org.joml.Vector3fc;

public class SkyrootBedRenderer implements BlockEntityRenderer<SkyrootBedBlockEntity> {
    private static final ResourceLocation BED_LOCATION = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/bed/skyroot/undyed.png");
    public static final ResourceLocation[] DYED_BED_TEXTURES = Arrays.stream(DyeColor.values()).sorted(Comparator.comparingInt(DyeColor::getId)).map((dyeColor) -> ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/bed/skyroot/" + dyeColor.getName() + ".png")).toArray(ResourceLocation[]::new);
    private final ModelPart headModel;
    private final ModelPart footModel;

    public SkyrootBedRenderer(BlockEntityRendererProvider.Context context) {
        this(context.getModelSet());
    }

    public SkyrootBedRenderer(EntityModelSet modelSet) {
        this.headModel = modelSet.bakeLayer(AetherIIModelLayers.SKYROOT_BED_HEAD);
        this.footModel = modelSet.bakeLayer(AetherIIModelLayers.SKYROOT_BED_FOOT);
    }

    public static LayerDefinition createHeadLayer() {
        MeshDefinition meshDefinition = new MeshDefinition();
        PartDefinition partDefinition = meshDefinition.getRoot();

        partDefinition.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 58).addBox(8.0F, -3.0F, -8.0F, 2.0F, 3.0F, 16.0F, new CubeDeformation(0.0F))
                .texOffs(92, 58).addBox(22.0F, -3.0F, -8.0F, 2.0F, 3.0F, 16.0F, new CubeDeformation(0.0F))
                .texOffs(36, 58).addBox(10.0F, -3.0F, -8.0F, 12.0F, 3.0F, 16.0F, new CubeDeformation(0.0F))
                .texOffs(32, 12).addBox(8.0F, -9.0F, -8.0F, 16.0F, 6.0F, 16.0F, new CubeDeformation(0.0F))
                .texOffs(46, 4).addBox(8.0F, -13.0F, 6.0F, 16.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(48, 0).addBox(9.0F, -15.0F, 6.0F, 14.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(8.0F, 16.0F, 9.0F, 1.5708F, 0.0F, -3.1416F));

        return LayerDefinition.create(meshDefinition, 128, 128);
    }

    public static LayerDefinition createFootLayer() {
        MeshDefinition meshDefinition = new MeshDefinition();
        PartDefinition partDefinition = meshDefinition.getRoot();

        partDefinition.addOrReplaceChild("foot", CubeListBuilder.create().texOffs(0, 77).addBox(-8.0F, -3.0F, -8.0F, 2.0F, 3.0F, 16.0F, new CubeDeformation(0.0F))
                .texOffs(92, 77).addBox(6.0F, -3.0F, -8.0F, 2.0F, 3.0F, 16.0F, new CubeDeformation(0.0F))
                .texOffs(36, 77).addBox(-6.0F, -3.0F, -8.0F, 12.0F, 3.0F, 16.0F, new CubeDeformation(0.0F))
                .texOffs(32, 34).addBox(-8.0F, -9.0F, -8.0F, 16.0F, 6.0F, 16.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-8.0F, 16.0F, 9.0F, 1.5708F, 0.0F, -3.1416F));

        return LayerDefinition.create(meshDefinition, 128, 128);
    }

    public SkyrootBedRenderState createRenderState() {
        return new SkyrootBedRenderState();
    }

    private void extractRenderState(SkyrootBedBlockEntity blockEntity, SkyrootBedRenderState state, float p_446851_) {
        boolean flag = blockEntity.getLevel() != null;
        BlockState blockstate = flag ? blockEntity.getBlockState() : AetherIIBlocks.SKYROOT_BED.get().defaultBlockState().setValue(SkyrootBedBlock.FACING, Direction.SOUTH);
        state.angle = blockstate.getValue(SkyrootBedBlock.FACING);
        state.bedTexture = blockstate.getBlock() != AetherIIBlocks.SKYROOT_BED.get() ? DYED_BED_TEXTURES[blockEntity.getColor().getId()] : BED_LOCATION;
        if (flag) {
            DoubleBlockCombiner.NeighborCombineResult<? extends SkyrootBedBlockEntity> combiner = DoubleBlockCombiner.combineWithNeigbour(AetherIIBlockEntityTypes.SKYROOT_BED.get(), SkyrootBedBlock::getBlockType, SkyrootBedBlock::getConnectedDirection, SkyrootBedBlock.FACING, blockstate, blockEntity.getLevel(), blockEntity.getBlockPos(), (levelAccessor, blockPos) -> false);
            int i = combiner.apply(new BrightnessCombiner<>()).get(state.lightCoords);
            state.lightCoords = i;
        }
        state.bedPart = blockstate.getValue(SkyrootBedBlock.PART);
    }

    @Override
    public void render(SkyrootBedBlockEntity blockEntity, float partial, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        SkyrootBedRenderState frame = createRenderState();
        frame.lightCoords = light;
        frame.overlay = overlay;
        extractRenderState(blockEntity, frame, partial);
        poseStack.pushPose();
        renderFrame(frame, poseStack, buffers);
        poseStack.popPose();
    }

    public void renderFrame(SkyrootBedRenderState skyRootBedRenderState, PoseStack poseStack, MultiBufferSource buffers) {
        this.renderPiece(poseStack, buffers, skyRootBedRenderState.bedPart == BedPart.HEAD ? this.headModel : this.footModel, skyRootBedRenderState.angle, skyRootBedRenderState.bedTexture, skyRootBedRenderState.lightCoords, skyRootBedRenderState.overlay, false);
    }

    public void renderInHand(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay, ResourceLocation location) {
        this.renderPiece(poseStack, bufferSource, this.headModel, Direction.SOUTH, location, packedLight, packedOverlay, false);
        this.renderPiece(poseStack, bufferSource, this.footModel, Direction.SOUTH, location, packedLight, packedOverlay, true);
    }

    private void renderPiece(PoseStack poseStack, MultiBufferSource buffers, ModelPart model, Direction direction, ResourceLocation location, int packedLight, int packedOverlay, boolean isFeet) {
        poseStack.pushPose();
        preparePose(poseStack, isFeet, direction);
        model.render(poseStack, buffers.getBuffer(RenderType.entityCutout(location)), packedLight, packedOverlay);
        poseStack.popPose();
    }

    private static void preparePose(PoseStack poseStack, boolean isFeet, Direction direction) {
        poseStack.translate(0.0F, 0.5625F, isFeet ? -1.0F : 0.0F);
        poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
        poseStack.translate(0.5F, 0.5F, 0.5F);
        poseStack.mulPose(Axis.ZP.rotationDegrees(direction.toYRot()));
        poseStack.translate(-0.5F, -0.5F, -0.5F);
        poseStack.translate(1.0, -0.5F, 0.0F);
    }

    public void getExtents(Consumer<Vector3fc> output) {
        PoseStack posestack = new PoseStack();
        preparePose(posestack, false, Direction.SOUTH);
        collectExtents(this.headModel, posestack, output);
        posestack.setIdentity();
        preparePose(posestack, true, Direction.SOUTH);
        collectExtents(this.footModel, posestack, output);
    }

    private static void collectExtents(ModelPart part, PoseStack poses, Consumer<Vector3fc> output) {
        part.visit(poses, (pose, name, index, cube) -> {
            for (int corner = 0; corner < 8; corner++) {
                output.accept(new org.joml.Vector3f(
                        (corner & 1) == 0 ? cube.minX : cube.maxX,
                        (corner & 2) == 0 ? cube.minY : cube.maxY,
                        (corner & 4) == 0 ? cube.minZ : cube.maxZ).div(16).mulPosition(pose.pose()));
            }
        });
    }
}
