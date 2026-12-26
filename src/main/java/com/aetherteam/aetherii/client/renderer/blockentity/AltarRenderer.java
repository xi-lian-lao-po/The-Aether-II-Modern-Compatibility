package com.aetherteam.aetherii.client.renderer.blockentity;

import com.aetherteam.aetherii.AetherIITags;
import com.aetherteam.aetherii.block.utility.AltarBlock;
import com.aetherteam.aetherii.blockentity.AltarBlockEntity;
import com.aetherteam.aetherii.client.renderer.blockentity.state.AltarRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.model.IQuadTransformer;

public class AltarRenderer implements BlockEntityRenderer<AltarBlockEntity> {
    private final ItemRenderer itemRenderer;
    private final RandomSource random = RandomSource.create();
    private final EntityRenderDispatcher blockEntityRenderDispatcher;
    private final Map<BakedModel, Float> lowerBounds = new WeakHashMap<>();

    public AltarRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
        this.blockEntityRenderDispatcher = context.getEntityRenderer();
    }

    public AltarRenderState createRenderState() {
        return new AltarRenderState();
    }

    private void extractRenderState(AltarBlockEntity altarBlockEntity, AltarRenderState renderState, float partialTick) {
        ItemStack outputStack = altarBlockEntity.getItem(9);

        renderState.facing = altarBlockEntity.getBlockState().getValue(AltarBlock.FACING);
        renderState.level = altarBlockEntity.getLevel();
        renderState.displayItem = outputStack;
        renderState.seed = (int) altarBlockEntity.getBlockPos().asLong();
        renderState.itemInput = altarBlockEntity.getItem(0);
        renderState.fuelItems = new ArrayList<>();
        for (int slot = 1; slot <= 8; slot++) {
            ItemStack stack = altarBlockEntity.getItem(slot);
            if (stack.is(AetherIITags.Items.ALTAR_FUEL)) renderState.fuelItems.add(stack);
        }
        renderState.progress = altarBlockEntity.getProcessingProgress();
        if (renderState.bobOff < 0) {
            renderState.bobOff = altarBlockEntity.getLevel().getRandom().nextFloat() * Mth.TWO_PI;
        }
        altarBlockEntity.setInputItemRotation(altarBlockEntity.getInputItemRotation() + ((1.0F + partialTick) / 10.0F));
        altarBlockEntity.setAmbSpinningSpeed(net.minecraft.util.Mth.clamp(Mth.lerp(0.025F, altarBlockEntity.getAmbSpinningSpeed(), altarBlockEntity.getProcessingProgress() * 0.01F), 0.25F, 1.0F));
        altarBlockEntity.setAmbrosiumFinalRotation(altarBlockEntity.getAmbrosiumFinalRotation() + (altarBlockEntity.getAmbSpinningSpeed() / 15.0F));

        renderState.inputItemRotation = altarBlockEntity.getInputItemRotation();
        renderState.ambSpinningSpeed = altarBlockEntity.getAmbSpinningSpeed();
        renderState.ambFinalSpeed = altarBlockEntity.getAmbrosiumFinalRotation();
    }

    @Override
    public void render(AltarBlockEntity blockEntity, float partial, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        AltarRenderState frame = createRenderState();
        frame.lightCoords = light;
        frame.overlay = overlay;
        extractRenderState(blockEntity, frame, partial);
        poseStack.pushPose();
        renderFrame(frame, poseStack, buffers);
        poseStack.popPose();
    }

    public void renderFrame(AltarRenderState alterRenderState, PoseStack poseStack, MultiBufferSource buffers) {
        ItemStack inputStack = alterRenderState.itemInput;

        if (!inputStack.isEmpty()) {
            poseStack.pushPose();
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            poseStack.translate(0.5F, 0.5F, -1.01725F);
            poseStack.mulPose(Axis.ZP.rotationDegrees(alterRenderState.facing.toYRot() - 180));

            if (!inputStack.isEmpty()) {
                poseStack.scale(0.5F, 0.5F, 0.5F);
                itemRenderer.renderStatic(inputStack, ItemDisplayContext.FIXED, alterRenderState.lightCoords, alterRenderState.overlay, poseStack, buffers, alterRenderState.level, alterRenderState.seed);
            }
            poseStack.popPose();
        }
        if (!alterRenderState.displayItem.isEmpty()) {
            poseStack.pushPose();

            poseStack.translate(0.5, 1.0, 0.5);
            var baked = itemRenderer.getModel(alterRenderState.displayItem, alterRenderState.level, null, 0);
            float f = 0.0625F - lowerBounds.computeIfAbsent(baked, AltarRenderer::lowerBound);
            float f1 = Mth.sin(alterRenderState.inputItemRotation / 10.0F + alterRenderState.bobOff) * 0.05F + 0.05F;
            poseStack.translate(0.0F, f1 + f, 0.0F);
            float f2 = alterRenderState.inputItemRotation / 20.0F + alterRenderState.bobOff;
            poseStack.mulPose(Axis.YP.rotation(f2));
            var display = alterRenderState.displayItem;
            random.setSeed(net.minecraft.world.item.Item.getId(display.getItem()) + display.getDamageValue());
            int count = display.getCount();
            int copies = count > 48 ? 5 : count > 32 ? 4 : count > 16 ? 3 : count > 1 ? 2 : 1;
            boolean solid = baked.isGui3d();
            var scale = baked.getTransforms().ground.scale;
            if (!solid) poseStack.translate(0, 0, -0.046875F * (copies - 1) * scale.z);
            for (int copy = 0; copy < copies; copy++) {
                poseStack.pushPose();
                if (copy > 0) {
                    float spread = solid ? 0.15F : 0.075F;
                    poseStack.translate((random.nextFloat() * 2 - 1) * spread, (random.nextFloat() * 2 - 1) * spread,
                            solid ? (random.nextFloat() * 2 - 1) * spread : 0);
                }
                itemRenderer.render(display, ItemDisplayContext.GROUND, false, poseStack, buffers,
                        alterRenderState.lightCoords, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, baked);
                poseStack.popPose();
                if (!solid) poseStack.translate(0, 0, 0.09375F * scale.z);
            }

            poseStack.popPose();
        }
        for (int i = 0; i < alterRenderState.fuelItems.size(); i++) {
            ItemStack fuelStack = alterRenderState.fuelItems.get(i);
            poseStack.pushPose();
            float radius = 1.25F;
            float theta = 5.0F;

            float dist = Mth.PI * i / alterRenderState.fuelItems.size() * 2.0F;
            float x = radius * Mth.cos(theta + dist);
            float y = 0.0F;
            float z = radius * Mth.sin(theta + dist);
            float deltaX = z * Mth.cos((float) alterRenderState.ambFinalSpeed) - x * Mth.sin((float) alterRenderState.ambFinalSpeed);
            float deltaZ = x * Mth.cos((float) alterRenderState.ambFinalSpeed) + z * Mth.sin((float) alterRenderState.ambFinalSpeed);
            poseStack.translate(0.5, 1.25, 0.5);
            poseStack.scale(0.3F, 0.3F, 0.3F);
            poseStack.translate(deltaX, y, deltaZ);
            poseStack.mulPose(Axis.YN.rotationDegrees(this.blockEntityRenderDispatcher.camera.getYRot()));
            itemRenderer.renderStatic(fuelStack, ItemDisplayContext.FIXED, alterRenderState.lightCoords, alterRenderState.overlay, poseStack, buffers, alterRenderState.level, alterRenderState.seed + i + 1);

            poseStack.popPose();
        }
    }

    // 按掉落物变换后的实际顶点求底面高度，避免细长物品穿过祭坛。
    private static float lowerBound(BakedModel model) {
        var pose = new PoseStack();
        model.getTransforms().ground.apply(false, pose);
        pose.translate(-0.5F, -0.5F, -0.5F);
        var matrix = pose.last().pose();
        float min = Float.POSITIVE_INFINITY;
        RandomSource random = RandomSource.create();
        Direction[] directions = Direction.values();
        for (int i = 0; i <= directions.length; i++) {
            random.setSeed(42);
            for (var quad : model.getQuads(null, i == directions.length ? null : directions[i], random)) {
                int[] vertices = quad.getVertices();
                for (int index = IQuadTransformer.POSITION; index < vertices.length; index += IQuadTransformer.STRIDE) {
                    float x = Float.intBitsToFloat(vertices[index]);
                    float y = Float.intBitsToFloat(vertices[index + 1]);
                    float z = Float.intBitsToFloat(vertices[index + 2]);
                    min = Math.min(min, matrix.m01() * x + matrix.m11() * y + matrix.m21() * z + matrix.m31());
                }
            }
        }
        return Float.isFinite(min) ? min : -model.getTransforms().ground.scale.y() * 0.25F;
    }
}
