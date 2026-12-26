package com.aetherteam.aetherii.world.density;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.DensityFunction;

public record FindTopSurfaceFunction(DensityFunction density, DensityFunction upperBound,
                                     int lowerBound, int cellHeight) implements DensityFunction {
    public static final KeyDispatchDataCodec<FindTopSurfaceFunction> CODEC = KeyDispatchDataCodec.of(
            RecordCodecBuilder.mapCodec(instance -> instance.group(
                    HOLDER_HELPER_CODEC.fieldOf("density").forGetter(FindTopSurfaceFunction::density),
                    HOLDER_HELPER_CODEC.fieldOf("upper_bound").forGetter(FindTopSurfaceFunction::upperBound),
                    Codec.intRange(DimensionType.MIN_Y * 2, DimensionType.MAX_Y * 2).fieldOf("lower_bound").forGetter(FindTopSurfaceFunction::lowerBound),
                    ExtraCodecs.POSITIVE_INT.fieldOf("cell_height").forGetter(FindTopSurfaceFunction::cellHeight)
            ).apply(instance, FindTopSurfaceFunction::new)));

    @Override
    public double compute(FunctionContext context) {
        int top = Mth.floor(upperBound.compute(context) / cellHeight) * cellHeight;
        if (top <= lowerBound) return lowerBound;
        for (long y = top; y >= lowerBound; y -= cellHeight) {
            if (density.compute(new SinglePointContext(context.blockX(), (int) y, context.blockZ())) > 0.0) return y;
        }
        return lowerBound;
    }

    @Override
    public void fillArray(double[] values, ContextProvider contexts) {
        contexts.fillAllDirectly(values, this);
    }

    @Override
    public DensityFunction mapAll(Visitor visitor) {
        return visitor.apply(new FindTopSurfaceFunction(density.mapAll(visitor), upperBound.mapAll(visitor), lowerBound, cellHeight));
    }

    @Override
    public double minValue() {
        return lowerBound;
    }

    @Override
    public double maxValue() {
        return Math.max(lowerBound, upperBound.maxValue());
    }

    @Override
    public KeyDispatchDataCodec<? extends DensityFunction> codec() {
        return CODEC;
    }
}
