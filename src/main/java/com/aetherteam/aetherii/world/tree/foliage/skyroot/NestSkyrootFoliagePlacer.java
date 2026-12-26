package com.aetherteam.aetherii.world.tree.foliage.skyroot;

import com.aetherteam.aetherii.data.resources.registries.holyisles.HolyIslesConfiguredFeatures;
import com.aetherteam.aetherii.world.tree.foliage.AbstractBranchedFoliagePlacer;
import com.aetherteam.aetherii.world.tree.foliage.AetherIIFoliagePlacerTypes;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;

import java.util.Objects;
import java.util.function.BiConsumer;

public class NestSkyrootFoliagePlacer extends AbstractBranchedFoliagePlacer {
    public static final MapCodec<NestSkyrootFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec((instance) -> foliagePlacerParts(instance)
            .apply(instance, NestSkyrootFoliagePlacer::new));

    public NestSkyrootFoliagePlacer(IntProvider radius, IntProvider offset) {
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

        int offsetX = random.nextIntBetweenInclusive(0, 1) == 0 ? -1 : 1;
        int offsetZ = random.nextIntBetweenInclusive(0, 1) == 0 ? -1 : 1;

        if (level instanceof net.minecraft.world.level.WorldGenLevel worldGenLevel) {
            ChunkGenerator chunk = worldGenLevel.getLevel().getChunkSource().getGenerator();
            ConfiguredFeature<?, ?> nest = Objects.requireNonNull(worldGenLevel.registryAccess().lookupOrThrow(Registries.CONFIGURED_FEATURE).get(HolyIslesConfiguredFeatures.MOA_NEST).orElse(null)).value();

            for (int i = offset; i >= offset - foliageHeight; --i) {
                this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x + 2 * offsetX, y - 7, z + 2 * offsetZ), 13, i, doubleTrunk);
                this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x + 2 * offsetX, y - 6, z + 2 * offsetZ), 16, i, doubleTrunk);

                this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x + offsetX, y - 1, z + offsetZ), 11, i, doubleTrunk);
                this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x + offsetX, y, z + offsetZ), 15, i, doubleTrunk);

                tryPlaceLog(level, foliageSetter, random, config, new BlockPos(x + offsetX, y - 1, z + offsetZ), Direction.Axis.Y);

                if (!(random.nextInt(2) == 0)) {
                    this.placeLeavesRow(level, foliageSetter, random, config, new BlockPos(x + random.nextIntBetweenInclusive(-1, 1), y - random.nextIntBetweenInclusive(9, 10) + random.nextIntBetweenInclusive(-1, 1), z), 4, i, doubleTrunk);
                }
            }
            nest.place(worldGenLevel, chunk, random, new BlockPos(x + 2 * offsetX, y - 6, z + 2 * offsetZ));
        }
    }

    /** 树冠高度固定为七格 */
    @Override
    public int foliageHeight(RandomSource random, int height, TreeConfiguration config) {
        return 3;
    }

    /** 随机略去球形边界上的部分叶片 */
    @Override
    protected boolean shouldSkipLocation(RandomSource random, int localX, int localY, int localZ, int range, boolean large) {
        return Mth.square(localX) + Mth.square(localY + 2) + Mth.square(localZ) > range + random.nextInt(3);
    }

    @Override
    protected FoliagePlacerType<?> type() {
        return AetherIIFoliagePlacerTypes.NEST_SKYROOT_FOLIAGE_PLACER.get();
    }
}