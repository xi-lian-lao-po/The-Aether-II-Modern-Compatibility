package com.aetherteam.aetherii;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import com.aetherteam.aetherii.compat.forge.AetherIIAttachments;

import com.aetherteam.aetherii.advancement.trigger.AetherIIAdvancementTriggers;
import com.aetherteam.aetherii.attachment.AetherIIDataAttachments;
import com.aetherteam.aetherii.block.AetherIIBlocks;
import com.aetherteam.aetherii.client.event.hooks.BiomeHooks;
import com.aetherteam.aetherii.data.resources.registries.AetherIIDamageTypes;
import com.aetherteam.aetherii.effect.buildup.EffectBuildupPresets;
import com.aetherteam.aetherii.entity.AetherIIEntityTypes;
import com.aetherteam.aetherii.event.FreezeEvent;
import com.aetherteam.aetherii.event.hooks.BlockHooks;
import com.aetherteam.aetherii.event.hooks.PlayerHooks;
import com.aetherteam.aetherii.item.AetherIIItems;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.ToolAction;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityMountEvent;
import net.minecraftforge.event.entity.EntityTravelToDimensionEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.*;
import net.minecraftforge.event.level.AlterGroundEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.event.level.BlockEvent;

import java.util.*;

public class AetherIIEventListeners {
    public static void listen(IEventBus bus) {
        AetherIIDataAttachments.init();
        bus.addListener(AetherIIEventListeners::onToolSpeed);
        bus.addListener(AetherIIEventListeners::onToolHarvest);
        // 玩家
        bus.addListener(AetherIIEventListeners::onPlayerLogin);
        bus.addListener(AetherIIEventListeners::onPlayerLogout);
        bus.addListener(AetherIIEventListeners::onPlayerJoinLevel);
        bus.addListener(AetherIIEventListeners::onPlayerRespawn);

        bus.addListener(AetherIIEventListeners::onPlayerClone);
        bus.addListener(AetherIIEventListeners::onPlayerChangedDimension);
        bus.addListener(AetherIIEventListeners::onPlayerPostTick);
        bus.addListener(AetherIIEventListeners::onPlayerRightClickBlock);
        bus.addListener(AetherIIEventListeners::onPlayerEntityInteractSpecific);
        bus.addListener(AetherIIEventListeners::onPlayerCriticalHitAttack);
        bus.addListener(AetherIIEventListeners::onPlayerAdvancementProgression);
        bus.addListener(AetherIIEventListeners::onPlayerSetSpawn);
        bus.addListener(AetherIIEventListeners::canPlayerSleep);
        bus.addListener(AetherIIEventListeners::onPlayerWakeUp);
        bus.addListener(EventPriority.LOWEST, AetherIIEventListeners::onArmorDamaged);
        bus.addListener(EventPriority.HIGHEST, true, LivingDamageEvent.class, AetherIIEventListeners::restoreArmor);
        bus.addListener(AetherIIEventListeners::onArrowJoin);
        bus.addListener(AetherIIEventListeners::onPlayerMount);

        // 实体
        bus.addListener(EventPriority.LOWEST, AetherIIEventListeners::queueLivingTick);
        bus.addListener(AetherIIEventListeners::onEntitySpawn);
        bus.addListener(AetherIIEventListeners::onEntityTravelToDimension);
        bus.addListener(AetherIIEventListeners::onEntityCauseExplosion);
        bus.addListener(AetherIIEventListeners::onProjectileImpact);

        // 生物
        bus.addListener(AetherIIEventListeners::onLivingPreDamaged);
        bus.addListener(AetherIIEventListeners::onLivingKnockBack);
        bus.addListener(AetherIIEventListeners::onLivingBlockAttack);
        bus.addListener(AetherIIEventListeners::onLivingItemUsed);
        bus.addListener(AetherIIEventListeners::onLivingDrops);
        bus.addListener(AetherIIEventListeners::onEffectRemove);

        // 方块
        bus.addListener(AetherIIEventListeners::onBreakBlock);
        bus.addListener(AetherIIEventListeners::onBlockUpdateNeighbor);
        bus.addListener(AetherIIEventListeners::onModifyBlock);
        bus.addListener(AetherIIEventListeners::onAlterGround);
        bus.addListener(AetherIIEventListeners::onBlockFreeze);
        bus.addListener(AetherIIEventListeners::onBreatheInBlock);

        // 物品
        bus.addListener(AetherIIEventListeners::onAddAttributeTooltips);

        // 世界
        bus.addListener(AetherIIEventListeners::onLevelTick);
    }

