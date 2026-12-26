package com.aetherteam.aetherii.entity.monster.dungeon.boss;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.AetherIITags;
import com.aetherteam.aetherii.block.AetherIIBlockStateProperties;
import com.aetherteam.aetherii.block.AetherIIBlocks;
import com.aetherteam.aetherii.block.dungeon.CopyBlock;
import com.aetherteam.aetherii.block.dungeon.GroundTrapBlock;
import com.aetherteam.aetherii.blockentity.CopyBlockEntity;
import com.aetherteam.aetherii.client.sound.AetherIISoundEvents;
import com.aetherteam.aetherii.compat.forge.AetherIINetwork;
import com.aetherteam.aetherii.compat.nitrogen.entity.BossRoomTracker;
import com.aetherteam.aetherii.entity.EntityUtil;
import com.aetherteam.aetherii.entity.ai.controller.BlankMoveControl;
import com.aetherteam.aetherii.entity.ai.goal.MostDamageTargetGoal;
import com.aetherteam.aetherii.entity.ai.goal.boss.*;
import com.aetherteam.aetherii.network.packet.clientbound.BossInfoPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.IEntityAdditionalSpawnData;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.network.NetworkHooks;
import org.apache.commons.lang3.tuple.Pair;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.WeakHashMap;
import javax.annotation.Nullable;

public class Slider extends PathfinderMob implements AetherBossMob<Slider>, Enemy, IEntityAdditionalSpawnData {
    private static final EntityDataAccessor<Boolean> DATA_AWAKE_ID = SynchedEntityData.defineId(Slider.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Component> DATA_BOSS_NAME_ID = SynchedEntityData.defineId(Slider.class, EntityDataSerializers.COMPONENT);
    private static final EntityDataAccessor<Float> DATA_HURT_ANGLE_ID = SynchedEntityData.defineId(Slider.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_HURT_ANGLE_X_ID = SynchedEntityData.defineId(Slider.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_HURT_ANGLE_Z_ID = SynchedEntityData.defineId(Slider.class, EntityDataSerializers.FLOAT);
    private static final Music SLIDER_MUSIC = new Music(AetherIISoundEvents.MUSIC_BOSS_SLIDER.getHolder().orElseThrow(), 0, 0, true);

    /** 群体索敌目标 */
    private MostDamageTargetGoal mostDamageTargetGoal;

    /** 首领血条管理 */
    private final ServerBossEvent bossFight;
    @Nullable
    private BossRoomTracker bronzeDungeon;

    private int chatCooldown;

    private Direction moveDirection = null;
    private int moveDelay = this.calculateMoveDelay();
    private Vec3 targetPoint = null;
    private int attackCooldown = 0;
    public int sliderDeathTime = 0;
    public float lastHealthStage = 0.0F;
    private boolean breakTreasureVault;

    public Slider(EntityType<? extends Slider> type, Level level) {
        super(type, level);
        this.moveControl = new BlankMoveControl(this);
        this.bossFight = (ServerBossEvent) new ServerBossEvent(this.getBossName(), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS).setPlayBossMusic(true);
        this.setBossFight(false);
        this.xpReward = XP_REWARD_BOSS;
        this.setRot(0, 0);
        this.setPersistenceRequired();
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnReason, @Nullable SpawnGroupData spawnData, CompoundTag spawnTag) {
        MutableComponent mk = Component.literal("Mk.E-");
        for (int i = 0; i < 4; i++) {
            if (this.getRandom().nextBoolean()) {
                mk.append(Component.literal(String.valueOf(this.random.nextInt(10))));
            } else {
                mk.append(Component.literal(String.valueOf((char) (this.getRandom().nextInt(26) + 'a')).toUpperCase()));
            }
        }
        MutableComponent name = Component.translatable("gui.aether_ii.slider.title", mk);
        this.setBossName(name);
        this.moveTo(Mth.floor(this.getX()), this.getY(), Mth.floor(this.getZ()), 0, 0);
        return spawnData;
    }

    public static AttributeSupplier.Builder createMobAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 350.0)
                .add(Attributes.FOLLOW_RANGE, 64.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new CollideGoal(this));
        this.goalSelector.addGoal(2, new CrushGoal(this));
        this.goalSelector.addGoal(3, new BackOffAfterAttackGoal(this));
        this.goalSelector.addGoal(4, new SetPathUpOrDownGoal(this));
        this.goalSelector.addGoal(5, new AvoidObstaclesGoal(this));
        this.goalSelector.addGoal(6, new SliderDeathWithBreakDoorGoal(this));
        this.goalSelector.addGoal(7, new SliderMoveGoal(this));

        this.mostDamageTargetGoal = new MostDamageTargetGoal(this);
        this.targetSelector.addGoal(1, this.mostDamageTargetGoal);
        this.targetSelector.addGoal(2, new SliderNearestAttackableTargetGoal<>(this, Player.class, false));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_AWAKE_ID, false);
        this.entityData.define(DATA_BOSS_NAME_ID, Component.literal("Slider"));
        this.entityData.define(DATA_HURT_ANGLE_ID, 0.0F);
        this.entityData.define(DATA_HURT_ANGLE_X_ID, 0.0F);
        this.entityData.define(DATA_HURT_ANGLE_Z_ID, 0.0F);
    }

