package com.aetherteam.aetherii.client.particle;

import com.aetherteam.aetherii.client.particle.options.AttackShockParticleOption;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import org.joml.Quaternionf;

public class YellowAttackShockParticle extends net.minecraft.client.particle.TextureSheetParticle {
    private final SpriteSet sprites;
    private final float rotation;

    public YellowAttackShockParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, float rotation, float shade, SpriteSet sprites) {
        super(level, x, y, z);
        this.setSprite(sprites.get(0, 1));
        this.sprites = sprites;
        this.lifetime = 4;
        this.rCol = shade;
        this.gCol = shade;
        this.bCol = shade;
        this.quadSize = 1.0F;
        this.rotation = rotation;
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
            this.move(this.xd, this.yd, this.zd);
            this.setSpriteFromAge(this.sprites);
        }
    }

    @Override
    public void render(VertexConsumer renderState, Camera camera, float partialTicks) {
        Quaternionf quaternionf = new Quaternionf();
        quaternionf.rotationYXZ(0.0F, -Mth.HALF_PI, -(this.rotation * Mth.DEG_TO_RAD));
        this.renderRotatedQuad(renderState, camera, quaternionf, partialTicks);
        quaternionf.rotationYXZ(0.0F, Mth.HALF_PI, ((this.rotation * Mth.DEG_TO_RAD) + Mth.PI));
        this.renderRotatedQuad(renderState, camera, quaternionf, partialTicks);
    }

    @Override
    public net.minecraft.client.particle.ParticleRenderType getRenderType() {
        return net.minecraft.client.particle.ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }

    @Override
    public int getLightColor(float partialTick) {
        return 15728880;
    }

    public static class Provider implements ParticleProvider<AttackShockParticleOption> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        public Particle createParticle(AttackShockParticleOption options, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            RandomSource randomSource = level.random;
            return new YellowAttackShockParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, options.rotation(), options.shade(), this.sprites);
        }
    }

    private void renderRotatedQuad(VertexConsumer out, Camera camera, Quaternionf rotation, float partial) {
        var origin = camera.getPosition();
        quad(out, rotation, (float) (Mth.lerp(partial, xo, x) - origin.x),
                (float) (Mth.lerp(partial, yo, y) - origin.y), (float) (Mth.lerp(partial, zo, z) - origin.z),
                getQuadSize(partial), getU0(), getU1(), getV0(), getV1(), rCol, gCol, bCol, alpha, getLightColor(partial));
    }

    static void quad(VertexConsumer out, Quaternionf rotation, float x, float y, float z, float size,
                     float u0, float u1, float v0, float v1, float r, float g, float b, float a, int light) {
        var vertex = new org.joml.Vector3f();
        for (int i = 0; i < 4; i++) {
            boolean left = i < 2;
            boolean top = i == 1 || i == 2;
            vertex.set(left ? -1F : 1F, top ? 1F : -1F, 0F).rotate(rotation).mul(size).add(x, y, z);
            out.vertex(vertex.x, vertex.y, vertex.z).uv(left ? u1 : u0, top ? v0 : v1)
                    .color(r, g, b, a).uv2(light).endVertex();
        }
    }
}