    public static void onToolSpeed(PlayerEvent.BreakSpeed event) {
        var stack = event.getEntity().getMainHandItem();
        var rule = com.aetherteam.aetherii.api.ItemReinforcement.rule(stack, event.getState(), "speed");
        if (rule == null) return;
        float speed = stack.getDestroySpeed(event.getState());
        if (speed > 0) event.setNewSpeed(event.getNewSpeed() * rule.getFloat("speed") / speed);
    }

    public static void onToolHarvest(PlayerEvent.HarvestCheck event) {
        var stack = event.getEntity().getMainHandItem();
        var rule = com.aetherteam.aetherii.api.ItemReinforcement.rule(stack, event.getTargetBlock(), "correct_for_drops");
        if (rule != null) event.setCanHarvest(rule.getBoolean("correct_for_drops"));
    }

    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        Player player = event.getEntity();

        AetherIIAttachments.get(player, AetherIIDataAttachments.PLAYER).login(player);
        AetherIIAttachments.get(player, AetherIIDataAttachments.AERBUNNY_MOUNT).login(player);
        AetherIIAttachments.get(player, AetherIIDataAttachments.ABILITY_BEHAVIOR).login(player);
        AetherIIAttachments.get(player, AetherIIDataAttachments.GUIDEBOOK_DISCOVERY).login(player);
        AetherIIAttachments.get(player, AetherIIDataAttachments.OUTPOST_TRACKER).login(player);
        BiomeHooks.sendColors(player);
    }

    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        Player player = event.getEntity();

        AetherIIAttachments.get(player, AetherIIDataAttachments.PLAYER).logout(player);
        AetherIIAttachments.get(player, AetherIIDataAttachments.ABILITY_BEHAVIOR).logout(player);
    }

    public static void onPlayerJoinLevel(EntityJoinLevelEvent event) {
        Entity entity = event.getEntity();

        if (entity instanceof Player player) {
            AetherIIAttachments.get(player, AetherIIDataAttachments.PLAYER).onJoinLevel(player);
            AetherIIAttachments.get(player, AetherIIDataAttachments.DAMAGE_SYSTEM).onJoinLevel(player);
            AetherIIAttachments.get(player, AetherIIDataAttachments.ABILITY_BEHAVIOR).onJoinLevel(player);
        }
    }

    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        onPlayerPositionRespawn(event);
        Player player = event.getEntity();

        AetherIIAttachments.get(player, AetherIIDataAttachments.OUTPOST_TRACKER).respawn(player);
    }

    public static void onPlayerPositionRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.isEndConquered()) return;
        var tracker = AetherIIAttachments.get(player, AetherIIDataAttachments.OUTPOST_TRACKER);
        var destination = tracker.findOutpostRespawnLocation(player);
        if (destination != null) {
            var pos = destination.position();
            player.teleportTo(destination.level(), pos.x, pos.y, pos.z, 0, 0);
            player.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
        }
    }

    public static void onPlayerClone(PlayerEvent.Clone event) {
        Player player = event.getEntity();

        AetherIIAttachments.get(player, AetherIIDataAttachments.GUIDEBOOK_DISCOVERY).clone(player);
    }

    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        Player player = event.getEntity();
        ResourceKey<Level> to = event.getTo();

        AetherIIAttachments.get(player, AetherIIDataAttachments.PLAYER).changeDimension(player, to);
        AetherIIAttachments.get(player, AetherIIDataAttachments.ABILITY_BEHAVIOR).changeDimension(player);
        AetherIIAttachments.get(player, AetherIIDataAttachments.AERBUNNY_MOUNT).remountAerbunny(player);
    }

    public static void onPlayerPostTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Player player = event.player;

        AetherIIAttachments.get(player, AetherIIDataAttachments.PLAYER).postTickUpdate(player);
        AetherIIAttachments.get(player, AetherIIDataAttachments.AERBUNNY_MOUNT).postTickUpdate(player);
        AetherIIAttachments.get(player, AetherIIDataAttachments.SWET_LATCH).postTickUpdate();
        AetherIIAttachments.get(player, AetherIIDataAttachments.ABILITY_BEHAVIOR).postTickUpdate(player);
        AetherIIAttachments.get(player, AetherIIDataAttachments.GUIDEBOOK_DISCOVERY).postTickUpdate(player);
        PlayerHooks.forceSpecialLoadingCrouch(player);
        PlayerHooks.mountAercloudEffects(player);
        onEntityPostTick(player);
    }

    public static void onPlayerRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        Level level = event.getLevel();
        InteractionHand hand = event.getHand();
        ItemStack itemStack = event.getItemStack();
        BlockPos pos = event.getPos();
        Direction face = event.getFace();
        boolean cancelled = false;

        cancelled = PlayerHooks.playerActivatePortal(player, level, pos, face, itemStack, hand, cancelled);
        cancelled = PlayerHooks.cancelPlacementOnAercloud(player, level, pos, itemStack, cancelled);
        cancelled = PlayerHooks.snowlogBlock(player, level, pos, itemStack, hand, cancelled);
        cancelled = PlayerHooks.ferrositeMudBottleConversion(player, level, pos, itemStack, hand, face, cancelled);
        cancelled = PlayerHooks.interactWithMimicContainer(level, pos, cancelled);

        if (cancelled) {
            event.setCanceled(true);
        }
    }

    public static void onPlayerEntityInteractSpecific(PlayerInteractEvent.EntityInteractSpecific event) {
        Player player = event.getEntity();
        InteractionHand interactionHand = event.getHand();
        Entity targetEntity = event.getTarget();
        Optional<InteractionResult> result = Optional.empty();

        PlayerHooks.milkWithSkyrootBucket(targetEntity, player, interactionHand);
        PlayerHooks.feedCarrionSprout(event.getLevel(), targetEntity, player, interactionHand);
        PlayerHooks.useGoldenWyndberry(targetEntity, player, interactionHand);

        result = PlayerHooks.pickupBucketableTarget(targetEntity, player, interactionHand, result);

        if (result.isPresent()) {
            event.setCancellationResult(result.get());
            event.setCanceled(true);
        }
    }

    public static void onPlayerCriticalHitAttack(CriticalHitEvent event) {
        Player player = event.getEntity();
        float modifier = event.getDamageModifier();

        AetherIIAttachments.get(player, AetherIIDataAttachments.DAMAGE_SYSTEM).setCriticalDamageModifier(modifier);
    }

    public static void onPlayerAdvancementProgression(AdvancementEvent.AdvancementProgressEvent event) {
        Player player = event.getEntity();
        Advancement advancementHolder = event.getAdvancement();

        AetherIIAttachments.get(player, AetherIIDataAttachments.GUIDEBOOK_DISCOVERY).progressAdvancement(player, advancementHolder);
    }

    public static void onPlayerSetSpawn(PlayerSetSpawnEvent event) {
        Player player = event.getEntity();
        BlockPos pos = event.getNewSpawn();

        if (PlayerHooks.cancelBedrollSpawn(player, pos)) {
            event.setCanceled(true);
        }
    }

    public static void canPlayerSleep(PlayerSleepInBedEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getPos() != null) {
            var level = player.level();
            event.setResult(PlayerHooks.handleBedrollSleeping(player, level, event.getPos(),
                    level.getBlockState(event.getPos()), event.getResultStatus()));
        }
    }

    public static void onPlayerWakeUp(PlayerWakeUpEvent event) {
        Player player = event.getEntity();

        PlayerHooks.breakBedrollAfterSleeping(player);
    }

    private static final Map<LivingEntity, Map<ItemStack, net.minecraft.nbt.Tag>> protectedArmor =
            new java.util.WeakHashMap<>();

    // 耐久结算位于两个伤害事件之间，保留原有的不可破坏标记。
    public static void onArmorDamaged(LivingHurtEvent event) {
        if (event.getEntity().level().isClientSide() || event.getAmount() <= 0 || !event.getSource().is(AetherIIDamageTypes.ALKAHEST)) return;
        var entity = event.getEntity();
        for (ItemStack stack : entity.getArmorSlots()) {
            if (!stack.isDamageableItem() || !com.aetherteam.aetherii.item.ItemDefaults.has(stack,
                    com.aetherteam.aetherii.item.ItemDefaults.REINFORCEMENT_TIER)) continue;
            var tag = stack.getOrCreateTag();
            protectedArmor.computeIfAbsent(entity, key -> new java.util.IdentityHashMap<>()).put(stack, tag.get("Unbreakable"));
            tag.putBoolean("Unbreakable", true);
        }
    }

    private static void restoreArmor(LivingDamageEvent event) {
        if (!event.getEntity().level().isClientSide()) restoreArmorTags(event.getEntity());
    }

    private static void restoreArmorTags(LivingEntity entity) {
        var armor = protectedArmor.remove(entity);
        if (armor != null) armor.forEach((stack, old) -> {
            if (old == null) stack.removeTagKey("Unbreakable");
            else stack.getOrCreateTag().put("Unbreakable", old);
        });
    }

    private static void onArrowJoin(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.getEntity() instanceof net.minecraft.world.entity.projectile.AbstractArrow arrow
                && arrow.getOwner() instanceof LivingEntity owner && !arrow.getPersistentData().contains("aether_ii:weapon")) {
            ItemStack item = owner.getUseItem();
            if (item.isEmpty()) item = owner.getMainHandItem();
            if (!(item.getItem() instanceof net.minecraft.world.item.ProjectileWeaponItem)
                    && owner.getOffhandItem().getItem() instanceof net.minecraft.world.item.ProjectileWeaponItem) item = owner.getOffhandItem();
            arrow.getPersistentData().put("aether_ii:weapon", item.save(new net.minecraft.nbt.CompoundTag()));
        }
    }

    public static void onPlayerMount(EntityMountEvent event) {
        Entity riderEntity = event.getEntityMounting();
        Entity mountEntity = event.getEntityBeingMounted();
        boolean isDismounting = event.isDismounting();
        event.setCanceled(PlayerHooks.dismountPrevention(riderEntity, mountEntity, isDismounting));
    }

    // 此版本在生物更新前派发事件，按世界收集本刻实际更新的生物，在世界刻尾执行附件业务。
    private static final ThreadLocal<List<LivingEntity>> TICKED = ThreadLocal.withInitial(ArrayList::new);

    private static void queueLivingTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof Player)) TICKED.get().add(event.getEntity());
    }

    public static void onEntityPostTick(LivingEntity livingEntity) {
        if (!livingEntity.level().isClientSide() && !protectedArmor.isEmpty()) restoreArmorTags(livingEntity);
        if (livingEntity instanceof net.minecraft.world.entity.AgeableMob mob && mob.level() instanceof ServerLevel server) {
            PlayerHooks.updateAgeLock(mob, server);
        }
        AetherIIAttachments.get(livingEntity, AetherIIDataAttachments.DAMAGE_SYSTEM).postTickUpdate(livingEntity);
        AetherIIAttachments.get(livingEntity, AetherIIDataAttachments.EFFECTS_SYSTEM).postTickUpdate(livingEntity);
        AetherIIAttachments.get(livingEntity, AetherIIDataAttachments.ACCESSORIES).postTickUpdate(livingEntity);
    }

    public static void onEntitySpawn(MobSpawnEvent.SpawnPlacementCheck event) {
        EntityType<?> type = event.getEntityType();
        ServerLevelAccessor level = event.getLevel();
        BlockPos pos = event.getPos();
        ServerLevel serverLevel = level.getLevel();
        StructureManager structureManager = serverLevel.structureManager();
        Registry<Structure> structureRegistry = serverLevel.registryAccess().registryOrThrow(Registries.STRUCTURE);

        if (!type.builtInRegistryHolder().is(AetherIITags.EntityTypes.DUNGEON_MOBS)) {
            for (Holder<Structure> structure : structureRegistry.getTagOrEmpty(AetherIITags.Structures.DUNGEONS)) {
                StructureStart structureStart = structureManager.getStructureAt(pos, structure.value());
                if (structureStart.isValid() && structureManager.structureHasPieceAt(pos, structureStart)) {
                    event.setResult(net.minecraftforge.eventbus.api.Event.Result.DENY);
                }
            }
        }
    }

    public static void onEntityTravelToDimension(EntityTravelToDimensionEvent event) {
        Entity entity = event.getEntity();
        ResourceKey<Level> dimension = event.getDimension();

        if (entity instanceof Player player && !player.level().dimension().equals(dimension)) {
            AetherIIAttachments.get(player, AetherIIDataAttachments.AERBUNNY_MOUNT).removeAerbunny();
        }
    }

    public static void onEntityCauseExplosion(ExplosionEvent.Detonate event) {
        Explosion explosion = event.getExplosion();
        Entity directSource = explosion.getDirectSourceEntity();
        Entity indirectSource = explosion.getIndirectSourceEntity();

        if (indirectSource != null && (indirectSource.getType() == AetherIIEntityTypes.DETONATION_SENTRY.get() || indirectSource.getType() == AetherIIEntityTypes.SENTRY_GOLEM.get())) {
            event.getAffectedEntities().removeIf((entity) -> entity instanceof ItemEntity);
            event.getAffectedEntities().forEach((entity) -> {
                if (entity instanceof LivingEntity livingEntity) {
                    if (!livingEntity.isBlocking()) {
                        AetherIIAttachments.get(livingEntity, AetherIIDataAttachments.EFFECTS_SYSTEM).addBuildup(livingEntity, indirectSource, directSource, EffectBuildupPresets.STUN, 150);
                    }
                }
            });
        }
    }

    public static void onProjectileImpact(ProjectileImpactEvent event) {
        HitResult hitResult = event.getRayTraceResult();
        Projectile projectile = event.getProjectile();

        if (hitResult instanceof EntityHitResult entityHitResult) {
            if (entityHitResult.getEntity() instanceof Player player) {
                AetherIIAttachments.get(player, AetherIIDataAttachments.PLAYER).stickProjectile(projectile, player);
            }
        }
    }

    public static void onLivingPreDamaged(LivingDamageEvent event) {
        LivingEntity target = event.getEntity();
        DamageSource source = event.getSource();
        float damage = event.getAmount();

        damage = AetherIIAttachments.get(target, AetherIIDataAttachments.DAMAGE_SYSTEM).getDamageTypeModifiedValue(target, source, damage);

        event.setAmount(damage);
    }

    public static void onLivingKnockBack(LivingKnockBackEvent event) {
        LivingEntity livingEntity = event.getEntity();

        if (!event.isCanceled() && AetherIIAttachments.get(livingEntity, AetherIIDataAttachments.DAMAGE_SYSTEM).cancelKnockback(livingEntity)) {
            event.setCanceled(true);
        }
    }

    public static void onLivingBlockAttack(ShieldBlockEvent event) {
        LivingEntity livingEntity = event.getEntity();
        DamageSource source = event.getDamageSource();
        double blockedDamage = event.getBlockedDamage();

        AetherIIAttachments.get(livingEntity, AetherIIDataAttachments.DAMAGE_SYSTEM).buildUpShieldStun(livingEntity, source.getEntity(), blockedDamage);
    }

    public static void onLivingItemUsed(LivingEntityUseItemEvent.Finish event) {
        ItemStack itemStack = event.getItem();

        if (event.getEntity() instanceof Player player) {
            PlayerHooks.valkyrieTeaAbility(player, itemStack);
        }
    }

    public static void onLivingDrops(LivingDropsEvent event) {
        LivingEntity entity = event.getEntity();
        Collection<ItemEntity> drops = event.getDrops();

        AetherIIAttachments.get(entity, AetherIIDataAttachments.ACCESSORIES).dropItems(entity, drops);
        if (entity instanceof Player player) {
            AetherIIAttachments.get(player, AetherIIDataAttachments.CURRENCY).dropAll(player, drops);
        }
    }

    public static void onEffectRemove(MobEffectEvent.Remove event) {
        LivingEntity livingEntity = event.getEntity();
        Holder<MobEffect> effect = net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.wrapAsHolder(event.getEffect());
        if (effect.is(AetherIITags.MobEffects.MILK_DOESNT_CLEAR) && livingEntity.getUseItem().getItem() instanceof net.minecraft.world.item.MilkBucketItem) {
            event.setCanceled(true);
        }
    }

    public static void onBreakBlock(BlockEvent.BreakEvent event) {
        LevelAccessor level = event.getLevel();
        Player player = event.getPlayer();
        BlockPos pos = event.getPos();
        ItemStack stack = event.getPlayer().getMainHandItem();

        PlayerHooks.interactWithMimicContainer(level, pos, false);
        if (player instanceof ServerPlayer serverPlayer) {
            AetherIIAdvancementTriggers.ITEM_BREAK_BLOCK.get().trigger(serverPlayer, pos, stack);
        }
    }

    public static void onBlockUpdateNeighbor(BlockEvent.NeighborNotifyEvent event) {
        LevelAccessor levelAccessor = event.getLevel();
        BlockPos blockPos = event.getPos();
        boolean cancelled = false;

        BlockHooks.sendIcestoneFreezableUpdateEvent(levelAccessor, blockPos);

        cancelled = BlockHooks.activatePortalFromBlockUpdate(levelAccessor, blockPos, cancelled);

        if (cancelled) {
            event.setCanceled(true);
        }
    }

    public static void onModifyBlock(BlockEvent.BlockToolModificationEvent event) {
        LevelAccessor levelAccessor = event.getLevel();
        UseOnContext context = event.getContext();
        ToolAction toolAction = event.getToolAction();
        ItemStack itemStack = event.getHeldItemStack();
        BlockPos blockPos = event.getPos();
        BlockState oldState = event.getState();
        BlockState newState = oldState;

        if (!event.isSimulated() && !event.isCanceled()) {
            BlockHooks.stripMossyWisproot(levelAccessor, oldState, itemStack, toolAction, context);
            BlockHooks.stripAmberoot(levelAccessor, oldState, itemStack, toolAction, context);

            newState = AetherIIBlocks.registerBlockModifications(levelAccessor, toolAction, blockPos, oldState, newState);

            if (newState != oldState) {
                event.setFinalState(newState);
            }
        }
    }

    public static void onAlterGround(AlterGroundEvent event) {
        event.setNewAlteredState(BlockHooks.modifyPodzolAlterGroundStateProvider(event));
    }

    public static void onBlockFreeze(FreezeEvent.FreezeFromBlock event) {
        LevelAccessor level = event.getLevel();
        BlockPos sourcePos = event.getSourcePos();
        BlockPos pos = event.getPos();
        boolean cancelled = false;

        cancelled = BlockHooks.preventBlockFreezing(level, sourcePos, pos, cancelled);

        if (cancelled) {
            event.setCanceled(true);
        }
    }

    public static void onBreatheInBlock(LivingBreatheEvent event) {
        LivingEntity entity = event.getEntity();
        if (!BlockHooks.canBreathe(entity)) {
            event.setCanBreathe(false);
        }
    }

    public static void onAddAttributeTooltips(ItemTooltipEvent event) {
        ItemStack itemStack = event.getItemStack();
        List<Component> tooltipLines = new ArrayList<>();

        AetherIIItems.modifyTooltipAttributes(itemStack, tooltipLines, event);

        event.getToolTip().addAll(tooltipLines);
    }

    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        var ticked = TICKED.get();
        if (event.phase == TickEvent.Phase.START) {
            ticked.clear();
            return;
        }
        Level level = event.level;
        try {
            for (int i = 0, count = ticked.size(); i < count; i++) {
                var living = ticked.get(i);
                if (living.level() == level && !living.isRemoved()) onEntityPostTick(living);
            }
        } finally {
            ticked.clear();
        }

        AetherIIAttachments.get(level, AetherIIDataAttachments.ALKAHEST_BREAKAGE).postTickUpdate(level);
    }

}
