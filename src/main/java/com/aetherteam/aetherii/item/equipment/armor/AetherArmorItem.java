package com.aetherteam.aetherii.item.equipment.armor;

import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

public class AetherArmorItem extends ArmorItem {
    public AetherArmorItem(ArmorMaterial material, Type type, Properties properties) {
        super(material, type, properties);
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }

    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment enchantment) {
        return false;
    }

    @Override
    public @org.jetbrains.annotations.Nullable String getArmorTexture(ItemStack stack, net.minecraft.world.entity.Entity entity, net.minecraft.world.entity.EquipmentSlot slot, String type) {
        if (net.minecraftforge.fml.loading.FMLEnvironment.dist.isClient()) {
            return com.aetherteam.aetherii.client.AetherIIClientExtensions.armorTexture(stack, slot, entity instanceof net.minecraft.world.entity.LivingEntity living && living.isBaby());
        }
        return super.getArmorTexture(stack, entity, slot, type);
    }

    @Override
    public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientItemExtensions> consumer) {
        com.aetherteam.aetherii.client.AetherIIClientExtensions.initializeItem(com.aetherteam.aetherii.item.ItemDefaults.registrationPath(), consumer);
    }
}
