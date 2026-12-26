package com.aetherteam.aetherii.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.IntProviderType;

public final class TrapezoidInt extends IntProvider {
    public static final Codec<TrapezoidInt> CODEC = RecordCodecBuilder.<TrapezoidInt>create(instance -> instance.group(
            Codec.INT.fieldOf("min").forGetter(TrapezoidInt::minValue),
            Codec.INT.fieldOf("max").forGetter(TrapezoidInt::maxValue),
            Codec.INT.optionalFieldOf("plateau", 0).forGetter((TrapezoidInt p) -> p.plateau)
    ).apply(instance, TrapezoidInt::new)).flatXmap(TrapezoidInt::validate, TrapezoidInt::validate);

    private static DataResult<TrapezoidInt> validate(TrapezoidInt p) {
        if (p.max < p.min) return DataResult.error(() -> "Maximum below minimum: " + p.max + " < " + p.min);
        if (p.plateau > p.max - p.min) return DataResult.error(() -> "Plateau exceeds range: " + p.plateau);
        return DataResult.success(p);
    }

    private final int min;
    private final int max;
    private final int plateau;

    public TrapezoidInt(int min, int max, int plateau) {
        this.min = min;
        this.max = max;
        this.plateau = plateau;
    }

    @Override
    public int sample(RandomSource random) {
        // 对称三角形使用两次抽样的差，保持相同种子下的随机序列。
        if (plateau == 0 && max == -min) return random.nextInt(max + 1) - random.nextInt(max + 1);
        int span = max - min;
        if (plateau == span) return Mth.randomBetweenInclusive(random, min, max);
        int slope = (span - plateau) / 2;
        return min + Mth.randomBetweenInclusive(random, 0, span - slope)
                + Mth.randomBetweenInclusive(random, 0, slope);
    }

    public int minValue() { return min; }
    public int maxValue() { return max; }

    @Override
    public int getMinValue() { return minValue(); }

    @Override
    public int getMaxValue() { return maxValue(); }

    @Override
    public IntProviderType<TrapezoidInt> getType() {
        return AetherIIIntProviderTypes.TRAPEZOID.get();
    }
}