    @Override
    public void handleEntityEvent(byte p_21375_) {
        if (p_21375_ == 60) {
            this.explode();
        } else {
            super.handleEntityEvent(p_21375_);
        }
    }

    /** 清理目标追踪，处理液体蒸发和消息冷却 */
    @Override
    public void tick() {
        super.tick();
        if (!this.isAwake() || (this.getTarget() instanceof Player player && (player.isCreative() || player.isSpectator()))) {
            this.setTarget(null);
        }
        if (this.isAwake()) {
            this.evaporate();
        }
        if (this.getChatCooldown() > 0) {
            this.chatCooldown--;
        }

        if (this.level() instanceof ServerLevel serverLevel) {
            float stageIncrement = this.getMaxHealth() / (14 + 2);
            if (this.getHealth() <= this.lastHealthStage - stageIncrement) {
                this.triggerTrap(serverLevel);
                this.lastHealthStage = this.getHealth();
            }
        }
    }

    /** 蒸发液体方块 */
    private void evaporate() {
        Pair<BlockPos, BlockPos> minMax = this.getDefaultBounds(this);
        AetherBossMob.super.evaporate(this, minMax.getLeft(), minMax.getRight(), (blockState) -> true);
    }

    private void triggerTrap(ServerLevel serverLevel) {
        if (this.getDungeon() != null) {
            AABB bounds = this.getDungeon().roomBounds();
            List<BlockPos> positions = new ArrayList<>();
            BlockPos.betweenClosed((int) bounds.minX, (int) bounds.minY, (int) bounds.minZ, (int) bounds.maxX, (int) bounds.minY + 2, (int) bounds.maxZ).forEach(position -> positions.add(position.immutable()));
            Collections.shuffle(positions);
            for (BlockPos pos : positions) {
                BlockState oldState = serverLevel.getBlockState(pos);
                if (oldState.is(AetherIIBlocks.SENTRY_TRAP.get()) && oldState.getValue(GroundTrapBlock.LOCKED) && oldState.getValue(GroundTrapBlock.TRAP_STATE) == AetherIIBlockStateProperties.TrapState.LOADED) {
                    BlockState newState = oldState.setValue(GroundTrapBlock.TRAP_STATE,  AetherIIBlockStateProperties.TrapState.TRIGGERED);
                    serverLevel.setBlock(pos, newState, 1 | 2);
                    break;
                }
            }
        }
    }

    /** 同步追踪首领战和地牢 */
    @Override
    public void customServerAiStep() {
        ServerLevel serverLevel = (ServerLevel) this.level();
        super.customServerAiStep();
        this.bossFight.setProgress(this.getHealth() / this.getMaxHealth());
        // 房间跟踪器只移除仍可查到的玩家，离线或跨维度的记录也要在脱战判定前清理。
        if (this.getDungeon() != null && this.getDungeon().dungeonPlayers().removeIf(id -> serverLevel.getEntity(id) == null)) {
            com.mojang.logging.LogUtils.getLogger().debug("Removed disconnected players from Slider room {}", this.getUUID());
        }
        this.trackDungeon();
        if (this.moveDelay > 0) {
            --this.moveDelay;
        }
        if (this.attackCooldown > 0) {
            --this.attackCooldown;
        }
    }

