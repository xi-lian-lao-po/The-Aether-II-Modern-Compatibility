package com.aetherteam.aetherii.world;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public final class BlockPlacementUtil {
    /** 生成圆盘 */
    public static void placeDisk(WorldGenLevel level, BlockStateProvider blockProvider, BlockPos center, float radius, RandomSource random, boolean replaceBlocks) {
        float radiusSq = radius * radius;
        placeProvidedBlock(level, blockProvider, center, random, replaceBlocks);
        for (int z = 0; z < radius; z++) {
            for (int x = 0; x < radius; x++) {
                if (x * x + z * z > radiusSq) continue;
                placeProvidedBlock(level, blockProvider, center.offset(x, 0, z), random, replaceBlocks);
                placeProvidedBlock(level, blockProvider, center.offset(-x, 0, -z), random, replaceBlocks);
                placeProvidedBlock(level, blockProvider, center.offset(-z, 0, x), random, replaceBlocks);
                placeProvidedBlock(level, blockProvider, center.offset(z, 0, -x), random, replaceBlocks);
            }
        }
    }

    /** 仅在位置空闲时放置 */
    @SuppressWarnings("UnusedReturnValue")
    public static boolean placeProvidedBlock(WorldGenLevel level, BlockStateProvider provider, BlockPos pos, RandomSource random, boolean replaceBlocks) {
        if (replaceBlocks) {
            return level.setBlock(pos, provider.getState(random, pos), 2);
        } else if (level.getBlockState(pos).isAir()) {
            return level.setBlock(pos, provider.getState(random, pos), 2);
        } else {
            return false;
        }
    }

    /** 改变圆柱特征半径以增加变化 */
    public static float shapeVariator(RandomSource random, float value) {
        if (random.nextInt(16) == 5) {
            return value * 1.5F;
        }
        else if (random.nextInt(12) == 5) {
            return value * 1.25F;
        } else {
            return value;
        }
    }
}