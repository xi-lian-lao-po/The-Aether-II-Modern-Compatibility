package com.aetherteam.aetherii.data.resources.registries;

import com.aetherteam.aetherii.AetherII;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

public class AetherIINoises {
    public static final ResourceKey<NormalNoise.NoiseParameters> TEMPERATURE = createKey("temperature");
    public static final ResourceKey<NormalNoise.NoiseParameters> VEGETATION = createKey("vegetation");
    public static final ResourceKey<NormalNoise.NoiseParameters> VEGETATION_RARE = createKey("vegetation_rare");
    public static final ResourceKey<NormalNoise.NoiseParameters> CONTINENTALNESS = createKey("continentalness");
    public static final ResourceKey<NormalNoise.NoiseParameters> EROSION = createKey("erosion");
    public static final ResourceKey<NormalNoise.NoiseParameters> CAVE_BIOMES = createKey("cave_biomes");
    public static final ResourceKey<NormalNoise.NoiseParameters> AMPLIFICATION = createKey("amplification");
    public static final ResourceKey<NormalNoise.NoiseParameters> RIDGES = createKey("ridges");
    public static final ResourceKey<NormalNoise.NoiseParameters> ELEVATION = createKey("elevation");
    public static final ResourceKey<NormalNoise.NoiseParameters> ELEVATION_SHATTERED = createKey("elevation_shattered");
    public static final ResourceKey<NormalNoise.NoiseParameters> CAVES = createKey("caves");
    public static final ResourceKey<NormalNoise.NoiseParameters> CAVE_THICKNESS = createKey("cave_thickness");
    public static final ResourceKey<NormalNoise.NoiseParameters> ARCTIC_SNOW = createKey("arctic_snow");
    public static final ResourceKey<NormalNoise.NoiseParameters> QUICKSOIL_IRRADIATED = createKey("quicksoil_irradiated");

    private static ResourceKey<NormalNoise.NoiseParameters> createKey(String name) {
        return ResourceKey.create(Registries.NOISE, ResourceLocation.fromNamespaceAndPath(AetherII.MODID, name));
    }

    public static void register(BootstrapContext<NormalNoise.NoiseParameters> context, ResourceKey<NormalNoise.NoiseParameters> key, int firstOctave, double firstAmplitude, double... amplitudes) {
        context.register(key, new NormalNoise.NoiseParameters(firstOctave, firstAmplitude, amplitudes));
    }
}