package com.aetherteam.aetherii.item;

import com.aetherteam.aetherii.item.miscellaneous.SpecialTooltipItem;
import com.aetherteam.aetherii.item.miscellaneous.TooltipTemplate;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class AetherIITooltips {
    public static final TooltipTemplate CURATIVE = (stack, context, tooltipComponents, tooltipFlag) -> {
        if (stack.getItem() instanceof SpecialTooltipItem item) {
            AetherIIConsumables consumable = item.use;
            List<Holder<MobEffect>> removeEffects = new ArrayList<>();
            List<Holder<MobEffect>> reduceEffects = new ArrayList<>();
            if (consumable.removal() != null) removeEffects.add(consumable.removal());
            if (consumable.reduction() != null) reduceEffects.addAll(consumable.reduction().effects().keySet());
            if (!removeEffects.isEmpty()) {
                MutableComponent removeComponents = Component.translatable(removeEffects.get(0).value().getDescriptionId());
                for (int i = 1; i < removeEffects.size(); i++) {
                    removeComponents = removeComponents.append(Component.literal(", ").append(Component.translatable(removeEffects.get(i).value().getDescriptionId())));
                }
                tooltipComponents.accept(Component.translatable("aether_ii.tooltip.item.curative.removes", removeComponents.withStyle(ChatFormatting.WHITE)).withStyle(ChatFormatting.GREEN));
            }
            if (!reduceEffects.isEmpty()) {
                MutableComponent reduceComponents = Component.translatable(reduceEffects.get(0).value().getDescriptionId());
                for (int i = 1; i < reduceEffects.size(); i++) {
                    reduceComponents = reduceComponents.append(Component.literal(", ").append(Component.translatable(reduceEffects.get(i).value().getDescriptionId())));
                }
                tooltipComponents.accept(Component.translatable("aether_ii.tooltip.item.curative.reduces", reduceComponents.withStyle(ChatFormatting.WHITE)).withStyle(ChatFormatting.DARK_GREEN));
            }
        }
    };

    public static final TooltipTemplate TEA = (stack, context, tooltipComponents, tooltipFlag) -> {
        if (stack.getItem() instanceof SpecialTooltipItem item) {
            AetherIIConsumables consumable = item.use;
            List<MobEffectInstance> effects = new ArrayList<>();
            if (consumable.application() != null) effects.add(consumable.application());
            Consumer<Component> tooltipAdder = tooltipComponents::accept;

            List<Component> lines = new ArrayList<>();
            net.minecraft.world.item.alchemy.PotionUtils.addPotionTooltip(effects, lines, 1.0F);
            lines.forEach(tooltipAdder);
        }
    };
}
