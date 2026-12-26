package com.aetherteam.aetherii.client;

import com.aetherteam.aetherii.AetherII;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import java.io.IOException;
import java.io.UncheckedIOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;

public final class AetherIIRenderPipelines {
    private static final ResourceLocation DISSOLVE_MASK = ResourceLocation.fromNamespaceAndPath(
            AetherII.MODID, "textures/misc/dissolve_mask.png");
    private static ShaderInstance cloudCover;
    private static ShaderInstance entityDither;

    public static void registerShaders(RegisterShadersEvent event) {
        try {
            event.registerShader(new ShaderInstance(event.getResourceProvider(),
                    ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "cloud_cover"), DefaultVertexFormat.POSITION_COLOR),
                    shader -> cloudCover = shader);
            event.registerShader(new ShaderInstance(event.getResourceProvider(),
                    ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "entity_dither"), DefaultVertexFormat.NEW_ENTITY),
                    shader -> entityDither = shader);
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    public static ShaderInstance getEntityDitherNoCull() {
        // 环境雾由原版上传，圆柱形视距雾按当前渲染距离单独计算。
        float distance = Minecraft.getInstance().gameRenderer.getRenderDistance();
        float fade = Mth.clamp(distance / 10F, 4F, 64F);
        entityDither.safeGetUniform("FogRenderDistanceStart").set(distance - fade);
        entityDither.safeGetUniform("FogRenderDistanceEnd").set(distance);
        entityDither.setSampler("DissolveMaskSampler", Minecraft.getInstance().getTextureManager().getTexture(DISSOLVE_MASK));
        return entityDither;
    }

    public static ShaderInstance getCloudCoverShader() {
        return cloudCover;
    }
}
