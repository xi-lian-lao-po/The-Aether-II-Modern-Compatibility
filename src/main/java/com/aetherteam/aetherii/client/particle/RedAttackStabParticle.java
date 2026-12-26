package com.aetherteam.aetherii.client.particle;

import com.aetherteam.aetherii.client.particle.options.AttackStabParticleOption;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.RandomSource;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class RedAttackStabParticle extends TextureSheetParticle {
    private final SpriteSet sprites;

    public RedAttackStabParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, float shade, SpriteSet sprites) {
        super(level, x, y, z, 0, 0, 0);
        this.sprites = sprites;
        this.lifetime = 7;
        this.rCol = shade;
        this.gCol = shade;
        this.bCol = shade;
        this.quadSize = 0.15F;
        this.xd = xSpeed;
        this.yd = ySpeed;
        this.zd = zSpeed;
        this.setSpriteFromAge(sprites);
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
        } else {
            this.xd *= 0.8;
            this.yd *= 0.8;
            this.zd *= 0.8;
            this.move(this.xd, this.yd, this.zd);
            this.setSpriteFromAge(this.sprites);
        }
    }

    @Override
    public void render(VertexConsumer particleTypeRenderState, net.minecraft.client.Camera camera, float partialTickTime) {
        Quaternionf rotation = new Quaternionf(camera.rotation());
        if (roll != 0) rotation.rotateZ(net.minecraft.util.Mth.lerp(partialTickTime, oRoll, roll));
        var origin = camera.getPosition();
        float x = (float) (net.minecraft.util.Mth.lerp(partialTickTime, xo, this.x) - origin.x);
        float y = (float) (net.minecraft.util.Mth.lerp(partialTickTime, yo, this.y) - origin.y);
        float z = (float) (net.minecraft.util.Mth.lerp(partialTickTime, zo, this.z) - origin.z);
        int count = this.age * (10 - 1) / this.lifetime;
        if (count % 2 == 1) {
            Vector3f offset = new Vector3f(-0.1F, 0.1F, 0.0F).rotate(rotation).mul(this.getQuadSize(partialTickTime));
            x += offset.x();
            y += offset.y();
            z += offset.z();
        }
        YellowAttackShockParticle.quad(particleTypeRenderState, rotation, x, y, z, getQuadSize(partialTickTime),
                getU0(), getU1(), getV0(), getV1(), rCol, gCol, bCol, alpha, getLightColor(partialTickTime));
    }

    @Override
    public int getLightColor(float partialTick) {
        return 15728880;
    }

    @Override
    public net.minecraft.client.particle.ParticleRenderType getRenderType() {
        return net.minecraft.client.particle.ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }

    public static class Provider implements ParticleProvider<AttackStabParticleOption> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        public Particle createParticle(AttackStabParticleOption options, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            RandomSource randomSource = level.random;
            return new RedAttackStabParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, options.shade(), this.sprites);
        }
    }
}
