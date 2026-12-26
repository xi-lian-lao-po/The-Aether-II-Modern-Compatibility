package com.aetherteam.aetherii.entity.passive;

import com.aetherteam.aetherii.AetherIITags;
import com.aetherteam.aetherii.attachment.AetherIIDataAttachments;
import com.aetherteam.aetherii.client.AetherIIClientProxy;
import com.aetherteam.aetherii.client.sound.AetherIISoundEvents;
import com.aetherteam.aetherii.compat.forge.AetherIIAttachments;
import com.aetherteam.aetherii.compat.forge.AetherIINetwork;
import com.aetherteam.aetherii.entity.AetherIIEntityTypes;
import com.aetherteam.aetherii.entity.EntityUtil;
import com.aetherteam.aetherii.entity.ai.goal.FallingRandomStrollGoal;
import com.aetherteam.aetherii.entity.ai.navigator.FallPathNavigation;
import com.aetherteam.aetherii.mixin.mixins.common.accessor.EntityAccessor;
import com.aetherteam.aetherii.mixin.mixins.common.accessor.ServerGamePacketListenerImplAccessor;
import com.aetherteam.aetherii.network.packet.clientbound.AerbunnyMessagePacket;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.event.ForgeEventFactory;

import java.util.EnumSet;
import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;

public class Aerbunny extends AetherTamableAnimal {
    public static int PUFF_PARTICLE_EVENT = 100;

