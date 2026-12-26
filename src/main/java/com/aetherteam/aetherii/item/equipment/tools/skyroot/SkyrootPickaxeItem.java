package com.aetherteam.aetherii.item.equipment.tools.skyroot;

import com.aetherteam.aetherii.item.equipment.AetherIIToolMaterials;
import com.aetherteam.aetherii.item.equipment.tools.abilities.SkyrootTool;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

public class SkyrootPickaxeItem extends net.minecraft.world.item.PickaxeItem implements SkyrootTool {
    public SkyrootPickaxeItem(Properties properties) {
        super(AetherIIToolMaterials.SKYROOT, properties.attributes(net.minecraft.world.item.DiggerItem.createAttributes(AetherIIToolMaterials.SKYROOT, 1.0F, -2.8F)));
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
