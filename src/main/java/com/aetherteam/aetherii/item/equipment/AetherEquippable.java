package com.aetherteam.aetherii.item.equipment;

import com.aetherteam.aetherii.entity.passive.Moa;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public class AetherEquippable extends Item {
    public AetherEquippable(Properties properties) {
        super(properties.stacksTo(1));
    }

    public static void removeSaddle(PlayerInteractEvent.EntityInteract event) {
        Player player = event.getEntity();
        InteractionHand hand = event.getHand();
        ItemStack tool = player.getItemInHand(hand);
        if (event.getTarget() instanceof Moa moa && moa.isSaddled() && !moa.isVehicle() && tool.canPerformAction(ItemAbilities.SHEARS_HARVEST)) {
            if (!player.level().isClientSide) {
                moa.spawnAtLocation(moa.getInventory().removeItem(0, 1));
                moa.playSound(net.minecraft.sounds.SoundEvents.SHEEP_SHEAR);
                tool.hurtAndBreak(1, player, net.minecraft.world.entity.LivingEntity.getSlotForHand(hand));
            }
            event.setCancellationResult(InteractionResult.sidedSuccess(player.level().isClientSide));
            event.setCanceled(true);
        }
    }
}