    private static final EntityDataAccessor<Integer> DATA_PUFFINESS_ID = SynchedEntityData.defineId(Aerbunny.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_PUFF_COOLDOWN_ID = SynchedEntityData.defineId(Aerbunny.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_LAST_Y_ID = SynchedEntityData.defineId(Aerbunny.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_AFRAID_TIME_ID = SynchedEntityData.defineId(Aerbunny.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_FAST_FALLING_ID = SynchedEntityData.defineId(Aerbunny.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_COLLAR_COLOR = SynchedEntityData.defineId(Aerbunny.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Optional<UUID>> DATA_VEHICLE_REFERENCE = SynchedEntityData.defineId(Aerbunny.class, EntityDataSerializers.OPTIONAL_UUID);

    private static final int MAXIMUM_PUFFS = 11;

    private int puffSubtract;

    public Aerbunny(EntityType<? extends Aerbunny> type, Level level) {
        super(type, level);
        this.moveControl = new AerbunnyMoveControl(this);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(2, new RunWhenAfraid(this, 1.3));
        this.goalSelector.addGoal(3, new BreedGoal(this, 1.0));
        this.goalSelector.addGoal(4, new TemptGoal(this, 1.2, Ingredient.of(AetherIITags.Items.AERBUNNY_FOOD), false));
        this.goalSelector.addGoal(5, new FollowOwnerGoal(this, 1.1F, 10.0F, 2.0F, false));

        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(7, new FallingRandomStrollGoal(this, 1.0, 80));
    }

    public static AttributeSupplier.Builder createMobAttributes() {
        return Animal.createMobAttributes()
                .add(Attributes.MOVEMENT_SPEED, 0.28);
    }

    @Override
    public void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_PUFFINESS_ID, 0);
        this.entityData.define(DATA_PUFF_COOLDOWN_ID, 0);
        this.entityData.define(DATA_LAST_Y_ID, Float.MAX_VALUE);
        this.entityData.define(DATA_AFRAID_TIME_ID, 0);
        this.entityData.define(DATA_FAST_FALLING_ID, false);
        this.entityData.define(DATA_COLLAR_COLOR, DyeColor.BLUE.getId());
        this.entityData.define(DATA_VEHICLE_REFERENCE, Optional.empty());
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new FallPathNavigation(this, level);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == PUFF_PARTICLE_EVENT) {
            this.spawnPuffParticles();
        } else {
            super.handleEntityEvent(id);
        }
    }

    /** 处理缓降、蓬松度与骑乘 */
    @Override
    public void tick() {
        super.tick();
        if (!this.isFastFalling()) { // 未进入快速下落时缓降
            this.handleFallSpeed();
        } else if (this.onGround()) {
            this.setFastFalling(false);
        }
        this.setPuffiness(this.getPuffiness() - this.puffSubtract);
        if (this.getPuffiness() > 0) {
            this.puffSubtract = 1;
        } else {
            this.puffSubtract = 0;
            this.setPuffiness(0);
        }
        this.handlePlayerInput();

        boolean blockIntersection = false;
        if (this.getVehicle() != null) {
            AABB vehicleBounds = this.getVehicle().getBoundingBox();
            BlockPos minPos = BlockPos.containing(vehicleBounds.minX, vehicleBounds.minY, vehicleBounds.minZ);
            BlockPos maxPos = BlockPos.containing(vehicleBounds.maxX, vehicleBounds.maxY, vehicleBounds.maxZ);
            for (int x = minPos.getX(); x <= maxPos.getX(); x++) {
                for (int y = minPos.getY(); y <= maxPos.getY(); y++) {
                    for (int z = minPos.getZ(); z <= maxPos.getZ(); z++) {
                        BlockPos pos = BlockPos.containing(x, y, z);
                        BlockState blockState = this.level().getBlockState(pos);
                        VoxelShape shape = blockState.getShape(this.getVehicle().level(), this.getVehicle().blockPosition());
                        for (AABB aabb : shape.toAabbs()) {
                            AABB offset = aabb.move(pos);
                            if (vehicleBounds.intersects(offset)) {
                                blockIntersection = true;
                            }
                        }
                    }
                }
            }
        }

        if (!this.level().isClientSide()) {
            if (this.getVehicle() != null && (this.getVehicle().onGround() || (this.getVehicle().isInWaterOrBubble() || this.getVehicle().isInLava()) || blockIntersection)) { // 接触表面后重置下落起点
                this.setLastY(Float.MAX_VALUE);
            }
        }

        if (this.getVehicle() == null) {
            this.setPuffCooldown(0);
        } else if (this.getPuffCooldown() > 0) {
            this.setPuffCooldown(this.getPuffCooldown() - 1);
        }
    }

    /** 更新惊吓持续时间 */
    @Override
    public void aiStep() {
        super.aiStep();
        if (this.getAfraidTime() > 0) {
            this.setAfraidTime(this.getAfraidTime() - 1);
        }
    }

    /** 使实体缓慢下落 */
    private void handleFallSpeed() {
        AttributeInstance gravity = this.getAttribute(ForgeMod.ENTITY_GRAVITY.get());
        if (gravity != null) {
            double fallSpeed = Math.min(gravity.getValue() * -1.25, -0.1); // 限制受重力影响时的最低下落速度
            if (this.getDeltaMovement().y() < fallSpeed) {
                this.setDeltaMovement(this.getDeltaMovement().x(), fallSpeed, this.getDeltaMovement().z());
            }
        }
    }

    /** 使玩家缓降并处理额外跳跃 */
    private void handlePlayerInput() {
        if (this.getVehicle() instanceof Player player) {
            if (player.isSpectator()) {
                this.stopRiding();
            }

            EntityUtil.copyRotations(this, player);

            if (!player.onGround() && !player.isFallFlying()) {
                AttributeInstance playerGravity = player.getAttribute(ForgeMod.ENTITY_GRAVITY.get());
                if (playerGravity != null) {
                    if (!player.getAbilities().flying && playerGravity.getValue() > 0.02 && !player.isInWater()  ) {  // 限制受重力影响时的最低下落速度
                        if (!player.getUseItem().is(AetherIITags.Items.TOOLS_GLIDERS)) {
                            player.setDeltaMovement(player.getDeltaMovement().add(0.0, 0.05, 0.0));
                        }
                    }
                }

                var data = AetherIIAttachments.get(player, AetherIIDataAttachments.PLAYER);
                if (player.getDeltaMovement().y() <= 0.0) {
                    if (this.getLastY() == Float.MAX_VALUE) { // 记录玩家开始下落时的位置
                        this.setLastY((float) this.position().y());
                    }
                    // 仅在飞兔低于上次记录位置时允许跳跃
                    if (!player.onGround() && data.isJumping() && this.position().y() < this.getLastY() - 1.1) {
                        if (this.getPuffCooldown() <= 0) { // 同时检查冷却
                            if (this.level().isClientSide()) {
                                player.setDeltaMovement(player.getDeltaMovement().x(), 0.125, player.getDeltaMovement().z());
                            } else {
                                this.puff();
                                this.level().broadcastEntityEvent(this, (byte) Aerbunny.PUFF_PARTICLE_EVENT);
                                this.setPuffCooldown(20);
                                this.setLastY(Float.MAX_VALUE);
                            }
                        }
                    }
                }
            } else if (player.isFallFlying()) { // 装备鞘翅时解除骑乘
                this.stopRiding();
            }
            if (player instanceof ServerPlayer serverPlayer) { // 避免正常缓降被判为异常飞行
                ServerGamePacketListenerImplAccessor serverGamePacketListenerImplAccessor = (ServerGamePacketListenerImplAccessor) serverPlayer.connection;
                serverGamePacketListenerImplAccessor.aether_ii$setAboveGroundTickCount(0);
            }
        }
    }

    /** 入水时解除骑乘 */
    @Override
    public void baseTick() {
        if (this.getVehicle() instanceof Player vehicle) {
            if (!vehicle.isCrouching() && this.getBoundingBox().getYsize() != 0.03F) {
                this.refreshDimensions();
            } else if (vehicle.isCrouching() && this.getBoundingBox().getYsize() == 0.03F) {
                this.refreshDimensions();
            }
        }
        super.baseTick();
        if (this.isAlive() && this.isPassenger() && this.getVehicle() != null) {
            if (this.isInWater() && this.getFluidHeight(FluidTags.WATER) > this.getFluidJumpThreshold()
                    || this.isInLava()
                 ) {
                float f = this.getJumpPower();
                if (!this.getVehicle().isShiftKeyDown()) {
                    if (!(f <= 1.0E-5F)) {
                        Vec3 vec3 = this.getVehicle().getDeltaMovement();
                        this.getVehicle().setDeltaMovement(vec3.x, Math.max(0.025, vec3.y), vec3.z);
                        if (this.getVehicle() instanceof Player player && AetherIIAttachments.get(player, AetherIIDataAttachments.PLAYER).isJumping()) {
                            player.setDeltaMovement(player.getDeltaMovement().add(0.0, 0.015, 0.0));
                        }
                    }
                }
            }
        }
    }

    /** 右键切换飞兔骑乘状态 */
    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);

        InteractionResult result = super.mobInteract(player, hand);

        if (!result.consumesAction()) {
            result = itemStack.interactLivingEntity(player, this, hand);
            if (result.consumesAction()) {
                return result;
            }
            if (this.isTame()) {
                if (this.isOwnedBy(player)) {
                    DyeColor dyeColor = DyeColor.getColor(itemStack);
                    if (dyeColor != null) {
                        if (dyeColor != this.getCollarColor()) {
                            if (!this.level().isClientSide()) {
                                this.setCollarColor(dyeColor);
                                if (!player.getAbilities().instabuild) itemStack.shrink(1);
                                this.setPersistenceRequired();
                            }
                            return InteractionResult.SUCCESS;
                        }
                    } else if (this.isFood(itemStack) && this.getHealth() < this.getMaxHealth()) {
                        var food = itemStack.getFoodProperties(this);
                        var sound = itemStack.getEatingSound();
                        this.usePlayerItem(player, hand, itemStack);
                        this.heal(food == null ? 2.0F : 2.0F * food.getNutrition());
                        this.playSound(sound);
                        return InteractionResult.SUCCESS;
                    }

                    if (!result.consumesAction() && player.isShiftKeyDown()) {
                        this.setOrderedToSit(!this.isOrderedToSit());
                        result = InteractionResult.SUCCESS;
                    }
                }
            } else if (itemStack.is(AetherIITags.Items.AERBUNNY_TAME_ITEMS) && this.getAfraidTime() <= 0) {
                if (!this.level().isClientSide()) {
                    this.usePlayerItem(player, hand, itemStack);
                    if (this.random.nextInt(3) == 0 && !ForgeEventFactory.onAnimalTame(this, player)) {
                        this.tame(player);
                        this.setOrderedToSit(true);
                        this.level().broadcastEntityEvent(this, (byte) 7);
                    } else {
                        this.level().broadcastEntityEvent(this, (byte) 6);
                    }
                    this.setPersistenceRequired();
                }

                return InteractionResult.SUCCESS;
            }

            if (this.isTame() && !this.isFood(itemStack)) {
                if (!(this.getVehicle() instanceof Player vehicle) || vehicle.equals(player)) { // 仅允许当前携带者交互
                    // 潜行且没有其他交互时切换骑乘
                    if ((this.getVehicle() != null || result == InteractionResult.PASS || result == InteractionResult.FAIL) && !super.isInWall()) {
                        result = this.ridePlayer(player);
                    }
                }
            }
        }

        return result;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        double d0 = this.getType().getDimensions().makeBoundingBox(this.position()).getSize();
        if (Double.isNaN(d0)) {
            d0 = 1.0F;
        }
        d0 *= 64.0 * getViewScale();
        return distance < d0 * d0;
    }

    /** 处理飞兔上下肩 */
    private InteractionResult ridePlayer(Player player) {
        if (!this.isBaby() && (!this.isTame() || this.isTame() && this.isOwnedBy(player))) {
            if (this.isPassenger()) {
                if (this.isTame()) {
                    this.setOrderedToSit(true);
                }
                // 解除骑乘
                this.stopRiding();
                this.setFastFalling(true); // 离开肩膀后快速下落
                Vec3 playerMovement = player.getDeltaMovement();
                this.setDeltaMovement(playerMovement.x() * 5, playerMovement.y() * 0.5 + 0.5, playerMovement.z() * 5);
                this.level().playSound(player, this, AetherIISoundEvents.ENTITY_AERBUNNY_LAND.get(), SoundSource.NEUTRAL, 1.0F, (this.getRandom().nextFloat() - this.getRandom().nextFloat()) * 0.2F + 1.0F);
            } else if (this.startRiding(player)) { // 开始骑乘
                if (this.isTame()) {
                    this.setOrderedToSit(false);
                }
                if (!player.level().isClientSide()) {
                    AetherIIAttachments.get(player, AetherIIDataAttachments.AERBUNNY_MOUNT).setMountedAerbunny(this);
                }
                this.level().playSound(player, this, AetherIISoundEvents.ENTITY_AERBUNNY_LIFT.get(), SoundSource.NEUTRAL, 1.0F, (this.getRandom().nextFloat() - this.getRandom().nextFloat()) * 0.2F + 1.0F);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    public boolean startRiding(Entity vehicle, boolean force) {
        return startRiding(vehicle, force, true);
    }

    public boolean startRiding(Entity vehicle, boolean force, boolean sendEventAndTriggers) {
        if (vehicle == this.getVehicle()) {
            return false;
        } else if (!((EntityAccessor) vehicle).callCouldAcceptPassenger()) {
            return false;
        } else {
            for (Entity entity = vehicle; entity.getVehicle() != null; entity = entity.getVehicle()) {
                if (entity.getVehicle() == this) {
                    return false;
                }
            }

            if (!ForgeEventFactory.canMountEntity(this, vehicle, true)) {
                return false;
            } else if (force || this.canRide(vehicle) && ((EntityAccessor) vehicle).callCanAddPassenger(this)) {
                if (this.isPassenger()) {
                    this.stopRiding();
                }

                this.setPose(Pose.STANDING);
                ((EntityAccessor) this).aether_ii$setVehicle(vehicle);
                ((EntityAccessor) this.getVehicle()).callAddPassenger(this);
                if (sendEventAndTriggers) {
                    this.level().gameEvent(this, GameEvent.ENTITY_MOUNT, this.getVehicle().position());
                    ((EntityAccessor) vehicle).callGetIndirectPassengersStream().filter((entity) -> entity instanceof ServerPlayer).forEach((player) -> CriteriaTriggers.START_RIDING_TRIGGER.trigger((ServerPlayer) player));
                }
                if (this.getVehicle() instanceof Player player) {
                    this.setVehicleReference(Optional.of(player.getUUID()));
                    if (player instanceof ServerPlayer serverPlayer && !this.firstTick) {
                        AetherIINetwork.sendToPlayer(serverPlayer, new AerbunnyMessagePacket());
                    }
                }
                return true;
            } else {
                return false;
            }
        }
    }

    /** 停止追踪肩上的飞兔 */
    @Override
    public void stopRiding() {
        if (this.getVehicle() instanceof Player player) {
            AetherIIAttachments.get(player, AetherIIDataAttachments.AERBUNNY_MOUNT).setMountedAerbunny(null);
        }
        if (this.getVehicleReference().isPresent()) {
            this.setVehicleReference(Optional.empty());
        }
        super.stopRiding();

        this.refreshDimensions();
    }

    /** 被玩家击中时进入惊吓状态 */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!(this.level() instanceof ServerLevel serverLevel)) return false;
        boolean flag = super.hurt(source, amount);
        if (flag && source.getEntity() instanceof Player) {
            this.setAfraidTime(100 + this.getRandom().nextInt(50));
        }
        return flag;
    }

    /** 处理空中小跳 */
    protected void midairJump() {
        Vec3 motion = this.getDeltaMovement();
        if (motion.y() < 0) {
            this.puff();
            this.level().broadcastEntityEvent(this, (byte) PUFF_PARTICLE_EVENT);
        }
        this.setDeltaMovement(new Vec3(motion.x(), 0.25, motion.z()));
    }

    /** 将动画蓬松度设为最大 */
    public void puff() {
        if (this.level() instanceof ServerLevel) {
            this.setPuffiness(MAXIMUM_PUFFS);
        }
        this.level().playSound(null, this, AetherIISoundEvents.ENTITY_AERBUNNY_HOP.get(), SoundSource.NEUTRAL, 2.0F, (this.getRandom().nextFloat() - this.getRandom().nextFloat()) * 0.2F + 1.0F);
    }

    private void spawnPuffParticles() {
        for (int i = 0; i < 5; i++) {
            EntityUtil.spawnMovementExplosionParticles(this);
        }
    }

    /** 动画蓬松度 */
    public int getPuffiness() {
        return this.entityData.get(DATA_PUFFINESS_ID);
    }

    /** 设置动画蓬松度 */
    public void setPuffiness(int puffiness) {
        this.entityData.set(DATA_PUFFINESS_ID, puffiness);
    }

    public int getPuffCooldown() {
        return this.entityData.get(DATA_PUFF_COOLDOWN_ID);
    }

    public void setPuffCooldown(int cooldown) {
        this.entityData.set(DATA_PUFF_COOLDOWN_ID, cooldown);
    }

    public float getLastY() {
        return this.entityData.get(DATA_LAST_Y_ID);
    }

    public void setLastY(float y) {
        this.entityData.set(DATA_LAST_Y_ID, y);
    }

    /** 惊吓剩余时间 */
    public int getAfraidTime() {
        return this.entityData.get(DATA_AFRAID_TIME_ID);
    }

    /** 设置惊吓持续时间 */
    public void setAfraidTime(int afraidTime) {
        this.entityData.set(DATA_AFRAID_TIME_ID, afraidTime);
    }

    /** 是否快速下落 */
    public boolean isFastFalling() {
        return this.entityData.get(DATA_FAST_FALLING_ID);
    }

    /** 切换快速下落 */
    public void setFastFalling(boolean fastFalling) {
        this.entityData.set(DATA_FAST_FALLING_ID, fastFalling);
    }

    /** 动画每次扣除的蓬松度 */
    public int getPuffSubtract() {
        return this.puffSubtract;
    }

    public DyeColor getCollarColor() {
        return DyeColor.byId(this.entityData.get(DATA_COLLAR_COLOR));
    }

    public void setCollarColor(DyeColor pCollarColor) {
        this.entityData.set(DATA_COLLAR_COLOR, pCollarColor.getId());
    }

    public Optional<UUID> getVehicleReference() {
        return this.entityData.get(DATA_VEHICLE_REFERENCE);
    }

    public void setVehicleReference(Optional<UUID> reference) {
        this.entityData.set(DATA_VEHICLE_REFERENCE, reference);
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return AetherIISoundEvents.ENTITY_AERBUNNY_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return AetherIISoundEvents.ENTITY_AERBUNNY_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return AetherIISoundEvents.ENTITY_AERBUNNY_DEATH.get();
    }

    /** 空中移动速度 */
    @Override
    protected float getFlyingSpeed() {
        return this.getSpeed() * 0.216F;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(AetherIITags.Items.AERBUNNY_FOOD);
    }

    @Override
    public double getMyRidingOffset() {
        return 0.0D;
    }

    @Override
    public void rideTick() {
        super.rideTick();
        if (this.getVehicle() instanceof Player player && player.hasPose(Pose.SLEEPING)) {
            this.setPos(this.position().subtract(this.getVehicleAttachmentPoint(player)));
        }
    }

    public Vec3 getVehicleAttachmentPoint(Entity entity) {
        Vec3 vehicleAttachmentPoint = Vec3.ZERO;
        if (entity instanceof Player player && player.hasPose(Pose.SLEEPING) && player.getBedOrientation() != null) {
            vehicleAttachmentPoint = vehicleAttachmentPoint.add(0, 0.1, 0.5).yRot(-player.getBedOrientation().toYRot() * Mth.DEG_TO_RAD);
        }
        return vehicleAttachmentPoint;
    }

    @Override
    public boolean canRiderInteract() {
        if (this.getVehicle() instanceof Player player && player.level().isClientSide()) {
            return AetherIIClientProxy.isAerbunnyInteractable();
        }
        return true;
    }

    /** 检查飞兔交互条件 */
    @Override
    public boolean isPickable() {
        if (this.getVehicle() instanceof Player player && player.level().isClientSide()) {
            if (!AetherIIClientProxy.isAerbunnyInteractable()) {
                return false;
            } else {
                return player.getBoundingBox().expandTowards(player.getViewVector(0.0F)).contains(this.getBoundingBox().getCenter().add(0, this.getBoundingBox().getSize() / 2, 0));
            }
        }
        return true;
    }

    /** 避免被承载实体伤害 */
    @Override
    public boolean isInvulnerableTo(DamageSource damageSource) {
        return (this.getVehicle() != null && damageSource.getEntity() != null && damageSource.getEntity().equals(this.getOwner())) || super.isInvulnerableTo(damageSource);
    }

    /** 检查是否嵌入墙内 */
    @Override
    public boolean isInWall() {
        return !this.isPassenger() && super.isInWall();
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob entity) {
        Aerbunny aerbunny = AetherIIEntityTypes.AERBUNNY.get().create(level);
        if (aerbunny != null) {
            UUID reference = this.getOwnerUUID();
            if (reference != null) {
                aerbunny.setOwnerUUID(reference);
                aerbunny.setTame(true);
                aerbunny.setOrderedToSit(true);
            }
        }

        return aerbunny;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag output) {
        super.addAdditionalSaveData(output);
        output.putInt("AfraidTime", this.getAfraidTime());
        output.putString("CollarColor", this.getCollarColor().getSerializedName());
        if (this.getVehicleReference().isPresent()) {
            output.putUUID("VehicleUUID", this.getVehicleReference().get());
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag input) {
        super.readAdditionalSaveData(input);
        this.setAfraidTime(input.getInt("AfraidTime"));
        this.setCollarColor(DyeColor.byName(input.getString("CollarColor"), this.getCollarColor()));
        this.setVehicleReference(input.hasUUID("VehicleUUID") ? Optional.of(input.getUUID("VehicleUUID")) : Optional.empty());
    }

    @Override
    public int getMaxFallDistance() {
        return 3;
    }

    /** 设置逃跑目标 */
    public static class RunWhenAfraid extends Goal {
        private final Aerbunny aerbunny;
        private final double speedModifier;

        public RunWhenAfraid(Aerbunny aerbunny, double speedModifier) {
            this.aerbunny = aerbunny;
            this.speedModifier = speedModifier;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return this.aerbunny.getAfraidTime() > 0;
        }

        @Override
        public boolean canContinueToUse() {
            return !this.aerbunny.getNavigation().isDone() && this.aerbunny.getRandom().nextInt(20) != 0;
        }

        @Override
        public void start() {
            LivingEntity attacker = this.aerbunny.level().getNearestPlayer(this.aerbunny, 12);
            if (attacker == null) {
                return;
            }
            Vec3 position = this.aerbunny.position();
            double angle = Mth.atan2(position.x() - attacker.getX(), position.z() - attacker.getZ());
            float angleOffset = this.aerbunny.getRandom().nextFloat() * 2 - 1;
            angle += angleOffset * 0.75;
            double x = position.x() + Math.sin(angle) * 8;
            double z = position.z() + Math.cos(angle) * 8;
            boolean flag = this.aerbunny.getNavigation().moveTo(x, this.aerbunny.getY(), z, this.speedModifier);
            if (!flag) {
                this.aerbunny.getLookControl().setLookAt(attacker, 30, 30);
            }
        }

        /** 生成哭泣粒子 */
        @Override
        public void tick() {
            if (this.aerbunny.level() instanceof ServerLevel serverLevel) {
                if (this.aerbunny.getRandom().nextInt(4) == 0) {
                    serverLevel.sendParticles(ParticleTypes.SPLASH, this.aerbunny.getRandomX(0.5), this.aerbunny.getRandomY(), this.aerbunny.getRandomZ(0.5), 2, 0, 0, 0, 0);
                }
            }
        }
    }

    /** 控制飞兔跳跃 */
    public static class AerbunnyMoveControl extends MoveControl {
        private final Aerbunny aerbunny;

        public AerbunnyMoveControl(Aerbunny aerbunny) {
            super(aerbunny);
            this.aerbunny = aerbunny;
        }

        @Override
        public void tick() {
            if (this.operation == Operation.JUMPING) {
                this.mob.setSpeed((float) (this.speedModifier * this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED)));
                if (this.mob.onGround()) {
                    this.operation = Operation.WAIT;
                } else {
                    this.operation = Operation.MOVE_TO;
                }
            } else {
                super.tick();
            }
            if (this.aerbunny.zza != 0 && !this.aerbunny.isInSittingPose()) {
                if (this.aerbunny.onGround()) {
                    this.aerbunny.getJumpControl().jump();
                } else {
                    int x = Mth.floor(this.aerbunny.getX());
                    int y = Mth.floor(this.aerbunny.getBoundingBox().minY);
                    int z = Mth.floor(this.aerbunny.getZ());
                    if (this.checkForSurfaces(this.aerbunny.level(), x, y, z) && !this.aerbunny.horizontalCollision) {
                        this.aerbunny.midairJump();
                    }
                }
            }
        }

        private boolean checkForSurfaces(Level level, int x, int y, int z) {
            BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, y, z);
            if (level.getBlockState(pos.setY(y - 1)).isAir()) {
                return false;
            }
            return level.getBlockState(pos.setY(y + 2)).isAir() && level.getBlockState(pos.setY(y + 1)).isAir();
        }
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntityDimensions dimensions) {
        return 0.25F * (dimensions.height / 0.45F);
    }
}