    /** 处理滑行方块受伤 */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!(this.level() instanceof ServerLevel serverLevel)) return false;
        Optional<LivingEntity> damageResult = this.canDamageSlider(source);
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            super.hurt(source, amount);
            if (!this.level().isClientSide() && source.getEntity() instanceof LivingEntity living) {
                this.mostDamageTargetGoal.addAggro(living, amount); // 受伤行为目标
            }
        } else if (damageResult.isPresent()) {
            LivingEntity attacker = damageResult.get();
            if (super.hurt(source, amount) && this.getHealth() > 0) {
                if (!this.isBossFight()) {
                    this.start();
                }
                this.setDeltaMovement(this.getDeltaMovement().scale(0.75F));

                // 控制受伤时的模型倾斜
                double a = Math.abs(this.position().x() - attacker.position().x());
                double c = Math.abs(this.position().z() - attacker.position().z());
                if (a > c) {
                    this.setHurtAngleZ(1);
                    this.setHurtAngleX(0);
                    if (this.position().x() > attacker.position().x()) {
                        this.setHurtAngleZ(-1);
                    }
                } else {
                    this.setHurtAngleX(1);
                    this.setHurtAngleZ(0);
                    if (this.position().z() > attacker.position().z()) {
                        this.setHurtAngleX(-1);
                    }
                }
                this.setHurtAngle(0.7F - 0.4F * this.getHealth() / this.getMaxHealth());

                if (!this.level().isClientSide() && source.getEntity() instanceof LivingEntity living) {
                    this.mostDamageTargetGoal.addAggro(living, amount); // 受伤行为目标
                }
                return true;
            }
        }
        return false;
    }

    /** 检查伤害条件并提示玩家 */
    private Optional<LivingEntity> canDamageSlider(DamageSource source) {
        if (this.level().getDifficulty() != Difficulty.PEACEFUL) {
            if (source.getDirectEntity() instanceof LivingEntity attacker) {
                if (this.getDungeon() == null || this.getDungeon().isPlayerWithinRoomInterior(this, attacker)) { // 仅在首领房间内允许造成伤害
                    if (attacker.getMainHandItem().is(AetherIITags.Items.SLIDER_DAMAGING_ITEMS)
                            || attacker.getMainHandItem().isCorrectToolForDrops(AetherIIBlocks.UNDERSHALE_BRICKS.get().defaultBlockState())) { // 检查工具类型
                        return Optional.of(attacker);
                    } else {
                        return this.sendInvalidToolMessage(attacker);
                    }
                } else {
                    this.sendTooFarMessage(attacker);
                }
            } else if (source.getDirectEntity() instanceof Projectile projectile) {
                if (projectile.getOwner() instanceof LivingEntity attacker) {
                    if (this.getDungeon() == null || this.getDungeon().isPlayerWithinRoomInterior(this, attacker)) { // 仅在首领房间内允许造成伤害
                        if (projectile.getType().builtInRegistryHolder().is(AetherIITags.EntityTypes.SLIDER_DAMAGING_PROJECTILES)) {
                            return Optional.of(attacker);
                        } else {
                            return this.sendInvalidToolMessage(attacker);
                        }
                    } else {
                        return this.sendTooFarMessage(attacker);
                    }
                }
            }
        }
        return Optional.empty();
    }

    /** 提示攻击工具无效 */
    private Optional<LivingEntity> sendInvalidToolMessage(LivingEntity attacker) {
        if (!this.level().isClientSide() && attacker instanceof Player player && !this.isAwake()) {
            if (this.getChatCooldown() <= 0) {
                player.displayClientMessage(Component.translatable("gui.aether_ii.slider.message.attack.invalid"), true);
                this.setChatCooldown(15);
            }
        }
        return Optional.empty();
    }

    /** 提示攻击距离过远 */
    private Optional<LivingEntity> sendTooFarMessage(LivingEntity attacker) {
        if (!this.level().isClientSide() && attacker instanceof ServerPlayer player) {
            if (this.getChatCooldown() <= 0) {
                this.displayTooFarMessage(player); // 距离过远
                this.setChatCooldown(15);
            }
        }
        return Optional.empty();
    }

    /** 唤醒首领并关闭房间，开始战斗 */
    private void start() {
        if (this.getAwakenSound() != null) {
            this.playSound(this.getAwakenSound(), 2.5F, 1.0F / (this.getRandom().nextFloat() * 0.2F + 0.9F));
        }
        this.setHealth(this.getMaxHealth());
        this.lastHealthStage = this.getMaxHealth();
        this.setAwake(true);
        this.setBossFight(true);
        if (this.getDungeon() != null) {
            this.closeRoom();
        }
    }

    /** 重置首领战 */
    public void reset() {
        this.setDeltaMovement(Vec3.ZERO);
        this.setAwake(false);
        this.setBossFight(false);
        this.setTarget(null);
        this.setMoveDirection(null);
        this.setTargetPoint(null);
        this.setAttackCooldown(0);
        this.setMoveDelay(this.calculateMoveDelay());
        if (this.getDungeon() != null) {
            this.setPos(this.getDungeon().originCoordinates());
            this.openRoom();
        }
    }

    /** 死亡时结束战斗、开启房间并授予进度 */
    @Override
    public void die(DamageSource source) {
        this.setDeltaMovement(Vec3.ZERO);
        if (this.level() instanceof ServerLevel) {
            this.bossFight.setProgress(this.getHealth() / this.getMaxHealth()); // 强制更新首领血条
            if (this.getDungeon() != null) {
                this.getDungeon().grantAdvancements(this, source);
                // 在死亡动画更新中执行拆除
            }
        }
        if (this.isDeadOrDying()) {

            this.setAwake(true);
        }
        super.die(source);
    }

    public void setBreakTreasureVault() {
        this.breakTreasureVault = true;

    }

    @Override
    protected void tickDeath() {
        this.sliderDeathTime++;

        // 死亡动画期间仍可执行行为目标
        if (this.level() instanceof ServerLevel) {
            ProfilerFiller profilerfiller = this.level().getProfiler();
            int i = this.tickCount + this.getId();
            if (i % 2 != 0 && this.tickCount > 1) {
                profilerfiller.push("targetSelector");
                this.targetSelector.tickRunningGoals(false);
                profilerfiller.pop();
                profilerfiller.push("goalSelector");
                this.goalSelector.tickRunningGoals(false);
                profilerfiller.pop();
            } else {
                profilerfiller.push("targetSelector");
                this.targetSelector.tick();
                profilerfiller.pop();
                profilerfiller.push("goalSelector");
                this.goalSelector.tick();
                profilerfiller.pop();
            }
            if (this.moveDelay > 0) {
                --this.moveDelay;
            }
            if (this.attackCooldown > 0) {
                --this.attackCooldown;
            }
        }
        if (this.breakTreasureVault && this.getMoveDelay() < 2) {
            this.level().broadcastEntityEvent(this, (byte) 60);
            this.playSound(SoundEvents.GENERIC_EXPLODE, 2.5F, 1.0F / (this.getRandom().nextFloat() * 0.2F + 0.9F));

            if (this.getDungeon() != null) {
                this.tearDownRoom();
            }
            this.remove(Entity.RemovalReason.KILLED);
            this.gameEvent(GameEvent.ENTITY_DIE);
        }
    }

    /** 生成爆炸粒子 */
    public void explode() {
        for (int i = 0; i < 16; i++) {
            double x = this.getX() + (double) (this.getRandom().nextFloat() - this.getRandom().nextFloat()) * 1.5;
            double y = this.getY() + 1.75 + (double) (this.getRandom().nextFloat() - this.getRandom().nextFloat()) * 1.5;
            double z = this.getZ() + (double) (this.getRandom().nextFloat() - this.getRandom().nextFloat()) * 1.5;
            this.level().addParticle(ParticleTypes.POOF, x, y, z, 0.0, 0.0, 0.0);
        }
        for (int i = 0; i < 64; i++) {

            double x = this.getX() + (double) (this.getRandom().nextFloat() - this.getRandom().nextFloat()) * 1.5;
            double y = this.getY() + 1.5 + (double) (this.getRandom().nextFloat() - this.getRandom().nextFloat()) * 1.5;
            double z = this.getZ() + (double) (this.getRandom().nextFloat() - this.getRandom().nextFloat()) * 1.5;
            float xMove = (this.getRandom().nextFloat() - this.getRandom().nextFloat()) * 10;
            float yMove = (this.getRandom().nextFloat() - this.getRandom().nextFloat()) * 10;
            float zMove = (this.getRandom().nextFloat() - this.getRandom().nextFloat()) * 10;

            this.level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, AetherIIBlocks.SENTRY_BASE_BRICKS.get().defaultBlockState()), x, y, z, xMove, yMove, zMove);
        }
    }

    private static final Map<Projectile, UUID> LAST_DEFLECTOR = new WeakHashMap<>();

    public static void deflectProjectile(ProjectileImpactEvent event) {
        if (!(event.getRayTraceResult() instanceof EntityHitResult hit)
                || !(hit.getEntity() instanceof Slider slider)) return;
        Projectile deflected = event.getProjectile();
        if (deflected.getType().is(AetherIITags.EntityTypes.SLIDER_DAMAGING_PROJECTILES)) return;
        event.setCanceled(true);
        if (slider.level().isClientSide || slider.getUUID().equals(LAST_DEFLECTOR.put(deflected, slider.getUUID()))) return;
        float rotation = 170.0F + slider.getRandom().nextFloat() * 20.0F;
        deflected.setDeltaMovement(deflected.getDeltaMovement().scale(-0.2F));
        deflected.setYRot(deflected.getYRot() + rotation);
        deflected.yRotO += rotation;
        deflected.hasImpulse = true;
        if (deflected instanceof EntityUtil.AcceleratingProjectile projectile) {
            projectile.setAcceleration(projectile.getAcceleration() * 0.5D);
        } else if (deflected instanceof AbstractHurtingProjectile fireball) {
            fireball.xPower *= -0.5D;
            fireball.yPower *= -0.5D;
            fireball.zPower *= -0.5D;
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    /** 免疫击退 */
    @Override
    public void knockback(double strength, double x, double z) {
    }

    /** 禁止推动 */
    @Override
    public void push(double x, double y, double z) {
    }

    @Override
    public void setDeltaMovement(Vec3 deltaMovement) {
        if (this.isAwake()) {
            super.setDeltaMovement(deltaMovement);
        }
    }

    /** 即使构造时已标记持久化，仍需保留此检查 */
    @Override
    public void checkDespawn() {
    }

    /** 击败首领时逐一处理房间内方块 */
    @Nullable
    @Override
    public BlockState convertBlock(Level level, BlockPos pos, BlockState oldState) {
        if (oldState.getBlock() instanceof CopyBlock && !oldState.getValue(CopyBlock.EMPTY)) {
            if (level.getBlockEntity(pos) instanceof CopyBlockEntity blockEntity) {
                return blockEntity.destroy(level, pos);
            }
        }
        if (oldState.getBlock() instanceof GroundTrapBlock && oldState.getValue(GroundTrapBlock.LOCKED)) {
            return oldState.setValue(GroundTrapBlock.LOCKED, false);
        }
        return null;
    }

    /** 开始追踪附近参战玩家并显示血条 */
    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        AetherIINetwork.sendToPlayer(player, new BossInfoPacket.Display(this.bossFight.getId(), this.getId()));
        if (this.getDungeon() == null || this.getDungeon().isPlayerTracked(this, player)) {
            this.bossFight.addPlayer(player);
        }
    }

    /** 停止追踪参战玩家并移除血条 */
    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        AetherIINetwork.sendToPlayer(player, new BossInfoPacket.Remove(this.bossFight.getId(), this.getId()));
        this.bossFight.removePlayer(player);
    }

    /** 玩家进入地牢时加入战斗 */
    @Override
    public void onDungeonPlayerAdded(@Nullable Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            this.bossFight.addPlayer(serverPlayer);
        }
    }

    /** 玩家离开地牢时移出战斗 */
    @Override
    public void onDungeonPlayerRemoved(@Nullable Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            this.bossFight.removePlayer(serverPlayer);
        }
    }

    /** 是否已唤醒 */
    public boolean isAwake() {
        return this.getEntityData().get(DATA_AWAKE_ID);
    }

    /** 设置唤醒状态 */
    public void setAwake(boolean awake) {
        this.getEntityData().set(DATA_AWAKE_ID, awake);
    }

    /** 首领名称 */
    @Override
    public Component getBossName() {
        if (this.hasCustomName()) {
            return this.getCustomName();
        } else {
            return this.getEntityData().get(DATA_BOSS_NAME_ID);
        }
    }

    /** 同步实体与血条名称 */
    @Override
    public void setBossName(Component component) {
        this.getEntityData().set(DATA_BOSS_NAME_ID, component);
        this.bossFight.setName(component);
    }

    /** 受伤时的横轴倾角 */
    public float getHurtAngleX() {
        return this.getEntityData().get(DATA_HURT_ANGLE_X_ID);
    }

    /** 设置受伤时的横轴倾角 */
    public void setHurtAngleX(float hurtAngleX) {
        this.getEntityData().set(DATA_HURT_ANGLE_X_ID, hurtAngleX);
    }

    /** 受伤时的纵深轴倾角 */
    public float getHurtAngleZ() {
        return this.getEntityData().get(DATA_HURT_ANGLE_Z_ID);
    }

    /** 设置受伤时的纵深轴倾角 */
    public void setHurtAngleZ(float hurtAngleZ) {
        this.getEntityData().set(DATA_HURT_ANGLE_Z_ID, hurtAngleZ);
    }

    /** 受伤倾斜幅度 */
    public float getHurtAngle() {
        return this.getEntityData().get(DATA_HURT_ANGLE_ID);
    }

    /** 设置受伤倾斜幅度 */
    public void setHurtAngle(float hurtAngle) {
        this.getEntityData().set(DATA_HURT_ANGLE_ID, hurtAngle);
    }

    /** 青铜地牢房间追踪器 */
    @Nullable
    @Override
    public BossRoomTracker getDungeon() {
        return this.bronzeDungeon;
    }

    /** 设置青铜地牢追踪器 */
    @Override
    public void setDungeon(@Nullable BossRoomTracker dungeon) {
        this.bronzeDungeon = dungeon;
    }

    /** 战斗是否进行且血条可见 */
    @Override
    public boolean isBossFight() {
        return this.bossFight.isVisible();
    }

    /** 同步战斗状态和血条可见性 */
    @Override
    public void setBossFight(boolean isFighting) {
        this.bossFight.setVisible(isFighting);
    }

    /** 首领血条 */
    @Nullable
    @Override
    public ResourceLocation getBossBarTexture() {
        return ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "boss_bar/slider");
    }

    /** 首领血条背景资源 */
    @Nullable
    @Override
    public ResourceLocation getBossBarBackgroundTexture() {
        return ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "boss_bar/slider_background");
    }

    /** 首领战音乐 */
    @Nullable
    @Override
    public Music getBossMusic() {
        return SLIDER_MUSIC;
    }

    /** 聊天提示剩余冷却 */
    public int getChatCooldown() {
        return this.chatCooldown;
    }

    /** 设置聊天提示冷却 */
    public void setChatCooldown(int cooldown) {
        this.chatCooldown = cooldown;
    }

    @Nullable
    public Direction getMoveDirection() {
        return this.moveDirection;
    }

    public void setMoveDirection(@Nullable Direction moveDirection) {
        this.moveDirection = moveDirection;
    }

    public int getMoveDelay() {
        return this.moveDelay;
    }

    public void setMoveDelay(int moveDelay) {
        this.moveDelay = moveDelay;
    }

    @Nullable
    public Vec3 findTargetPoint() {
        Vec3 pos = this.targetPoint;
        if (pos != null) {
            return pos;
        } else {
            LivingEntity target = getTarget();
            return target == null ? null : target.position();
        }
    }

    @Nullable
    public Vec3 getTargetPoint() {
        return this.targetPoint;
    }

    public void setTargetPoint(@Nullable Vec3 targetPoint) {
        this.targetPoint = targetPoint;
    }

    public int attackCooldown() {
        return this.attackCooldown;
    }

    public void setAttackCooldown(int attackCooldown) {
        this.attackCooldown = attackCooldown;
    }

    /** 恢复移动前的随机冷却 */
    public int calculateMoveDelay() {
        return this.isCritical() ? 1 + this.getRandom().nextInt(10) : 2 + this.getRandom().nextInt(14);
    }

    public static Direction calculateDirection(double x, double y, double z) {
        double absX = Math.abs(x);
        double absY = Math.abs(y);
        double absZ = Math.abs(z);
        if (absY > absX && absY > absZ) {
            return y > 0 ? Direction.UP : Direction.DOWN;
        } else if (absX > absZ) {
            return x > 0 ? Direction.EAST : Direction.WEST;
        } else {
            return z > 0 ? Direction.SOUTH : Direction.NORTH;
        }
    }

    /** 沿指定轴构建相邻碰撞箱 */
    public static AABB calculateAdjacentBox(AABB box, Direction direction) {
        double minX = box.minX;
        double minY = box.minY;
        double minZ = box.minZ;
        double maxX = box.maxX;
        double maxY = box.maxY;
        double maxZ = box.maxZ;
        if (direction == Direction.UP) {
            minY = maxY;
            maxY += 1;
        } else if (direction == Direction.DOWN) {
            maxY = minY;
            minY -= 1;
        } else if (direction == Direction.NORTH) {
            maxZ = minZ;
            minZ -= 1;
        } else if (direction == Direction.SOUTH) {
            minZ = maxZ;
            maxZ += 1;
        } else if (direction == Direction.EAST) {
            minX = maxX;
            maxX += 1;
        } else { // 西侧
            maxX = minX;
            minX -= 1;
        }
        return new AABB(minX, minY, minZ, maxX, maxY, maxZ);
    }

    /** 按当前状态计算加速度 */
    public float getVelocityIncrease() {
        return Math.max(this.isCritical() ? 0.045F - (this.getHealth() / 10000) : 0.035F - (this.getHealth() / 30000), 400.0F / 30000);
    }

    /** 生命值降至四分之一时进入危急阶段 */
    public boolean isCritical() {
        return this.getHealth() <= this.getMaxHealth() / 4.0F;
    }

    /** 最大速度限制 */
    public float getMaxVelocity() {
        return 2.5F;
    }

    @Override
    public void setCustomName(@Nullable Component name) {
        super.setCustomName(name);
        this.setBossName(name);
    }

    protected SoundEvent getAwakenSound() {
        return AetherIISoundEvents.ENTITY_SLIDER_AWAKEN.get();
    }

    public SoundEvent getCollideSound() {
        return AetherIISoundEvents.ENTITY_SLIDER_COLLIDE.get();
    }

    public SoundEvent getMoveSound() {
        return AetherIISoundEvents.ENTITY_SLIDER_MOVE.get();
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return AetherIISoundEvents.ENTITY_SLIDER_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return AetherIISoundEvents.ENTITY_SLIDER_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return AetherIISoundEvents.ENTITY_SLIDER_DEATH.get();
    }

    @Override
    public SoundSource getSoundSource() {
        return SoundSource.HOSTILE;
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        return target.canBeSeenAsEnemy();
    }

    /** 免疫爆炸 */
    @Override
    public boolean ignoreExplosion() {
        return true;
    }

    @Override
    public float getYRot() {
        return 0;
    }

    /** 检查能否像方块一样碰撞 */
    @Override
    public boolean canBeCollidedWith() {
        return !this.isAwake();
    }

    /** 禁止推动 */
    @Override
    public boolean isPushable() {
        return false;
    }

    /** 忽略重力 */
    @Override
    public boolean isNoGravity() {
        return true;
    }

    /** 忽略摩擦 */
    @Override
    public boolean shouldDiscardFriction() {
        return true;
    }

    /** 不受流体影响 */
    @Override
    public boolean isAffectedByFluids() {
        return false;
    }

    /** 禁止着火 */
    @Override
    public boolean displayFireAnimation() {
        return false;
    }

    /** 免疫冻结 */
    @Override
    public boolean isFullyFrozen() {
        return false;
    }

    /** 禁止播放脚步声 */
    @Override
    protected Entity.MovementEmission getMovementEmission() {
        return Entity.MovementEmission.EVENTS;
    }

    /** 保存首领数据 */
    @Override
    public void addAdditionalSaveData(CompoundTag output) {
        super.addAdditionalSaveData(output);
        this.addBossSaveData(output);
        output.putBoolean("Awake", this.isAwake());
        output.putFloat("LastHealthStage", this.lastHealthStage);
    }

    /** 读取首领数据 */
    @Override
    public void readAdditionalSaveData(CompoundTag input) {
        super.readAdditionalSaveData(input);
        this.readBossSaveData(input);
        this.setAwake(input.getBoolean("Awake"));
        this.bossFight.setProgress(this.getHealth() / this.getMaxHealth());
        this.lastHealthStage = (input.contains("LastHealthStage", 99) ? input.getFloat("LastHealthStage") : this.getMaxHealth());
    }

    @Override
    public void writeSpawnData(FriendlyByteBuf buffer) {
        this.writeBossSpawnData(buffer);
    }

    @Override
    public void readSpawnData(FriendlyByteBuf buffer) {
        this.readBossSpawnData(buffer);
    }
}
