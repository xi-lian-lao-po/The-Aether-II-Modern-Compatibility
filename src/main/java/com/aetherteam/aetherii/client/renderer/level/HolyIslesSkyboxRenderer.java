package com.aetherteam.aetherii.client.renderer.level;

import net.minecraft.client.renderer.*;
import com.aetherteam.aetherii.client.renderer.AetherIIDimensionRenderers;
import com.aetherteam.aetherii.client.renderer.AetherIIRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.awt.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.FastColor.ARGB32;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;

import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
public class HolyIslesSkyboxRenderer {
    private static final ResourceLocation MOON_LOCATION = ResourceLocation.withDefaultNamespace("textures/environment/moon_phases.png");
    private static final ResourceLocation SUN_LOCATION = ResourceLocation.withDefaultNamespace("textures/environment/sun.png");
    private VertexBuffer starBuffer;
    private VertexBuffer skyBuffer;

    private void createLightSky() {
        if (this.skyBuffer != null) {
            this.skyBuffer.close();
        }

        this.skyBuffer = new VertexBuffer(VertexBuffer.Usage.STATIC);
        this.skyBuffer.bind();
        this.skyBuffer.upload(buildSkyDisc(Tesselator.getInstance(), 16.0F));
        VertexBuffer.unbind();
    }

    private static BufferBuilder.RenderedBuffer buildSkyDisc(Tesselator tesselator, float height) {
        float f = Math.signum(height) * 512.0F;
        float f1 = 512.0F;
        BufferBuilder bufferbuilder = tesselator.getBuilder();
        bufferbuilder.begin(VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION);
        bufferbuilder.vertex(0.0F, height, 0.0F).endVertex();

        for (int i = -180; i <= 180; i += 45) {
            bufferbuilder.vertex(f * Mth.cos((float)i * (float) (Math.PI / 180.0)), height, 512.0F * Mth.sin((float)i * (float) (Math.PI / 180.0))).endVertex();
        }

        return bufferbuilder.end();
    }

    private void createStars() {
        if (this.starBuffer != null) {
            this.starBuffer.close();
        }

        this.starBuffer = new VertexBuffer(VertexBuffer.Usage.STATIC);
        this.starBuffer.bind();
        this.starBuffer.upload(this.drawStars(Tesselator.getInstance()));
        VertexBuffer.unbind();
    }

    private BufferBuilder.RenderedBuffer drawStars(Tesselator tesselator) {
        RandomSource randomsource = RandomSource.create(10842L);
        int i = 1500;
        float f = 100.0F;
        BufferBuilder bufferbuilder = tesselator.getBuilder();
        bufferbuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);

        for (int j = 0; j < 1500; j++) {
            float f1 = randomsource.nextFloat() * 2.0F - 1.0F;
            float f2 = randomsource.nextFloat() * 2.0F - 1.0F;
            float f3 = randomsource.nextFloat() * 2.0F - 1.0F;
            float f4 = 0.15F + randomsource.nextFloat() * 0.1F;
            float f5 = (float) Mth.lengthSquared(f1, f2, f3);
            if (!(f5 <= 0.010000001F) && !(f5 >= 1.0F)) {
                Vector3f vector3f = new Vector3f(f1, f2, f3).normalize(100.0F);
                float f6 = (float)(randomsource.nextDouble() * (float) Math.PI * 2.0);
                Quaternionf quaternionf = new Quaternionf().rotateTo(new Vector3f(0.0F, 0.0F, -1.0F), vector3f).rotateZ(f6);
                vector3f.add(new Vector3f(f4, -f4, 0.0F).rotate(quaternionf));
                bufferbuilder.vertex(vector3f.x(), vector3f.y(), vector3f.z()).endVertex();
                vector3f.add(new Vector3f(f4, f4, 0.0F).rotate(quaternionf));
                bufferbuilder.vertex(vector3f.x(), vector3f.y(), vector3f.z()).endVertex();
                vector3f.add(new Vector3f(-f4, f4, 0.0F).rotate(quaternionf));
                bufferbuilder.vertex(vector3f.x(), vector3f.y(), vector3f.z()).endVertex();
                vector3f.add(new Vector3f(-f4, -f4, 0.0F).rotate(quaternionf));
                bufferbuilder.vertex(vector3f.x(), vector3f.y(), vector3f.z()).endVertex();
            }
        }

