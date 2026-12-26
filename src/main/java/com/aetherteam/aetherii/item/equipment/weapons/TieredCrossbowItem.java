package com.aetherteam.aetherii.item.equipment.weapons;

import com.aetherteam.aetherii.item.ItemAttributeModifiers;
import com.aetherteam.aetherii.compat.forge.AetherIIAttachments;
import com.aetherteam.aetherii.attachment.AetherIIDataAttachments;
import com.aetherteam.aetherii.item.AetherIIItems;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import javax.annotation.Nullable;
import java.util.function.Predicate;

public class TieredCrossbowItem extends CrossbowItem {
    public static final Predicate<ItemStack> BOLT_ONLY = stack -> stack.is(AetherIIItems.SCATTERGLASS_BOLT.get());

    public TieredCrossbowItem(Tier tier, Properties properties) {
        super(properties.durability(tier.getUses()));
        this.attributes = ItemAttributeModifiers.take(properties);
    }

    @Override
    public net.minecraft.world.InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!isCharged(stack)) {
            if (!player.getProjectile(stack).isEmpty()) {
                AetherIIAttachments.get(player, AetherIIDataAttachments.ABILITY_BEHAVIOR).setCrossbowSpecial(player.isCrouching());
                AetherIIAttachments.sync(player, AetherIIDataAttachments.ABILITY_BEHAVIOR);
            }
        }
        if (!isCharged(stack) && player.getAbilities().instabuild && player.getProjectile(stack).isEmpty()) {
            AetherIIAttachments.get(player, AetherIIDataAttachments.ABILITY_BEHAVIOR).setCrossbowSpecial(player.isCrouching());
            AetherIIAttachments.sync(player, AetherIIDataAttachments.ABILITY_BEHAVIOR);
        }
        return super.use(level, player, hand);
    }

    protected Projectile createProjectile(Level level, LivingEntity shooter, ItemStack weapon, ItemStack ammo, boolean isCrit) {
        Projectile projectile = ((ScatterglassBoltItem) ammo.getItem()).createArrow(level, ammo, shooter, weapon);
        if (projectile instanceof AbstractArrow abstractArrow) {
            abstractArrow.setBaseDamage(1.0);
            abstractArrow.setCritArrow(isCrit);
            abstractArrow.setSoundEvent(SoundEvents.CROSSBOW_HIT);
        }
        return projectile;
    }

    protected int getDurabilityUse(ItemStack stack) {
        return 1;
    }

    @Override
    public Predicate<ItemStack> getSupportedHeldProjectiles() {
        return BOLT_ONLY;
    }

    @Override
    public Predicate<ItemStack> getAllSupportedProjectiles() {
        return BOLT_ONLY;
    }

    public ItemStack getDefaultCreativeAmmo(@Nullable Player player, ItemStack projectileWeaponItem) {
        return AetherIIItems.SCATTERGLASS_BOLT.get().getDefaultInstance();
    }

    public float getChargeTime(ItemStack stack, LivingEntity shooter, float crossbowChargingTime) {
        return 1.25F;
    }

    public int getProjectileCount(ServerLevel level, ItemStack tool, Entity entity, int projectileCount) {
        return projectileCount;
    }

    public float getProjectileSpread(ServerLevel level, ItemStack tool, Entity entity, float projectileSpread) {
        return projectileSpread;
    }

    public float getCrossbowShootingPower(ItemStack projectile) {
        return 3.15F;
    }

    @Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level context, java.util.List<Component> tooltipAdder, TooltipFlag flag) {

    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }

    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment enchantment) {
        return false;
    }

    private final java.util.function.Supplier<ItemAttributeModifiers> attributes;

    @Override
    public com.google.common.collect.Multimap<net.minecraft.world.entity.ai.attributes.Attribute, net.minecraft.world.entity.ai.attributes.AttributeModifier> getDefaultAttributeModifiers(net.minecraft.world.entity.EquipmentSlot slot) {
        return this.attributes.get().forSlot(slot);
    }

    @Override
    public void releaseUsing(ItemStack weapon, Level level, LivingEntity shooter, int remaining) {
        super.releaseUsing(weapon, level, shooter, remaining);
        if (isCharged(weapon) && shooter instanceof Player player && player.getAbilities().instabuild) {
            var ammo = weapon.getOrCreateTag().getList("ChargedProjectiles", 10);
            for (int i = 0; i < ammo.size(); i++) {
                if (!BOLT_ONLY.test(ItemStack.of(ammo.getCompound(i)))) {
                    ammo.set(i, getDefaultCreativeAmmo(player, weapon).save(new net.minecraft.nbt.CompoundTag()));
                }
            }
        }
    }
}
