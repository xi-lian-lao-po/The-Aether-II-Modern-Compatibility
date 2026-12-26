package com.aetherteam.aetherii.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import com.aetherteam.aetherii.block.AetherIIFluids;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;

public class AetherIIParticleFactories {
    /** 由客户端事件入口接线 */
    public static void registerParticleFactories(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(AetherIIParticleTypes.AETHER_PORTAL.get(), AetherPortalParticle.Factory::new);
        event.registerSpriteSet(AetherIIParticleTypes.SKYROOT_LEAVES.get(), AetherLeafParticle.SkyrootFactory::new);
        event.registerSpriteSet(AetherIIParticleTypes.SKYPLANE_LEAVES.get(), AetherLeafParticle.SkyplaneFactory::new);
        event.registerSpriteSet(AetherIIParticleTypes.SKYBIRCH_LEAVES.get(), AetherLeafParticle.SkybirchFactory::new);
        event.registerSpriteSet(AetherIIParticleTypes.SKYPINE_LEAVES.get(), AetherLeafParticle.SkypineFactory::new);
        event.registerSpriteSet(AetherIIParticleTypes.WISPROOT_LEAVES.get(), AetherLeafParticle.WisprootFactory::new);
        event.registerSpriteSet(AetherIIParticleTypes.WISPTOP_LEAVES.get(), AetherLeafParticle.WisptopFactory::new);
        event.registerSpriteSet(AetherIIParticleTypes.GREATROOT_LEAVES.get(), AetherLeafParticle.GreatrootFactory::new);
        event.registerSpriteSet(AetherIIParticleTypes.GREATOAK_LEAVES.get(), AetherLeafParticle.GreatoakFactory::new);
        event.registerSpriteSet(AetherIIParticleTypes.GREATBOA_LEAVES.get(), AetherLeafParticle.GreatboaFactory::new);
        event.registerSpriteSet(AetherIIParticleTypes.AMBEROOT_LEAVES.get(), AetherLeafParticle.AmberootFactory::new);
        event.registerSpriteSet(AetherIIParticleTypes.IRRADIATED_LEAVES.get(), AetherLeafParticle.AmberootFactory::new);
        event.registerSpriteSet(AetherIIParticleTypes.DRIPPING_WATER.get(), spriteSet -> (particleType, level, x, y, z, xSpeed, ySpeed, zSpeed) -> new DripParticle.DripHangParticle(level, x, y, z, Fluids.WATER, AetherIIParticleTypes.FALLING_WATER.get()) {
                { pickSprite(spriteSet); }
            @Override
            public net.minecraft.client.particle.ParticleRenderType getRenderType() {
                return net.minecraft.client.particle.ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
            }
        });
        event.registerSpriteSet(AetherIIParticleTypes.FALLING_WATER.get(), spriteSet -> (particleType, level, x, y, z, xSpeed, ySpeed, zSpeed) -> new DripParticle.FallAndLandParticle(level, x, y, z, Fluids.WATER, AetherIIParticleTypes.SPLASH.get()) {
                { pickSprite(spriteSet); }
            @Override
            public net.minecraft.client.particle.ParticleRenderType getRenderType() {
                return net.minecraft.client.particle.ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
            }
        });
        event.registerSpriteSet(AetherIIParticleTypes.SPLASH.get(), spriteSet -> (particle, level, x, y, z, xSpeed, ySpeed, zSpeed) -> {
            SplashParticle splashParticle = new SplashParticle(level, x, y, z, xSpeed, ySpeed, zSpeed) {
                { pickSprite(spriteSet); }
                @Override
                public net.minecraft.client.particle.ParticleRenderType getRenderType() {
                    return net.minecraft.client.particle.ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
                }
            };
            return splashParticle;
        });
        event.registerSpriteSet(AetherIIParticleTypes.GLASS_FEATHERS.get(), GlassFeathersParticle.Provider::new);
        event.registerSpriteSet(AetherIIParticleTypes.AMBROSIUM.get(), AmbrosiumParticle.Provider::new);
        event.registerSpriteSet(AetherIIParticleTypes.ALKAHEST.get(), AlkahestParticle.Provider::new);
        event.registerSpriteSet(AetherIIParticleTypes.HESTVEIL.get(), HestveilParticle.Provider::new);
        event.registerSpriteSet(AetherIIParticleTypes.DRIPPING_ALKAHEST.get(), spriteSet -> (particleType, level, x, y, z, xSpeed, ySpeed, zSpeed) -> {
            DripParticle particle = new DripParticle.DripHangParticle(level, x, y, z, AetherIIFluids.ALKAHEST.get(), AetherIIParticleTypes.FALLING_ALKAHEST.get());
            particle.pickSprite(spriteSet);
            particle.setColor(0.65F, 0.9F, 0.6F);
            return particle;
        });
        event.registerSpriteSet(AetherIIParticleTypes.FALLING_ALKAHEST.get(), spriteSet -> (particleType, level, x, y, z, xSpeed, ySpeed, zSpeed) -> {
            DripParticle particle = new AlkahestDrop(level, x, y, z, false);
            particle.pickSprite(spriteSet);
            particle.setColor(0.65F, 0.9F, 0.6F);
            return particle;
        });
        event.registerSpriteSet(AetherIIParticleTypes.DRIPPING_DRIPSTONE_ALKAHEST.get(), spriteSet -> (particleType, level, x, y, z, xSpeed, ySpeed, zSpeed) -> {
            DripParticle particle = new DripParticle.DripHangParticle(level, x, y, z, AetherIIFluids.ALKAHEST.get(), AetherIIParticleTypes.FALLING_DRIPSTONE_ALKAHEST.get());
            particle.pickSprite(spriteSet);
            particle.setColor(0.65F, 0.9F, 0.6F);
            return particle;
        });
        event.registerSpriteSet(AetherIIParticleTypes.FALLING_DRIPSTONE_ALKAHEST.get(), spriteSet -> (particleType, level, x, y, z, xSpeed, ySpeed, zSpeed) -> {
            DripParticle particle = new AlkahestDrop(level, x, y, z, true);
            particle.pickSprite(spriteSet);
            particle.setColor(0.65F, 0.9F, 0.6F);
            return particle;
        });
        event.registerSpriteSet(AetherIIParticleTypes.GRAVITY_DUST.get(), GravityDustParticle.Provider::new);

        event.registerSpriteSet(AetherIIParticleTypes.RAIN.get(), spriteSet -> (particle, level, x, y, z, xSpeed, ySpeed, zSpeed) -> {
            WaterDropParticle rainParticle = new WaterDropParticle(level, x, y, z) {
                { pickSprite(spriteSet); }
                @Override
                public net.minecraft.client.particle.ParticleRenderType getRenderType() {
                    return net.minecraft.client.particle.ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
                }
            };
            return rainParticle;
        });
        event.registerSpriteSet(AetherIIParticleTypes.IRRADIATION.get(), IrradiationParticle.Factory::new);

        event.registerSpriteSet(AetherIIParticleTypes.SLASH_DAMAGE.get(), DamageTypeParticle.Provider::new);
        event.registerSpriteSet(AetherIIParticleTypes.IMPACT_DAMAGE.get(), DamageTypeParticle.Provider::new);
        event.registerSpriteSet(AetherIIParticleTypes.PIERCE_DAMAGE.get(), DamageTypeParticle.Provider::new);
        event.registerSpriteSet(AetherIIParticleTypes.SWEEP_ATTACK.get(), BlueAttackSweepParticle.Provider::new);
        event.registerSpriteSet(AetherIIParticleTypes.SHOCK_ATTACK.get(), YellowAttackShockParticle.Provider::new);
        event.registerSpriteSet(AetherIIParticleTypes.STAB_ATTACK.get(), RedAttackStabParticle.Provider::new);
        event.registerSpriteSet(AetherIIParticleTypes.EFFECT_BUILDUP.get(), sprites ->
                (options, level, x, y, z, dx, dy, dz) ->
                        new BuildupParticle(level, x, y, z, dx, dy, dz, sprites, options.color()));

        event.registerSpriteSet(AetherIIParticleTypes.ZEPHYR_SNOWFLAKE.get(), SnowflakeParticle.Provider::new);
        event.registerSpriteSet(AetherIIParticleTypes.TEMPEST_SMOKE.get(), TempestSmokeParticle.Provider::new);
        event.registerSpriteSet(AetherIIParticleTypes.MOA_HUNGRY.get(), HeartParticle.Provider::new);

        event.registerSpriteSet(AetherIIParticleTypes.LOCKED_BLOCK.get(), CopyBlockParticle.Provider::new);
        event.registerSpriteSet(AetherIIParticleTypes.BOSS_DOORWAY_BLOCK.get(), CopyBlockParticle.Provider::new);
        event.registerSpriteSet(AetherIIParticleTypes.TREASURE_DOORWAY_BLOCK.get(), CopyBlockParticle.Provider::new);
    }
    private static final class AlkahestDrop extends DripParticle.FallAndLandParticle {
        private final boolean dripstone;

