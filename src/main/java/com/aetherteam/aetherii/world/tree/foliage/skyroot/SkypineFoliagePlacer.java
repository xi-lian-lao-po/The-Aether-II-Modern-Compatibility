package com.aetherteam.aetherii.world.tree.foliage.skyroot;

import com.aetherteam.aetherii.world.tree.foliage.AbstractBranchedFoliagePlacer;
import com.aetherteam.aetherii.world.tree.foliage.AetherIIFoliagePlacerTypes;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;

import java.util.function.BiConsumer;

public class SkypineFoliagePlacer extends AbstractBranchedFoliagePlacer {
    public static final MapCodec<SkypineFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec((instance) -> foliagePlacerParts(instance)
            .apply(instance, SkypineFoliagePlacer::new));

    public SkypineFoliagePlacer(IntProvider radius, IntProvider offset) {
        super(radius, offset);
    }

    /** 按树冠参数在指定位置布置树叶。 */

    @Override
    protected void createFoliage(LevelSimulatedReader level, FoliageSetter foliageSetter, RandomSource random, TreeConfiguration config, int maxFreeTreeHeight, FoliageAttachment attachment, int foliageHeight, int foliageRadius, int offset) {
        BlockPos blockpos = attachment.pos();
        int i = 0;
        int j = 0;
        int k = 0;

        for (int l = offset; l >= -foliageHeight; l--) {
            this.placeLeavesRow(level, foliageSetter, random, config, blockpos, i, l, attachment.doubleTrunk());
            if (i >= j) {
                i = k;
                k = 1;
                j = Math.min(j + 1, foliageRadius + attachment.radiusOffset());
            } else {
                i++;
            }
        }
    }

    /** 树冠高度固定为七格 */

    @Override
    public int foliageHeight(RandomSource random, int height, TreeConfiguration config) {
        return height - 4;
    }

    /** 随机略去球形边界上的部分叶片 */

    @Override
    protected boolean shouldSkipLocation(RandomSource random, int localX, int localY, int localZ, int range, boolean large) {
        return localX == range && localZ == range && range > 0;

    }

    @Override
    protected FoliagePlacerType<?> type() {
        return AetherIIFoliagePlacerTypes.SKYPINE_FOLIAGE_PLACER.get();
    }
}