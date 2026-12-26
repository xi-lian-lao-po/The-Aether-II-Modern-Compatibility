package com.aetherteam.aetherii.entity.attributes;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.TooltipFlag;

import java.util.function.Supplier;

public class EffectResistanceAttribute extends PercentageAttribute {
    private final Supplier<MobEffect> effect;

    public EffectResistanceAttribute(Supplier<MobEffect> effect, String pDescriptionId, double pDefaultValue, double pMin, double pMax, double scaleFactor) {
        super(pDescriptionId, pDefaultValue, pMin, pMax, scaleFactor);
        this.effect = effect;
    }

    public EffectResistanceAttribute(Supplier<MobEffect> effect, String pDescriptionId, double pDefaultValue, double pMin, double pMax) {
        super(pDescriptionId, pDefaultValue, pMin, pMax);
        this.effect = effect;
    }

    @Override
    public MutableComponent toComponent(AttributeModifier modif, TooltipFlag flag) {
        Attribute attr = this;
        double value = modif.getAmount();
        String key = value > 0.0 ? "attribute.modifier.plus.0" : "attribute.modifier.take.0";
        ChatFormatting color = value > 0.0 ? ChatFormatting.BLUE : ChatFormatting.RED;
        Component attrDesc = Component.translatable(attr.getDescriptionId(), Component.translatable(this.effect.get().getDescriptionId()));
        Component valueComp = this.toValueComponent(modif.getOperation(), Math.abs(value), flag);
        MutableComponent comp = Component.translatable(key, valueComp, attrDesc).withStyle(color);
        return comp.append(this.getDebugInfo(modif, flag));
    }

    @Override
    public MutableComponent toValueComponent(AttributeModifier.Operation op, double value, TooltipFlag flag) {
        return (op == null || op == AttributeModifier.Operation.ADDITION)
                ? percent(value * this.scaleFactor)
                : percent(value * 100.0);
    }

    public MobEffect getEffect() {
        return this.effect.get();
    }
}
