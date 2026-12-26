package com.aetherteam.aetherii.item.equipment.tools.arkenium;

import com.aetherteam.aetherii.item.equipment.AetherIIToolMaterials;
import net.minecraft.core.Holder;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

public class ArkeniumAxeItem extends AxeItem {
    public ArkeniumAxeItem(Properties properties) {
        super(AetherIIToolMaterials.ARKENIUM, properties.attributes(net.minecraft.world.item.DiggerItem.createAttributes(AetherIIToolMaterials.ARKENIUM, 1.5F, -3.2F)));
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }

    @Override
    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        return false;
    }
}