        return bufferbuilder.end();
    }

    public void renderSky(ClientLevel level, Matrix4f view, Matrix4f projection, float partial, Camera camera, boolean fog, Runnable setupFog) {
        Minecraft minecraft = Minecraft.getInstance();
        if (skyBuffer == null) createLightSky();
        if (starBuffer == null) createStars();
        setupFog.run();
        PoseStack posestack = new PoseStack();
        posestack.mulPoseMatrix(view);
        Vec3 vec3 = level.getSkyColor(camera.getPosition(), partial);
        float f = (float)vec3.x;
        float f1 = (float)vec3.y;
        float f2 = (float)vec3.z;
        FogRenderer.levelFogColor();
        Tesselator tesselator = Tesselator.getInstance();
        RenderSystem.depthMask(false);
        RenderSystem.setShaderColor(f, f1, f2, 1.0F);
        ShaderInstance shaderinstance = GameRenderer.getPositionShader();
        this.skyBuffer.bind();
        this.skyBuffer.drawWithShader(posestack.last().pose(), projection, shaderinstance);
        VertexBuffer.unbind();
        RenderSystem.enableBlend();
        float[] afloat = level.effects().getSunriseColor(level.getTimeOfDay(partial), partial);
        if (afloat != null) {
            RenderSystem.setShader(GameRenderer::getPositionColorShader);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            posestack.pushPose();
            posestack.mulPose(Axis.XP.rotationDegrees(90.0F));
            float f3 = Mth.sin(level.getSunAngle(partial)) < 0.0F ? 180.0F : 0.0F;
            posestack.mulPose(Axis.ZP.rotationDegrees(f3));
            posestack.mulPose(Axis.ZP.rotationDegrees(90.0F));
            float f4 = afloat[0];
            float f5 = afloat[1];
            float f6 = afloat[2];
            Matrix4f matrix4f = posestack.last().pose();
            BufferBuilder bufferbuilder = tesselator.getBuilder();
            bufferbuilder.begin(VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);
            bufferbuilder.vertex(matrix4f, 0.0F, 100.0F, 0.0F).color(f4, f5, f6, afloat[3]).endVertex();
            int i = 16;

            for (int j = 0; j <= 16; j++) {
                float f7 = (float)j * (float) (Math.PI * 2) / 16.0F;
                float f8 = Mth.sin(f7);
                float f9 = Mth.cos(f7);
                bufferbuilder.vertex(matrix4f, f8 * 120.0F, f9 * 120.0F, -f9 * 40.0F * afloat[3])
                    .color(afloat[0], afloat[1], afloat[2], 0.0F).endVertex();
            }

            tesselator.end();
            posestack.popPose();
        }

        RenderSystem.blendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO
        );
        posestack.pushPose();
        float f11 = 1.0F - level.getRainLevel(partial);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, f11);
        posestack.mulPose(Axis.YP.rotationDegrees(-90.0F));
        posestack.mulPose(Axis.XP.rotationDegrees(level.getTimeOfDay(partial) * 360.0F));
        Matrix4f matrix4f1 = posestack.last().pose();
        float f12 = 30.0F;
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, SUN_LOCATION);
        BufferBuilder bufferbuilder1 = tesselator.getBuilder();
        bufferbuilder1.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        bufferbuilder1.vertex(matrix4f1, -f12, 100.0F, -f12).uv(0.0F, 0.0F).endVertex();
        bufferbuilder1.vertex(matrix4f1, f12, 100.0F, -f12).uv(1.0F, 0.0F).endVertex();
        bufferbuilder1.vertex(matrix4f1, f12, 100.0F, f12).uv(1.0F, 1.0F).endVertex();
        bufferbuilder1.vertex(matrix4f1, -f12, 100.0F, f12).uv(0.0F, 1.0F).endVertex();
        tesselator.end();
        f12 = 20.0F;
        RenderSystem.setShaderTexture(0, MOON_LOCATION);
        int k = level.getMoonPhase();
        int l = k % 4;
        int i1 = k / 4 % 2;
        float f13 = (float)(l + 0) / 4.0F;
        float f14 = (float)(i1 + 0) / 2.0F;
        float f15 = (float)(l + 1) / 4.0F;
        float f16 = (float)(i1 + 1) / 2.0F;
        bufferbuilder1 = tesselator.getBuilder();
        bufferbuilder1.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        bufferbuilder1.vertex(matrix4f1, -f12, -100.0F, f12).uv(f15, f16).endVertex();
        bufferbuilder1.vertex(matrix4f1, f12, -100.0F, f12).uv(f13, f16).endVertex();
        bufferbuilder1.vertex(matrix4f1, f12, -100.0F, -f12).uv(f13, f14).endVertex();
        bufferbuilder1.vertex(matrix4f1, -f12, -100.0F, -f12).uv(f15, f14).endVertex();
        tesselator.end();
        float f10 = level.getStarBrightness(partial) * f11;
        if (f10 > 0.0F) {
            RenderSystem.setShaderColor(f10, f10, f10, f10);
            FogRenderer.setupNoFog();
            this.starBuffer.bind();
            this.starBuffer.drawWithShader(posestack.last().pose(), projection, GameRenderer.getPositionShader());
            VertexBuffer.unbind();
            setupFog.run();
        }

        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
        posestack.popPose();
        float day = AetherIIDimensionRenderers.timeOfDay(level.getDayTime());
        var buffers = minecraft.renderBuffers().bufferSource();
        renderCloudCoverDisc(level, partial, posestack, buffers, day, color(1, f, f1, f2), getSunriseOrSunsetColor(day));
        buffers.endBatch(AetherIIRenderTypes.cloudCover());
        RenderSystem.depthMask(true);
    }

    private static int color(float a, float r, float g, float b) {
        return ARGB32.color((int)(a*255), (int)(r*255), (int)(g*255), (int)(b*255));
    }

    public void close() {
        if (starBuffer != null) starBuffer.close();
        if (skyBuffer != null) skyBuffer.close();
        starBuffer = skyBuffer = null;
    }

    public void renderCloudCoverDisc(ClientLevel level, float partial, PoseStack poseStack, MultiBufferSource.BufferSource multiBufferSource, float timeOfDay, int skyColor, int sunColor) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.XP.rotationDegrees(0.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(0.0F));
        Matrix4f matrix4f = poseStack.last().pose();

        VertexConsumer cloudCoverBuffer = multiBufferSource.getBuffer(AetherIIRenderTypes.cloudCover());

        float r = (ARGB32.red(skyColor) / 255.0F);
        float g = (ARGB32.green(skyColor) / 255.0F);
        float b = (ARGB32.blue(skyColor) / 255.0F);
        Color color = new Color((int) (r * 255), (int) (g * 255), (int) (b * 255)).brighter();
        float weatherMultiplier = Math.max(1.0F - (((level.getRainLevel(partial) + level.getThunderLevel(partial)) * 0.5F) * 0.275F), 0.175F);
        float bluePower = Math.min(0.5F / weatherMultiplier, 0.85F);
        r = (Math.min(color.getRed() + 20, 255.0F) / 255.0F) * weatherMultiplier;
        g = (Math.min(color.getGreen() + 20, 255.0F) / 255.0F) * weatherMultiplier;
        b = (Math.min(color.getBlue() + 35, 255.0F) / 255.0F) * (float) Math.pow(weatherMultiplier, bluePower);

        if (isSunriseOrSunset(timeOfDay)) {
            float cosTime = Mth.cos(timeOfDay * Mth.TWO_PI);
            float alpha;
            if (cosTime > 0) {
                alpha = net.minecraft.util.Mth.clamp(20.0F * (float) Math.pow(0.4F - Mth.abs(cosTime), 2.5F), 0.0F, 0.6F);
            } else {
                alpha = (1.5F * (float) Math.pow(0.4F - Mth.abs(cosTime), 1.0F));
            }
            r = Mth.clamp((((ARGB32.red(sunColor) / 255.0F)) * alpha + r * (1.0F - alpha)), 0.0F, 1.0F);
            g = Mth.clamp((((ARGB32.green(sunColor) / 255.0F)) * alpha + g * (1.0F - alpha)), 0.0F, 1.0F);
            b = Mth.clamp((((ARGB32.blue(sunColor) / 255.0F)) * alpha + b * (1.0F - alpha)), 0.0F, 1.0F);
        }

        double cameraHeight = (Minecraft.getInstance().player.getEyePosition(partial).y - 66) * 0.03125F;
        if (cameraHeight < 1.0) {
            if (cameraHeight < 0.0) {
                cameraHeight = 0.0;
            }
            cameraHeight *= cameraHeight;
            r *= (float) net.minecraft.util.Mth.clamp(cameraHeight, 0.15F, 1.0F);
            g *= (float) net.minecraft.util.Mth.clamp(cameraHeight, 0.15F, 1.0F);
            b *= (float) net.minecraft.util.Mth.clamp(cameraHeight * 1.25F, 0.15F * 1.25F, 1.0F);
        }

        cloudCoverBuffer.vertex(matrix4f, 0.0F, -16.0F, 0.0F).color(color(1.0F, r, g, b)).endVertex();
        for (int i = -180; i <= 180; i += 9) {
            cloudCoverBuffer.vertex(matrix4f, Math.signum(-16.0F) * 512.0F * Mth.cos((float) i * (float) (Math.PI / 180.0)), -16.0F, 512.0F * Mth.sin((float) i * (float) (Math.PI / 180.0))).color(color(0.0F, r, g, b)).endVertex();
        }

        poseStack.popPose();
    }

    public static boolean isSunriseOrSunset(float timeOfDay) {
        float f = Mth.cos(timeOfDay * Mth.TWO_PI);
        return f >= -0.4F && f <= 0.4F;
    }

    public static int getSunriseOrSunsetColor(float timeOfDay) {
        float f = Mth.cos(timeOfDay * Mth.TWO_PI);
        float f1 = f / 0.4F * 0.5F + 0.5F;
        float f2 = Mth.square(1.0F - (1.0F - Mth.sin(f1 * Mth.PI)) * 0.99F);
        return color(f2, f1 * 0.3F + 0.65F, f1 * f1 * 0.7F + 0.25F, 0.4F);
    }
}
