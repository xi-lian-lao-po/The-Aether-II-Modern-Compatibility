package com.aetherteam.aetherii.item.equipment.tools.holystone;

import com.aetherteam.aetherii.item.equipment.AetherIIToolMaterials;
import com.aetherteam.aetherii.item.equipment.tools.abilities.HolystoneTool;
import net.minecraft.core.Holder;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

public class HolystoneAxeItem extends AxeItem implements HolystoneTool {
    public HolystoneAxeItem(Properties properties) {
        super(AetherIIToolMaterials.HOLYSTONE, properties.attributes(net.minecraft.world.item.DiggerItem.createAttributes(AetherIIToolMaterials.HOLYSTONE, 1.5F, -3.2F)));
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
