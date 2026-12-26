package com.aetherteam.aetherii.client.renderer.blockentity;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.block.AetherIIBlockStateProperties;
import com.aetherteam.aetherii.block.dungeon.SentrySpawnerBlock;
import com.aetherteam.aetherii.blockentity.SentrySpawnerBlockEntity;
import com.aetherteam.aetherii.client.AetherIIAtlases;
import com.aetherteam.aetherii.client.renderer.AetherIIModelLayers;
import com.aetherteam.aetherii.client.renderer.blockentity.model.SentrySpawnerModel;
import com.aetherteam.aetherii.client.renderer.blockentity.model.SentrySpawnerPistonModel;
import com.aetherteam.aetherii.client.renderer.blockentity.state.SentrySpawnerRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;
import org.joml.Vector3f;

public class SentrySpawnerRenderer implements BlockEntityRenderer<SentrySpawnerBlockEntity> {
    public static int SENTRY_SPAWNER_FRAMES = 11;
    public static final ResourceLocation PISTON_OFF = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/sentry_spawner/piston_off.png");
    public static final ResourceLocation PISTON_ON = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/sentry_spawner/piston_on.png");
    public static final ResourceLocation PISTON_ON_EMISSIVE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/sentry_spawner/piston_on_emissive.png");
    public static final ResourceLocation PISTON_SPAWNING = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/sentry_spawner/piston_spawning.png");
    public static final ResourceLocation PISTON_SPAWNING_EMISSIVE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/sentry_spawner/piston_spawning_emissive.png");

    private final SentrySpawnerModel sentrySpawnerModel;
    private final SentrySpawnerPistonModel sentrySpawnerPistonModel;

    public SentrySpawnerRenderer(BlockEntityRendererProvider.Context context) {

        this.sentrySpawnerModel = new SentrySpawnerModel(context.getModelSet().bakeLayer(AetherIIModelLayers.SENTRY_SPAWNER));
        this.sentrySpawnerPistonModel = new SentrySpawnerPistonModel(context.getModelSet().bakeLayer(AetherIIModelLayers.SENTRY_SPAWNER_PISTON));
    }

    public static Map<Integer, Material> getFrames() {
        Map<Integer, Material> pieces = new HashMap<>();
        for (int i = 0; i <= SENTRY_SPAWNER_FRAMES - 1; i++) {
            pieces.put(i, AetherIIAtlases.SENTRY_SPAWNER_MAPPER.apply(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "sentry_spawner_base_" + (i % SENTRY_SPAWNER_FRAMES))));
        }
        return pieces;
    }

    @Override
    public void render(SentrySpawnerBlockEntity blockEntity, float partial, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        SentrySpawnerRenderState frame = createRenderState();
        frame.lightCoords = light;
        frame.overlay = overlay;
        extractRenderState(blockEntity, frame, partial);
        poseStack.pushPose();
        renderFrame(frame, poseStack, buffers);
        poseStack.popPose();
    }

    public void renderFrame(SentrySpawnerRenderState sentrySpawnerRenderState, PoseStack poseStack, MultiBufferSource buffers) {
        poseStack.translate(0.5F, 1.5F, 0.5F);
        poseStack.mulPose(Axis.XN.rotationDegrees(180F));

        AetherIIBlockStateProperties.SentrySpawnerState spawnerState = sentrySpawnerRenderState.sentrySpawnerState;

        int frame = sentrySpawnerRenderState.open;

        Material baseMaterial = AetherIIAtlases.SENTRY_SPAWNER_MATERIALS.get(frame);
        ResourceLocation pistonLocation = PISTON_OFF;
        ResourceLocation emissiveLocation = null;

        switch (spawnerState) {
            case TRIGGERED, CLOSING -> {
                pistonLocation = PISTON_ON;
                emissiveLocation = PISTON_ON_EMISSIVE;
            }
            case OPENING -> {
                pistonLocation = PISTON_SPAWNING;
                emissiveLocation = PISTON_SPAWNING_EMISSIVE;
            }
        }

        RenderType renderType = baseMaterial.renderType(RenderType::entityCutout);
        this.sentrySpawnerModel.renderToBuffer(poseStack, baseMaterial.sprite().wrap(buffers.getBuffer(renderType)), sentrySpawnerRenderState.lightCoords, sentrySpawnerRenderState.overlay, 1F, 1F, 1F, 1F);

        this.sentrySpawnerPistonModel.root().resetPose();
        this.sentrySpawnerPistonModel.root().offsetPos(new Vector3f(0, -(frame), 0));

        RenderType pistonRenderType = RenderType.entityCutout(pistonLocation);
        this.sentrySpawnerPistonModel.renderToBuffer(poseStack, buffers.getBuffer(pistonRenderType), sentrySpawnerRenderState.lightCoords, sentrySpawnerRenderState.overlay, 1F, 1F, 1F, 1F);

        if (emissiveLocation != null) {
            RenderType pistonEmissiveRenderType = RenderType.entityTranslucentEmissive(emissiveLocation);

            this.sentrySpawnerPistonModel.renderToBuffer(poseStack, buffers.getBuffer(pistonEmissiveRenderType), sentrySpawnerRenderState.lightCoords, sentrySpawnerRenderState.overlay, 1F, 1F, 1F, 1F);
        }
    }

    public SentrySpawnerRenderState createRenderState() {
        return new SentrySpawnerRenderState();
    }

    private void extractRenderState(SentrySpawnerBlockEntity sentrySpawnerBlockEntity, SentrySpawnerRenderState sentrySpawnerRenderState, float partialTick) {
        int frame = Math.max(0, (int) Math.ceil(sentrySpawnerBlockEntity.getPistonAnimationScale(partialTick) * 10));
        sentrySpawnerRenderState.open = frame;
        sentrySpawnerRenderState.sentrySpawnerState = sentrySpawnerBlockEntity.getBlockState().getValue(SentrySpawnerBlock.SENTRY_SPAWNER_STATE);
    }
}
