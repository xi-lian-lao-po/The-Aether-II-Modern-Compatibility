package com.aetherteam.aetherii.entity.passive;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.AetherIITags;
import com.aetherteam.aetherii.advancement.trigger.AetherIIAdvancementTriggers;
import com.aetherteam.aetherii.api.entity.CustomPickItemEntity;
import com.aetherteam.aetherii.client.particle.AetherIIParticleTypes;
import com.aetherteam.aetherii.client.sound.AetherIISoundEvents;
import com.aetherteam.aetherii.compat.forge.AetherIIItemData;
import com.aetherteam.aetherii.compat.forge.CompatCodecs;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;
import com.aetherteam.aetherii.effect.AetherIIMobEffects;
import com.aetherteam.aetherii.entity.AetherIIEntityTypes;
import com.aetherteam.aetherii.entity.EntityItemComponents;
import com.aetherteam.aetherii.entity.EntityUtil;
import com.aetherteam.aetherii.entity.ai.brain.MoaAi;
import com.aetherteam.aetherii.entity.ai.navigator.FallPathNavigation;
import com.aetherteam.aetherii.entity.attributes.AetherIIAttributes;
import com.aetherteam.aetherii.inventory.menu.GuidebookEquipmentMenu;
import com.aetherteam.aetherii.item.AetherIIItems;
import com.aetherteam.aetherii.item.components.MoaEggType;
import com.aetherteam.aetherii.item.components.MoaVariant;
import com.aetherteam.aetherii.item.miscellaneous.MoaFeedItem;
import com.aetherteam.aetherii.item.miscellaneous.MoaSaddlebagItem;
import com.mojang.serialization.Codec;
import net.minecraft.Util;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.*;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.*;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerListener;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.common.ToolActions;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Contract;

import java.util.*;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.Predicate;
import java.util.stream.Stream;
import javax.annotation.Nullable;

public class Moa extends MountableAetherAnimal implements ContainerListener, HasCustomInventoryScreen, OwnableEntity, CustomPickItemEntity, PlayerRideableJumping {
    protected static final EntityDataAccessor<Optional<UUID>> DATA_MOA_REFERENCE = SynchedEntityData.defineId(Moa.class, EntityDataSerializers.OPTIONAL_UUID);
    protected static final EntityDataAccessor<Integer> DATA_FEATHER_SHAPE = SynchedEntityData.defineId(Moa.class, EntityDataSerializers.INT);
    protected static final EntityDataAccessor<Integer> DATA_KERATIN_COLOR = SynchedEntityData.defineId(Moa.class, EntityDataSerializers.INT);
    protected static final EntityDataAccessor<Integer> DATA_EYE_COLOR = SynchedEntityData.defineId(Moa.class, EntityDataSerializers.INT);
    protected static final EntityDataAccessor<Integer> DATA_FEATHER_COLOR = SynchedEntityData.defineId(Moa.class, EntityDataSerializers.INT);

    protected static final EntityDataAccessor<Boolean> DATA_HUNGRY = SynchedEntityData.defineId(Moa.class, EntityDataSerializers.BOOLEAN);
    protected static final EntityDataAccessor<Integer> DATA_AMOUNT_FED_POINT = SynchedEntityData.defineId(Moa.class, EntityDataSerializers.INT);
    protected static final EntityDataAccessor<Boolean> DATA_PLAYER_GROWN = SynchedEntityData.defineId(Moa.class, EntityDataSerializers.BOOLEAN);
    protected static final EntityDataAccessor<Integer> DATA_SHEARING_TIME = SynchedEntityData.defineId(Moa.class, EntityDataSerializers.INT);

    protected static final EntityDataAccessor<Optional<UUID>> DATA_RIDER_REFERENCE = SynchedEntityData.defineId(Moa.class, EntityDataSerializers.OPTIONAL_UUID);
    protected static final EntityDataAccessor<Optional<UUID>> DATA_LAST_RIDER_REFERENCE = SynchedEntityData.defineId(Moa.class, EntityDataSerializers.OPTIONAL_UUID);
    protected static final EntityDataAccessor<Integer> DATA_REMAINING_STAMINA = SynchedEntityData.defineId(Moa.class, EntityDataSerializers.INT);
    protected static final EntityDataAccessor<Boolean> DATA_SITTING = SynchedEntityData.defineId(Moa.class, EntityDataSerializers.BOOLEAN);
    protected static final EntityDataAccessor<Optional<UUID>> DATA_FOLLOWING_ID = SynchedEntityData.defineId(Moa.class, EntityDataSerializers.OPTIONAL_UUID);

