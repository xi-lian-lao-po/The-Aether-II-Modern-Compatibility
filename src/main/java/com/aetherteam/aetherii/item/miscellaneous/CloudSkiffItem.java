package com.aetherteam.aetherii.item.miscellaneous;

import com.aetherteam.aetherii.entity.vehicle.CloudSkiff;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Supplier;

public class CloudSkiffItem extends Item {
    private final Supplier<? extends EntityType<? extends CloudSkiff>> entityType;

    public CloudSkiffItem(Supplier<? extends EntityType<? extends CloudSkiff>> entityType, Item.Properties properties) {
        super(properties);
        this.entityType = entityType;
    }

    public net.minecraft.world.InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        HitResult result = getPlayerPOVHitResult(level, player, ClipContext.Fluid.ANY);
        if (result.getType() == HitResult.Type.MISS) {
            return net.minecraft.world.InteractionResultHolder.pass(player.getItemInHand(hand));
        } else {
            Vec3 viewVec = player.getViewVector(1.0F);
            List<Entity> entities = level.getEntities(player, player.getBoundingBox().expandTowards(viewVec.scale(5.0F)).inflate(1.0F), EntitySelector.NO_SPECTATORS.and(Entity::isPickable));
            if (!entities.isEmpty()) {
                Vec3 eyePos = player.getEyePosition();
                for (Entity entity : entities) {
                    AABB bounds = entity.getBoundingBox().inflate(entity.getPickRadius());
                    if (bounds.contains(eyePos)) {
                        return net.minecraft.world.InteractionResultHolder.pass(player.getItemInHand(hand));
                    }
                }
            }

            if (result.getType() == HitResult.Type.BLOCK) {
                CloudSkiff skiff = this.getBoat(level, result, stack, player);
                if (skiff == null) {
                    return net.minecraft.world.InteractionResultHolder.fail(player.getItemInHand(hand));
                } else {
                    skiff.setYRot(player.getYRot() - 90);
                    if (!level.noCollision(skiff, skiff.getBoundingBox())) {
                        return net.minecraft.world.InteractionResultHolder.fail(player.getItemInHand(hand));
                    } else {
                        if (!level.isClientSide()) {
                            level.addFreshEntity(skiff);
                            level.gameEvent(player, GameEvent.ENTITY_PLACE, result.getLocation());
                            if (!(player instanceof net.minecraft.world.entity.player.Player) || !((net.minecraft.world.entity.player.Player) player).getAbilities().instabuild) stack.shrink(1);
                        }
                        player.awardStat(Stats.ITEM_USED.get(this));
                        return net.minecraft.world.InteractionResultHolder.success(player.getItemInHand(hand));
                    }
                }
            } else {
                return net.minecraft.world.InteractionResultHolder.pass(player.getItemInHand(hand));
            }
        }
    }

    @Nullable
    private CloudSkiff getBoat(Level level, HitResult hitResult, ItemStack stack, Player player) {
        CloudSkiff skiff = this.entityType.get().create(level);
        if (skiff != null) {
            Vec3 hitPos = hitResult.getLocation();
            skiff.setPos(hitPos.x, hitPos.y, hitPos.z);
            skiff.setAnimateUnfold(true);
            if (level instanceof ServerLevel serverlevel) {
                EntityType.createDefaultStackConfig(serverlevel, stack, player).accept(skiff);
            }
        }
        return skiff;
    }
}
