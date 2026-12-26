package com.aetherteam.aetherii.item.miscellaneous;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public class BiomeMobSpawnEggItem extends net.minecraftforge.common.ForgeSpawnEggItem {
    private final String biome;

    public BiomeMobSpawnEggItem(String biome, java.util.function.Supplier<? extends net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob>> type, Properties props) {
        super(type, 0xFFFFFF, 0xFFFFFF, props);
        this.biome = biome;
    }

    @Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level context, java.util.List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        tooltipComponents.add(Component.translatable("aether_ii." + this.biome).withStyle(ChatFormatting.GRAY).withStyle(ChatFormatting.ITALIC));
    }
}
