package com.aetherteam.aetherii.item.equipment.tools.arkenium;

import com.aetherteam.aetherii.item.equipment.AetherIIToolMaterials;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

public class ArkeniumPickaxeItem extends net.minecraft.world.item.PickaxeItem {
    public ArkeniumPickaxeItem(Properties properties) {
        super(AetherIIToolMaterials.ARKENIUM, properties.attributes(net.minecraft.world.item.DiggerItem.createAttributes(AetherIIToolMaterials.ARKENIUM, 1, -2.8F)));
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
