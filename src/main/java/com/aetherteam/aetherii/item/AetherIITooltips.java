package com.aetherteam.aetherii.item;

import com.aetherteam.aetherii.item.miscellaneous.SpecialTooltipItem;

import com.aetherteam.aetherii.item.miscellaneous.TooltipTemplate;
import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Pair;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.neoforged.neoforge.common.util.AttributeUtil;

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
                MutableComponent removeComponents = Component.translatable(removeEffects.getFirst().value().getDescriptionId());
                for (int i = 1; i < removeEffects.size(); i++) {
                    removeComponents = removeComponents.append(Component.literal(", ").append(Component.translatable(removeEffects.get(i).value().getDescriptionId())));
                }
                tooltipComponents.accept(Component.translatable("aether_ii.tooltip.item.curative.removes", removeComponents.withStyle(ChatFormatting.WHITE)).withStyle(ChatFormatting.GREEN));
            }
            if (!reduceEffects.isEmpty()) {
                MutableComponent reduceComponents = Component.translatable(reduceEffects.getFirst().value().getDescriptionId());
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

            List<Pair<Holder<Attribute>, AttributeModifier>> list = Lists.newArrayList();
            boolean flag = true;

            for (MobEffectInstance effectInstance : effects) {
                flag = false;
                MutableComponent component = Component.translatable(effectInstance.getDescriptionId());
                Holder<MobEffect> holder = effectInstance.getEffect();
                holder.value().createModifiers(effectInstance.getAmplifier(), (attributeHolder, attributeModifier) -> list.add(new Pair<>(attributeHolder, attributeModifier)));
                if (effectInstance.getAmplifier() > 0) {
                    component = Component.translatable("potion.withAmplifier", component, Component.translatable("potion.potency." + effectInstance.getAmplifier()));
                }

                if (!effectInstance.endsWithin(20)) {
                    component = Component.translatable("potion.withDuration", component, MobEffectUtil.formatDuration(effectInstance, 1.0F, context.tickRate()));
                }

                tooltipAdder.accept(component.withStyle(holder.value().getCategory().getTooltipFormatting()));
            }

            if (flag) {
                tooltipAdder.accept(Component.translatable("effect.none").withStyle(ChatFormatting.GRAY));
            }

            if (!list.isEmpty()) {
                tooltipAdder.accept(CommonComponents.EMPTY);
                tooltipAdder.accept(Component.translatable("potion.whenDrank").withStyle(ChatFormatting.DARK_PURPLE));
                AttributeUtil.addPotionTooltip(list, tooltipAdder);
            }
        }
    };
}