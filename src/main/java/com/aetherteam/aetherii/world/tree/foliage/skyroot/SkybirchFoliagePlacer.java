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

public class SkybirchFoliagePlacer extends FoliagePlacer {
    public static final MapCodec<SkybirchFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec((instance) -> foliagePlacerParts(instance)
            .apply(instance, SkybirchFoliagePlacer::new));

    public SkybirchFoliagePlacer(IntProvider radius, IntProvider offset) {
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

        int branchHeightX = random.nextInt(2) - 4;
        int branchHeightNX = random.nextInt(2) - 4;
        int branchHeightZ = random.nextInt(2) - 4;
        int branchHeightNZ = random.nextInt(2) - 4;

        for (int i = offset; i >= offset - foliageHeight; --i) {
            this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x, y - 4, z), 1, i, doubleTrunk);
            this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x, y - 2, z), 2, i, doubleTrunk);
            this.placeLeavesRow(level, foliageSetter, random, config, pos, 2, i, doubleTrunk);
            this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x, y + 2, z), 1, i, doubleTrunk);
            this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x, y + 4, z), 0, i, doubleTrunk);
        }

        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x, y + branchHeightX, z), 2, -1, doubleTrunk);
        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x + 1, y + branchHeightX, z), 2, -1, doubleTrunk);
        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x + 2, y + 1 + branchHeightX, z), 2, -1, doubleTrunk);
        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x + 3, y + 1 + branchHeightX, z), 1,  0, doubleTrunk);
        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x + 3, y + 2 + branchHeightX, z), 1,  0, doubleTrunk);
        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x + 3, y + 3 + branchHeightX, z), 0,  0, doubleTrunk);
        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x + 4, y + 3 + branchHeightX, z), 0,  0, doubleTrunk);
        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x + 4, y + 4 + branchHeightX, z), 0,  0, doubleTrunk);

        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x, y + branchHeightNX, z), 2, -1, doubleTrunk);
        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x - 1, y + branchHeightNX, z), 2, -1, doubleTrunk);
        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x - 2, y + 1 + branchHeightNX, z), 2, -1, doubleTrunk);
        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x - 3, y + 1 + branchHeightNX, z), 1,  0, doubleTrunk);
        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x - 3, y + 2 + branchHeightNX, z), 1,  0, doubleTrunk);
        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x - 3, y + 3 + branchHeightNX, z), 0,  0, doubleTrunk);
        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x - 4, y + 3 + branchHeightNX, z), 0,  0, doubleTrunk);
        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x - 4, y + 4 + branchHeightNX, z), 0,  0, doubleTrunk);

        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x, y + branchHeightZ, z), 2, -1, doubleTrunk);
        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x, y + branchHeightZ, z + 1), 2, -1, doubleTrunk);
        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x, y + 1 + branchHeightZ, z + 2), 2, -1, doubleTrunk);
        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x, y + 1 + branchHeightZ, z + 3), 1,  0, doubleTrunk);
        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x, y + 2 + branchHeightZ, z + 3), 1,  0, doubleTrunk);
        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x, y + 3 + branchHeightZ, z + 3), 0,  0, doubleTrunk);
        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x, y + 3 + branchHeightZ, z + 4), 0,  0, doubleTrunk);
        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x, y + 4 + branchHeightZ, z + 4), 0,  0, doubleTrunk);

        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x, y + branchHeightNZ, z), 2, -1, doubleTrunk);
        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x, y + branchHeightNZ, z - 1), 2, -1, doubleTrunk);
        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x, y + 1 + branchHeightNZ, z - 2), 2, -1, doubleTrunk);
        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x, y + 1 + branchHeightNZ, z - 3), 1,  0, doubleTrunk);
        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x, y + 2 + branchHeightNZ, z - 3), 1,  0, doubleTrunk);
        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x, y + 3 + branchHeightNZ, z - 3), 0,  0, doubleTrunk);
        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x, y + 3 + branchHeightNZ, z - 4), 0,  0, doubleTrunk);
        this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x, y + 4 + branchHeightNZ, z - 4), 0,  0, doubleTrunk);
    }

    /** 树冠高度固定为七格 */
    @Override
    public int foliageHeight(RandomSource random, int height, TreeConfiguration config) {
        return 6;
    }

    /** 随机略去球形边界上的部分叶片 */
    @Override
    protected boolean shouldSkipLocation(RandomSource random, int localX, int localY, int localZ, int range, boolean large) {
        return Mth.square(localX) + Mth.square(localY) + Mth.square(localZ) > range + (localY != 0 ? random.nextInt(2) : 0);
    }

    @Override
    protected FoliagePlacerType<?> type() {
        return AetherIIFoliagePlacerTypes.SKYBIRCH_FOLIAGE_PLACER.get();
    }
}