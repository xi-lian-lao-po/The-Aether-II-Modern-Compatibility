package com.aetherteam.aetherii.world.tree.foliage.skyroot;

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

public class LargeSkyrootFoliagePlacer extends AbstractBranchedFoliagePlacer {
    public static final MapCodec<LargeSkyrootFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec((instance) -> foliagePlacerParts(instance)
            .apply(instance, LargeSkyrootFoliagePlacer::new));

    public LargeSkyrootFoliagePlacer(IntProvider radius, IntProvider offset) {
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

        int offsetX = random.nextIntBetweenInclusive(0, 1) == 0 ? -1 : 1;
        int offsetZ = random.nextIntBetweenInclusive(0, 1) == 0 ? -1 : 1;

        for (int i = offset; i >= offset - foliageHeight; --i) {
            this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x + offsetX, y - 1, z + offsetZ), 8, i, doubleTrunk);
            this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x + offsetX * -1, y + 1, z + offsetZ * -1), 8, i, doubleTrunk);

            tryPlaceLog(level, foliageSetter, random, config, new BlockPos(x + offsetX, y - 3, z + offsetZ), Direction.Axis.Y);
            tryPlaceLog(level, foliageSetter, random, config, new BlockPos(x + offsetX * -1, y - 1, z + offsetZ * -1), Direction.Axis.Y);
        }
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
        return AetherIIFoliagePlacerTypes.LARGE_SKYROOT_FOLIAGE_PLACER.get();
    }
}