package com.aetherteam.aetherii.client.renderer.entity;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.client.renderer.AetherIIModelLayers;
import com.aetherteam.aetherii.client.renderer.entity.model.AerwhaleModel;
import com.aetherteam.aetherii.client.renderer.entity.state.EntityFrame;
import com.aetherteam.aetherii.entity.passive.Aerwhale;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.aetherteam.aetherii.entity.vehicle.CloudSkiff;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class AerwhaleRenderer extends FrameMobRenderer<Aerwhale, EntityFrame, AerwhaleModel> {
    private static final ResourceLocation AERWHALE_TEXTURE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/mobs/aerwhale/aerwhale.png");

    // 新版四点绳由被牵引一端提交，持绳方也可能是巨鲸。
    public static boolean renderQuadLeash(Entity subject, Entity holder, float partial, PoseStack poses, MultiBufferSource buffers) {
        Vec3[] ends;
        if (holder instanceof Aerwhale whale && whale.supportQuadLeashAsHolder()) ends = whale.getQuadLeashHolderOffsets();
        else if (holder instanceof Ghast && (subject instanceof Aerwhale || subject instanceof CloudSkiff))
            ends = corners(holder, 0, 0.5, 0.5, 0);
        else return false;

        Vec3[] starts;
        if (subject instanceof Aerwhale whale && whale.supportQuadLeash()) starts = whale.getQuadLeashOffsets();
        else if (subject instanceof CloudSkiff skiff) starts = skiff.getQuadLeashOffsets();
        else if (subject instanceof Boat) starts = corners(subject, 0, 0.64, 0.382, 0.88);
        else if (subject instanceof AbstractHorse && !(subject instanceof Llama))
            starts = corners(subject, 0.04, 0.52, 0.23, 0.87);
        else if (subject instanceof Sniffer) starts = corners(subject, -0.01, 0.63, 0.38, 1.15);
        else return false;

        var dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        int from = dispatcher.getPackedLightCoords(subject, partial);
        int to = dispatcher.getPackedLightCoords(holder, partial);
        Vec3 relative = holder.getPosition(partial).subtract(subject.getPosition(partial));
        float yaw = -bodyRotation(subject, partial) * Mth.DEG_TO_RAD;
        float holderYaw = -bodyRotation(holder, partial) * Mth.DEG_TO_RAD;
        for (int i = 0; i < 4; i++) {
            Vec3 start = starts[i].yRot(yaw);
            Vec3 span = relative.add(ends[i].yRot(holderYaw)).subtract(start);
            poses.pushPose();
            poses.translate(start.x, start.y, start.z);
            strand(poses.last(), buffers.getBuffer(RenderType.leash()), span, from, to);
            poses.popPose();
        }
        return true;
    }

    private static Vec3[] corners(Entity entity, double offset, double depth, double width, double height) {
        double x = width * entity.getBbWidth();
        double y = height * entity.getBbHeight();
        double front = (offset + depth) * entity.getBbWidth();
        double back = (offset - depth) * entity.getBbWidth();
        return new Vec3[]{new Vec3(-x, y, front), new Vec3(-x, y, back), new Vec3(x, y, back), new Vec3(x, y, front)};
    }

    // 四点绳始终绷直，正反两面交错着色。垂直悬挂时取固定横向法线。
    private static void strand(PoseStack.Pose pose, VertexConsumer out, Vec3 span, int from, int to) {
        double length = Math.hypot(span.x, span.z);
        float dx = length == 0 ? 0.025F : (float) (span.z * 0.025 / length);
        float dz = length == 0 ? 0 : (float) (span.x * 0.025 / length);
        for (int side = 0; side < 2; side++) {
            float rise = side == 0 ? 0.05F : 0;
            for (int step = 0; step <= 24; step++) {
                int segment = side == 0 ? step : 24 - step;
                float t = segment / 24F;
                float x = (float) span.x * t;
                float y = (float) span.y * t;
                float z = (float) span.z * t;
                float shade = segment % 2 == side ? 0.7F : 1F;
                int light = LightTexture.pack(
                        (int) Mth.lerp(t, LightTexture.block(from), LightTexture.block(to)),
                        (int) Mth.lerp(t, LightTexture.sky(from), LightTexture.sky(to)));
                out.vertex(pose.pose(), x - dx, y + rise, z + dz).color(0.5F * shade, 0.4F * shade, 0.3F * shade, 1F).uv2(light).endVertex();
                out.vertex(pose.pose(), x + dx, y + 0.05F - rise, z - dz).color(0.5F * shade, 0.4F * shade, 0.3F * shade, 1F).uv2(light).endVertex();
            }
        }
    }

    public AerwhaleRenderer(EntityRendererProvider.Context context) {
        super(context, new AerwhaleModel(context.bakeLayer(AetherIIModelLayers.AERWHALE)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityFrame renderState) {
        return AERWHALE_TEXTURE;
    }

    @Override
    public EntityFrame createRenderState() {
        return new EntityFrame();
    }

    @Override
    protected void scale(Aerwhale subject, PoseStack poseStack, float partial) {
        EntityFrame renderState = model.frame();
        poseStack.translate(0.0, -0.5, 0.0);
        poseStack.scale(2.0F, 2.0F, 2.0F);
    }

    @Override
    public boolean shouldRender(Aerwhale entity, net.minecraft.client.renderer.culling.Frustum frustum, double x, double y, double z) {
        return super.shouldRender(entity, frustum, x, y, z) || entity.shouldRender(x, y, z)
                && frustum.isVisible(entity.getBoundingBoxForCulling().inflate(0.5 + 3.0));
    }

    @Override
    public void extractRenderState(Aerwhale whale, EntityFrame state, float partialTicks) {
        super.extractRenderState(whale, state, partialTicks);
        state.yRot = state.bodyRot = whale.getViewYRot(partialTicks) + 90.0F;
        state.xRot = whale.getViewXRot(partialTicks);
    }

    @Override
    protected void setupRotations(Aerwhale subject, PoseStack poseStack, float age, float bodyRot, float partial) {
        EntityFrame state = model.frame();
        super.setupRotations(subject, poseStack, age, state.bodyRot, partial);
        poseStack.mulPose(Axis.XN.rotationDegrees(state.xRot));
    }

    private static float bodyRotation(Entity entity, float partial) {
        return entity instanceof net.minecraft.world.entity.LivingEntity living
                ? Mth.rotLerp(partial, living.yBodyRotO, living.yBodyRot) : entity.getViewYRot(partial);
    }
}
