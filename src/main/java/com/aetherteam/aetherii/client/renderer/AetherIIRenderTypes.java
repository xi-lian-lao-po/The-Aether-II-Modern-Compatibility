package com.aetherteam.aetherii.client.renderer;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.client.AetherIIRenderPipelines;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.function.BiFunction;
import net.minecraft.Util;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RegisterRenderBuffersEvent;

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
            VertexFormat.Mode.TRIANGLE_FAN, 1536, CompositeState.builder()
                    .setShaderState(new ShaderStateShard(AetherIIRenderPipelines::getCloudCoverShader))
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY).setWriteMaskState(COLOR_WRITE).createCompositeState(false));

    private static final RenderType IRRADIATED_GLINT = create(
        "aether_ii:irradiated_glint",
        DefaultVertexFormat.POSITION_TEX,
        VertexFormat.Mode.QUADS,
        1536,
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

    public static void registerRenderBuffers(RegisterRenderBuffersEvent event) {
        event.registerRenderBuffer(cloudCover());
        event.registerRenderBuffer(irradiatedGlint());
    }
}