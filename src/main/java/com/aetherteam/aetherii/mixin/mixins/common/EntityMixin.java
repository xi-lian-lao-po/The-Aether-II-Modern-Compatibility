package com.aetherteam.aetherii.mixin.mixins.common;

import com.aetherteam.aetherii.AetherIITags;
import com.aetherteam.aetherii.attachment.AetherIIDataAttachments;
import com.aetherteam.aetherii.attachment.living.EffectsSystemAttachment;
import com.aetherteam.aetherii.compat.forge.AetherIIAttachments;
import com.aetherteam.aetherii.compat.forge.AetherIINetwork;
import com.aetherteam.aetherii.data.resources.registries.AetherIIDimensions;
import com.aetherteam.aetherii.entity.AetherIIEntityTypes;
import com.aetherteam.aetherii.entity.passive.Moa;
import com.aetherteam.aetherii.item.equipment.EquipmentUtil;
import com.aetherteam.aetherii.mixin.MixinHooks;
import com.aetherteam.aetherii.mixin.mixins.common.accessor.LivingEntityAccessor;
import com.aetherteam.aetherii.network.packet.clientbound.SetVehiclePacket;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.Saddleable;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class EntityMixin {
    @ModifyArg(method = "doWaterSplashEffect()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"), index = 0)
    private ParticleOptions doWaterSplashEffect(ParticleOptions particleOptions) {
        Entity entity = (Entity) (Object) this;
        if (entity.level().isClientSide()) {
            return MixinHooks.replaceSplashParticles(entity, entity.blockPosition(), particleOptions);
        }
        return particleOptions;
    }

    /** 处理实体跌出天境的情况。 */
    @Inject(at = @At(value = "TAIL"), method = "tick()V")
    private void travel(CallbackInfo ci) {
        Entity entity = (Entity) (Object) this;
        if (entity.isRemoved()) return;
        Level level = entity.level();
        if (level instanceof ServerLevel serverLevel) {
            if (serverLevel.dimension() == AetherIIDimensions.AETHER_HOLY_ISLES_LEVEL) {
                if (entity.getY() <= serverLevel.getMinBuildHeight() && !entity.isPassenger()) {
                    if (entity instanceof Player || entity.isVehicle() || (entity instanceof Saddleable mount && mount.isSaddled()) || (entity instanceof Moa moa && moa.isSaddled()) || ((entity instanceof OwnableEntity) && ((OwnableEntity) entity).getOwner() != null)) { // 保留玩家、坐骑、宠物及玩家掉落的物品
                        entityFell(entity);
                    } else if (entity instanceof Projectile projectile && projectile.getOwner() instanceof Player) {
                        entityFell(projectile);
                    } else if (entity instanceof ItemEntity itemEntity) {
                        if (AetherIIAttachments.has(itemEntity, AetherIIDataAttachments.DROPPED_ITEM)) {
                            if (itemEntity.getOwner() instanceof Player || AetherIIAttachments.get(itemEntity, AetherIIDataAttachments.DROPPED_ITEM).getOwner(level) instanceof Player) { // 保留玩家、坐骑、宠物及玩家掉落的物品
                                entityFell(entity);
                            }
                        }
                    }
                }
            }
        }
    }

    /** 换维度后恢复乘客关系。 */
    @Nullable
    private static Entity entityFell(Entity entity) {
        Level serverLevel = entity.level();
        MinecraftServer minecraftserver = serverLevel.getServer();
        if (minecraftserver != null) {
            ServerLevel destination = minecraftserver.getLevel(Level.OVERWORLD);
            if (destination != null) {
                List<Entity> passengers = entity.getPassengers();
                ProfilerFiller profiler = serverLevel.getProfiler();
                profiler.push("aether_fall");
                entity.setPortalCooldown();
                Entity target;
                try {
                    target = MixinHooks.fallToOverworld(entity, destination);
                } finally {
                    profiler.pop();
                }
                // 检查乘客
                if (target != null) {
                    for (Entity passenger : passengers) {
                        passenger.stopRiding();
                        Entity nextPassenger = entityFell(passenger);
                        if (nextPassenger != null) {
                            nextPassenger.startRiding(target, true);
                            if (target instanceof ServerPlayer serverPlayer) { // 同步客户端骑乘状态
                                AetherIINetwork.sendToPlayer(serverPlayer, new SetVehiclePacket(nextPassenger.getId(), target.getId()));
                            }
                        }
                    }
                }
                return target;
            }
        }
        return null;
    }

    @Redirect(
            method = "collide",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;onGround()Z")
    )
    private boolean aetherII$collide(Entity subject) {
        Entity entity = (Entity) (Object) this;
        return subject.onGround() || entity instanceof Moa moa && moa.hasControllingPassenger();
    }

    @ModifyArg(method = "move(Lnet/minecraft/world/entity/MoverType;Lnet/minecraft/world/phys/Vec3;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;maybeBackOffFromEdge(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/entity/MoverType;)Lnet/minecraft/world/phys/Vec3;"), index = 0)
    private Vec3 move(Vec3 movement) {
        Entity entity = (Entity) (Object) this;
        if (entity instanceof LivingEntity livingEntity) {
            EffectsSystemAttachment attachment = AetherIIAttachments.get(livingEntity, AetherIIDataAttachments.EFFECTS_SYSTEM);
            Vec3 multiplier = attachment.getMotionMultiplier();
            if (multiplier.length() != new Vec3(1, 1, 1).length()) {
                return movement.multiply(multiplier);
            }
        }
        return movement;
    }

    @Inject(method = "checkFallDamage(DZLnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)V", at = @At("HEAD"), cancellable = true)
    private void aetherII$checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos, CallbackInfo ci) {
        Entity entity = (Entity) (Object) this;
        if ((entity.getFirstPassenger() != null && entity.getFirstPassenger().getType() == AetherIIEntityTypes.AERBUNNY.get())
                || (entity instanceof LivingEntity livingEntity && livingEntity.getUseItem().is(AetherIITags.Items.TOOLS_GLIDERS))
                || (entity instanceof Player player && !player.onGround() && !(player.isInWater()) && ((LivingEntityAccessor) player).aether$isJumping() && ((LivingEntityAccessor) player).aether$getNoJumpDelay() == 0 && EquipmentUtil.hasArmorAbility(player, AetherIITags.Items.GRAVITITE_ARMOR) && !AetherIIAttachments.get(player, AetherIIDataAttachments.ABILITY_BEHAVIOR).isGravititeJumpUsed())) {
            entity.resetFallDistance();
            ci.cancel();
        }
    }
}
