package com.aetherteam.aetherii.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import com.aetherteam.aetherii.block.AetherIIFluids;
import com.aetherteam.aetherii.client.AetherIIClient;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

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
        event.registerSpriteSet(AetherIIParticleTypes.DRIPPING_WATER.get(), spriteSet -> (particleType, level, x, y, z, xSpeed, ySpeed, zSpeed) -> new DripHangParticle(level, x, y, z, Fluids.WATER, AetherIIParticleTypes.FALLING_WATER.get()) {
                { pickSprite(spriteSet); }
            @Override
            public net.minecraft.client.particle.ParticleRenderType getRenderType() {
                return net.minecraft.client.particle.ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
            }
        });
        event.registerSpriteSet(AetherIIParticleTypes.FALLING_WATER.get(), spriteSet -> (particleType, level, x, y, z, xSpeed, ySpeed, zSpeed) -> new FallAndLandParticle(level, x, y, z, Fluids.WATER, AetherIIParticleTypes.SPLASH.get()) {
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
            DripParticle particle = new DripHangParticle(level, x, y, z, AetherIIFluids.ALKAHEST.get(), AetherIIParticleTypes.FALLING_ALKAHEST.get());
            particle.pickSprite(spriteSet);
            particle.setColor(0.65F, 0.9F, 0.6F);
            return particle;
        });
        event.registerSpriteSet(AetherIIParticleTypes.FALLING_ALKAHEST.get(), spriteSet -> (particleType, level, x, y, z, xSpeed, ySpeed, zSpeed) -> {
            DripParticle particle = new FallAndLandParticle(level, x, y, z, AetherIIFluids.ALKAHEST.get(), ParticleTypes.WHITE_SMOKE);
            particle.pickSprite(spriteSet);
            particle.setColor(0.65F, 0.9F, 0.6F);
            return particle;
        });
        event.registerSpriteSet(AetherIIParticleTypes.DRIPPING_DRIPSTONE_ALKAHEST.get(), spriteSet -> (particleType, level, x, y, z, xSpeed, ySpeed, zSpeed) -> {
            DripParticle particle = new DripHangParticle(level, x, y, z, AetherIIFluids.ALKAHEST.get(), AetherIIParticleTypes.FALLING_DRIPSTONE_ALKAHEST.get());
            particle.pickSprite(spriteSet);
            particle.setColor(0.65F, 0.9F, 0.6F);
            return particle;
        });
        event.registerSpriteSet(AetherIIParticleTypes.FALLING_DRIPSTONE_ALKAHEST.get(), spriteSet -> (particleType, level, x, y, z, xSpeed, ySpeed, zSpeed) -> {
            DripParticle particle = new DripstoneFallAndLandParticle(level, x, y, z, AetherIIFluids.ALKAHEST.get(), ParticleTypes.WHITE_SMOKE);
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
        event.registerSpriteSet(AetherIIParticleTypes.EFFECT_BUILDUP.get(), SpellParticle.MobEffectProvider::new);

        event.registerSpriteSet(AetherIIParticleTypes.ZEPHYR_SNOWFLAKE.get(), SnowflakeParticle.Provider::new);
        event.registerSpriteSet(AetherIIParticleTypes.TEMPEST_SMOKE.get(), TempestSmokeParticle.Provider::new);
        event.registerSpriteSet(AetherIIParticleTypes.MOA_HUNGRY.get(), HeartParticle.Provider::new);

        event.registerSpriteSet(AetherIIParticleTypes.LOCKED_BLOCK.get(), CopyBlockParticle.Provider::new);
        event.registerSpriteSet(AetherIIParticleTypes.BOSS_DOORWAY_BLOCK.get(), CopyBlockParticle.Provider::new);
        event.registerSpriteSet(AetherIIParticleTypes.TREASURE_DOORWAY_BLOCK.get(), CopyBlockParticle.Provider::new);
    }
    static class DripHangParticle extends DripParticle {
        private final ParticleOptions fallingParticle;

        DripHangParticle(ClientLevel p_106085_, double p_106086_, double p_106087_, double p_106088_, Fluid p_106089_, ParticleOptions p_106090_) {
            super(p_106085_, p_106086_, p_106087_, p_106088_, p_106089_);
            this.fallingParticle = p_106090_;
            this.gravity *= 0.02F;
            this.lifetime = 40;
        }

        @Override
        protected void preMoveUpdate() {
            if (this.lifetime-- <= 0) {
                this.remove();
                this.level.addParticle(this.fallingParticle, this.x, this.y, this.z, this.xd, this.yd, this.zd);
            }
        }

        @Override
        protected void postMoveUpdate() {
            this.xd *= 0.02;
            this.yd *= 0.02;
            this.zd *= 0.02;
        }
    }
    static class FallAndLandParticle extends FallingParticle {
        protected final ParticleOptions landParticle;

        FallAndLandParticle(ClientLevel p_106116_, double p_106117_, double p_106118_, double p_106119_, Fluid p_106120_, ParticleOptions p_106121_) {
            super(p_106116_, p_106117_, p_106118_, p_106119_, p_106120_);
            this.landParticle = p_106121_;
        }

        @Override
        protected void postMoveUpdate() {
            if (this.onGround) {
                this.remove();
                this.level.addParticle(this.landParticle, this.x, this.y, this.z, 0.0, 0.0, 0.0);
            }
        }
    }
    static class FallingParticle extends DripParticle {
        FallingParticle(ClientLevel p_106132_, double p_106133_, double p_106134_, double p_106135_, Fluid p_106136_) {
            this(p_106132_, p_106133_, p_106134_, p_106135_, p_106136_, (int)(64.0 / (Math.random() * 0.8 + 0.2)));
        }

        FallingParticle(ClientLevel p_172022_, double p_172023_, double p_172024_, double p_172025_, Fluid p_172026_, int p_172027_) {
            super(p_172022_, p_172023_, p_172024_, p_172025_, p_172026_);
            this.lifetime = p_172027_;
        }

        @Override
        protected void postMoveUpdate() {
            if (this.onGround) {
                this.remove();
            }
        }
    }
    static class DripstoneFallAndLandParticle extends FallAndLandParticle {
        DripstoneFallAndLandParticle(ClientLevel p_171930_, double p_171931_, double p_171932_, double p_171933_, Fluid p_171934_, ParticleOptions p_171935_) {
            super(p_171930_, p_171931_, p_171932_, p_171933_, p_171934_, p_171935_);
        }

        @Override
        protected void postMoveUpdate() {
            if (this.onGround) {
                this.remove();
                this.level.addParticle(this.landParticle, this.x, this.y, this.z, 0.0, 0.0, 0.0);
                SoundEvent soundevent = this.getType() == Fluids.LAVA ? SoundEvents.POINTED_DRIPSTONE_DRIP_LAVA : SoundEvents.POINTED_DRIPSTONE_DRIP_WATER;
                float f = Mth.randomBetween(this.random, 0.3F, 1.0F);
                this.level.playLocalSound(this.x, this.y, this.z, soundevent, SoundSource.BLOCKS, f, 1.0F, false);
            }
        }
    }
}
