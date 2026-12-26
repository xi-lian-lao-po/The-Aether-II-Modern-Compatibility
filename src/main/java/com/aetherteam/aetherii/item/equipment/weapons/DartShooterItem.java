package com.aetherteam.aetherii.item.equipment.weapons;

import com.aetherteam.aetherii.item.ItemDefaults;
import com.aetherteam.aetherii.compat.forge.AetherIIItemData;
import com.aetherteam.aetherii.item.components.AetherIIDataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.FastColor.ARGB32;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.ForgeEventFactory;
import org.jetbrains.annotations.Nullable;
import java.util.function.Predicate;

public class DartShooterItem extends ProjectileWeaponItem {
    public static final int FIRE_RATE = 4;

    public DartShooterItem(Properties properties) {
        super(properties);
    }

    @Override
    public net.minecraft.world.InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (isLoaded(stack) && isCharged(stack)) {
            player.startUsingItem(hand);
            return net.minecraft.world.InteractionResultHolder.consume(player.getItemInHand(hand));
        }
        return net.minecraft.world.InteractionResultHolder.fail(player.getItemInHand(hand));
    }

    @Override
    public void onUseTick(Level level, LivingEntity livingEntity, ItemStack stack, int count) {
        InteractionHand hand = livingEntity.getUsedItemHand();
        if (!level.isClientSide()) {
            if (isLoaded(stack) && isCharged(stack)) {
                float f = (float) (stack.getUseDuration() - count) / 5.0F;
                this.performShooting(level, livingEntity, hand, stack, 1.75F, f, null);
            }
        }
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity livingEntity, int count) {
        int i = this.getUseDuration(stack) - count;
        if (getPowerForTime(i, stack, livingEntity) >= 1.0F && isCharged(stack)) {
            livingEntity.gameEvent(net.minecraft.world.level.gameevent.GameEvent.ITEM_INTERACT_FINISH);
        }
    }

    @Override
    public boolean useOnRelease(ItemStack stack) {
        return true;
    }

    private void performShooting(Level level, LivingEntity shooter, InteractionHand hand, ItemStack weapon, float velocity, float inaccuracy, @Nullable LivingEntity target) {
        if (level instanceof ServerLevel serverlevel) {
            if (shooter instanceof Player player) {
                if (ForgeEventFactory.onArrowLoose(weapon, shooter.level(), player, 1, true) < 0) {
                    return;
                }
            }
            if (shooter.tickCount % FIRE_RATE == 0) {
                var projectiles = weapon.getOrCreateTag().getList("ChargedProjectiles", 10);
                if (projectiles != null && !projectiles.isEmpty()) {
                    for (int index = 0; index < projectiles.size(); index++) {
                        var ammo = ItemStack.of(projectiles.getCompound(index));
                        if (ammo.getItem() instanceof AmberDartsItem darts) {
                            var arrow = darts.createArrow(level, ammo, shooter, weapon);
                            shootProjectile(shooter, arrow, index, velocity, inaccuracy, 0, target);
                            serverlevel.addFreshEntity(arrow);
                        }
                    }
                    AetherIIItemData.set(weapon, AetherIIDataComponents.DARTS_LOADED, getDartsLoaded(weapon) - 1);
                    if (!isLoaded(weapon)) {
                        weapon.hurtAndBreak(1, shooter, owner -> owner.broadcastBreakEvent(hand));
                        weapon.removeTagKey("ChargedProjectiles");
                        weapon.removeTagKey("Charged");
                        AetherIIItemData.remove(weapon, ItemDefaults.BUILDUP_CONTENTS);
                        AetherIIItemData.remove(weapon, AetherIIDataComponents.DARTS_LOADED);
                    }
                }
            }
        }
    }

    protected void shootProjectile(LivingEntity livingEntity, Projectile projectile, int i, float v, float v1, float v2, @Nullable LivingEntity livingEntity1) {
        projectile.shootFromRotation(livingEntity, livingEntity.getXRot(), livingEntity.getYRot() + v2, 0.0F, v, v1);
    }

    private static float getPowerForTime(int timeLeft, ItemStack stack, LivingEntity shooter) {
        return Math.min((float) timeLeft / (float) getChargeDuration(stack, shooter), 1.0F);
    }

    public static int getChargeDuration(ItemStack stack, LivingEntity shooter) {
        return Mth.floor(1.25F * 20.0F);
    }

    public static boolean isCharged(ItemStack stack) {
        return stack.hasTag() && !stack.getTag().getList("ChargedProjectiles", 10).isEmpty();
    }

    public static boolean isLoaded(ItemStack stack) {
        return getDartsLoaded(stack) > 0;
    }

    public static int getDartsLoaded(ItemStack stack) {
        return ItemDefaults.getOrDefault(stack, AetherIIDataComponents.DARTS_LOADED, 0);
    }

    @Override
    public Predicate<ItemStack> getAllSupportedProjectiles() {
        return (stack) -> false;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.NONE;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return AmberDartsItem.FULL_AMOUNT * FIRE_RATE;
    }

    protected int getDurabilityUse(ItemStack stack) {
        return 0;
    }

    @Override
    public int getDefaultProjectileRange() {
        return 15;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return (isCharged(stack) && isLoaded(stack)) || super.isBarVisible(stack);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        if (isCharged(stack) && isLoaded(stack)) {
            return ARGB32.color(255, (int) (0.973F * 255), (int) (0.71F * 255), (int) (0.184F * 255));
        }
        return super.getBarColor(stack);
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        if (isCharged(stack) && isLoaded(stack)) {
            return Mth.ceil(((float) getDartsLoaded(stack) / (float) AmberDartsItem.FULL_AMOUNT) * 13);
        }
        return super.getBarWidth(stack);
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }

    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment enchantment) {
        return false;
    }

    @Override
    public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientItemExtensions> consumer) {
        com.aetherteam.aetherii.client.AetherIIClientExtensions.initializeItem(com.aetherteam.aetherii.item.ItemDefaults.registrationPath(), consumer);
    }
}
