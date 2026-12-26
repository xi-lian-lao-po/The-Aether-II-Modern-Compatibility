package com.aetherteam.aetherii.world.tree.foliage.greatroot;

import com.aetherteam.aetherii.world.tree.foliage.AbstractBranchedFoliagePlacer;
import com.aetherteam.aetherii.world.tree.foliage.AetherIIFoliagePlacerTypes;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;

import java.util.function.BiConsumer;

public class GreatboaFoliagePlacer extends AbstractBranchedFoliagePlacer {
    public static final MapCodec<GreatboaFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec((instance) -> foliagePlacerParts(instance)
            .apply(instance, GreatboaFoliagePlacer::new));

    public GreatboaFoliagePlacer(IntProvider radius, IntProvider offset) {
        super(radius, offset);
    }

    /** 生成球形树冠。 */
    @Override
    protected void createFoliage(LevelSimulatedReader level, FoliageSetter foliageSetter, RandomSource random, TreeConfiguration config, int maxFreeTreeHeight, FoliageAttachment attachment, int foliageHeight, int foliageRadius, int offset) {
        BlockPos pos = attachment.pos();
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();
        boolean doubleTrunk = attachment.doubleTrunk();

        for (int i = offset; i >= offset - foliageHeight; --i) {
            this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x, y - 1, z), 16, i, doubleTrunk);
            this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x + 1, y - 1, z), 18, i, doubleTrunk);
            this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x, y - 1, z + 1), 18, i, doubleTrunk);
            this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x + 1, y - 1, z + 1), 18, i, doubleTrunk);
            this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x + random.nextIntBetweenInclusive(0, 1), y, z + random.nextIntBetweenInclusive(0, 1)), 7, i, doubleTrunk);

            this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x + random.nextIntBetweenInclusive(0, 1), y - 9, z + random.nextIntBetweenInclusive(0, 1)), 8, i, doubleTrunk);

            this.placeCornerLogs(level, foliageSetter, random, config, pos, 0, 0);
            this.placeCornerLogs(level, foliageSetter, random, config, pos, -1, 0);
            this.placeCornerLogs(level, foliageSetter, random, config, pos, -2, 0);
            this.placeCornerLogs(level, foliageSetter, random, config, pos, -2, 1);
        }
        this.placeCornerLogs(level, foliageSetter, random, config, pos, -3, 0);
        this.placeCornerLogs(level, foliageSetter, random, config, pos, 0, 1);
    }

    /** 树冠高度固定为七格 */
    @Override
    public int foliageHeight(RandomSource random, int height, TreeConfiguration config) {
        return 7;
    }

    /** 随机略去球形边界上的部分叶片 */

    @Override
    protected boolean shouldSkipLocation(RandomSource random, int localX, int localY, int localZ, int range, boolean large) {
        return Mth.square(localX) + Mth.square(localY - 1) + Mth.square(localZ) > range + random.nextInt(3);
    }

    @Override
    protected FoliagePlacerType<?> type() {
        return AetherIIFoliagePlacerTypes.GREATBOA_FOLIAGE_PLACER.get();
    }
}