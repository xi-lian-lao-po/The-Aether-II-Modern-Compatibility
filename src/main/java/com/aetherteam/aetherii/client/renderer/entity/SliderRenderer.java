package com.aetherteam.aetherii.client.renderer.entity;

import com.aetherteam.aetherii.client.AetherIIColorResolvers.ARGB;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.client.renderer.AetherIIModelLayers;
import com.aetherteam.aetherii.client.renderer.entity.layers.SliderGlowLayer;
import com.aetherteam.aetherii.client.renderer.entity.model.SliderModel;
import com.aetherteam.aetherii.client.renderer.entity.state.SliderRenderState;
import com.aetherteam.aetherii.entity.monster.dungeon.boss.Slider;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class SliderRenderer extends FrameMobRenderer<Slider, SliderRenderState, SliderModel> {
    private static final ResourceLocation SLIDER_ASLEEP_TEXTURE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/mobs/slider/slider_asleep.png");
    private static final ResourceLocation SLIDER_AWAKE_TEXTURE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/mobs/slider/slider_awake.png");
    private static final ResourceLocation SLIDER_AWAKE_CRITICAL_TEXTURE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/mobs/slider/slider_awake_critical.png");

    private static final float HALF_SQRT_3 = (float) (Math.sqrt(3.0) / 2.0);

    public SliderRenderer(EntityRendererProvider.Context context) {
        super(context, new SliderModel(context.bakeLayer(AetherIIModelLayers.SLIDER)), 0.7F);
        this.addLayer(new SliderGlowLayer(this));
    }

    @Override
    public SliderRenderState createRenderState() {
        return new SliderRenderState();
    }

    @Override
    public void extractRenderState(Slider slider, SliderRenderState sliderRenderState, float partialTick) {
        super.extractRenderState(slider, sliderRenderState, partialTick);
        sliderRenderState.awake = slider.isAwake();
        sliderRenderState.critical = slider.isCritical();
        sliderRenderState.hurtAngle = slider.getHurtAngle();
        if (slider.getHurtAngle() > 0.0) {
            slider.setHurtAngle(Mth.lerp(sliderRenderState.partialTick, slider.getHurtAngle(), slider.getHurtAngle() * 0.78F));
        }
        sliderRenderState.hurtAngleX = slider.getHurtAngleX();
        sliderRenderState.hurtAngleZ = slider.getHurtAngleZ();
        sliderRenderState.deathTime = slider.sliderDeathTime > 0 ? slider.sliderDeathTime + partialTick : 0.0F;
    }

    @Override
    public void render(Slider subject, float yaw, float partial, PoseStack poseStack, MultiBufferSource buffers, int light) {
        if (subject.sliderDeathTime > 0) {
            float f2 = (subject.sliderDeathTime + partial) / 300.0F;
            poseStack.pushPose();
            poseStack.translate(0.0F, 1.0F, 0.0F);
            renderRays(poseStack, f2, buffers, com.aetherteam.aetherii.client.renderer.AetherIIRenderTypes.RAY_COLOR);
            renderRays(poseStack, f2, buffers, com.aetherteam.aetherii.client.renderer.AetherIIRenderTypes.RAY_DEPTH);

            poseStack.popPose();
        }

        super.render(subject, yaw, partial, poseStack, buffers, light);
    }

    private static void renderRays(PoseStack poseStack, float progress, MultiBufferSource buffers, RenderType renderType) {
        poseStack.pushPose();
        var vertices = buffers.getBuffer(renderType);
        boolean depth = renderType == com.aetherteam.aetherii.client.renderer.AetherIIRenderTypes.RAY_DEPTH;
        float f = Math.min(progress > 0.8F ? (progress - 0.8F) / 0.2F : 0.0F, 1.0F);
        int i = ARGB.colorFromFloat(1.0F - f, 1.0F, 0.5F, 0.5F);
        RandomSource randomsource = RandomSource.create(432L);
        Vector3f vector3f = new Vector3f();
        Vector3f vector3f1 = new Vector3f();
        Vector3f vector3f2 = new Vector3f();
        Vector3f vector3f3 = new Vector3f();
        Quaternionf quaternionf = new Quaternionf();
        int k = Mth.floor((progress + progress * progress) / 2.0F * 60.0F);
        int color = 16711680;
        for (int l = 0; l < k; ++l) {
            quaternionf.rotationXYZ(randomsource.nextFloat() * ((float) Math.PI * 2F), randomsource.nextFloat() * ((float) Math.PI * 2F), randomsource.nextFloat() * ((float) Math.PI * 2F)).rotateXYZ(randomsource.nextFloat() * ((float) Math.PI * 2F), randomsource.nextFloat() * ((float) Math.PI * 2F), randomsource.nextFloat() * ((float) Math.PI * 2F) + progress * ((float) Math.PI / 2F));
            poseStack.mulPose(quaternionf);
            var pose = poseStack.last();
            float f1 = randomsource.nextFloat() * 20.0F + 5.0F + f * 10.0F;
            float f2 = randomsource.nextFloat() * 2.0F + 1.0F + f * 2.0F;
            vector3f1.set(-HALF_SQRT_3 * f2, f1, -0.5F * f2);
            vector3f2.set(HALF_SQRT_3 * f2, f1, -0.5F * f2);
            vector3f3.set(0.0F, f1, f2);
            rayVertex(vertices, pose, vector3f, i, depth);
            rayVertex(vertices, pose, vector3f1, color, depth);
            rayVertex(vertices, pose, vector3f2, color, depth);
            rayVertex(vertices, pose, vector3f, i, depth);
            rayVertex(vertices, pose, vector3f2, color, depth);
            rayVertex(vertices, pose, vector3f3, color, depth);
            rayVertex(vertices, pose, vector3f, i, depth);
            rayVertex(vertices, pose, vector3f3, color, depth);
            rayVertex(vertices, pose, vector3f1, color, depth);
        }

        poseStack.popPose();
    }

    @Override
    protected void setupRotations(Slider subject, PoseStack poseStack, float age, float bodyRot, float partial) {
        SliderRenderState renderState = model.frame();
        if (!Minecraft.getInstance().isPaused()) {
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyRot));

            if (renderState.hurtAngle != 0) {
                poseStack.mulPose(Axis.of(new Vector3f(renderState.hurtAngleX, 0.0F, -renderState.hurtAngleZ)).rotationDegrees(renderState.hurtAngle * -15.0F));
            }

            float f2 = renderState.deathTime / 150.0F;

            if (renderState.deathTime > 0) {
                poseStack.mulPose(Axis.YP.rotationDegrees((float) (Math.cos(Mth.floor(renderState.ageInTicks) * 3.25F) * Math.PI * 0.4F) * f2));
            }
            if (isEntityUpsideDown(subject)) {
                poseStack.translate(0.0, subject.getBbHeight() + 0.1F, 0.0);
                poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
            }
        }
    }

    @Override
    public ResourceLocation getTextureLocation(SliderRenderState slider) {
        if (!slider.awake) {
            return SLIDER_ASLEEP_TEXTURE;
        } else {
            return !slider.critical ? SLIDER_AWAKE_TEXTURE : SLIDER_AWAKE_CRITICAL_TEXTURE;
        }
    }

    private static void rayVertex(com.mojang.blaze3d.vertex.VertexConsumer vertices, PoseStack.Pose pose,
                                  Vector3f point, int color, boolean depth) {
        var vertex = vertices.vertex(pose.pose(), point.x(), point.y(), point.z());
        if (!depth) vertex.color(color);
        vertex.endVertex();
    }
}
