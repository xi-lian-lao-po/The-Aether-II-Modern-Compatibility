package com.aetherteam.aetherii.item.equipment.armor;

import net.minecraft.core.registries.Registries;
import com.aetherteam.aetherii.AetherII;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.minecraft.world.item.crafting.Ingredient;
import java.util.List;

import com.aetherteam.aetherii.AetherIITags;
import com.aetherteam.aetherii.client.sound.AetherIISoundEvents;
import com.aetherteam.aetherii.data.resources.registries.AetherIIEquipmentAssets;
import net.minecraft.Util;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorItem;

import java.util.EnumMap;

public class AetherIIArmorMaterials {
    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, AetherII.MODID);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> BEAST_PELT = ARMOR_MATERIALS.register("beast_pelt", () -> new ArmorMaterial(Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
        map.put(ArmorItem.Type.BOOTS, 1);
        map.put(ArmorItem.Type.LEGGINGS, 2);
        map.put(ArmorItem.Type.CHESTPLATE, 3);
        map.put(ArmorItem.Type.HELMET, 1);
    }), 15, AetherIISoundEvents.ITEM_ARMOR_EQUIP_BEAST_PELT,
            () -> Ingredient.of(AetherIITags.Items.BEAST_PELT_REPAIRING), List.of(new ArmorMaterial.Layer(AetherIIEquipmentAssets.BEAST_PELT, "", true)), 0.0F, 0.0F));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> BURRUKAI_PLATE = ARMOR_MATERIALS.register("burrukai_plate", () -> new ArmorMaterial(Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
        map.put(ArmorItem.Type.BOOTS, 1);
        map.put(ArmorItem.Type.LEGGINGS, 4);
        map.put(ArmorItem.Type.CHESTPLATE, 5);
        map.put(ArmorItem.Type.HELMET, 2);
    }), 15, AetherIISoundEvents.ITEM_ARMOR_EQUIP_BURRUKAI_PLATE,
            () -> Ingredient.of(AetherIITags.Items.BURRUKAI_PLATE_REPAIRING), List.of(new ArmorMaterial.Layer(AetherIIEquipmentAssets.BURRUKAI_PLATE, "", true)), 0.0F, 0.0F));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> ZANITE = ARMOR_MATERIALS.register("zanite", () -> new ArmorMaterial(Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
        map.put(ArmorItem.Type.BOOTS, 2);
        map.put(ArmorItem.Type.LEGGINGS, 5);
        map.put(ArmorItem.Type.CHESTPLATE, 6);
        map.put(ArmorItem.Type.HELMET, 2);
    }), 9, AetherIISoundEvents.ITEM_ARMOR_EQUIP_ZANITE,
            () -> Ingredient.of(AetherIITags.Items.ZANITE_REPAIRING), List.of(new ArmorMaterial.Layer(AetherIIEquipmentAssets.ZANITE, "", false)), 0.0F, 0.0F));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> ARKENIUM = ARMOR_MATERIALS.register("arkenium", () -> new ArmorMaterial(Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
        map.put(ArmorItem.Type.BOOTS, 2);
        map.put(ArmorItem.Type.LEGGINGS, 5);
        map.put(ArmorItem.Type.CHESTPLATE, 6);
        map.put(ArmorItem.Type.HELMET, 2);
    }), 10, AetherIISoundEvents.ITEM_ARMOR_EQUIP_ARKENIUM,
            () -> Ingredient.of(AetherIITags.Items.ARKENIUM_REPAIRING), List.of(new ArmorMaterial.Layer(AetherIIEquipmentAssets.ARKENIUM, "", false)), 1.0F, 0.0F));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> GRAVITITE = ARMOR_MATERIALS.register("gravitite", () -> new ArmorMaterial(Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
        map.put(ArmorItem.Type.BOOTS, 3);
        map.put(ArmorItem.Type.LEGGINGS, 6);
        map.put(ArmorItem.Type.CHESTPLATE, 8);
        map.put(ArmorItem.Type.HELMET, 3);
    }), 10, AetherIISoundEvents.ITEM_ARMOR_EQUIP_GRAVITITE,
            () -> Ingredient.of(AetherIITags.Items.GRAVITITE_REPAIRING), List.of(new ArmorMaterial.Layer(AetherIIEquipmentAssets.GRAVITITE, "", false)), 2.0F, 0.0F));

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> SENTRY = ARMOR_MATERIALS.register("sentry", () -> new ArmorMaterial(Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
        map.put(ArmorItem.Type.BOOTS, 2);
        map.put(ArmorItem.Type.LEGGINGS, 5);
        map.put(ArmorItem.Type.CHESTPLATE, 6);
        map.put(ArmorItem.Type.HELMET, 2);
    }), 9, AetherIISoundEvents.ITEM_ARMOR_EQUIP_SENTRY,
            () -> Ingredient.of(AetherIITags.Items.SENTRY_BOOTS_REPAIRING), List.of(new ArmorMaterial.Layer(AetherIIEquipmentAssets.SENTRY, "", false)), 0.0F, 0.0F));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> NEPTUNE = ARMOR_MATERIALS.register("neptune", () -> new ArmorMaterial(Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
        map.put(ArmorItem.Type.BOOTS, 2);
        map.put(ArmorItem.Type.LEGGINGS, 5);
        map.put(ArmorItem.Type.CHESTPLATE, 6);
        map.put(ArmorItem.Type.HELMET, 2);
    }), 10, AetherIISoundEvents.ITEM_ARMOR_EQUIP_NEPTUNE,
            () -> Ingredient.of(AetherIITags.Items.NEPTUNE_REPAIRING), List.of(new ArmorMaterial.Layer(AetherIIEquipmentAssets.NEPTUNE, "", false)), 1.0F, 0.0F));
    public static int durability(net.minecraft.core.Holder<ArmorMaterial> material) {
        if (material == BEAST_PELT || material == BURRUKAI_PLATE) return 5;
        if (material == ZANITE || material == ARKENIUM) return 15;
        return 33;
    }
}
