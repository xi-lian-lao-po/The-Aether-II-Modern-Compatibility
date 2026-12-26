package com.aetherteam.aetherii.client.renderer;

import com.aetherteam.aetherii.client.AetherIIColorResolvers.ARGB;
import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.client.renderer.level.HolyIslesCloudsRenderer;
import com.aetherteam.aetherii.client.renderer.level.HolyIslesSkyboxRenderer;
import com.aetherteam.aetherii.client.renderer.level.HolyIslesWeatherEffectRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import org.joml.Matrix4f;

public final class AetherIIDimensionRenderers extends DimensionSpecialEffects {
    private final HolyIslesSkyboxRenderer sky = new HolyIslesSkyboxRenderer();
    private final HolyIslesCloudsRenderer clouds = new HolyIslesCloudsRenderer();
    private final HolyIslesWeatherEffectRenderer weather = new HolyIslesWeatherEffectRenderer();

    private AetherIIDimensionRenderers() {
        super(320.33F, false, SkyType.NORMAL, false, false);
    }

    public static void registerDimensionEffect(RegisterDimensionSpecialEffectsEvent event) {
        event.register(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "aether_holy_isles"), new AetherIIDimensionRenderers());
    }

    public static void unload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ClientLevel level && level.effects() instanceof AetherIIDimensionRenderers effects) {
            effects.sky.close();
            effects.clouds.close();
        }
    }

    @Override
    public float[] getSunriseColor(float day, float partial) {
        if (!HolyIslesSkyboxRenderer.isSunriseOrSunset(day)) return null;
        int color = HolyIslesSkyboxRenderer.getSunriseOrSunsetColor(day);
        return new float[]{ARGB.redFloat(color), ARGB.greenFloat(color), ARGB.blueFloat(color), ARGB.alphaFloat(color)};
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 color, float brightness) {
        return color.multiply(brightness * .94F + .06F, brightness * .94F + .06F, brightness * .91F + .09F);
    }

    @Override
    public boolean isFoggyAt(int x, int z) {
        return false;
    }

    @Override
    public boolean renderSky(ClientLevel level, int ticks, float partial, Matrix4f view, Camera camera, Matrix4f projection, boolean fog, Runnable setupFog) {
        sky.renderSky(level, view, projection, partial, camera, fog, setupFog);
        return true;
    }

    @Override
    public boolean renderClouds(ClientLevel level, int ticks, float partial, PoseStack pose, double x, double y, double z, Matrix4f view, Matrix4f projection) {
        clouds.renderClouds(level, ticks, pose, view, projection, partial, x, y, z);
        return true;
    }

    @Override
    public boolean renderSnowAndRain(ClientLevel level, int ticks, float partial, LightTexture light, double x, double y, double z) {
        weather.renderSnowAndRain(ticks, light, partial, x, y, z);
        return true;
    }

    @Override
    public boolean tickRain(ClientLevel level, int ticks, Camera camera) {
        return weather.tickRain(level, ticks, camera);
    }

    public static float timeOfDay(long dayTime) {
        double d0 = Mth.frac((double) dayTime / (double) 24000.0F - (double) 0.25F);
        double d1 = (double) 0.5F - Math.cos(d0 * Math.PI) / (double) 2.0F;
        return (float) (d0 * (double) 2.0F + d1) / 3.0F;
    }
}
