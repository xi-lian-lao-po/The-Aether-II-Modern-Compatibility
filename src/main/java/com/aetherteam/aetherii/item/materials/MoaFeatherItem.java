package com.aetherteam.aetherii.item.materials;

import com.aetherteam.aetherii.item.ItemDefaults;
import com.aetherteam.aetherii.entity.passive.Moa;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public class MoaFeatherItem extends Item {
    public MoaFeatherItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level context, java.util.List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
        Moa.FeatherColor featherColor = ItemDefaults.get(stack, ItemDefaults.FEATHER_COLOR);
        if (featherColor != null) {
            tooltipComponents.add(Component.translatable("aether_ii.tooltip.item.moa_egg.feather_color." + featherColor.getSerializedName()).withStyle(ChatFormatting.GRAY));
        }
    }
}