    private static final EntityDataAccessor<ItemStack> DATA_SADDLE = SynchedEntityData.defineId(Moa.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<Boolean> DATA_GLIDING = SynchedEntityData.defineId(Moa.class, EntityDataSerializers.BOOLEAN);
    protected static final EntityDataAccessor<ItemStack> DATA_SADDLEBAG = SynchedEntityData.defineId(Moa.class, EntityDataSerializers.ITEM_STACK);

    protected static final EntityDataAccessor<OptionalInt> DATA_SPECIAL_VARIANT = SynchedEntityData.defineId(Moa.class, EntityDataSerializers.OPTIONAL_UNSIGNED_INT);
    private static final int MOA_FEEDING_TICK = 8000;

    private SimpleContainer inventory;

    private int jumpCooldown;
    private int flapCooldown;
    private int staminaHealCooldown;

    private float flap;
    private float flapO;

    private int flyTick;
    private int hungryTick;
    private int feedingTimeCount;
    private int feedingCooldown;

    private float playerJumpPendingScale;

    private int eggTime = this.getEggTime();

    public Moa(EntityType<? extends Moa> type, Level level) {
        super(type, level);
        this.setPathfindingMalus(BlockPathTypes.DAMAGE_FIRE, -1.0F);
        this.setPathfindingMalus(BlockPathTypes.POWDER_SNOW, -1.0F);
        this.setPathfindingMalus(BlockPathTypes.DANGER_POWDER_SNOW, -1.0F);
        this.setPathfindingMalus(BlockPathTypes.DAMAGE_OTHER, -1.0F);
        this.setPathfindingMalus(BlockPathTypes.LAVA, -1.0F);
        this.createInventory();
        this.setFeedingCooldown();
        this.hungryTick = MOA_FEEDING_TICK;
    }

    public static AttributeSupplier.Builder createMobAttributes() {
        return Animal.createMobAttributes()
                .add(Attributes.MOVEMENT_SPEED, 0.5)
                .add(ForgeMod.STEP_HEIGHT_ADDITION.get(), 1.0D - 0.6F)
                .add(Attributes.FOLLOW_RANGE, 6.0)
                .add(Attributes.ATTACK_DAMAGE, 2.0)
                .add(Attributes.ATTACK_KNOCKBACK, 2.0)
                .add(AetherIIAttributes.MOA_STRENGTH.get())
                .add(AetherIIAttributes.MOA_STAMINA.get())
                .add(AetherIIAttributes.MOA_SPEED.get());
    }

    /** 初始化新生成的恐鸟。 */
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData spawnData, CompoundTag spawnTag) {
        this.generateMoaReference(); // 此版本不再传入标签参数

        if (reason != MobSpawnType.NATURAL) {
            this.setKeratinColor(KeratinColor.getRandom(this.getRandom(), false));
            this.setEyeColor(EyeColor.getRandom(this.getRandom(), false));
            this.setFeatherColor(FeatherColor.getRandom(this.getRandom(), false));
            this.setFeatherShape(FeatherShape.getRandom(this.getRandom(), false));
        }
        if (spawnData == null) { // 群体生成时排除幼年恐鸟
            spawnData = new AgeableMob.AgeableMobGroupData(false);
        }
        if (reason == MobSpawnType.STRUCTURE) {
            // 在巢穴生成时记录家园
            MoaAi.initMoaHomeMemories(this, this.random);
        }
        return super.finalizeSpawn(level, difficulty, reason, spawnData, spawnTag);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_MOA_REFERENCE, Optional.empty());
        this.entityData.define(DATA_FEATHER_SHAPE, FeatherShape.DEFAULT.id());
        this.entityData.define(DATA_KERATIN_COLOR, KeratinColor.DEFAULT.id());
        this.entityData.define(DATA_EYE_COLOR, EyeColor.DEFAULT.id());
        this.entityData.define(DATA_FEATHER_COLOR, FeatherColor.DEFAULT.id());
        this.entityData.define(DATA_RIDER_REFERENCE, Optional.empty());
        this.entityData.define(DATA_LAST_RIDER_REFERENCE, Optional.empty());
        this.entityData.define(DATA_REMAINING_STAMINA, 0);
        this.entityData.define(DATA_HUNGRY, false);
        this.entityData.define(DATA_AMOUNT_FED_POINT, 0);
        this.entityData.define(DATA_PLAYER_GROWN, false);
        this.entityData.define(DATA_SHEARING_TIME, 0);
        this.entityData.define(DATA_SITTING, false);
        this.entityData.define(DATA_FOLLOWING_ID, Optional.empty());
        this.entityData.define(DATA_SADDLE, ItemStack.EMPTY);
        this.entityData.define(DATA_GLIDING, false);
        this.entityData.define(DATA_SADDLEBAG, ItemStack.EMPTY);
        this.entityData.define(DATA_SPECIAL_VARIANT, OptionalInt.empty());
    }

    /** 刷新恐鸟碰撞箱 */
    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> dataAccessor) {
        if (DATA_SITTING.equals(dataAccessor)) {
            this.refreshDimensions();
        }
        super.onSyncedDataUpdated(dataAccessor);
    }

    @Override
    protected Brain<Moa> makeBrain(com.mojang.serialization.Dynamic<?> packedBrain) {
        return MoaAi.configure(MoaAi.BRAIN_PROVIDER.makeBrain(packedBrain));
    }

    @SuppressWarnings("unchecked")
    @Override
    public Brain<Moa> getBrain() {
        return (Brain<Moa>) super.getBrain();
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new FallPathNavigation(this, level);
    }

    public void createInventory() {
        SimpleContainer simplecontainer = this.inventory;
        this.inventory = new SimpleContainer(this.getInventorySize());
        this.inventory.addListener(container -> this.syncToClients());
        if (simplecontainer != null) {
            int i = Math.min(simplecontainer.getContainerSize(), this.inventory.getContainerSize());

            for (int j = 0; j < i; ++j) {
                ItemStack itemstack = simplecontainer.getItem(j);
                if (!itemstack.isEmpty()) {
                    this.inventory.setItem(j, itemstack.copy());
                }
            }
        }

        this.syncToClients();
    }

    @Override
    public void slotChanged(AbstractContainerMenu abstractContainerMenu, int i, ItemStack itemStack) {
        this.syncToClients();
    }

    @Override
    public void dataChanged(AbstractContainerMenu abstractContainerMenu, int i, int i1) {
        this.syncToClients();
    }

    @Override
    protected void customServerAiStep() {
        ServerLevel serverLevel = (ServerLevel) this.level();
        ProfilerFiller profiler = this.level().getProfiler();
        profiler.push("kirridBrain");
        this.getBrain().tick(serverLevel, this);
        profiler.pop();
        profiler.push("kirridActivityUpdate");
        MoaAi.updateActivity(this);
        profiler.pop();
    }

    @Override
    public boolean hurt(DamageSource pSource, float pAmount) {
        if (!(this.level() instanceof ServerLevel serverLevel)) return false;
        boolean flag = super.hurt(pSource, pAmount);
        if (this.level().isClientSide()) {
            return false;
        } else {
            if (flag && pSource.getEntity() instanceof LivingEntity) {
                MoaAi.maybeRetaliate(serverLevel, this, (LivingEntity) pSource.getEntity());
            }

            return flag;
        }
    }

    /** 更新翅膀动画 */
    @Override
    public void aiStep() {
        this.updateFallFlying();
        super.aiStep();

    }

    @Override
    public boolean isFallFlying() {
        return this.entityData.get(DATA_GLIDING);
    }

    protected void updateFallFlying() {
        this.checkSlowFallDistance();
        if (!this.canGlide()) {
            this.entityData.set(DATA_GLIDING, false);
        }
    }

    public boolean tryToStartFallFlying() {
        if (!this.isFallFlying() && this.canGlide() && !this.isInWater()) {
            this.startFallFlying();
            return true;
        } else {
            return false;
        }
    }

    public void changeFlyMode() {
        if (!this.isFallFlying()) {
            this.tryToStartFallFlying();
        } else {
            this.stopFallFlying();
        }
        this.playSound(AetherIISoundEvents.ENTITY_MOA_FLAP.get());
    }

    public void startFallFlying() {
        this.entityData.set(DATA_GLIDING, true);
    }

    public void stopFallFlying() {
        this.entityData.set(DATA_GLIDING, false);
    }

    protected boolean canGlide() {
        return !this.onGround() && this.isPlayerGrown() && this.getControllingPassenger() instanceof Player;
    }

    /** 更新恐鸟行为 */
    @Override
    public void tick() {
        super.tick();

        if (!this.onGround()) {
            if (++this.flyTick > 40) {
                if (this.getControllingPassenger() != null && this.getControllingPassenger().isSprinting()) {
                    this.getControllingPassenger().setSprinting(false);
                }
            }
        } else {
            this.flyTick = 0;
        }

        AttributeInstance gravity = this.getAttribute(ForgeMod.ENTITY_GRAVITY.get());
        if (gravity != null) {
            if (!this.isFallFlying() && (!this.isVehicle() || this.fallDistance > 3.0)) {
                double max = this.isVehicle() ? -0.04 : -0.1;
                double fallSpeed = Math.min(gravity.getValue() * -0.5, max); // 限制受重力影响时的最低下落速度
                if (this.getDeltaMovement().y() < fallSpeed && !this.playerTriedToCrouch()) {
                    this.setDeltaMovement(this.getDeltaMovement().x(), fallSpeed, this.getDeltaMovement().z());
                    this.hasImpulse = true;
                    this.setEntityOnGround(false);
                }
            }
        }
        if (this.getRemainingStamina() < this.getMaxStamina()) {
            if (this.getStaminaHealCooldown() > 0) {
                int heal = this.onGround() ? 12 : 1;
                this.setStaminaHealCooldown(this.getStaminaHealCooldown() - heal);
            } else {
                this.setRemainingStamina(this.getRemainingStamina() + 1);
                this.setStaminaHealCooldown(300);
            }
        }
        if (this.getJumpCooldown() > 0) { // 重置跳跃状态
            this.setJumpCooldown(this.getJumpCooldown() - 1);

        } else if (this.getJumpCooldown() == 0) {
            this.setMountJumping(false);
        }

        // 处理产卵
        if (!this.level().isClientSide() && this.isAlive()) {
            if (this.getRandom().nextInt(900) == 0 && this.deathTime == 0) {
                this.heal(1.0F);
            }

        }

        // 更新幼鸟饥饿状态
        if (this.isBaby()) {
            if (!this.isHungry()) {
                if (!this.level().isClientSide()) {
                    if (--this.feedingCooldown <= 0) {
                        this.hungryTick = MOA_FEEDING_TICK;
                        this.setHungry(true);
                    }
                }
            } else {

                if (this.hungryTick > MOA_FEEDING_TICK / 2) {
                    if (this.getRandom().nextInt(10) == 0) {

                        this.level().broadcastEntityEvent(this, (byte) 42);
                    }
                } else {
                    if (this.getRandom().nextInt(10) == 0) {
                        this.level().broadcastEntityEvent(this, (byte) 13);

                    }
                }
                if (this.hungryTick > 0) {
                    this.hungryTick--;
                } else {
                    // 错过喂食时机
                    this.setHungry(false);
                    this.feedingTimeCount++;
                    this.setFeedingCooldown();
                    switch (this.feedingTimeCount) {
                        case 0 -> this.setAge(-24000);
                        case 1 -> this.setAge(-16000);
                        case 2 -> this.setAge(-8000);
                        case 3 -> this.setBaby(false);
                    }
                    if (this.feedingTimeCount > 3 && !this.isBaby()) {
                        this.setBaby(false);
                    }
                    this.hungryTick = MOA_FEEDING_TICK;

                    if (!this.level().isClientSide()) {
                        this.level().broadcastEntityEvent(this, (byte) 13);
                    }
                }
            }
        } else {
            this.setHungry(false);
            this.setAmountFed(0);
        }

        // 追踪骑手
        if (this.getControllingPassenger() instanceof Player player) {
            if (this.getRider() == null) {
                this.setRider(player.getUUID());
            }

        } else {
            if (this.getRider() != null) {
                this.setRider(null);
            }

        }

        // 更新振翅音效冷却
        if (this.getFlapCooldown() > 0) {
            this.setFlapCooldown(this.getFlapCooldown() - 1);
        } else if (this.getFlapCooldown() == 0) {
            if (!this.onGround()) {
                this.level().playSound(null, this, AetherIISoundEvents.ENTITY_MOA_FLAP.get(), SoundSource.NEUTRAL, 0.15F, Mth.clamp(this.getRandom().nextFloat(), 0.7F, 1.0F) + Mth.clamp(this.getRandom().nextFloat(), 0.0F, 0.3F));
                this.setFlapCooldown(15);
            }
        }

        if (this.level().isClientSide()) {
            this.flapO = this.flap;
            if (!this.onGround()) {
                this.flap = Mth.clamp(this.flap + 0.2F, 0, 1F);
            } else {
                this.flap = Mth.clamp(this.flap - 0.2F, 0, 1F);
            }
        }

        if (!this.level().isClientSide() && this.getShearingTime() > 0) {
            this.setShearingTime(this.getShearingTime() - 1);
        }
    }

    protected void addParticlesAroundSelf(ParticleOptions particleOption) {
        for (int i = 0; i < 6; i++) {
            double d0 = this.random.nextGaussian() * 0.02;
            double d1 = this.random.nextGaussian() * 0.02;
            double d2 = this.random.nextGaussian() * 0.02;
            this.level().addParticle(particleOption, this.getRandomX(1.0), this.getRandomY() + 1.0, this.getRandomZ(1.0), d0, d1, d2);
        }
    }

    @Override
    public void handleEntityEvent(byte p_35391_) {
        if (p_35391_ == 13) {
            this.level().addParticle(ParticleTypes.ANGRY_VILLAGER, this.getX() + (this.getRandom().nextDouble() - 0.5) * this.getBbWidth(), this.getY() + 1, this.getZ() + (this.getRandom().nextDouble() - 0.5) * this.getBbWidth(), 0.0, 0.0, 0.0);
        } else if (p_35391_ == 42) {
            this.level().addParticle(AetherIIParticleTypes.MOA_HUNGRY.get(), this.getX() + (this.getRandom().nextDouble() - 0.5) * this.getBbWidth(), this.getY() + 1, this.getZ() + (this.getRandom().nextDouble() - 0.5) * this.getBbWidth(), 0.0, 0.0, 0.0);
        } else {
            super.handleEntityEvent(p_35391_);
        }
    }

    private void setFeedingCooldown() {
        this.feedingCooldown = 2400 + this.random.nextInt(2400);
    }

    @Override
    public boolean isAlliedTo(Entity entity) {
        if (this.isPlayerGrown()) {
            LivingEntity rootOwner = this.getOwner();
            if (entity == rootOwner) {
                return true;
            }

            if (rootOwner != null) {
                return rootOwner.isAlliedTo(entity);
            }
        }
        return super.isAlliedTo(entity);
    }

    public void die(DamageSource cause) {
        Component deathMessage = this.getCombatTracker().getDeathMessage();
        super.die(cause);
        if (this.dead && this.level() instanceof ServerLevel serverlevel) {
            if (serverlevel.getGameRules().getBoolean(GameRules.RULE_SHOWDEATHMESSAGES)) {
                LivingEntity owner = this.getOwner();
                if (owner instanceof ServerPlayer serverplayer) {
                    serverplayer.sendSystemMessage(deathMessage);
                }
            }
        }
    }

    public float getFlyAmount(float pPartialTicks) {
        return Mth.lerp(pPartialTicks, this.flapO, this.flap);
    }

    /** 骑乘时记录骑手和恐鸟外观 */
    @Override
    protected void addPassenger(Entity passenger) {
        if (passenger instanceof Player player) {
            this.generateMoaReference();
            if (this.getLastRider() == null || !this.getLastRider().equals(player.getUUID())) {
                this.setLastRider(player.getUUID());
            }
        }
        super.addPassenger(passenger);
    }

    /** 处理移动和实体转向 */

    /** 跳跃时更新冷却、耐力和粒子 */
    @Override
    protected void tickRidden(Player controller, Vec3 riddenInput) {
        super.tickRidden(controller, riddenInput);
        if (this.isControlledByLocalInstance()) {
            if (this.playerJumpPendingScale > 0.0F && !this.jumping) {
                this.executeRidersJump(this.playerJumpPendingScale, riddenInput);
            }
            this.playerJumpPendingScale = 0.0F;
            this.checkSlowFallDistance();
        }
    }

    @Override
    public void onPlayerJump(int jumpAmount) {
        if (jumpAmount < 0) {
            jumpAmount = 0;
        }
        this.playerJumpPendingScale = jumpAmount >= 90 ? 1.0F : 0.4F + 0.4F * Math.max(0, jumpAmount) / 90.0F;

        if (!this.onGround()) {
            this.setStaminaHealCooldown(300);
            this.setRemainingStamina(this.getRemainingStamina() - 1);
        }

        this.setJumpCooldown(10);
        if (!this.onGround()) {
            this.spawnExplosionParticle();
            if (this.getControllingPassenger() instanceof Player && this.isFallFlying()) {
                Vec3 vec31 = this.getLookAngle();
                Vec3 vec32 = this.getDeltaMovement();
                this.setDeltaMovement(vec32.add(vec31.x * 0.1D + (vec31.x * 1.5D - vec32.x) * 0.5D, vec31.y * 0.1D + (vec31.y * 1.5D - vec32.y) * 0.5D, vec31.z * 0.1D + (vec31.z * 1.5D - vec32.z) * 0.5D).scale(0.9));
            }
        }
        this.setFlapCooldown(0); // 触发骑乘时的振翅音效
    }

    @Override
    public void handleStartJump(int jumpScale) {

    }

    @Override
    public void handleStopJump() {

    }

    @Override
    public Vec3 getLookAngle() {
        if (this.getControllingPassenger() instanceof Player player) {
            return player.getLookAngle();
        }
        return super.getLookAngle();
    }

    /** 处理恐鸟交互 */
    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);
        if (itemStack.is(AetherIIItems.MOA_SADDLE.get()) && this.isSaddleable() && !this.isSaddled()) {
            if (!this.level().isClientSide()) {
                this.inventory.setItem(0, itemStack.copyWithCount(1));
                if (!player.getAbilities().instabuild) itemStack.shrink(1);
                this.playSound(AetherIISoundEvents.ENTITY_MOA_SADDLE.get());
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide());
        }
        if (itemStack.is(AetherIIItems.MOA_EGG.get())) {
            if (!this.level().isClientSide()) {
                if (player.getAbilities().instabuild) {
                    MoaEggType type = AetherIIItemData.get(itemStack, EntityItemComponents.MOA_EGG_TYPE);
                    if (type != null) {
                        Moa moa = AetherIIEntityTypes.MOA.get().create(this.level());
                        if (moa != null) {
                            Vec3 vec3 = this.blockPosition().getCenter();
                            moa.setBaby(false);
                            moa.setPlayerGrown(true);
                            moa.setKeratinColor(type.keratinColor());
                            moa.setEyeColor(type.eyeColor());
                            moa.setFeatherColor(type.featherColor());
                            moa.setFeatherShape(type.featherShape());
                            moa.moveTo(vec3.x(), vec3.y(), vec3.z(), Mth.wrapDegrees(this.getRandom().nextFloat() * 360.0F), 0.0F);
                            this.level().addFreshEntity(moa);
                            return InteractionResult.SUCCESS;
                        }
                    }
                }
            }
        } else if (itemStack.canPerformAction(ToolActions.SHEARS_HARVEST) && !this.isBaby() && this.isPlayerGrown() && this.getShearingTime() == 0) {
            if (this.level() instanceof ServerLevel serverLevel) {
                ItemStack featherStack = new ItemStack(AetherIIItems.MOA_FEATHER.get(), 4);
                FeatherColor featherColor = this.getFeatherColor();
                var specialVariantOpt = this.getSpecialVariant();
                if (specialVariantOpt.isPresent()) {
                    var specialVariant = specialVariantOpt.get();
                    featherColor = specialVariant.getFeatherColor(this);
                    specialVariant.addDataToFeatherItem(featherStack);
                }
                AetherIIItemData.set(featherStack, EntityItemComponents.FEATHER_COLOR, featherColor);
                this.spawnAtLocation(featherStack);
                this.gameEvent(GameEvent.ENTITY_INTERACT);
                this.playSound(SoundEvents.SHEEP_SHEAR);
                this.setShearingTime(this.getRandom().nextInt(2000));
            }
            itemStack.hurtAndBreak(32, player, p -> p.broadcastBreakEvent(hand));
            return InteractionResult.SUCCESS;
        } else {
            if (this.isPlayerGrown() && player.isShiftKeyDown() && !this.isBaby()) {

                if (!this.level().isClientSide()) {
                    this.openMenu(player);
                }
                return InteractionResult.SUCCESS;
            } else if (this.isPlayerGrown() && !this.isBaby() && this.isSaddled() && !this.isVehicle() && !player.isSecondaryUseActive()) {
                this.doPlayerRide(player);
                return InteractionResult.SUCCESS;
            } else if (!this.level().isClientSide() && this.isPlayerGrown() && this.isBaby() && this.isHungry() && this.feedingTimeCount < 3 && itemStack.is(AetherIITags.Items.MOA_FOOD)) { // 喂食饥饿幼鸟
                if (!player.getAbilities().instabuild) {
                    itemStack.shrink(1);
                }
                if (this.hungryTick > MOA_FEEDING_TICK / 2) {
                    this.setAmountFed(this.getAmountFed() + 2);
                } else {
                    // 降低额外奖励
                    this.setAmountFed(this.getAmountFed() + 1);
                }
                this.feedingTimeCount++;
                switch (this.feedingTimeCount) {
                    case 0 -> this.setAge(-24000);
                    case 1 -> this.setAge(-16000);
                    case 2 -> this.setAge(-8000);
                    case 3 -> this.setBaby(false);
                }
                this.setFeedingCooldown();
                if (this.feedingTimeCount > 3 && !this.isBaby()) {
                    this.setBaby(false);
                }
                this.setHungry(false);

                return InteractionResult.CONSUME;
            } else if (this.isPlayerGrown() && !this.isBaby() && this.getHealth() < this.getMaxHealth() && itemStack.is(AetherIITags.Items.MOA_FOOD)) { // 治疗已驯服恐鸟
                if (!player.getAbilities().instabuild) {
                    itemStack.shrink(1);
                }
                this.heal(5.0F);
                if (player instanceof ServerPlayer serverPlayer) {
                    AetherIIAdvancementTriggers.FEED_MOA.get().trigger(serverPlayer, itemStack, this);
                }
                return InteractionResult.SUCCESS;
            }
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public void openCustomInventoryScreen(Player player) {
        if (!this.level().isClientSide() && (!this.isVehicle() || this.hasPassenger(player)) && this.isPlayerGrown()) {
            this.openMenu(player);
        }
    }

    private void openMenu(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            NetworkHooks.openScreen(serverPlayer, new SimpleMenuProvider(
                    (id, inventory, user) -> new GuidebookEquipmentMenu(id, inventory, this),
                    Component.translatable("gui.aether_ii.guidebook.equipment.title")), buffer -> buffer.writeInt(this.getId()));
        }
    }

    @Override
    protected void dropEquipment() {
        super.dropEquipment();
        if (this.getInventory() != null) {
            for (int i = 0; i < this.getInventory().getContainerSize(); i++) {
                ItemStack itemstack = this.inventory.getItem(i);
                if (!itemstack.isEmpty() && !EnchantmentHelper.hasVanishingCurse(itemstack)) {
                    this.spawnAtLocation(itemstack);
                }
            }
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        if (this.getFirstPassenger() instanceof Player player) {
            if (player.containerMenu instanceof GuidebookEquipmentMenu) {
                player.closeContainer();
            }
        }
        super.remove(reason);
    }

    public void spawnExplosionParticle() {
        for (int i = 0; i < 20; ++i) {
            EntityUtil.spawnMovementExplosionParticles(this);
        }
    }

    /** 生成用于追踪外观的恐鸟唯一标识 */
    public void generateMoaReference() {
        if (this.getMoaReference() == null) {
            this.setMoaReference(UUID.randomUUID());
        }
    }

    /** 恐鸟唯一标识 */
    @Nullable
    public UUID getMoaReference() {
        return this.getEntityData().get(DATA_MOA_REFERENCE).orElse(null);
    }

    /** 设置恐鸟唯一标识 */
    private void setMoaReference(@Nullable UUID reference) {
        this.getEntityData().set(DATA_MOA_REFERENCE, Optional.ofNullable(reference));
    }

    public FeatherShape getFeatherShape() {
        return FeatherShape.BY_ID.apply(this.entityData.get(DATA_FEATHER_SHAPE));
    }

    public void setFeatherShape(FeatherShape shape) {
        this.entityData.set(DATA_FEATHER_SHAPE, shape.id);
    }

    public KeratinColor getKeratinColor() {
        return KeratinColor.BY_ID.apply(this.entityData.get(DATA_KERATIN_COLOR));
    }

    public void setKeratinColor(KeratinColor color) {
        this.entityData.set(DATA_KERATIN_COLOR, color.id);
    }

    public EyeColor getEyeColor() {
        return EyeColor.BY_ID.apply(this.entityData.get(DATA_EYE_COLOR));
    }

    public void setEyeColor(EyeColor color) {
        this.entityData.set(DATA_EYE_COLOR, color.id);
    }

    public FeatherColor getFeatherColor() {
        return FeatherColor.BY_ID.apply(this.entityData.get(DATA_FEATHER_COLOR));
    }

    public void setFeatherColor(FeatherColor color) {
        this.entityData.set(DATA_FEATHER_COLOR, color.id);
    }

    public void calculatePotentialStats() {
        if (this.getAmountFed() != 4 || this.getAmountFed() != 5) {
            if (this.getAmountFed() == 0) {
                this.getAttribute(AetherIIAttributes.MOA_STAMINA.get()).setBaseValue(this.getAttributeBaseValue(AetherIIAttributes.MOA_STAMINA.get()) - 4);
                this.getAttribute(AetherIIAttributes.MOA_SPEED.get()).setBaseValue(this.getAttributeBaseValue(AetherIIAttributes.MOA_SPEED.get()) - 4);
                this.getAttribute(AetherIIAttributes.MOA_STRENGTH.get()).setBaseValue(this.getAttributeBaseValue(AetherIIAttributes.MOA_STRENGTH.get()) - 4);

            } else if (this.getAmountFed() == 1 && this.getAmountFed() == 2) {
                this.getAttribute(AetherIIAttributes.MOA_STAMINA.get()).setBaseValue(this.getAttributeBaseValue(AetherIIAttributes.MOA_STAMINA.get()) - 2);
                this.getAttribute(AetherIIAttributes.MOA_SPEED.get()).setBaseValue(this.getAttributeBaseValue(AetherIIAttributes.MOA_SPEED.get()) - 2);
                this.getAttribute(AetherIIAttributes.MOA_STRENGTH.get()).setBaseValue(this.getAttributeBaseValue(AetherIIAttributes.MOA_STRENGTH.get()) - 2);
            } else if (this.getAmountFed() == 3) {
                this.getAttribute(AetherIIAttributes.MOA_STAMINA.get()).setBaseValue(this.getAttributeBaseValue(AetherIIAttributes.MOA_STAMINA.get()) - 1);
                this.getAttribute(AetherIIAttributes.MOA_SPEED.get()).setBaseValue(this.getAttributeBaseValue(AetherIIAttributes.MOA_SPEED.get()) - 1);
                this.getAttribute(AetherIIAttributes.MOA_STRENGTH.get()).setBaseValue(this.getAttributeBaseValue(AetherIIAttributes.MOA_STRENGTH.get()) - 1);
            } else {
                this.getAttribute(AetherIIAttributes.MOA_STAMINA.get()).setBaseValue(this.getAttributeBaseValue(AetherIIAttributes.MOA_STAMINA.get()) + 1);
                this.getAttribute(AetherIIAttributes.MOA_SPEED.get()).setBaseValue(this.getAttributeBaseValue(AetherIIAttributes.MOA_SPEED.get()) + 1);
                this.getAttribute(AetherIIAttributes.MOA_STRENGTH.get()).setBaseValue(this.getAttributeBaseValue(AetherIIAttributes.MOA_STRENGTH.get()) + 1);
            }
        }
    }

    /** 当前骑手标识 */
    @Nullable
    public UUID getRider() {
        return this.getEntityData().get(DATA_RIDER_REFERENCE).orElse(null);
    }

    /** 设置当前骑手 */
    public void setRider(@Nullable UUID reference) {
        this.getEntityData().set(DATA_RIDER_REFERENCE, Optional.ofNullable(reference));
    }

    /** 最近骑手标识，含当前骑手 */
    @Nullable
    public UUID getLastRider() {
        return this.getEntityData().get(DATA_LAST_RIDER_REFERENCE).orElse(null);
    }

    /** 记录最近骑手 */
    public void setLastRider(@Nullable UUID reference) {
        this.getEntityData().set(DATA_LAST_RIDER_REFERENCE, Optional.ofNullable(reference));
    }

    /** 记录最近骑手 */
    public void setLastRider(@Nullable LivingEntity lastRider) {
        this.getEntityData().set(DATA_LAST_RIDER_REFERENCE, Optional.ofNullable(lastRider).map(LivingEntity::getUUID));
    }

    /** 剩余耐力 */
    public int getRemainingStamina() {
        return this.getEntityData().get(DATA_REMAINING_STAMINA);
    }

    /** 设置剩余耐力 */
    public void setRemainingStamina(int remainingStamina) {
        this.getEntityData().set(DATA_REMAINING_STAMINA, remainingStamina);
    }

    /** 是否饥饿 */
    public boolean isHungry() {
        return this.getEntityData().get(DATA_HUNGRY);
    }

    /** 设置饥饿状态 */
    public void setHungry(boolean hungry) {
        this.getEntityData().set(DATA_HUNGRY, hungry);
    }

    /** 影响成长属性的喂食加成 */
    public int getAmountFed() {
        return this.getEntityData().get(DATA_AMOUNT_FED_POINT);
    }

    /** 设置喂食加成 */
    public void setAmountFed(int amountFed) {
        this.getEntityData().set(DATA_AMOUNT_FED_POINT, amountFed);
    }

    /** 是否由玩家养大 */
    public boolean isPlayerGrown() {
        return this.getEntityData().get(DATA_PLAYER_GROWN);
    }

    /** 标记玩家饲养状态 */
    public void setPlayerGrown(boolean playerGrown) {
        this.getEntityData().set(DATA_PLAYER_GROWN, playerGrown);
    }

    public int getShearingTime() {
        return this.getEntityData().get(DATA_SHEARING_TIME);
    }

    public void setShearingTime(int shearingTime) {
        this.getEntityData().set(DATA_SHEARING_TIME, shearingTime);
    }

    /** 是否坐下 */
    public boolean isSitting() {
        return this.getEntityData().get(DATA_SITTING);
    }

    /** 切换坐姿 */
    public void setSitting(boolean isSitting) {
        this.getEntityData().set(DATA_SITTING, isSitting);
    }

    /** 是否跟随玩家 */
    @Nullable
    public UUID getFollowing() {
        return this.getEntityData().get(DATA_FOLLOWING_ID).orElse(null);
    }

    /** 切换跟随状态 */
    public void setFollowing(@Nullable UUID reference) {
        this.getEntityData().set(DATA_FOLLOWING_ID, Optional.ofNullable(reference));
    }

    public ItemStack getSaddlebagStack() {
        return this.getEntityData().get(DATA_SADDLEBAG);
    }

    public void setSaddlebagStack(ItemStack itemStack) {
        this.getEntityData().set(DATA_SADDLEBAG, itemStack);
    }

    public int getSaddlebagRowSize() {
        return this.getSaddlebagStack().getItem() instanceof MoaSaddlebagItem saddlebagItem ? saddlebagItem.getRowSize() : 0;
    }

    /** 跳跃剩余冷却 */
    public int getJumpCooldown() {
        return this.jumpCooldown;
    }

    /** 设置跳跃冷却 */
    public void setJumpCooldown(int jumpCooldown) {
        this.jumpCooldown = jumpCooldown;
    }

    /** 振翅音效剩余冷却 */
    public int getFlapCooldown() {
        return this.flapCooldown;
    }

    /** 设置振翅音效冷却 */
    public void setFlapCooldown(int flapCooldown) {
        this.flapCooldown = flapCooldown;
    }

    /** 耐力恢复剩余冷却 */
    public int getStaminaHealCooldown() {
        return staminaHealCooldown;
    }

    /** 设置耐力恢复冷却 */
    public void setStaminaHealCooldown(int staminaHealCooldown) {
        this.staminaHealCooldown = staminaHealCooldown;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 580;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return AetherIISoundEvents.ENTITY_MOA_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return AetherIISoundEvents.ENTITY_MOA_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return AetherIISoundEvents.ENTITY_MOA_DEATH.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(AetherIISoundEvents.ENTITY_MOA_STEP.get(), 0.15F, 1.0F);
    }

    @Override
    protected float nextStep() {
        return (int) this.moveDist + 4;
    }

    /** 恐鸟种类决定的跳跃次数上限 */
    public int getMaxStamina() {
        return this.getAttribute(AetherIIAttributes.MOA_STAMINA.get()) != null ? (int) this.getAttribute(AetherIIAttributes.MOA_STAMINA.get()).getValue() : 3;
    }

    /** 距产卵的剩余时间 */
    public int getEggTime() {
        return this.random.nextInt(6000) + 6000;
    }

    @Nullable
    public UUID getOwnerUUID() {
        return this.getEntityData().get(DATA_RIDER_REFERENCE).orElseGet(this::getLastRider);
    }

    public void setOwner(@Nullable LivingEntity owner) {
        setLastRider(owner);
    }

    public void setOwnerReference(@Nullable UUID owner) {
        setLastRider(owner);
    }

    public void tame(Player player) {
        this.setOwner(player);
        if (player instanceof ServerPlayer serverplayer) {
            CriteriaTriggers.TAME_ANIMAL.trigger(serverplayer, this);
        }
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return false;
    }

    /** 玩家养大的恐鸟免疫醉酒 */
    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return (effect.getEffect() != AetherIIMobEffects.TOXIN.get() || !this.isPlayerGrown()) && super.canBeAffected(effect);
    }

    @Override
    public boolean canSprint() {
        return true;
    }

    /** 结合耐力和冷却判断能否跳跃 */
    @Override
    public boolean canJump() {
        return (this.getRemainingStamina() > 0 && this.getJumpCooldown() == 0 || this.onGround());
    }

    public ItemStack getSaddleStack() {
        return this.entityData.get(DATA_SADDLE);
    }

    public boolean isSaddled() {
        return this.getSaddleStack().is(AetherIIItems.MOA_SADDLE.get());
    }

    public boolean isSaddleable() {
        return !this.isBaby() && this.isPlayerGrown();
    }

    protected void syncToClients() {
        if (!this.level().isClientSide()) {
            this.entityData.set(DATA_SADDLE, this.inventory.getItem(0).copy());
            this.setSaddlebagStack(this.inventory.getItem(1).copy());
        }
    }

    @Override
    protected float getRiddenSpeed(Player controller) {
        float multiplier = controller != null && controller.isSprinting() && this.onGround() ? (float) (this.getAttributeValue(AetherIIAttributes.MOA_SPEED.get()) * 0.1F) : 0.0F;
        return (float) this.getAttributeValue(Attributes.MOVEMENT_SPEED) * 0.35F + multiplier;
    }

    @Override
    public float getFlyingSpeed() {
        if (this.isVehicle() && this.isSaddled() && this.getControllingPassenger() instanceof Player controller) {
            if (this.onGround()) {
                return this.getRiddenSpeed(controller) * 0.2F;
            } else if (this.isFallFlying()) {
                return this.getRiddenSpeed(controller) * 0.25F;
            } else {
                return this.getRiddenSpeed(controller) * 0.2F;
            }
        } else {
            return (float) this.getAttributeValue(Attributes.MOVEMENT_SPEED) * 0.025F;
        }
    }

    @Override
    protected float getMountedJumpPower(float multiplier) {
        float strength = (float) (this.getAttributeValue(AetherIIAttributes.MOA_STRENGTH.get()) * 0.01F);
        return this.onGround() ? 0.95F + strength : 0.90F + strength;
    }

    @Override
    protected void updateWalkAnimation(float pPartialTick) {
        if (this.hasControllingPassenger()) {
            float f = Math.min(pPartialTick * 1.0F, 1.0F);
            this.walkAnimation.update(f, pPartialTick);
        } else {
            super.updateWalkAnimation(pPartialTick);
        }
    }

    @Override
    public LivingEntity getControllingPassenger() {
        return this.isSaddled() && this.getFirstPassenger() instanceof Player passenger ? passenger : super.getControllingPassenger();
    }

    /** 寻路允许的最大跳跃高度 */
    @Override
    public int getMaxFallDistance() {
        return this.onGround() || this.fallDistance < 5 ? 3 : 14;
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction move) {
        if (this.hasPassenger(passenger)) {
            Vec3 offset = this.getPassengerAttachmentPoint(passenger, this.getDimensions(this.getPose()), this.getScale());
            move.accept(passenger, this.getX() + offset.x, this.getY() + offset.y + passenger.getMyRidingOffset(), this.getZ() + offset.z);
        }
    }

    protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scale) {
        double base = 1.425;
        double back = -0.85F;
        return new Vec3(0.0F, base, back + 0.55F).yRot(-this.getYRot() * Mth.DEG_TO_RAD);
    }

    /** 固定碰撞箱缩放比例 */
    @Override
    public float getScale() {
        return 1.0F;
    }

    /** 根据姿态调整碰撞箱高度 */
    @Override
    public EntityDimensions getDimensions(Pose pose) {
        EntityDimensions dimensions = this.getType().getDimensions();
        if (this.isSitting()) {
            dimensions = dimensions.scale(1.0F, 0.5F);
        }
        if (this.isBaby()) {
            dimensions = dimensions.scale(0.5F, 0.5F);
        }
        return dimensions;
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob entity) {
        return null;
    }

    @Override
    public boolean canBreed() {
        return false;
    }

    /** 只接受指定的年龄阶段 */
    @Override
    public void setAge(int age) {
        if (age % -8000 == 0 || (age == 0 && this.feedingTimeCount > 3)) {
            super.setAge(age);
        }
    }

    @Override
    protected void ageBoundaryReached() {
        super.ageBoundaryReached();
        if (!this.isBaby()) {

            this.calculatePotentialStats();
        }
    }

    public SimpleContainer getInventory() {
        return this.inventory;
    }

    public int getInventorySize() {
        return 30;
    }

    public Optional<SpecialVariant> getSpecialVariant() {
        OptionalInt optionalInt = this.entityData.get(DATA_SPECIAL_VARIANT);
        if (!optionalInt.isEmpty()) {
            var variant = SpecialVariant.BY_ID.apply(optionalInt.getAsInt());
            if (variant.canApplyTo(this)) {
                return Optional.of(variant);
            } else {
                this.entityData.set(DATA_SPECIAL_VARIANT, optionalInt = OptionalInt.empty());
            }
        }
        for (var specialVariant : SpecialVariant.VALUES) {
            if (specialVariant.test(this)) {
                return Optional.of(specialVariant);
            }
        }
        return Optional.empty();
    }

    public MoaEggType getDefaultEggType() {
        return new MoaEggType(this.getKeratinColor(), this.getEyeColor(), this.getFeatherColor(), this.getFeatherShape());
    }

    public MoaEggType getEggType() {
        return this.getSpecialVariant().map(variant -> variant.getEggType(this)).orElseGet(this::getDefaultEggType);
    }

    @Override
    public ItemStack getPickResult() {
        ItemStack moaEggItem = new ItemStack(AetherIIItems.MOA_EGG.get());
        AetherIIItemData.set(moaEggItem, EntityItemComponents.MOA_EGG_TYPE, this.getEggType());
        return moaEggItem;
    }

    @Override
    public ItemStack getPickResult(ServerPlayer player, boolean includeData) {
        if (includeData) {
            ItemStack itemstack = super.getPickResult();
            if (itemstack == null) return null;
            if (itemstack.getItem() instanceof SpawnEggItem) {
                AetherIIItemData.set(itemstack, EntityItemComponents.MOA_VARIANT, this.getVariant());
                {
                    CompoundTag tag = itemstack.getOrCreateTagElement("EntityTag");
                    tag.putString("id", EntityType.getKey(this.getType()).toString());
                    tag.putString("FeatherShape", this.getFeatherShape().getSerializedName());
                    tag.putString("KeratinColor", this.getKeratinColor().getSerializedName());
                    tag.putString("EyeColor", this.getEyeColor().getSerializedName());
                    tag.putString("FeatherColor", this.getFeatherColor().getSerializedName());
                    this.getSpecialVariant().ifPresent(variant -> tag.putInt("MoaVariant", variant.id));
                }
            }
            return itemstack;
        } else {
            return this.getPickResult();
        }
    }

    public MoaVariant getVariant() {
        return new MoaVariant(this.getKeratinColor(), this.getEyeColor(), this.getFeatherColor(), this.getFeatherShape(), this.getSpecialVariant());
    }

    public void setVariant(MoaVariant variant) {
        this.setKeratinColor(variant.keratinColor());
        this.setEyeColor(variant.eyeColor());
        this.setFeatherColor(variant.featherColor());
        this.setFeatherShape(variant.featherShape());
        var specialVariant = variant.specialVariant();
        this.entityData.set(DATA_SPECIAL_VARIANT, specialVariant.isPresent() ? OptionalInt.of(specialVariant.get().id) : OptionalInt.empty());
    }

    public void applyImplicitComponents(ItemStack components) {
        MoaVariant variant = AetherIIItemData.get(components, EntityItemComponents.MOA_VARIANT);
        if (variant != null) this.setVariant(variant);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag output) {
        super.addAdditionalSaveData(output);
        if (this.getMoaReference() != null) {
            output.putUUID("MoaUUID", this.getMoaReference());
        }
        output.putBoolean("IsBaby", this.isBaby());
        output.putString("FeatherShape", this.getFeatherShape().getSerializedName());
        output.putString("KeratinColor", this.getKeratinColor().getSerializedName());
        output.putString("EyeColor", this.getEyeColor().getSerializedName());
        output.putString("FeatherColor", this.getFeatherColor().getSerializedName());
        this.entityData.get(DATA_SPECIAL_VARIANT).ifPresentOrElse((variantId) -> {
            var variant = SpecialVariant.BY_ID.apply(variantId);
            if (variant.canApplyTo(this)) {
                output.putInt("MoaVariant", variant.id);
            } else {
                output.remove("MoaVariant");
            }
        }, () -> {
            output.remove("MoaVariant");
        });
        if (this.getRider() != null) {
            output.putUUID("Rider", this.getRider());
        }
        if (this.getLastRider() != null) {
            output.putUUID("LastRider", this.getLastRider());
        }
        output.putInt("StaminaHealCooldown", this.getStaminaHealCooldown());
        output.putInt("RemainingStamina", this.getRemainingStamina());
        output.putBoolean("Hungry", this.isHungry());
        output.putInt("MoaHungryTick", this.hungryTick);
        output.putInt("FeedingTimeCount", this.feedingTimeCount);
        output.putInt("FeedingCooldown", this.feedingCooldown);
        output.putInt("AmountFed", this.getAmountFed());
        output.putBoolean("PlayerGrown", this.isPlayerGrown());
        output.putBoolean("Sitting", this.isSitting());
        if (this.getFollowing() != null) {
            output.putUUID("Following", this.getFollowing());
        }

        ItemStack saddlebags = this.getSaddlebagStack();
        if (!saddlebags.isEmpty()) {
            output.put("SaddlebagsItem", saddlebags.save(new CompoundTag()));
        }

        if (!this.getInventory().getItem(2).isEmpty()) {
            output.put("FeedItem", this.inventory.getItem(2).save(new CompoundTag()));
        }

        ListTag list = new ListTag();
        output.put("SaddlebagItems", list);
        for (int i = 0; i < this.inventory.getContainerSize(); i++) {
            ItemStack itemStack = this.inventory.getItem(i);
            if (!itemStack.isEmpty()) {
                CompoundTag entry = new CompoundTag();
                entry.putInt("Slot", i);
                list.add(itemStack.save(entry));
            }
        }
        output.putBoolean("FlyingMode", this.isFallFlying());
        output.putInt("ShearingTime", this.getShearingTime());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag input) {
        super.readAdditionalSaveData(input);
        if (input.hasUUID("MoaUUID")) this.setMoaReference(input.getUUID("MoaUUID"));
        this.setBaby(input.getBoolean("IsBaby"));
        if (input.contains("FeatherShape", 8)) Optional.ofNullable(FeatherShape.byName(input.getString("FeatherShape"))).ifPresent(this::setFeatherShape);
        if (input.contains("KeratinColor", 8)) Optional.ofNullable(KeratinColor.byName(input.getString("KeratinColor"))).ifPresent(this::setKeratinColor);
        if (input.contains("EyeColor", 8)) Optional.ofNullable(EyeColor.byName(input.getString("EyeColor"))).ifPresent(this::setEyeColor);
        if (input.contains("FeatherColor", 8)) Optional.ofNullable(FeatherColor.byName(input.getString("FeatherColor"))).ifPresent(this::setFeatherColor);
        if (input.hasUUID("Rider")) this.setRider(input.getUUID("Rider"));
        if (input.hasUUID("LastRider")) this.setLastRider(input.getUUID("LastRider"));
        if (input.contains("StaminaHealCooldown", 99)) this.setStaminaHealCooldown(input.getInt("StaminaHealCooldown"));
        if (input.contains("RemainingStamina", 99)) this.setRemainingStamina(input.getInt("RemainingStamina"));
        this.setHungry(input.getBoolean("Hungry"));
        this.hungryTick = input.getInt("MoaHungryTick");
        this.feedingTimeCount = input.getInt("FeedingTimeCount");
        if (input.contains("FeedingCooldown", 99)) this.feedingCooldown = input.getInt("FeedingCooldown");
        if (input.contains("AmountFed", 99)) this.setAmountFed(input.getInt("AmountFed"));
        this.setPlayerGrown(input.getBoolean("PlayerGrown"));
        this.setSitting(input.getBoolean("Sitting"));
        if (input.hasUUID("Following")) this.setFollowing(input.getUUID("Following"));

        if (input.contains("SaddlebagsItem", net.minecraft.nbt.Tag.TAG_COMPOUND)) {
            ItemStack stack = readStoredStack(input.getCompound("SaddlebagsItem"));
            if (!stack.isEmpty()) this.inventory.setItem(1, stack.getItem() instanceof MoaSaddlebagItem ? stack : ItemStack.EMPTY);
        }
        if (input.contains("FeedItem", net.minecraft.nbt.Tag.TAG_COMPOUND)) {
            ItemStack stack = readStoredStack(input.getCompound("FeedItem"));
            if (!stack.isEmpty()) this.inventory.setItem(2, stack.getItem() instanceof MoaFeedItem ? stack : ItemStack.EMPTY);
        }

        ListTag items = input.getList("SaddlebagItems", 10);
        for (int i = 0; i < items.size(); i++) {
            CompoundTag entry = items.getCompound(i);
            int slot = entry.getInt("Slot");
            if (!entry.isEmpty() && entry.contains("Slot", 99) && entry.contains("id", net.minecraft.nbt.Tag.TAG_STRING)
                    && slot >= 0 && slot < this.inventory.getContainerSize()) {
                ItemStack stack = readStoredStack(entry);
                if (!stack.isEmpty()) this.inventory.setItem(slot, stack);
            }
        }

        if (input.contains("MoaVariant", 99)) {
            int variantId = input.getInt("MoaVariant");
            var variant = SpecialVariant.BY_ID.apply(variantId);
            if (variant.canApplyTo(this)) {
                this.entityData.set(DATA_SPECIAL_VARIANT, OptionalInt.of(variant.id));
            } else {
                this.entityData.set(DATA_SPECIAL_VARIANT, OptionalInt.empty());
            }
        } else {
            this.entityData.set(DATA_SPECIAL_VARIANT, OptionalInt.empty());
        }
        if (input.getBoolean("FlyingMode")) {
            this.startFallFlying();
        }
        this.setShearingTime(input.getInt("ShearingTime"));
        this.syncToClients();
    }

    public enum KeratinColor implements StringRepresentable {
        GRAY("gray", 0, false),
        BLUE("blue", 1, false),
        BROWN("brown", 2, false),
        GREEN("green", 3, false),
        RED("red", 4, false),
        BLEY("bley", 5, true),
        ;

        public static final KeratinColor DEFAULT = GRAY;

        /** 灰色的别名 */
        public static final KeratinColor GREY = GRAY;

        public static final StringRepresentable.EnumCodec<KeratinColor> CODEC = StringRepresentable.fromEnum(KeratinColor::values);
        static final IntFunction<KeratinColor> BY_ID = ByIdMap.continuous(KeratinColor::id, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
        public static final StreamCodec<FriendlyByteBuf, KeratinColor> STREAM_CODEC = CompatCodecs.VAR_INT.map(BY_ID::apply, KeratinColor::id);

        private final String name;
        private final int id;
        public final boolean isSpecialColor;

        private static final KeratinColor[] VALUES = values();
        private static final KeratinColor[] NORMAL_VALUES = Stream.of(VALUES).filter(KeratinColor::isNormalColor).toArray(KeratinColor[]::new);

        private KeratinColor(String name, int id, boolean isSpecialColor) {
            this.name = name;
            this.id = id;
            this.isSpecialColor = isSpecialColor;
        }

        public boolean isSpecialColor() {
            return this.isSpecialColor;
        }

        public boolean isNormalColor() {
            return !this.isSpecialColor;
        }

        public static Stream<KeratinColor> stream() {
            return Stream.of(VALUES);
        }

        public static Stream<KeratinColor> stream(boolean includeSpecial) {
            return Stream.of(includeSpecial ? VALUES : NORMAL_VALUES);
        }

        public static KeratinColor getRandom(RandomSource random) {
            return Util.getRandom(VALUES, random);
        }

        public static KeratinColor getRandom(RandomSource random, boolean includeSpecial) {
            return Util.getRandom(includeSpecial ? VALUES : NORMAL_VALUES, random);
        }

        public String getName() {
            return this.name;
        }

        /** 按名称查询角质颜色 */
        @Nullable
        public static KeratinColor byName(@Nullable String name) {
            KeratinColor color = CODEC.byName(name);
            return color == null && "grey".equals(name) ? GRAY : color;
        }

        @Nullable
        @Contract("_,!null->!null;_,null->_")
        public static KeratinColor byName(@Nullable String name, @Nullable KeratinColor fallback) {
            KeratinColor color = KeratinColor.byName(name);
            return color != null ? color : fallback;
        }

        @Override
        public String toString() {
            return this.name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }

        private int id() {
            return this.id;
        }
    }

    public enum EyeColor implements StringRepresentable {
        BLUE("blue", 0, false),
        GREEN("green", 1, false),
        YELLOW("yellow", 2, false),
        GOLD("gold", 3, true),
        ;

        public static final EyeColor DEFAULT = BLUE;

        public static final StringRepresentable.EnumCodec<EyeColor> CODEC = StringRepresentable.fromEnum(EyeColor::values);
        static final IntFunction<EyeColor> BY_ID = ByIdMap.continuous(EyeColor::id, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
        public static final StreamCodec<FriendlyByteBuf, EyeColor> STREAM_CODEC = CompatCodecs.VAR_INT.map(BY_ID::apply, EyeColor::id);

        private final String name;
        private final int id;
        public final boolean isSpecialColor;

        private static final EyeColor[] VALUES = values();
        private static final EyeColor[] NORMAL_VALUES = Stream.of(VALUES).filter(EyeColor::isNormalColor).toArray(EyeColor[]::new);

        private EyeColor(String name, int id, boolean isSpecialColor) {
            this.name = name;
            this.id = id;
            this.isSpecialColor = isSpecialColor;
        }

        public boolean isSpecialColor() {
            return this.isSpecialColor;
        }

        public boolean isNormalColor() {
            return !this.isSpecialColor;
        }

        public static Stream<EyeColor> stream() {
            return Stream.of(VALUES);
        }

        public static Stream<EyeColor> stream(boolean includeSpecial) {
            return Stream.of(includeSpecial ? VALUES : NORMAL_VALUES);
        }

        public static EyeColor getRandom(RandomSource random) {
            return Util.getRandom(VALUES, random);
        }

        public static EyeColor getRandom(RandomSource random, boolean includeSpecial) {
            return Util.getRandom(includeSpecial ? VALUES : NORMAL_VALUES, random);
        }

        public String getName() {
            return this.name;
        }

        /** 按名称查询眼睛颜色 */
        @Nullable
        public static EyeColor byName(@Nullable String name) {
            return CODEC.byName(name);
        }

        @Nullable
        @Contract("_,!null->!null;_,null->_")
        public static EyeColor byName(@Nullable String name, @Nullable EyeColor fallback) {
            EyeColor color = CODEC.byName(name);
            return color != null ? color : fallback;
        }

        @Override
        public String toString() {
            return this.name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }

        private int id() {
            return this.id;
        }
    }

    public enum FeatherColor implements StringRepresentable {
        LIGHT_BLUE("light_blue", 0, DyeColor.LIGHT_BLUE, false),
        BLACK("black", 1, DyeColor.BLACK, false),
        BLOOMING_RED("blooming_red", 2, DyeColor.RED, false),
        BLUE("blue", 3, DyeColor.BLUE, false),
        BROWN("brown", 4, DyeColor.BROWN, false),
        CLASSIC_BLACK("classic_black", 5, DyeColor.BLACK, false),
        CYAN("cyan", 6, DyeColor.CYAN, false),
        GRAY("gray", 7, DyeColor.GRAY, false),
        GREEN("green", 8, DyeColor.GREEN, false),
        LIGHT_GRAY("light_gray", 9, DyeColor.LIGHT_GRAY, false),
        LIME("lime", 10, DyeColor.LIME, false),
        MAGENTA("magenta", 11, DyeColor.MAGENTA, false),
        ORANGE("orange", 12, DyeColor.ORANGE, false),
        PINK("pink", 13, DyeColor.PINK, false),
        PURPLE("purple", 14, DyeColor.PURPLE, false),
        RED("red", 15, DyeColor.RED, false),
        WHITE("white", 16, DyeColor.WHITE, false),
        YELLOW("yellow", 17, DyeColor.YELLOW, false),
        DEEP_BLUE("deep_blue", 18, DyeColor.BLUE, true),
        ;

        public static final FeatherColor DEFAULT = LIGHT_BLUE;

        /** 灰色的别名 */
        public static final FeatherColor GREY = GRAY;
        /** 浅灰色的别名 */
        public static final FeatherColor LIGHT_GREY = LIGHT_GRAY;

        public static final StringRepresentable.EnumCodec<FeatherColor> CODEC = StringRepresentable.fromEnum(FeatherColor::values);
        static final IntFunction<FeatherColor> BY_ID = ByIdMap.continuous(FeatherColor::id, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
        public static final StreamCodec<FriendlyByteBuf, FeatherColor> STREAM_CODEC = CompatCodecs.VAR_INT.map(BY_ID::apply, FeatherColor::id);

        private final String name;
        private final int id;
        public final DyeColor dyeColor;
        public final boolean isSpecialColor;

        private static final FeatherColor[] VALUES = values();
        private static final FeatherColor[] NORMAL_VALUES = Stream.of(VALUES).filter(FeatherColor::isNormalColor).toArray(FeatherColor[]::new);

        private static final EnumMap<DyeColor, EnumSet<FeatherColor>> BY_DYE_COLOR;

        static {
            var byDyeColor = new EnumMap<DyeColor, EnumSet<FeatherColor>>(DyeColor.class);
            Function<Object, EnumSet<FeatherColor>> ifAbsent = unused -> EnumSet.noneOf(FeatherColor.class);
            for (var featherColor : VALUES) {
                byDyeColor.computeIfAbsent(featherColor.dyeColor, ifAbsent).add(featherColor);
            }
            BY_DYE_COLOR = byDyeColor;
        }

        private FeatherColor(String name, int id, DyeColor dyeColor, boolean isSpecialColor) {
            this.name = name;
            this.id = id;
            this.dyeColor = dyeColor;
            this.isSpecialColor = isSpecialColor;
        }

        public boolean isSpecialColor() {
            return this.isSpecialColor;
        }

        public boolean isNormalColor() {
            return !this.isSpecialColor;
        }

        public DyeColor getDyeColor() {
            return this.dyeColor;
        }

        public static Stream<FeatherColor> stream() {
            return Stream.of(VALUES);
        }

        public static Stream<FeatherColor> stream(boolean includeSpecial) {
            return Stream.of(includeSpecial ? VALUES : NORMAL_VALUES);
        }

        public static FeatherColor getRandom(RandomSource random) {
            return Util.getRandom(VALUES, random);
        }

        public static FeatherColor getRandom(RandomSource random, boolean includeSpecial) {
            return Util.getRandom(includeSpecial ? VALUES : NORMAL_VALUES, random);
        }

        public String getName() {
            return this.name;
        }

        /** 按名称查询羽色 */
        @Nullable
        public static FeatherColor byName(@Nullable String name) {
            FeatherColor color = CODEC.byName(name);
            return color != null || name == null ? color : switch (name) {
                case "grey" -> GRAY;
                case "light_grey" -> LIGHT_GRAY;
                default -> null;
            };
        }

        @Nullable
        @Contract("_,!null->!null;_,null->_")
        public static FeatherColor byName(@Nullable String name, @Nullable FeatherColor fallback) {
            FeatherColor color = FeatherColor.byName(name);
            return color != null ? color : fallback;
        }

        @Nullable
        @Contract("!null->!null;null->null")
        public static FeatherColor byDyeColor(@Nullable DyeColor dyeColor) {
            EnumSet<FeatherColor> colors = BY_DYE_COLOR.get(dyeColor);
            if (colors == null) return null;
            if (colors.size() == 1) return colors.iterator().next();
            return colors.stream().min((color1, color2) -> color1.id - color2.id).get();
        }

        @Nullable
        @Contract("!null,_->!null;null,_->null")
        public static FeatherColor byDyeColor(@Nullable DyeColor dyeColor, RandomSource random) {
            EnumSet<FeatherColor> colors = BY_DYE_COLOR.get(dyeColor);
            if (colors == null) return null;
            if (colors.size() == 1) return colors.iterator().next();
            int i = random.nextInt(colors.size());
            for (var color : colors) {
                if (i-- == 0) return color;
            }
            throw new AssertionError("Unreachable code");
        }

        public static Set<FeatherColor> ofDyeColor(DyeColor dyeColor) {
            return Collections.unmodifiableSet(BY_DYE_COLOR.get(dyeColor));
        }

        @Override
        public String toString() {
            return this.name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }

        private int id() {
            return id;
        }
    }

    public enum FeatherShape implements StringRepresentable {
        CURVED("curved", 0, 1.0, 1.0, 1.0, false),
        FLAT("flat", 1, 1.0, 1.0, 1.0, false),
        POINTED("pointed", 2, 1.0, 1.0, 1.0, false),
        ;

        public static final FeatherShape DEFAULT = CURVED;

        public static final StringRepresentable.EnumCodec<FeatherShape> CODEC = StringRepresentable.fromEnum(FeatherShape::values);
        static final IntFunction<FeatherShape> BY_ID = ByIdMap.continuous(FeatherShape::id, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
        public static final StreamCodec<FriendlyByteBuf, FeatherShape> STREAM_CODEC = CompatCodecs.VAR_INT.map(BY_ID::apply, FeatherShape::id);

        private final String name;
        private final int id;
        public final double speed;
        public final double stamina;
        public final double strength;
        public final boolean isSpecialShape;

        private static final FeatherShape[] VALUES = values();
        private static final FeatherShape[] NORMAL_VALUES = Stream.of(VALUES).filter(FeatherShape::isNormalShape).toArray(FeatherShape[]::new);

        FeatherShape(String name, int id, double speed, double stamina, double strength, boolean isSpecialShape) {
            this.name = name;
            this.id = id;
            this.speed = speed;
            this.stamina = stamina;
            this.strength = strength;
            this.isSpecialShape = isSpecialShape;
        }

        public boolean isSpecialShape() {
            return this.isSpecialShape;
        }

        public boolean isNormalShape() {
            return !this.isSpecialShape;
        }

        public double getSpeed() {
            return this.speed;
        }

        public double getStamina() {
            return this.stamina;
        }

        public double getStrength() {
            return this.strength;
        }

        public static Stream<FeatherShape> stream() {
            return Stream.of(VALUES);
        }

        public static Stream<FeatherShape> stream(boolean includeSpecial) {
            return Stream.of(includeSpecial ? VALUES : NORMAL_VALUES);
        }

        public static FeatherShape getRandom(RandomSource random) {
            return Util.getRandom(VALUES, random);
        }

        public static FeatherShape getRandom(RandomSource random, boolean includeSpecial) {
            return Util.getRandom(includeSpecial ? VALUES : NORMAL_VALUES, random);
        }

        public String getName() {
            return this.name;
        }

        /** 按名称查询羽毛形状 */
        @Nullable
        public static FeatherShape byName(@Nullable String name) {
            return CODEC.byName(name);
        }

        @Nullable
        @Contract("_,!null->!null;_,null->_")
        public static FeatherShape byName(@Nullable String name, @Nullable FeatherShape fallback) {
            FeatherShape shape = CODEC.byName(name);
            return shape != null ? shape : fallback;
        }

        @Override
        public String toString() {
            return this.name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }

        private int id() {
            return this.id;
        }
    }

    public enum SpecialVariant implements StringRepresentable, Predicate<Moa> {
        RAPTOR("raptor", 0, "raptor", KeratinColor.BLEY, EyeColor.GOLD, FeatherColor.DEEP_BLUE, FeatherShape.CURVED) {
            @Override
            public boolean test(Moa moa) {
                if (moa.getCustomName() == null) return false;
                String customName = moa.getCustomName().getString(20);
                boolean result = switch (customName.hashCode()) {
                    case -1854343754, 387083286 -> customName.length() >= 6 && customName.length() < 20
                            && this.canApplyTo(moa);
                    default -> false;
                };
                return result;
            }

            @Override
            public boolean canApplyTo(Moa moa) {
                boolean result = moa.getFeatherShape() == FeatherShape.CURVED && switch (moa.getFeatherColor()) {
                    case BLUE:
                    case LIGHT_BLUE:
                    case DEEP_BLUE:
                        yield switch (moa.getEyeColor()) {
                            case YELLOW, GOLD -> switch (moa.getKeratinColor()) {
                                case GRAY, BLUE, BLEY -> true;
                                default -> false;
                            };
                            default -> false;
                        };
                    default:
                        yield false;
                };
                return result;
            }

            @Override
            public void addDataToFeatherItem(ItemStack feather) {
                feather.getOrCreateTag().putInt("CustomModelData", 1);
            }

            @Override
            public boolean dependsOnCustomName() {
                return true;
            }
        },
        ;

        public static final StringRepresentable.EnumCodec<SpecialVariant> CODEC = StringRepresentable.fromEnum(SpecialVariant::values);
        static final IntFunction<SpecialVariant> BY_ID = ByIdMap.continuous(SpecialVariant::id, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
        public static final StreamCodec<FriendlyByteBuf, SpecialVariant> STREAM_CODEC = CompatCodecs.VAR_INT.map(BY_ID::apply, SpecialVariant::id);
        public static final Codec<Optional<SpecialVariant>> OPTIONAL_INT_CODEC = Codec.INT.xmap(id -> Optional.of(BY_ID.apply(id)), opt -> opt.isPresent() ? opt.get().id + 1 : 0);
        public static final Codec<SpecialVariant> INT_CODEC = Codec.INT.xmap(BY_ID::apply, SpecialVariant::id);

        private final String name;
        private final int id;
        @Nullable
        public final ResourceLocation defaultTexture, babyTexture;
        @Nullable
        public final KeratinColor keratinColorOverride;
        @Nullable
        public final EyeColor eyeColorOverride;
        @Nullable
        public final FeatherColor featherColorOverride;
        @Nullable
        public final FeatherShape featherShapeOverride;
        @Nullable
        public final MoaEggType eggTypeOverride;

        private static final SpecialVariant[] VALUES = values();

        private SpecialVariant(String name, int id,
                               @Nullable ResourceLocation defaultTexture, @Nullable ResourceLocation babyTexture,
                               @Nullable KeratinColor keratinColorOverride, @Nullable EyeColor eyeColorOverride, @Nullable FeatherColor featherColorOverride, @Nullable FeatherShape featherShapeOverride,
                               @Nullable MoaEggType eggTypeOverride) {
            this.name = name;
            this.id = id;
            this.defaultTexture = defaultTexture;
            this.babyTexture = babyTexture;
            this.keratinColorOverride = keratinColorOverride;
            this.eyeColorOverride = eyeColorOverride;
            this.featherColorOverride = featherColorOverride;
            this.featherShapeOverride = featherShapeOverride;
            this.eggTypeOverride = eggTypeOverride;
        }

        private SpecialVariant(String name, int id) {
            this(name, id, null, null, null, null, null, null);
        }

        private SpecialVariant(String name, int id, String baseTextureNameNoModid) {
            this(name, id, baseTextureNameNoModid, null, null, null, null);
        }

        private SpecialVariant(String name, int id, ResourceLocation baseTextureName) {
            this(name, id, baseTextureName, null, null, null, null);
        }

        private SpecialVariant(String name, int id,
                               @Nullable ResourceLocation defaultTexture, @Nullable ResourceLocation babyTexture) {
            this(name, id, defaultTexture, babyTexture, null, null, null, null);
        }

        private SpecialVariant(String name, int id, String baseTextureNameNoModid,
                               @Nullable KeratinColor keratinColorOverride, @Nullable EyeColor eyeColorOverride, @Nullable FeatherColor featherColorOverride, @Nullable FeatherShape featherShapeOverride) {
            this(name, id,
                    ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/mobs/moa/" + baseTextureNameNoModid + ".png"), ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/mobs/moa/" + baseTextureNameNoModid + "_baby.png"),
                    keratinColorOverride, eyeColorOverride, featherColorOverride, featherShapeOverride);
        }

        private SpecialVariant(String name, int id, ResourceLocation baseTextureName,
                               @Nullable KeratinColor keratinColorOverride, @Nullable EyeColor eyeColorOverride, @Nullable FeatherColor featherColorOverride, @Nullable FeatherShape featherShapeOverride) {
            this(name, id,
                    baseTextureName.withPath(path -> "textures/entity/mobs/moa/" + path + ".png"), baseTextureName.withPath(path -> "textures/entity/mobs/moa/" + path + "_baby.png"),
                    keratinColorOverride, eyeColorOverride, featherColorOverride, featherShapeOverride);
        }

        private SpecialVariant(String name, int id,
                               @Nullable ResourceLocation defaultTexture, @Nullable ResourceLocation babyTexture,
                               @Nullable KeratinColor keratinColorOverride, @Nullable EyeColor eyeColorOverride, @Nullable FeatherColor featherColorOverride, @Nullable FeatherShape featherShapeOverride) {
            this(name, id,
                    defaultTexture, babyTexture,
                    keratinColorOverride, eyeColorOverride, featherColorOverride, featherShapeOverride,
                    keratinColorOverride != null && eyeColorOverride != null && featherColorOverride != null && featherShapeOverride != null ? new MoaEggType(keratinColorOverride, eyeColorOverride, featherColorOverride, featherShapeOverride) : null);
        }

        public boolean dependsOnCustomName() {
            return false;
        }

        @Nullable
        public ResourceLocation getDefaultTexture() {
            return this.defaultTexture;
        }

        @Nullable
        public ResourceLocation getBabyTexture() {
            return this.babyTexture;
        }

        @Nullable
        public KeratinColor getKeratinColorOverride() {
            return keratinColorOverride;
        }

        @Nullable
        public EyeColor getEyeColorOverride() {
            return eyeColorOverride;
        }

        @Nullable
        public FeatherColor getFeatherColorOverride() {
            return featherColorOverride;
        }

        @Nullable
        public FeatherShape getFeatherShapeOverride() {
            return featherShapeOverride;
        }

        @Nullable
        public MoaEggType getEggTypeOverride() {
            return eggTypeOverride;
        }

        public boolean canApplyTo(Moa moa) {
            return true;
        }

        @Override
        public boolean test(Moa moa) {
            return false;
        }

        public void addDataToFeatherItem(ItemStack feather) {
        }

        public KeratinColor getKeratinColor(Moa moa) {
            return keratinColorOverride != null ? keratinColorOverride : moa.getKeratinColor();
        }

        public EyeColor getEyeColor(Moa moa) {
            return eyeColorOverride != null ? eyeColorOverride : moa.getEyeColor();
        }

        public FeatherColor getFeatherColor(Moa moa) {
            return featherColorOverride != null ? featherColorOverride : moa.getFeatherColor();
        }

        public FeatherShape getFeatherShape(Moa moa) {
            return featherShapeOverride != null ? featherShapeOverride : moa.getFeatherShape();
        }

        public MoaEggType getEggType(Moa moa) {
            return eggTypeOverride != null ? eggTypeOverride : moa.getDefaultEggType();
        }

        public static Stream<SpecialVariant> stream() {
            return Stream.of(VALUES);
        }

        public String getName() {
            return this.name;
        }

        /** 按名称查询变种 */
        @Nullable
        public static SpecialVariant byName(@Nullable String name) {
            return CODEC.byName(name);
        }

        @Nullable
        @Contract("_,!null->!null;_,null->_")
        public static SpecialVariant byName(@Nullable String name, @Nullable SpecialVariant fallback) {
            SpecialVariant variant = CODEC.byName(name);
            return variant != null ? variant : fallback;
        }

        @Override
        public String toString() {
            return this.name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }

        public int id() {
            return this.id;
        }
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntityDimensions dimensions) {
        return 2.1F * (dimensions.height / 2.35F);
    }

    private static ItemStack readStoredStack(CompoundTag tag) {
        if (tag.isEmpty() || !tag.contains("id", 8) || tag.getString("id").isBlank() || tag.getInt("Count") <= 0) {
            return ItemStack.EMPTY;
        }
        return ItemStack.of(tag);
    }
}
