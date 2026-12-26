package com.aetherteam.aetherii.entity.projectile;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

abstract class AetherArrow extends AbstractArrow {
    private ItemStack pickupStack = ItemStack.EMPTY;
    private ItemStack weapon = ItemStack.EMPTY;

    protected AetherArrow(EntityType<? extends AbstractArrow> type, Level level) {
        super(type, level);
    }

    protected AetherArrow(EntityType<? extends AbstractArrow> type, LivingEntity owner, Level level, ItemStack pickup, ItemStack weapon) {
        super(type, owner, level);
        setStacks(pickup, weapon);
    }

    protected AetherArrow(EntityType<? extends AbstractArrow> type, double x, double y, double z, Level level, ItemStack pickup, ItemStack weapon) {
        super(type, x, y, z, level);
        setStacks(pickup, weapon);
    }

    private void setStacks(ItemStack pickup, ItemStack weapon) {
        this.pickupStack = pickup.copy();
        this.weapon = weapon == null ? ItemStack.EMPTY : weapon.copy();
    }

    public ItemStack getWeaponItem() {
        return this.weapon;
    }

    protected abstract ItemStack getDefaultPickupItem();

    @Override
    protected ItemStack getPickupItem() {
        return this.pickupStack.isEmpty() ? getDefaultPickupItem() : this.pickupStack.copy();
    }

    public double getGravity() {
        return this.isNoGravity() ? 0.0 : 0.05;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (!this.pickupStack.isEmpty()) tag.put("item", this.pickupStack.save(new CompoundTag()));
        if (!this.weapon.isEmpty()) tag.put("weapon", this.weapon.save(new CompoundTag()));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.pickupStack = tag.contains("item", 10) ? ItemStack.of(tag.getCompound("item")) : ItemStack.EMPTY;
        this.weapon = tag.contains("weapon", 10) ? ItemStack.of(tag.getCompound("weapon")) : ItemStack.EMPTY;
    }
}