        AlkahestDrop(ClientLevel level, double x, double y, double z, boolean dripstone) {
            super(level, x, y, z, AetherIIFluids.ALKAHEST.get(), ParticleTypes.SMOKE);
            this.dripstone = dripstone;
        }

        @Override
        protected void postMoveUpdate() {
            if (!onGround) return;
            remove();
            var engine = net.minecraft.client.Minecraft.getInstance().particleEngine;
            engine.add(new WhiteSmoke(level, x, y, z, SmokeSprites.SPRITES));
            if (dripstone) {
                level.playLocalSound(x, y, z, SoundEvents.POINTED_DRIPSTONE_DRIP_WATER, SoundSource.BLOCKS,
                        Mth.randomBetween(random, 0.3F, 1F), 1F, false);
            }
        }
    }

    private static final class SmokeSprites {
        // 白烟和普通烟雾采用相同的八帧，重载时引擎会重新绑定这一组精灵。
        private static final SpriteSet SPRITES = lookup();

        private static SpriteSet lookup() {
            var engine = net.minecraft.client.Minecraft.getInstance().particleEngine;
            java.util.Map<net.minecraft.resources.ResourceLocation, SpriteSet> sets =
                    net.minecraftforge.fml.util.ObfuscationReflectionHelper.getPrivateValue(
                            ParticleEngine.class, engine, "f_107295_");
            return sets.get(new net.minecraft.resources.ResourceLocation("smoke"));
        }
    }

