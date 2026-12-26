package com.aetherteam.aetherii.item.miscellaneous;

import com.aetherteam.aetherii.item.AetherIIConsumables;
import com.aetherteam.aetherii.item.AetherIIItems;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import java.util.List;

public class SpecialTooltipItem extends Item {
    public final TooltipTemplate tooltip;

    public final AetherIIConsumables use;

    public SpecialTooltipItem(TooltipTemplate tooltip, AetherIIConsumables use, Properties properties) {
        super(properties);
        this.tooltip = tooltip;
        this.use = use;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return use.animation();
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return use.ticks();
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return ItemUtils.startUsingInstantly(level, player, hand);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (entity instanceof ServerPlayer player) {
            CriteriaTriggers.CONSUME_ITEM.trigger(player, stack);
            player.awardStat(Stats.ITEM_USED.get(this));
        }
        if (!level.isClientSide) {
            use.apply(level, stack, entity);
            entity.gameEvent(use.animation() == UseAnim.DRINK ? GameEvent.DRINK : GameEvent.EAT);
        }
        if (use.animation() == UseAnim.DRINK && entity instanceof Player player && !player.getAbilities().instabuild) {
            return ItemUtils.createFilledResult(stack, player, new ItemStack(AetherIIItems.SCATTERGLASS_VIAL.get()), false);
        }
        if (!(entity instanceof net.minecraft.world.entity.player.Player) || !((net.minecraft.world.entity.player.Player) entity).getAbilities().instabuild) stack.shrink(1);
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level context, java.util.List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        this.tooltip.appendHoverText(stack, context, tooltipComponents::add, tooltipFlag);
    }
}
