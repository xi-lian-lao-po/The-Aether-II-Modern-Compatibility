package com.aetherteam.aetherii.entity.attributes;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public class PercentageAttribute extends RangedAttribute {
    protected final double scaleFactor;

    public PercentageAttribute(String id, double value, double min, double max) {
        this(id, value, min, max, 100.0);
    }

    public PercentageAttribute(String id, double value, double min, double max, double scaleFactor) {
        super(id, value, min, max);
        this.scaleFactor = scaleFactor;
    }

    public MutableComponent toComponent(AttributeModifier modifier, TooltipFlag flag) {
        boolean positive = modifier.getAmount() > 0;
        return Component.translatable(positive ? "attribute.modifier.plus.0" : "attribute.modifier.take.0",
                toValueComponent(modifier.getOperation(), Math.abs(modifier.getAmount()), flag),
                Component.translatable(getDescriptionId())).withStyle(positive ? ChatFormatting.BLUE : ChatFormatting.RED)
                .append(getDebugInfo(modifier, flag));
    }

    protected MutableComponent percent(double amount) {
        return Component.literal(ItemStack.ATTRIBUTE_MODIFIER_FORMAT.format(amount) + "%");
    }

    public MutableComponent toValueComponent(AttributeModifier.Operation operation, double value, TooltipFlag flag) {
        return percent(value * (operation == null || operation == AttributeModifier.Operation.ADDITION ? scaleFactor : 100.0));
    }

    protected MutableComponent getDebugInfo(AttributeModifier modifier, TooltipFlag flag) {
        return flag.isAdvanced() ? Component.literal(" [" + modifier.getOperation().toValue() + " = " + modifier.getAmount() + "]").withStyle(ChatFormatting.GRAY) : Component.empty();
    }
}
