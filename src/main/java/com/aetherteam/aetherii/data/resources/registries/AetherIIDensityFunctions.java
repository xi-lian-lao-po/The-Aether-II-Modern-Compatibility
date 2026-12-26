package com.aetherteam.aetherii.data.resources.registries;

import com.aetherteam.aetherii.AetherII;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.DensityFunction;

public class AetherIIDensityFunctions {
    public static final ResourceKey<DensityFunction> TEMPERATURE = createKey("holy_isles/temperature");
    public static final ResourceKey<DensityFunction> VEGETATION = createKey("holy_isles/vegetation");
    public static final ResourceKey<DensityFunction> VEGETATION_RARE = createKey("holy_isles/vegetation_rare");
    public static final ResourceKey<DensityFunction> VEGETATION_RARITY_MAPPER = createKey("holy_isles/vegetation_rarity_mapper");
    public static final ResourceKey<DensityFunction> CONTINENTS_HEIGHTMAP = createKey("holy_isles/continents_heightmap");
    public static final ResourceKey<DensityFunction> CONTINENTS = createKey("holy_isles/continents");
    public static final ResourceKey<DensityFunction> EROSION = createKey("holy_isles/erosion");
    public static final ResourceKey<DensityFunction> DEPTH = createKey("holy_isles/depth");
    public static final ResourceKey<DensityFunction> CAVE_BIOMES = createKey("holy_isles/cave_biomes");
    public static final ResourceKey<DensityFunction> CAVE_BIOMES_RARITY_MAPPER = createKey("holy_isles/cave_biomes_rarity_mapper");
    public static final ResourceKey<DensityFunction> AMPLIFICATION = createKey("holy_isles/amplification");
    public static final ResourceKey<DensityFunction> RIDGES = createKey("holy_isles/ridges");
    public static final ResourceKey<DensityFunction> BASE_3D_NOISE = createKey("holy_isles/base_3d_noise");
    public static final ResourceKey<DensityFunction> SHATTERED_ISLANDS = createKey("holy_isles/terrain/shattered_islands");
    public static final ResourceKey<DensityFunction> BASE_ISLANDS = createKey("holy_isles/terrain/base_islands");
    public static final ResourceKey<DensityFunction> FINAL_ISLANDS = createKey("holy_isles/terrain/final_islands");
    public static final ResourceKey<DensityFunction> FACTOR = createKey("holy_isles/terrain/base/factor");
    public static final ResourceKey<DensityFunction> ELEVATION = createKey("holy_isles/terrain/base/elevation");
    public static final ResourceKey<DensityFunction> ELEVATION_MAGNETIC = createKey("holy_isles/terrain/base/elevation_magnetic");
    public static final ResourceKey<DensityFunction> ELEVATION_MAPPER = createKey("holy_isles/terrain/base/elevation_mapper");
    public static final ResourceKey<DensityFunction> BOTTOM_SLIDE = createKey("holy_isles/terrain/base/bottom_slide");
    public static final ResourceKey<DensityFunction> TOP_SLIDE = createKey("holy_isles/terrain/base/top_slide");
    public static final ResourceKey<DensityFunction> SLOPER = createKey("holy_isles/terrain/base/sloper");
    public static final ResourceKey<DensityFunction> BASE_TERRAIN_SHAPER = createKey("holy_isles/terrain/base/base_terrain_shaper");
    public static final ResourceKey<DensityFunction> TERRAIN_SHAPER = createKey("holy_isles/terrain/base/terrain_shaper");
    public static final ResourceKey<DensityFunction> TOP_SLIDE_ARCTIC = createKey("holy_isles/terrain/arctic/top_slide_arctic");
    public static final ResourceKey<DensityFunction> SLOPER_ARCTIC = createKey("holy_isles/terrain/arctic/sloper_arctic");
    public static final ResourceKey<DensityFunction> FACTOR_SHATTERED = createKey("holy_isles/terrain/shattered/factor_shattered");
    public static final ResourceKey<DensityFunction> ELEVATION_SHATTERED = createKey("holy_isles/terrain/shattered/elevation_shattered");
    public static final ResourceKey<DensityFunction> BOTTOM_SLIDE_SHATTERED = createKey("holy_isles/terrain/shattered/bottom_slide_shattered");
    public static final ResourceKey<DensityFunction> TOP_SLIDE_SHATTERED = createKey("holy_isles/terrain/shattered/top_slide_shattered");
    public static final ResourceKey<DensityFunction> NOISE_CAVES = createKey("holy_isles/caves/noise_caves");
    public static final ResourceKey<DensityFunction> UNDERGROUND_SHAPER = createKey("holy_isles/caves/underground_shaper");
    public static final ResourceKey<DensityFunction> LAKES_NOISE = createKey("holy_isles/lakes/noise");
    public static final ResourceKey<DensityFunction> LAKES_NOISE_SWAMP = createKey("holy_isles/lakes/noise_swamp");
    public static final ResourceKey<DensityFunction> LAKES_FACTOR = createKey("holy_isles/lakes/factor");
    public static final ResourceKey<DensityFunction> LAKES_FLOOR = createKey("holy_isles/lakes/lake_floor");
    public static final ResourceKey<DensityFunction> LAKES_BARRIER = createKey("holy_isles/lakes/lake_barrier");
    public static final ResourceKey<DensityFunction> LAKES_SHORE = createKey("holy_isles/lakes/lake_shore");
    public static final ResourceKey<DensityFunction> LAKES_WATERFALLS = createKey("holy_isles/lakes/lakes_waterfalls");
    public static final ResourceKey<DensityFunction> COASTS_BASE_NOISE = createKey("holy_isles/coasts/base_noise");
    public static final ResourceKey<DensityFunction> COASTS_HIGHFIELDS = createKey("holy_isles/coasts/highfields");
    public static final ResourceKey<DensityFunction> COASTS_MAGNETIC = createKey("holy_isles/coasts/magnetic");
    public static final ResourceKey<DensityFunction> COASTS_FERROSITE_PILLAR = createKey("holy_isles/coasts/ferrosite_pillar");
    public static final ResourceKey<DensityFunction> COASTS_ARCTIC = createKey("holy_isles/coasts/arctic");
    public static final ResourceKey<DensityFunction> ENVIRONMENTAL_SNOW = createKey("holy_isles/environmental/snow");
    public static final ResourceKey<DensityFunction> ENVIRONMENTAL_TREE_MOSS = createKey("holy_isles/environmental/tree_moss");
    public static final ResourceKey<DensityFunction> ENVIRONMENTAL_CRATER = createKey("holy_isles/environmental/crater");
    public static final ResourceKey<DensityFunction> CLOUDBED_NOISE = createKey("holy_isles/cloudbed/noise");
    public static final ResourceKey<DensityFunction> CLOUDBED_Y_OFFSET = createKey("holy_isles/cloudbed/y_offset");
    public static final ResourceKey<DensityFunction> DUNGEONS_INFECTED_BLOCKS = createKey("holy_isles/dungeons/infected_blocks");
    public static final ResourceKey<DensityFunction> DUNGEONS_STRUCTURE_COVER = createKey("holy_isles/dungeons/structure_cover");
    public static final ResourceKey<DensityFunction> SHIFT_X = createVanillaKey("shift_x");
    public static final ResourceKey<DensityFunction> SHIFT_Z = createVanillaKey("shift_z");
    public static final ResourceKey<DensityFunction> Y = createVanillaKey("y");

    private static ResourceKey<DensityFunction> createKey(String name) {
        return ResourceKey.create(Registries.DENSITY_FUNCTION, ResourceLocation.fromNamespaceAndPath(AetherII.MODID, name));
    }

    private static ResourceKey<DensityFunction> createVanillaKey(String name) {
        return ResourceKey.create(Registries.DENSITY_FUNCTION, ResourceLocation.withDefaultNamespace(name));
    }
}
