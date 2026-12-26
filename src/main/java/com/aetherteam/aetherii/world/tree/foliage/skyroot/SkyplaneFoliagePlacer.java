package com.aetherteam.aetherii.world.tree.foliage.skyroot;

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
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;

import java.util.function.BiConsumer;

public class SkyplaneFoliagePlacer extends FoliagePlacer {
    public static final MapCodec<SkyplaneFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec((instance) -> foliagePlacerParts(instance)
            .apply(instance, SkyplaneFoliagePlacer::new));

    public SkyplaneFoliagePlacer(IntProvider radius, IntProvider offset) {
        super(radius, offset);
    }

    /** 按树冠参数在指定位置布置树叶。 */
    @Override
    protected void createFoliage(LevelSimulatedReader level, FoliageSetter foliageSetter, RandomSource random, TreeConfiguration config, int maxFreeTreeHeight, FoliageAttachment attachment, int foliageHeight, int foliageRadius, int offset) {
        BlockPos pos = attachment.pos();
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();
        boolean doubleTrunk = attachment.doubleTrunk();
        int xOffset = random.nextBoolean() ? 1 : -1;
        int zOffset = random.nextBoolean() ? 1 : -1;

        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x, y - 8, z), 1, 0, doubleTrunk);
        for (int i = offset; i >= offset - foliageHeight; --i) {
            this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x, y - 7, z), 2, i, doubleTrunk);
            this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x, y - 5, z), 3, i, doubleTrunk);
            this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x, y - 3, z), 3, i, doubleTrunk);
            this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x, y - 1, z), 3, i, doubleTrunk);
        }
        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x, y, z), 6, 1, doubleTrunk);
        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x, y + 1, z), 3, 1, doubleTrunk);


        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x + xOffset, y - 5, z + zOffset), 2, 1, doubleTrunk);
        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x + xOffset, y - 5, z + zOffset), 5, 0, doubleTrunk);
        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x + xOffset, y - 5, z + zOffset), 5, -1, doubleTrunk);

        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x + xOffset, y - 1, z - zOffset), 2, 1, doubleTrunk);
        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x + xOffset, y - 1, z - zOffset), 5, 0, doubleTrunk);
        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x + xOffset, y - 1, z - zOffset), 5, -1, doubleTrunk);


        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x - xOffset, y - 6, z - zOffset), 2, 1, doubleTrunk);
        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x - xOffset, y - 6, z - zOffset), 5, 0, doubleTrunk);
        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x - xOffset, y - 6, z - zOffset), 5, -1, doubleTrunk);

        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x - xOffset, y - 2, z + zOffset), 2, 1, doubleTrunk);
        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x - xOffset, y - 2, z + zOffset), 5, 0, doubleTrunk);
        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x - xOffset, y - 2, z + zOffset), 5, -1, doubleTrunk);
    }

    /** 树冠高度固定为七格 */
    @Override
    public int foliageHeight(RandomSource random, int height, TreeConfiguration config) {
        return 7;
    }

    /** 随机略去球形边界上的部分叶片 */
    @Override
    protected boolean shouldSkipLocation(RandomSource random, int localX, int localY, int localZ, int range, boolean large) {
        return Mth.square(localX) + Mth.square(localY) + Mth.square(localZ) > range + (localY != 0 && random.nextInt(4) == 0 ? -1 : 0);
    }

    @Override
    protected FoliagePlacerType<?> type() {
        return AetherIIFoliagePlacerTypes.SKYPLANE_FOLIAGE_PLACER.get();
    }
}