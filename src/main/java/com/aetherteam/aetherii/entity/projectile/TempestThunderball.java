package com.aetherteam.aetherii.entity.projectile;

import com.aetherteam.aetherii.client.sound.AetherIISoundEvents;
import com.aetherteam.aetherii.data.resources.registries.AetherIIDamageTypes;
import com.aetherteam.aetherii.effect.AetherIIMobEffects;
import com.aetherteam.aetherii.entity.AetherIIEntityTypes;
import com.aetherteam.aetherii.entity.ElectricField;
import com.aetherteam.aetherii.entity.EntityUtil.AcceleratingProjectile;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;

public class TempestThunderball extends AbstractHurtingProjectile implements AcceleratingProjectile {
    private static final EntityDataAccessor<Long> ACCELERATION = SynchedEntityData.defineId(TempestThunderball.class, EntityDataSerializers.LONG);
    private int ticksInAir;

    @Override
    public EntityDataAccessor<Long> accelerationKey() {
        return ACCELERATION;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ACCELERATION, Double.doubleToLongBits(0.1D));
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        var owner = this.getOwner();
        return new ClientboundAddEntityPacket(this, owner == null ? 0 : owner.getId());
    }

    @Override
    public void recreateFromPacket(ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        this.setDeltaMovement(packet.getXa(), packet.getYa(), packet.getZa());
    }

    public TempestThunderball(EntityType<? extends TempestThunderball> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
    }

    public TempestThunderball(Level level, LivingEntity shooter, double accelX, double accelY, double accelZ) {
        super(AetherIIEntityTypes.TEMPEST_THUNDERBALL.get(), shooter, accelX, accelY, accelZ, level);
        this.setDeltaMovement(this.xPower, this.yPower, this.zPower);
        this.hasImpulse = true;
        this.setNoGravity(true);
    }

    /** 沿用伤害投射物更新流程，去除点燃处理 */
    @SuppressWarnings("deprecation")
    @Override
    public void tick() {
        if (!this.onGround()) {
            ++this.ticksInAir;
        }
        if (this.ticksInAir > 400) {
            if (!this.level().isClientSide()) {
                this.discard();
            }
        }
        if (this.level().isClientSide() || (this.getOwner() == null || this.getOwner().isAlive()) && this.level().hasChunkAt(this.blockPosition())) {
            HitResult hitResult = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
            if (hitResult.getType() != HitResult.Type.MISS && !ForgeEventFactory.onProjectileImpact(this, hitResult)) {
                this.onHit(hitResult);
            }

            this.checkInsideBlocks();
            Vec3 vec3 = this.getDeltaMovement();
            double d0 = this.getX() + vec3.x();
            double d1 = this.getY() + vec3.y();
            double d2 = this.getZ() + vec3.z();
            ProjectileUtil.rotateTowardsMovement(this, 0.2F);
            float f = this.getInertia();
            if (this.isInWater()) {
                this.discard();
            }

            this.setDeltaMovement(vec3.add(vec3.normalize().scale(this.getAcceleration())).scale(f));
            if (level().isClientSide()) {
                this.level().addParticle(this.getTrailParticle(), d0, d1, d2, 0.0, 0.0, 0.0);
                this.level().addParticle(this.getTrailParticle(), d0 - random.nextFloat(), d1 + random.nextFloat() - 0.1, d2 - random.nextFloat(), 0, 0, 0);
                this.level().addParticle(this.getTrailParticle(), d0 + random.nextFloat(), d1 + random.nextFloat() - 0.1, d2 + random.nextFloat(), 0, 0, 0);
                this.level().addParticle(this.getTrailParticle(), d0 + random.nextFloat(), d1 + random.nextFloat() - 0.1, d2 - random.nextFloat(), 0, 0, 0);
                this.level().addParticle(this.getTrailParticle(), d0 - random.nextFloat(), d1 + random.nextFloat() - 0.1, d2 + random.nextFloat(), 0, 0, 0);
            }
            this.setPos(d0, d1, d2);
        } else {
            this.discard();
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide()) {
            this.discard();
        }

        this.spawnElectricCircle(result.getLocation().x(), result.getLocation().z());
    }

    private void spawnElectricCircle(double x, double z) {
        this.level().explode(this, this.getX(), this.getY(), this.getZ(), 1.0F, false, Level.ExplosionInteraction.NONE);
        ElectricField electricCircle = new ElectricField(this.level(), x, this.getY(), z);

        electricCircle.setParticle(this.getTrailParticle());
        electricCircle.setOwner((LivingEntity) this.getOwner());
        electricCircle.setRadius(2.5F);
        electricCircle.setRadiusOnUse(-0.5F);
        electricCircle.setWaitTime(10);
        electricCircle.setDuration(80);

        electricCircle.addEffect(new MobEffectInstance(AetherIIMobEffects.ELECTRIC_SHOCK.get(), 1, 0, false, false, false));
        electricCircle.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 10, 1, false, false, false));

        this.level().addFreshEntity(electricCircle);
        electricCircle.playSound(AetherIISoundEvents.ENTITY_ELECTRIC_FIELD_CREATE.get());
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (!this.level().isClientSide()) {
            Entity entity = result.getEntity();
            if (entity instanceof LivingEntity livingEntity) {
                if (livingEntity.level() instanceof ServerLevel serverLevel) {
                    if (this.getOwner() instanceof LivingEntity livingOwner) {
                        livingEntity.hurt(AetherIIDamageTypes.indirectEntityDamageSource(livingEntity.level(), AetherIIDamageTypes.SHOCK, this, livingOwner), 3.0F);
                    } else {
                        livingEntity.hurt(AetherIIDamageTypes.damageSource(livingEntity.level(), AetherIIDamageTypes.SHOCK), 3.0F);
                    }
                }
            }
        }
    }

    /** 防止投射物着火 */
    @Override
    protected boolean shouldBurn() {
        return false;
    }

    @Override
    protected ParticleOptions getTrailParticle() {
        return ParticleTypes.ELECTRIC_SPARK;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag output) {
        super.addAdditionalSaveData(output);
        output.putDouble("acceleration_power", this.getAcceleration());
        output.putInt("TicksInAir", this.ticksInAir);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag input) {
        super.readAdditionalSaveData(input);
        this.ticksInAir = input.getInt("TicksInAir");
        this.setAcceleration(input.contains("acceleration_power", 99) ? input.getDouble("acceleration_power") : 0.1D);
    }
}