    private static final class WhiteSmoke extends BaseAshSmokeParticle {
        WhiteSmoke(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
            super(level, x, y, z, 0.1F, 0.1F, 0.1F, 0, 0, 0, 1F, sprites, 0.3F, 8, -0.1F, true);
            setColor(186F / 255F, 177F / 255F, 194F / 255F);
        }
    }

    private static final class BuildupParticle extends TextureSheetParticle {
        private static final net.minecraft.util.RandomSource RANDOM = net.minecraft.util.RandomSource.create();
        private final SpriteSet sprites;
        private final float originalAlpha;

        BuildupParticle(ClientLevel level, double x, double y, double z, double dx, double dy, double dz,
                        SpriteSet sprites, int color) {
            super(level, x, y, z, 0.5 - RANDOM.nextDouble(), dy, 0.5 - RANDOM.nextDouble());
            this.sprites = sprites;
            friction = 0.96F;
            gravity = -0.1F;
            speedUpWhenYMotionIsBlocked = true;
            yd *= 0.2F;
            if (dx == 0 && dz == 0) {
                xd *= 0.1F;
                zd *= 0.1F;
            }
            quadSize *= 0.75F;
            lifetime = (int) (8 / (Math.random() * 0.8 + 0.2));
            hasPhysics = false;
            setSpriteFromAge(sprites);
            setColor(((color >> 16) & 255) / 255F, ((color >> 8) & 255) / 255F, (color & 255) / 255F);
            alpha = originalAlpha = (color >>> 24) / 255F;
        }

        @Override
        public ParticleRenderType getRenderType() {
            return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
        }

        @Override
        public void tick() {
            super.tick();
            setSpriteFromAge(sprites);
            var mc = net.minecraft.client.Minecraft.getInstance();
            boolean scoping = mc.player != null && mc.player.getEyePosition().distanceToSqr(x, y, z) <= 9
                    && mc.options.getCameraType().isFirstPerson() && mc.player.isScoping();
            alpha = scoping ? 0 : Mth.lerp(0.05F, alpha, originalAlpha);
        }
    }
}
