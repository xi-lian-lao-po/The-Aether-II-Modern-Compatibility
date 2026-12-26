package com.aetherteam.aetherii.item.equipment.tools.zanite;

import com.aetherteam.aetherii.item.equipment.AetherIIToolMaterials;
import com.aetherteam.aetherii.item.equipment.tools.abilities.ZaniteTool;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

public class ZanitePickaxeItem extends net.minecraft.world.item.PickaxeItem implements ZaniteTool {
    public ZanitePickaxeItem(Properties properties) {
        super(AetherIIToolMaterials.ZANITE, properties.attributes(net.minecraft.world.item.DiggerItem.createAttributes(AetherIIToolMaterials.ZANITE, 1.0F, -2.8F)));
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
