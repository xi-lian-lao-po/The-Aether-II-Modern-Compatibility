package com.aetherteam.aetherii.world.surfacerule;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.level.levelgen.synth.ImprovedNoise;

public final class NoisePalette3DPlacementRule extends SurfaceRules implements SurfaceRules.RuleSource {
    private final BlockState spot;
    private final int spotRatio;
    private final int emptyRatio;
    private final double noiseFreq;

    public NoisePalette3DPlacementRule(BlockState spot, int spotRatio, int emptyRatio, double noiseFreq) {
        this.spot = spot;
        this.spotRatio = spotRatio;
        this.emptyRatio = emptyRatio;
        this.noiseFreq = noiseFreq;
    }

    public BlockState spot() { return spot; }
    public int spotRatio() { return spotRatio; }
    public int emptyRatio() { return emptyRatio; }
    public double noiseFreq() { return noiseFreq; }

	public static final KeyDispatchDataCodec<NoisePalette3DPlacementRule> KEY_CODEC = KeyDispatchDataCodec.of(RecordCodecBuilder.create(inst -> inst.group(
			BlockState.CODEC.fieldOf("spot_blockstate").forGetter(NoisePalette3DPlacementRule::spot),
			Codec.INT.fieldOf("spot_ratio").forGetter(NoisePalette3DPlacementRule::spotRatio),
			Codec.INT.fieldOf("empty_ratio").forGetter(NoisePalette3DPlacementRule::emptyRatio),
			Codec.DOUBLE.fieldOf("noise_frequency").forGetter(NoisePalette3DPlacementRule::noiseFreq)
	).apply(inst, NoisePalette3DPlacementRule::new)));

	@Override
	public SurfaceRules.SurfaceRule apply(SurfaceRules.Context context) {
		ImprovedNoise noise = new ImprovedNoise(new XoroshiroRandomSource(0));
        return (x, y, z) -> {
            double noiseValue = noise.noise(x * this.noiseFreq, y * this.noiseFreq, z * this.noiseFreq);
			double normalizedNoise = noiseValue * 0.5 + 0.5;
			double clampedNoise = Mth.clamp(normalizedNoise, 0, 1);
			int lerpedNoise = Mth.floor((float) clampedNoise * (spotRatio + emptyRatio - 2)) + ((float) clampedNoise > 0.0F ? 1 : 0);

			return lerpedNoise < spotRatio ? spot : null;
		};
	}

	@Override
	public KeyDispatchDataCodec<? extends SurfaceRules.RuleSource> codec() {
		return KEY_CODEC;
	}
}
