package com.aetherteam.aetherii.world.feature;

import com.aetherteam.aetherii.world.density.PerlinNoiseFunction;
import com.aetherteam.aetherii.world.feature.configuration.CloudbedConfiguration;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

public class CloudbedFeature extends Feature<CloudbedConfiguration> {

    public CloudbedFeature(Codec<CloudbedConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<CloudbedConfiguration> context) {
        CloudbedConfiguration config = context.config();
        WorldGenLevel level = context.level();

        DensityFunction cloudNoise = config.cloudNoise();
        DensityFunction yOffsetNoise = config.yOffset();

        DensityFunction.Visitor visitor = PerlinNoiseFunction.createOrGetVisitor(level.getSeed());

        cloudNoise.mapAll(visitor);
        yOffsetNoise.mapAll(visitor);

        // 每区块放置一次
        int chunkX = context.origin().getX() - (context.origin().getX() % 16);
        int chunkZ = context.origin().getZ() - (context.origin().getZ() % 16);
        // 遍历整个区块放置方块
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                // 根据循环下标计算坐标
                int xCoord = chunkX + x;
                int zCoord = chunkZ + z;
                // 主噪声决定云层空隙
                double cloudCalc = cloudNoise.compute(new DensityFunction.SinglePointContext(xCoord, config.yLevel(), zCoord));
                // 用更平滑的大尺度噪声调整高度
                double offsetCalc = yOffsetNoise.compute(new DensityFunction.SinglePointContext(xCoord, config.yLevel(), zCoord));
                float realOffset =  cosineInterp((float) Mth.inverseLerp(offsetCalc, -0.5, 0.5), 0F, (float) config.maxYOffset());
                // 主噪声低于阈值时跳过生成
                if (cloudCalc >= 0) {
                    // 插值平滑过渡
                    float realCloud = cosineInterp((float) Mth.clamp(cloudCalc, 0, 1), 0, 1);
                    // 计算基准面以上的厚度
                    float blocksUp = Mth.lerp(realCloud, 0F, (float) config.cloudRadius()) + realOffset;
                    // 计算基准面以下的厚度
                    float blocksDown = Mth.lerp(realCloud, 0F, (float) config.cloudRadius() - 1F) - realOffset;
                    // 向下取整后放置方块
                    BlockState state = config.block().getState(context.random(), new BlockPos(xCoord, config.yLevel(), zCoord));
                    for (int i = Mth.floor(-blocksDown); i <= Mth.floor(blocksUp); i++) {
                        int y = Mth.clamp(config.yLevel() + i, context.level().getMinBuildHeight(), context.level().getMaxBuildHeight() - 1);
                        BlockPos pos = new BlockPos(xCoord, y, zCoord);
                        if (config.predicate().test(context.level(), pos)) {
                            this.setBlock(context.level(), pos, state);
                        }
                    }
                }
            }
        }
        return false;
    }
    
    private static float cosineInterp(float progress, float start, float end) {
        return (-Mth.cos((float) (Math.PI * progress)) + 1F) * 0.5F * (end - start) + start;
    }
}