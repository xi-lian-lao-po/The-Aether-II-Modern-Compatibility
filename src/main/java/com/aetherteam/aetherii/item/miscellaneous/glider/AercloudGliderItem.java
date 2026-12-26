package com.aetherteam.aetherii.item.miscellaneous.glider;

import com.aetherteam.aetherii.compat.forge.AetherIIAttachments;
import com.aetherteam.aetherii.AetherIITags;
import com.aetherteam.aetherii.attachment.AetherIIDataAttachments;
import com.aetherteam.aetherii.attachment.player.AbilityBehaviorAttachment;
import com.aetherteam.aetherii.client.AetherIIClientProxy;
import com.aetherteam.aetherii.entity.attributes.AetherIIAttributes;
import com.aetherteam.aetherii.item.miscellaneous.ToggleItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class AercloudGliderItem extends Item implements ToggleItem {
    public AercloudGliderItem(Properties properties) {
        super(properties);
    }

    @Override
    public net.minecraft.world.InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (AetherIIAttachments.get(player, AetherIIDataAttachments.ABILITY_BEHAVIOR).getGlidingTimer() < 0) {
            AetherIIAttachments.get(player, AetherIIDataAttachments.ABILITY_BEHAVIOR).setGlidingTimer(this.getUseDuration(stack, player));
        }
        if (!player.onGround() && AetherIIAttachments.get(player, AetherIIDataAttachments.ABILITY_BEHAVIOR).getGlidingTimer() > 0) {
            player.startUsingItem(hand);
            this.onParachuteOpen(level, player, hand, stack);
            if (AetherIIAttachments.get(player, AetherIIDataAttachments.ABILITY_BEHAVIOR).getCanRefuelGlide()) {
                AetherIIAttachments.get(player, AetherIIDataAttachments.ABILITY_BEHAVIOR).setCanRefuelGlide(false);
            }
            AetherIIAttachments.sync(player, AetherIIDataAttachments.ABILITY_BEHAVIOR);
            return super.use(level, player, hand);
        } else {
            return net.minecraft.world.InteractionResultHolder.fail(player.getItemInHand(hand));
        }
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingTicks) {
        if (entity instanceof Player player) {
            int timer = AetherIIAttachments.get(player, AetherIIDataAttachments.ABILITY_BEHAVIOR).getGlidingTimer();

            if (level.isClientSide()) {
                float x = entity.xxa * 0.5F; // 降低横移速度
                float z = entity.zza; // 保持正常前进速度
                if (z <= 0.0F) {
                    z *= 0.25F; // 降低后退速度
                }
                Vec3 travelVec = new Vec3(x, entity.yya, z);

                AttributeInstance gravity = entity.getAttribute(net.minecraftforge.common.ForgeMod.ENTITY_GRAVITY.get());
                double gravityModifier = gravity != null ? gravity.getValue() : 0.08;

                double y = entity.getDeltaMovement().y();
                if (!entity.isNoGravity()) {
                    y -= gravityModifier;
                }
                y *= 0.98;

                double descent = !entity.isShiftKeyDown() ? -0.025 : -0.15;
                double fallSpeed = Math.max(gravityModifier * -3.125, descent); // 减缓下降并限制最低下降速度，避免悬停

                if (entity.getDeltaMovement().y() < -0.075) {
                    entity.setDeltaMovement(entity.getDeltaMovement().x(), Math.max(y, fallSpeed), entity.getDeltaMovement().z());
                    this.calculateMovement(entity, travelVec);
                }
            }

            if (entity.onGround() || timer <= 0) {
                entity.stopUsingItem();
            } else {
                AetherIIAttachments.get(player, AetherIIDataAttachments.ABILITY_BEHAVIOR).setGlidingTimer(Math.max(timer - 1, 0));
            }

            if (timer > this.getUseDuration(stack, entity)) {
                AetherIIAttachments.get(player, AetherIIDataAttachments.ABILITY_BEHAVIOR).setGlidingTimer(this.getUseDuration(stack, entity));
            }
        }
        super.onUseTick(level, entity, stack, remainingTicks);
    }

    public void calculateMovement(LivingEntity entity, Vec3 vec3) {
        float speed = 0.03F;
        entity.moveRelative(speed, vec3);
        entity.move(MoverType.SELF, entity.getDeltaMovement());
        entity.getDeltaMovement();
    }

    @Override
    public void onStopUsing(ItemStack stack, LivingEntity entity, int count) {
        if (!entity.level().isClientSide()) {
            stack.hurtAndBreak(1, entity, owner -> owner.broadcastBreakEvent(entity.getUsedItemHand()));
        }
        if (entity instanceof Player player) {
            boolean reset = false;
            if (AetherIIAttachments.get(player, AetherIIDataAttachments.ABILITY_BEHAVIOR).getGlidingTimer() <= 0) {
                this.setCooldowns(player, 80);
                reset = true;
            } else {
                this.setCooldowns(player, 2);
                if (player.onGround()) {
                    reset = true;
                }
            }
            if (reset) {
                AetherIIAttachments.get(player, AetherIIDataAttachments.ABILITY_BEHAVIOR).setGlidingTimer(-1);
                if (AetherIIAttachments.get(player, AetherIIDataAttachments.ABILITY_BEHAVIOR).getCanRefuelAbilities().containsKey(stack.getItemHolder()) && !AetherIIAttachments.get(player, AetherIIDataAttachments.ABILITY_BEHAVIOR).getCanRefuelAbilities().get(stack.getItemHolder())) {
                    AetherIIAttachments.get(player, AetherIIDataAttachments.ABILITY_BEHAVIOR).getCanRefuelAbilities().put(stack.getItemHolder(), true);
                }
            }
            AetherIIAttachments.sync(player, AetherIIDataAttachments.ABILITY_BEHAVIOR);
        }
        super.onStopUsing(stack, entity, count);
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 72000;
    }

    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return AetherIIAttributes.getMaxEndurance(entity) * 5;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack p_41452_) {
        return UseAnim.NONE;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        if (this.isGliding()) {
            return true;
        }
        return super.isBarVisible(stack);
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        if (this.isGliding()) {
            AbilityBehaviorAttachment data = AetherIIClientProxy.getClientPlayerData(AetherIIDataAttachments.ABILITY_BEHAVIOR);
            if (data != null) {
                return Math.round((float) data.getGlidingTimer() * 13.0F / this.getUseDuration(stack, AetherIIClientProxy.getClientPlayer()));
            }
        }
        return super.getBarWidth(stack);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        if (this.isGliding()) {
            return 3183871;
        }
        return super.getBarColor(stack);
    }

    private boolean isGliding() {
        Player player = AetherIIClientProxy.getClientPlayer();
        if (player != null && player.getUseItem().getItem() instanceof AercloudGliderItem) {
            int progress = AetherIIAttachments.get(player, AetherIIDataAttachments.ABILITY_BEHAVIOR).getGlidingTimer();
            return progress > 0 && progress < this.getUseDuration(player.getUseItem(), player);
        }
        return false;
    }

    private void setCooldowns(Player player, int cooldown) {
        player.level().registryAccess().registryOrThrow(Registries.ITEM).getTagOrEmpty(AetherIITags.Items.TOOLS_GLIDERS).forEach((item) -> player.getCooldowns().addCooldown(item.value(), cooldown));
    }

    protected void onParachuteOpen(Level level, Player player, InteractionHand hand, ItemStack stack) {

    }

    @Override
    public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientItemExtensions> consumer) {
        com.aetherteam.aetherii.client.AetherIIClientExtensions.initializeItem(com.aetherteam.aetherii.item.ItemDefaults.registrationPath(), consumer);
    }
}
