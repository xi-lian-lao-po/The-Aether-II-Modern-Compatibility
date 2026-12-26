package com.aetherteam.aetherii.client.particle;

import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.particle.ParticleRenderType;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

public class BlueAttackSweepParticle extends TextureSheetParticle {
    private final SpriteSet sprites;

    @Override
    public int getLightColor(float partial) { return 15728880; }

    @Override
    public ParticleRenderType getRenderType() { return ParticleRenderType.PARTICLE_SHEET_LIT; }

    @Override
    public void tick() {
        xo = x;
        yo = y;
        zo = z;
        if (age++ >= lifetime) remove();
        else setSpriteFromAge(sprites);
    }

    public BlueAttackSweepParticle(ClientLevel level, double x, double y, double z, double quadSizeMultiplier, SpriteSet sprites) {
        super(level, x, y, z, 0, 0, 0);
        this.sprites = sprites;
        lifetime = 4;
        quadSize = 1F - (float) quadSizeMultiplier * 0.5F;
        setSpriteFromAge(sprites);
        float f = this.random.nextFloat() * 0.15F + 0.85F;
        this.rCol = f;
        this.gCol = f;
        this.bCol = f;
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            RandomSource randomSource = level.random;
            return new BlueAttackSweepParticle(level, x, y, z, xSpeed, this.sprites);
        }
    }
}
