package com.aetherteam.aetherii.item.miscellaneous;

import com.aetherteam.aetherii.item.components.AetherIIDataComponents;
import com.aetherteam.aetherii.item.components.MoaVariant;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;


public class MoaSpawnEggItem extends net.neoforged.neoforge.common.DeferredSpawnEggItem {
    public MoaSpawnEggItem(java.util.function.Supplier<? extends net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob>> type, Properties properties) {
        super(type, 0xFFFFFF, 0xFFFFFF, properties);
    }

    @SuppressWarnings("deprecation")
    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, java.util.List<Component> tooltipAdder, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltipAdder, flag);
        MoaVariant moaVariant = stack.get(AetherIIDataComponents.MOA_VARIANT.get());
        if (moaVariant != null) {
            var keratinColor = moaVariant.keratinColor();
            var eyeColor = moaVariant.eyeColor();
            var featherColor = moaVariant.featherColor();
            var featherShape = moaVariant.featherShape();
            var specialVariant = moaVariant.specialVariant().orElse(null);
            if (specialVariant != null) {
                if (specialVariant.keratinColorOverride != null) {
                    keratinColor = specialVariant.keratinColorOverride;
                }
                if (specialVariant.eyeColorOverride != null) {
                    eyeColor = specialVariant.eyeColorOverride;
                }
                if (specialVariant.featherColorOverride != null) {
                    featherColor = specialVariant.featherColorOverride;
                }
                if (specialVariant.featherShapeOverride != null) {
                    featherShape = specialVariant.featherShapeOverride;
                }
            }
            var style = Style.EMPTY.withColor(ChatFormatting.GRAY).withItalic(true);
            var keratinText = Component.translatable("aether_ii.tooltip.item.moa_egg.keratin", Component.translatable("aether_ii.tooltip.item.moa_egg.keratin_color." + keratinColor.getSerializedName())).withStyle(style);
            var eyeColorText = Component.translatable("aether_ii.tooltip.item.moa_egg.eyes", Component.translatable("aether_ii.tooltip.item.moa_egg.eye_color." + eyeColor.getSerializedName())).withStyle(style);
            var featherText = Component.translatable("aether_ii.tooltip.item.moa_egg.feathers", Component.translatable("aether_ii.tooltip.item.moa_egg.feather_shape." + featherShape.getSerializedName()), Component.translatable("aether_ii.tooltip.item.moa_egg.feather_color." + featherColor.getSerializedName())).withStyle(style);
            if (specialVariant != null) {
                keratinText.append(Component.literal(keratinColor == moaVariant.keratinColor() ? "*" : "**"));
                eyeColorText.append(Component.literal(eyeColor == moaVariant.eyeColor() ? "*" : "**"));
                featherText.append(Component.literal("*".repeat(1 + (featherColor == moaVariant.featherColor() ? 0 : 1) + (featherShape == moaVariant.featherShape() ? 0 : 1))));
            }
            tooltipAdder.add(keratinText);
            tooltipAdder.add(eyeColorText);
            tooltipAdder.add(featherText);
        }
    }
}
