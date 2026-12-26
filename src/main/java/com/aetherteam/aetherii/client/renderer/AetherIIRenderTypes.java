package com.aetherteam.aetherii.client.renderer;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.client.AetherIIRenderPipelines;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.function.BiFunction;
import net.minecraft.Util;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import com.mojang.blaze3d.vertex.BufferBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.GameRenderer;

public abstract class AetherIIRenderTypes extends RenderType {
    private AetherIIRenderTypes(String name, VertexFormat format, VertexFormat.Mode mode, int size, boolean crumbling,
                                boolean sorted, Runnable setup, Runnable clear) {
        super(name, format, mode, size, crumbling, sorted, setup, clear);
    }

    public static final ResourceLocation IRRADIATED_GLINT_ITEM = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/misc/irradiated_glint_item.png");

    public static final BiFunction<ResourceLocation, Boolean, RenderType> ENTITY_DITHER_NO_CULL = Util.memoize((location, outline) ->
            create("aether_ii:entity_dither_no_cull", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, true, false,
                    CompositeState.builder()
                            .setShaderState(new ShaderStateShard(AetherIIRenderPipelines::getEntityDitherNoCull))
                            .setTextureState(new TextureStateShard(location, false, false))
                            .setLightmapState(LIGHTMAP).setOverlayState(OVERLAY).setCullState(NO_CULL)
                            .createCompositeState(outline)));

    private static final RenderType CLOUD_COVER = create("aether_ii:cloud_cover", DefaultVertexFormat.POSITION_COLOR,
            VertexFormat.Mode.TRIANGLE_FAN, 1536, false, false, CompositeState.builder()
                    .setShaderState(new ShaderStateShard(AetherIIRenderPipelines::getCloudCoverShader))
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY).setWriteMaskState(COLOR_WRITE).createCompositeState(false));

    private static final RenderType IRRADIATED_GLINT = create(
        "aether_ii:irradiated_glint",
        DefaultVertexFormat.POSITION_TEX,
        VertexFormat.Mode.QUADS,
        1536, false, false,
        RenderType.CompositeState.builder()
            .setShaderState(RENDERTYPE_GLINT_SHADER)
            .setTextureState(new TextureStateShard(IRRADIATED_GLINT_ITEM, true, false))
            .setWriteMaskState(COLOR_WRITE)
            .setCullState(NO_CULL)
            .setDepthTestState(EQUAL_DEPTH_TEST)
            .setTransparencyState(GLINT_TRANSPARENCY)
            .setTexturingState(GLINT_TEXTURING)
            .createCompositeState(false)
    );

    public static RenderType entityDitherNoCull(ResourceLocation location) {
        return entityDitherNoCull(location, true);
    }

    public static RenderType entityDitherNoCull(ResourceLocation location, boolean outline) {
        if (ShaderCompatibility.areShadersActive()) {
            return RenderType.entityTranslucent(location, outline);
        }
        return ENTITY_DITHER_NO_CULL.apply(location, outline);
    }

    public static RenderType cloudCover() {
        return CLOUD_COVER;
    }

    public static RenderType irradiatedGlint() {
        return IRRADIATED_GLINT;
    }

    public static void registerRenderBuffers() {
        java.util.Map<RenderType, BufferBuilder> buffers =
                net.minecraftforge.fml.util.ObfuscationReflectionHelper.getPrivateValue(
                        RenderBuffers.class, Minecraft.getInstance().renderBuffers(), "f_110093_");
        for (RenderType type : java.util.List.of(cloudCover(), irradiatedGlint())) {
            buffers.computeIfAbsent(type, key -> new BufferBuilder(key.bufferSize()));
        }
    }

    private static RenderType cloudPass(boolean depth) {
        return create("aether_ii:clouds_" + depth, DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL,
                VertexFormat.Mode.QUADS, 786432, false, false, CompositeState.builder()
                        .setShaderState(new ShaderStateShard(GameRenderer::getPositionTexColorNormalShader))
                        .setTextureState(new TextureStateShard(new ResourceLocation("textures/environment/clouds.png"), false, false))
                        .setTransparencyState(TRANSLUCENT_TRANSPARENCY).setCullState(NO_CULL)
                        .setWriteMaskState(depth ? DEPTH_WRITE : COLOR_DEPTH_WRITE).setOutputState(CLOUDS_TARGET)
                        .createCompositeState(true));
    }

    private static RenderType rayPass(boolean depth) {
        var state = CompositeState.builder();
        if (depth) state.setShaderState(POSITION_SHADER).setWriteMaskState(DEPTH_WRITE);
        else state.setShaderState(RENDERTYPE_LIGHTNING_SHADER).setTransparencyState(LIGHTNING_TRANSPARENCY)
                .setWriteMaskState(COLOR_WRITE);
        return create("aether_ii:slider_rays_" + depth,
                depth ? DefaultVertexFormat.POSITION : DefaultVertexFormat.POSITION_COLOR,
                VertexFormat.Mode.TRIANGLES, 1536, false, false, state.createCompositeState(false));
    }

    public static final RenderType CLOUD_DEPTH = cloudPass(true);
    public static final RenderType CLOUD_COLOR = cloudPass(false);
    public static final RenderType RAY_COLOR = rayPass(false);
    public static final RenderType RAY_DEPTH = rayPass(true);
}
