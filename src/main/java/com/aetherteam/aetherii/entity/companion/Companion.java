package com.aetherteam.aetherii.entity.companion;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;
import java.util.UUID;

public interface Companion<T extends Mob & Companion<T>> {
    /** 找不到主人时移除伙伴 */
    default void tickCompanion(T companion) {
        if (this.getOwner().isPresent()) {
            Player player = companion.level().getPlayerByUUID(this.getOwner().get());
            if (player == null || !player.isAlive()) {
                companion.discard();
            }
        } else {
            companion.discard();
        }
    }

    void onEquip(ItemStack itemStack);
    void onUnequip(ItemStack itemStack);

    Optional<UUID> getOwner();
    void setOwner(Optional<UUID> owner);

    ItemStack getItem();
    void setItem(ItemStack stack);

    ItemStack getSummonItem();
}
