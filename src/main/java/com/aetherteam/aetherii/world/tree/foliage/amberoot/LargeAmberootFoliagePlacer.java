package com.aetherteam.aetherii.world.tree.foliage.amberoot;

import com.aetherteam.aetherii.world.tree.foliage.AbstractBranchedFoliagePlacer;
import com.aetherteam.aetherii.world.tree.foliage.AetherIIFoliagePlacerTypes;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;

import java.util.function.BiConsumer;

public class LargeAmberootFoliagePlacer extends AbstractBranchedFoliagePlacer {
    public static final MapCodec<LargeAmberootFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec((instance) -> foliagePlacerParts(instance)
            .apply(instance, LargeAmberootFoliagePlacer::new));

    public LargeAmberootFoliagePlacer(IntProvider radius, IntProvider offset) {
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

        if (random.nextBoolean()) {
            for (int i = offset; i >= offset - foliageHeight; --i) {
                placeTreeHalf(level, foliageSetter, random, config, attachment, 1, 0, i, Direction.Axis.X);
                placeTreeHalf(level, foliageSetter, random, config, attachment, -1, 0, i, Direction.Axis.X);
                if (random.nextBoolean()) {
                    this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x + random.nextIntBetweenInclusive(-1, 1), y - random.nextIntBetweenInclusive(2, 5), z + random.nextIntBetweenInclusive(-1, 1)), 1, i, doubleTrunk);
                }
            }
        } else {
            for (int i = offset; i >= offset - foliageHeight; --i) {
                placeTreeHalf(level, foliageSetter, random, config, attachment, 0, 1, i, Direction.Axis.Z);
                placeTreeHalf(level, foliageSetter, random, config, attachment, 0, -1, i, Direction.Axis.Z);
                if (random.nextBoolean()) {
                    this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x + random.nextIntBetweenInclusive(-1, 1), y - random.nextIntBetweenInclusive(2, 5), z + random.nextIntBetweenInclusive(-1, 1)), 1, i, doubleTrunk);
                }
            }
        }
    }

    // 按系数调整偏移和旋转，生成半边树冠
    public void placeTreeHalf(LevelSimulatedReader level, FoliageSetter foliageSetter, RandomSource random, TreeConfiguration config, FoliageAttachment attachment, int factorX, int factorZ, int i, Direction.Axis axis) {
        BlockPos pos = attachment.pos();
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();
        boolean doubleTrunk = attachment.doubleTrunk();

        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x + 2 * factorX, y + 1, z + 2 * factorZ), 6, i, doubleTrunk);
        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x + 4 * factorX, y + 2, z + 4 * factorZ), 2, i, doubleTrunk);
        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x + 5 * factorX, y + 3, z + 5 * factorZ), 0, i, doubleTrunk);
        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x + 2 * factorX, y + 4, z + 2 * factorZ), 1, i, doubleTrunk);
        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x + 2 * factorX, y + 6, z + 2 * factorZ), 0, i, doubleTrunk);
        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x + 2 * factorZ, y + 2, z + 2 * factorX), 2, i, doubleTrunk); // 此处有意交换两个系数

        tryPlaceLog(level, foliageSetter, random, config, new BlockPos(x + factorX, y - 1, z + factorZ), axis);
        tryPlaceLog(level, foliageSetter, random, config, new BlockPos(x + 2 * factorX, y - 1, z + 2 * factorZ), axis);
        tryPlaceLog(level, foliageSetter, random, config, new BlockPos(x + 3 * factorX, y, z + 3 * factorZ), Direction.Axis.Y);
        tryPlaceLog(level, foliageSetter, random, config, new BlockPos(x + 3 * factorX, y + 1, z + 3 * factorZ), Direction.Axis.Y);
    }

    /** 树冠高度固定为七格 */
    @Override
    public int foliageHeight(RandomSource random, int height, TreeConfiguration config) {
        return 7;
    }

    /** 随机略去球形边界上的部分叶片 */

    @Override
    protected boolean shouldSkipLocation(RandomSource random, int localX, int localY, int localZ, int range, boolean large) {
        return Mth.square(localX) + Mth.square(localY + 2) + Mth.square(localZ) > range + random.nextInt(3);
    }

    @Override
    protected FoliagePlacerType<?> type() {
        return AetherIIFoliagePlacerTypes.LARGE_AMBEROOT_FOLIAGE_PLACER.get();
    }
}