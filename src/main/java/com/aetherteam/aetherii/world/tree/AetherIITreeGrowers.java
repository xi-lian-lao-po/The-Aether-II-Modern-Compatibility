package com.aetherteam.aetherii.world.tree;
import net.minecraft.world.level.block.grower.AbstractMegaTreeGrower;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;

import com.aetherteam.aetherii.data.resources.registries.holyisles.HolyIslesConfiguredFeatures;

import java.util.Map;

public class AetherIITreeGrowers {
    public static final class TreeGrower extends AbstractMegaTreeGrower {
        private final ResourceKey<ConfiguredFeature<?, ?>> mega, normal, alternate;
        private final float chance;

        private TreeGrower(ResourceKey<ConfiguredFeature<?, ?>> mega, ResourceKey<ConfiguredFeature<?, ?>> normal,
                           ResourceKey<ConfiguredFeature<?, ?>> alternate, float chance) {
            this.mega = mega;
            this.normal = normal;
            this.alternate = alternate;
            this.chance = chance;
        }

        @Override
        protected ResourceKey<ConfiguredFeature<?, ?>> getConfiguredMegaFeature(RandomSource random) {
            return mega;
        }

        @Override
        protected ResourceKey<ConfiguredFeature<?, ?>> getConfiguredFeature(RandomSource random, boolean flowers) {
            return random.nextFloat() < chance && alternate != null ? alternate : normal;
        }

        @Override
        public boolean growTree(net.minecraft.server.level.ServerLevel level, net.minecraft.world.level.chunk.ChunkGenerator generator,
                                net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state, RandomSource random) {
            if (mega != null) return super.growTree(level, generator, pos, state, random);
            return ordinary.growTree(level, generator, pos, state, random);
        }

        private final net.minecraft.world.level.block.grower.AbstractTreeGrower ordinary = new net.minecraft.world.level.block.grower.AbstractTreeGrower() {
            protected ResourceKey<ConfiguredFeature<?, ?>> getConfiguredFeature(RandomSource random, boolean flowers) {
                return TreeGrower.this.getConfiguredFeature(random, flowers);
            }
        };
    }

    public static final TreeGrower SKYROOT = new TreeGrower(null, HolyIslesConfiguredFeatures.SHORT_SKYROOT, HolyIslesConfiguredFeatures.LARGE_SKYROOT, 0.2F);
    public static final TreeGrower IRRADIATED_SKYROOT = new TreeGrower(null, HolyIslesConfiguredFeatures.SKYROOT_IRRADIATED, HolyIslesConfiguredFeatures.LARGE_SKYROOT_IRRADIATED, 0.2F);

    public static final TreeGrower SKYPLANE = new TreeGrower(null, HolyIslesConfiguredFeatures.SKYPLANE, null, 0.0F);
    public static final TreeGrower IRRADIATED_SKYPLANE = new TreeGrower(null, HolyIslesConfiguredFeatures.SKYPLANE_IRRADIATED, null, 0.0F);

    public static final TreeGrower SKYBIRCH = new TreeGrower(null, HolyIslesConfiguredFeatures.SKYBIRCH, null, 0.0F);
    public static final TreeGrower IRRADIATED_SKYBIRCH = new TreeGrower(null, HolyIslesConfiguredFeatures.SKYBIRCH_IRRADIATED, null, 0.0F);

    public static final TreeGrower SKYPINE = new TreeGrower(null, HolyIslesConfiguredFeatures.SKYPINE, null, 0.0F);
    public static final TreeGrower IRRADIATED_SKYPINE = new TreeGrower(null, HolyIslesConfiguredFeatures.SKYPINE_IRRADIATED, null, 0.0F);

    public static final TreeGrower WISPROOT = new TreeGrower(null, HolyIslesConfiguredFeatures.WISPROOT, null, 0.0F);
    public static final TreeGrower IRRADIATED_WISPROOT = new TreeGrower(null, HolyIslesConfiguredFeatures.WISPROOT_IRRADIATED, null, 0.0F);

    public static final TreeGrower WISPTOP = new TreeGrower(null, HolyIslesConfiguredFeatures.WISPTOP, null, 0.0F);
    public static final TreeGrower IRRADIATED_WISPTOP = new TreeGrower(null, HolyIslesConfiguredFeatures.WISPTOP_IRRADIATED, null, 0.0F);

    public static final TreeGrower GREATROOT = new TreeGrower(HolyIslesConfiguredFeatures.GREATROOT, null, null, 0.0F);
    public static final TreeGrower IRRADIATED_GREATROOT = new TreeGrower(HolyIslesConfiguredFeatures.GREATROOT_IRRADIATED, null, null, 0.0F);

    public static final TreeGrower GREATOAK = new TreeGrower(HolyIslesConfiguredFeatures.GREATOAK, null, null, 0.0F);
    public static final TreeGrower IRRADIATED_GREATOAK = new TreeGrower(HolyIslesConfiguredFeatures.GREATOAK_IRRADIATED, null, null, 0.0F);

    public static final TreeGrower GREATBOA = new TreeGrower(HolyIslesConfiguredFeatures.GREATBOA, null, null, 0.0F);
    public static final TreeGrower IRRADIATED_GREATBOA = new TreeGrower(HolyIslesConfiguredFeatures.GREATBOA_IRRADIATED, null, null, 0.0F);

    public static final TreeGrower AMBEROOT = new TreeGrower(null, HolyIslesConfiguredFeatures.TREES_AMBEROOT_SPARSE, null, 0.0F);

    public static final Map<TreeGrower, TreeGrower> NORMAL_TO_IRRADIATED = Map.ofEntries(
            Map.entry(AetherIITreeGrowers.SKYROOT, AetherIITreeGrowers.IRRADIATED_SKYROOT),
            Map.entry(AetherIITreeGrowers.SKYPLANE, AetherIITreeGrowers.IRRADIATED_SKYPLANE),
            Map.entry(AetherIITreeGrowers.SKYBIRCH, AetherIITreeGrowers.IRRADIATED_SKYBIRCH),
            Map.entry(AetherIITreeGrowers.SKYPINE, AetherIITreeGrowers.IRRADIATED_SKYPINE),
            Map.entry(AetherIITreeGrowers.WISPROOT, AetherIITreeGrowers.IRRADIATED_WISPROOT),
            Map.entry(AetherIITreeGrowers.WISPTOP, AetherIITreeGrowers.IRRADIATED_WISPTOP),
            Map.entry(AetherIITreeGrowers.GREATROOT, AetherIITreeGrowers.IRRADIATED_GREATROOT),
            Map.entry(AetherIITreeGrowers.GREATOAK, AetherIITreeGrowers.IRRADIATED_GREATOAK),
            Map.entry(AetherIITreeGrowers.GREATBOA, AetherIITreeGrowers.IRRADIATED_GREATBOA)
    );
}
