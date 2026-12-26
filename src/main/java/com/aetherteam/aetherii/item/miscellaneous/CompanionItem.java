package com.aetherteam.aetherii.item.miscellaneous;

import com.aetherteam.aetherii.item.ItemDefaults;
import com.aetherteam.aetherii.compat.forge.AetherIIItemData;
import com.aetherteam.aetherii.compat.forge.AetherIIAttachments;
import com.aetherteam.aetherii.attachment.AetherIIDataAttachments;
import com.aetherteam.aetherii.item.components.AetherIIDataComponents;
import com.aetherteam.aetherii.network.packet.serverbound.DiscardCompanionPacket;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import com.aetherteam.aetherii.compat.forge.AetherIINetwork;
import net.minecraftforge.event.entity.EntityTravelToDimensionEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.living.LivingEvent.LivingTickEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class CompanionItem extends Item {
    private final java.util.function.Supplier<? extends EntityType<?>> companionType;
    private final java.util.function.Supplier<SoundEvent> sound;

    public CompanionItem(java.util.function.Supplier<? extends EntityType<?>> companionType, java.util.function.Supplier<SoundEvent> sound, Item.Properties properties) {
        super(properties.stacksTo(1));
        this.companionType = companionType;
        this.sound = sound;
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity interactionTarget, InteractionHand usedHand) {
        if (interactionTarget.getType() == this.getCompanionType()
                && interactionTarget instanceof OwnableEntity owned && owned.getOwner() instanceof Player owner && owner.getUUID().equals(player.getUUID())
                && ((!AetherIIAttachments.get(interactionTarget, AetherIIDataAttachments.COMPANION) && ItemDefaults.get(stack, AetherIIDataComponents.COMPANION_UUID) == null) || UUIDsMatch(stack, interactionTarget))) {
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), this.sound.get(), SoundSource.NEUTRAL, 1.0F, 1.0F);
            CompoundTag tag = removeCompanion(interactionTarget, player);
            AetherIIItemData.set(stack, AetherIIDataComponents.COMPANION_UUID, interactionTarget.getUUID());
            AetherIIItemData.set(stack, AetherIIDataComponents.COMPANION_NBT, tag);
            player.setItemInHand(usedHand, stack);
            return InteractionResult.CONSUME;
        }
        return super.interactLivingEntity(stack, player, interactionTarget, usedHand);
    }

    @Override
    public net.minecraft.world.InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        UUID companionUUID = ItemDefaults.get(stack, AetherIIDataComponents.COMPANION_UUID);
        CompoundTag companionNBT = ItemDefaults.get(stack, AetherIIDataComponents.COMPANION_NBT);

        if (player != null && companionUUID != null) {
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), this.sound.get(), SoundSource.NEUTRAL, 1.0F, 1.0F);
            if (companionNBT != null) {
                Vec3 pos = player.position();
                for (Direction direction : Direction.Plane.HORIZONTAL.shuffledCopy(player.getRandom())) {
                    if (level.getBlockState(BlockPos.containing(pos.relative(direction, 1.0F))).isAir()) {
                        pos = pos.relative(direction, 0.5F);
                        break;
                    }
                }
                spawnCompanion(player, pos, companionUUID, companionNBT);
                AetherIIItemData.remove(stack, AetherIIDataComponents.COMPANION_NBT);
                player.setItemInHand(hand, stack);
                return net.minecraft.world.InteractionResultHolder.consume(player.getItemInHand(hand));
            } else {
                Entity companion = level instanceof ServerLevel server ? server.getEntity(companionUUID) : null;
                if (companion instanceof LivingEntity living) {
                    CompoundTag tag = removeCompanion(living, player);
                    AetherIIItemData.set(stack, AetherIIDataComponents.COMPANION_NBT, tag);
                    player.setItemInHand(hand, stack);
                    return net.minecraft.world.InteractionResultHolder.consume(player.getItemInHand(hand));
                }
            }
        }
        return super.use(level, player, hand);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        InteractionHand hand = context.getHand();
        ItemStack stack = context.getItemInHand();
        Direction face = context.getClickedFace();
        BlockPos pos = context.getClickedPos();

        UUID companionUUID = ItemDefaults.get(stack, AetherIIDataComponents.COMPANION_UUID);
        CompoundTag companionNBT = ItemDefaults.get(stack, AetherIIDataComponents.COMPANION_NBT);

        if (player != null && companionUUID != null) {
            if (companionNBT != null) {
                Vec3 spawnPos = Vec3.atBottomCenterOf(pos.relative(face));
                if (face.getAxis().isVertical()) {
                    BlockState blockState = level.getBlockState(pos);
                    VoxelShape shape = blockState.getCollisionShape(level, pos);
                    spawnPos = Vec3.atBottomCenterOf(pos).relative(face, shape.isEmpty() ? 0 : shape.bounds().getYsize());
                }
                if (!level.getBlockState(BlockPos.containing(spawnPos)).isSolid()) {
                    player.level().playSound(null, player.getX(), player.getY(), player.getZ(), this.sound.get(), SoundSource.NEUTRAL, 1.0F, 1.0F);
                    spawnCompanion(player, spawnPos, companionUUID, companionNBT);
                    AetherIIItemData.remove(stack, AetherIIDataComponents.COMPANION_NBT);
                    player.setItemInHand(hand, stack);
                    return InteractionResult.CONSUME;
                }
            }
        }
        return super.useOn(context);
    }

    public static void appendStatus(ItemStack itemStack, Player player, java.util.List<Component> builder) {
        MutableComponent status = Component.translatable("aether_ii.tooltip.item.companion.status.empty");
        if (ItemDefaults.has(itemStack, AetherIIDataComponents.COMPANION_NBT.get())) {
            if (player != null && player.getCooldowns().isOnCooldown(itemStack.getItem())) {
                status = Component.translatable("aether_ii.tooltip.item.companion.status.recovering");
            } else {
                status = Component.translatable("aether_ii.tooltip.item.companion.status.stored");
            }
        } else if (ItemDefaults.has(itemStack, AetherIIDataComponents.COMPANION_UUID.get())) {
            status = Component.translatable("aether_ii.tooltip.item.companion.status.active");
        }
        MutableComponent combined = Component.translatable("aether_ii.tooltip.item.companion.status", status).withStyle(ChatFormatting.GRAY);
        builder.add(combined);
    }

    @Override
    public boolean isFoil(ItemStack itemStack) {
        return ItemDefaults.has(itemStack, AetherIIDataComponents.COMPANION_UUID.get()) && !ItemDefaults.has(itemStack, AetherIIDataComponents.COMPANION_NBT.get()) || super.isFoil(itemStack);
    }

    public static void companionPostTick(LivingTickEvent event) {
        Entity entity = event.getEntity();
        if (entity instanceof LivingEntity living) {
            if (living instanceof OwnableEntity owned && owned.getOwner() instanceof Player owner && AetherIIAttachments.get(living, AetherIIDataAttachments.COMPANION)) {
                AbstractContainerMenu menu = owner.containerMenu;
                ItemStack matchingStack = getMatchingStack(owner, living);
                if (matchingStack.isEmpty()) {
                    List<ItemEntity> itemEntityList = living.level().getEntitiesOfClass(ItemEntity.class, owner.getBoundingBox().inflate(2.0));
                    for (ItemEntity itemEntity : itemEntityList) {
                        ItemStack stack = itemEntity.getItem();
                        UUID uuid = ItemDefaults.get(stack, AetherIIDataComponents.COMPANION_UUID);
                        if (living.getUUID().equals(uuid)) {
                            CompoundTag tag = CompanionItem.removeCompanion(living, owner);
                            AetherIIItemData.set(stack, AetherIIDataComponents.COMPANION_NBT, tag);
                            itemEntity.setItem(stack.copy());
                            return;
                        }
                    }
                    living.discard();
                } else if (owner.getAbilities().instabuild && ItemStack.isSameItemSameTags(matchingStack, menu.getCarried())) {
                    if (menu instanceof InventoryMenu) {
                        if (owner.level().isClientSide()) {
                            AetherIINetwork.sendToServer(new DiscardCompanionPacket(living.getId(), menu.getCarried()));
                        }
                    } else {
                        if (UUIDsMatch(menu.getCarried(), entity)) {
                            CompoundTag tag = removeCompanion(living, owner);
                            AetherIIItemData.set(menu.getCarried(), AetherIIDataComponents.COMPANION_NBT, tag);
                        }
                    }
                }
            }
        }
    }

    public static void entityChangeDimension(EntityTravelToDimensionEvent event) {
        Entity entity = event.getEntity();
        if (entity instanceof LivingEntity companion && companion instanceof OwnableEntity owned && owned.getOwner() instanceof Player owner && AetherIIAttachments.get(entity, AetherIIDataAttachments.COMPANION)) {
            if (isCompanionSeparateFromPlayer(owner, companion)) {
                AbstractContainerMenu menu = owner.containerMenu;
                ItemStack stack = menu.getCarried();
                if (!UUIDsMatch(stack, entity)) {
                    for (ItemStack inventoryStack : menu.getItems()) {
                        if (UUIDsMatch(inventoryStack, entity)) {
                            stack = inventoryStack;
                        }
                    }
                }
                if (!stack.isEmpty()) {
                    CompoundTag tag = removeCompanion(companion, owner);
                    AetherIIItemData.set(stack, AetherIIDataComponents.COMPANION_NBT, tag);
                }
                event.setCanceled(true);
            }
        } else if (entity instanceof Player owner) {
            AbstractContainerMenu menu = owner.containerMenu;
            List<ItemStack> items = new ArrayList<>(menu.getItems());
            items.add(menu.getCarried());
            for (ItemStack inventoryStack : items) {
                UUID thisUUID = ItemDefaults.get(inventoryStack, AetherIIDataComponents.COMPANION_UUID);
                if (thisUUID != null && owner.level() instanceof ServerLevel world && world.getEntity(thisUUID) instanceof LivingEntity companion && AetherIIAttachments.get(companion, AetherIIDataAttachments.COMPANION)) {
                    if (isCompanionSeparateFromPlayer(owner, companion)) {
                        CompoundTag tag = removeCompanion(companion, owner);
                        AetherIIItemData.set(inventoryStack, AetherIIDataComponents.COMPANION_NBT, tag);
                    }
                }
            }
        }
    }

    public static void companionDeath(LivingDeathEvent event) {
        LivingEntity companion = event.getEntity();
        if (companion instanceof OwnableEntity owned && owned.getOwner() instanceof Player owner && AetherIIAttachments.get(companion, AetherIIDataAttachments.COMPANION)) {
            AbstractContainerMenu menu = owner.containerMenu;
            ItemStack stack = menu.getCarried();
            for (ItemStack inventoryStack : menu.getItems()) {
                if (UUIDsMatch(inventoryStack, companion)) {
                    stack = inventoryStack;
                }
            }
            if (!stack.isEmpty()) {
                CompoundTag tag = removeCompanion(companion, owner);
                AetherIIItemData.set(stack, AetherIIDataComponents.COMPANION_NBT, tag);
                owner.getCooldowns().addCooldown(stack.getItem(), 1000);
                if (companion.level() instanceof ServerLevel serverLevel && serverLevel.getGameRules().getBoolean(GameRules.RULE_SHOWDEATHMESSAGES) && owner instanceof ServerPlayer serverPlayer) {
                    serverPlayer.sendSystemMessage(Component.translatable("death.attack.aether_ii.retreat", companion.getDisplayName()));
                }
            }
            event.setCanceled(true);
        }
    }

    public static void playerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        Player player = event.getEntity();
        InventoryMenu menu = player.inventoryMenu;
        for (ItemStack inventoryStack : menu.getItems()) {
            UUID thisUUID = ItemDefaults.get(inventoryStack, AetherIIDataComponents.COMPANION_UUID);
            if (thisUUID != null && player.level() instanceof ServerLevel world && world.getEntity(thisUUID) instanceof LivingEntity companion && AetherIIAttachments.get(companion, AetherIIDataAttachments.COMPANION)) {
                CompoundTag tag = removeCompanion(companion, player);
                AetherIIItemData.set(inventoryStack, AetherIIDataComponents.COMPANION_NBT, tag);
            }
        }
    }

    public static void spawnCompanion(Player owner, Vec3 pos, UUID companionUUID, CompoundTag companionNBT) {
        if (owner.level() instanceof ServerLevel server && server.getEntity(companionUUID) == null) {
            EntityType.create(companionNBT, owner.level()).ifPresent((entity) -> {
                if (entity instanceof LivingEntity living && living.getHealth() <= 0) {
                    living.setHealth(living.getMaxHealth());
                    living.removeAllEffects();
                    living.clearFire();
                    living.setTicksFrozen(0);
                }
                entity.setDeltaMovement(Vec3.ZERO);
                entity.moveTo(pos.x(), pos.y(), pos.z(), 0.0F, 0.0F); // 旋转方向仍需核对
                owner.level().addFreshEntity(entity);
                entity.setYRot(owner.getViewYRot(1.0F));
                AetherIIAttachments.set(entity, AetherIIDataAttachments.COMPANION, true);
            });
        }
    }

    public static CompoundTag removeCompanion(LivingEntity companion, Player owner) {
        CompoundTag value = new CompoundTag();
        String id = companion.getEncodeId();
        if (id != null) {
            value.putString("id", id);
        }
        companion.saveWithoutId(value);
        companion.discard();
        return value;
    }

    public static boolean isCompanionSeparateFromPlayer(Player owner, Entity companion) {
        return (companion.getFirstPassenger() == null || !companion.getFirstPassenger().getUUID().equals(owner.getUUID()))
                && (companion.getVehicle() == null || !companion.getVehicle().getUUID().equals(owner.getUUID()))
                && (owner.getFirstPassenger() == null || !owner.getFirstPassenger().getUUID().equals(companion.getUUID()))
                && (owner.getVehicle() == null || !owner.getVehicle().getUUID().equals(companion.getUUID()));
    }

    public static ItemStack getMatchingStack(Player player, Entity entity) {
        AbstractContainerMenu menu = player.containerMenu;
        ItemStack carriedStack = menu.getCarried();
        if (UUIDsMatch(carriedStack, entity)) {
            return carriedStack;
        }
        for (ItemStack inventoryStack : menu.getItems()) {
            if (UUIDsMatch(inventoryStack, entity)) {
                return inventoryStack;
            }
        }
        return ItemStack.EMPTY;
    }

    public static boolean UUIDsMatch(ItemStack stack, Entity entity) {
        UUID thisUUID = ItemDefaults.get(stack, AetherIIDataComponents.COMPANION_UUID);
        if (thisUUID != null) {
            return thisUUID.equals(entity.getUUID());
        }
        return false;
    }

    public EntityType<?> getCompanionType() {
        return this.companionType.get();
    }
}
