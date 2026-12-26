package com.aetherteam.aetherii.item.equipment.tools.skyroot;

import com.aetherteam.aetherii.item.equipment.AetherIIToolMaterials;
import com.aetherteam.aetherii.item.equipment.tools.abilities.SkyrootTool;
import net.minecraft.core.Holder;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

public class SkyrootAxeItem extends AxeItem implements SkyrootTool {
    public SkyrootAxeItem(Properties properties) {
        super(AetherIIToolMaterials.SKYROOT, properties.attributes(net.minecraft.world.item.DiggerItem.createAttributes(AetherIIToolMaterials.SKYROOT, 1.5F, -3.2F)));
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
