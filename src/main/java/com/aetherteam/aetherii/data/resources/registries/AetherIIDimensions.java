package com.aetherteam.aetherii.data.resources.registries;

import com.aetherteam.aetherii.AetherII;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;


public class AetherIIDimensions {
    private final static ResourceLocation AETHER_HOLY_ISLES_LEVEL_ID = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "aether_holy_isles");

    // 维度类型决定规则和参数
    public static final ResourceKey<DimensionType> AETHER_HOLY_ISLES_DIMENSION_TYPE = ResourceKey.create(Registries.DIMENSION_TYPE, AETHER_HOLY_ISLES_LEVEL_ID);
    // 运行中的维度
    public static final ResourceKey<Level> AETHER_HOLY_ISLES_LEVEL = ResourceKey.create(Registries.DIMENSION, AETHER_HOLY_ISLES_LEVEL_ID);
    // 启动和数据生成阶段的维度定义
    public static final ResourceKey<LevelStem> AETHER_HOLY_ISLES_LEVEL_STEM = ResourceKey.create(Registries.LEVEL_STEM, AETHER_HOLY_ISLES_LEVEL_ID);

}