package com.aetherteam.aetherii.entity.projectile;

import com.aetherteam.aetherii.attachment.AetherIIDataAttachments;
import com.aetherteam.aetherii.compat.forge.AetherIIAttachments;
import com.aetherteam.aetherii.entity.AetherIIEntityTypes;
import com.aetherteam.aetherii.item.AetherIIItems;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class LassoLoop extends ThrowableProjectile {
    private UUID leashHolderId;
    private static final EntityDataAccessor<Integer> HOLDER =
            SynchedEntityData.defineId(LassoLoop.class, EntityDataSerializers.INT);

    public LassoLoop(EntityType<? extends LassoLoop> entityType, Level level) {
        super(entityType, level);
    }

    public LassoLoop(Level level) {
        super(AetherIIEntityTypes.LASSO_LOOP.get(), level);
    }

    public LassoLoop(Level level, LivingEntity owner) {
        super(AetherIIEntityTypes.LASSO_LOOP.get(), owner.getX(), owner.getEyeY() - 0.1F, owner.getZ(), level);
        this.setOwner(owner);
    }

    public LassoLoop(Level level, double x, double y, double z) {
        super(AetherIIEntityTypes.LASSO_LOOP.get(), x, y, z, level);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(HOLDER, 0);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 3) {
            ParticleOptions particleoptions = new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(AetherIIItems.BRETTL_LASSO.get()));
            for (int i = 0; i < 8; ++i) {
                this.level().addParticle(particleoptions, this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
            }
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        Entity entity = result.getEntity();
        if (this.getOwner() instanceof Player player && entity != player) {
            if (entity.isAlive() && entity instanceof Mob leashable) {
                if (!(leashable.getLeashHolder() instanceof Player)) {
                    if (!this.level().isClientSide() && leashable.canBeLeashed(player) && !leashable.isLeashed()) {
                        leashable.setLeashedTo(player, true);
                        AetherIIAttachments.set(entity, AetherIIDataAttachments.LASSO_CONNECTION, true);
                        this.playSound(SoundEvents.LEASH_KNOT_PLACE);
                    }
                }
            }
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide()) {
            this.level().broadcastEntityEvent(this, (byte) 3);
            this.discard();
        }
    }

    public void setLeashedTo(Entity holder, boolean sync) {
        this.leashHolderId = holder.getUUID();
        this.entityData.set(HOLDER, holder.getId());
    }

    @Nullable
    public Entity getLeashHolder() {
        int id = this.entityData.get(HOLDER);
        if (this.level() instanceof ServerLevel server && this.leashHolderId != null) {
            Entity holder = server.getEntity(this.leashHolderId);
            if (holder != null && id != holder.getId()) this.entityData.set(HOLDER, holder.getId());
            return holder;
        }
        return id == 0 ? null : this.level().getEntity(id);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide || this.isRemoved() || this.leashHolderId == null) return;
        Entity holder = this.getLeashHolder();
        if (holder == null ? this.tickCount > 100 : !holder.isAlive() || this.distanceTo(holder) > 10.0F) {
            this.discard();
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag output) {
        super.addAdditionalSaveData(output);
        if (this.leashHolderId != null) {
            CompoundTag leash = new CompoundTag();
            leash.putUUID("UUID", this.leashHolderId);
            output.put("Leash", leash);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag input) {
        super.readAdditionalSaveData(input);
        CompoundTag leash = input.getCompound("Leash");
        this.leashHolderId = leash.hasUUID("UUID") ? leash.getUUID("UUID") : null;
    }
}
