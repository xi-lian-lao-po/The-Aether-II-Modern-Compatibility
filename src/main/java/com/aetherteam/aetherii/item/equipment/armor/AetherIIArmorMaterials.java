package com.aetherteam.aetherii.item.equipment.armor;

import net.minecraft.world.item.crafting.Ingredient;
import com.aetherteam.aetherii.AetherIITags;
import com.aetherteam.aetherii.client.sound.AetherIISoundEvents;
import com.aetherteam.aetherii.data.resources.registries.AetherIIEquipmentAssets;
import net.minecraft.Util;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorItem;
import java.util.EnumMap;

public class AetherIIArmorMaterials {
    public record Material(String name, java.util.Map<ArmorItem.Type, Integer> defense, int enchantment,
            java.util.function.Supplier<net.minecraft.sounds.SoundEvent> sound, java.util.function.Supplier<Ingredient> repair,
            Object texture, boolean dyeable, float toughness, float resistance) implements ArmorMaterial, java.util.function.Supplier<ArmorMaterial> {
        public ArmorMaterial get() { return this; }
        public int getDurabilityForType(ArmorItem.Type type) {
            return durability(this) * switch(type) { case BOOTS -> 13; case LEGGINGS -> 15; case CHESTPLATE -> 16; case HELMET -> 11; };
        }
        public int getDefenseForType(ArmorItem.Type type) { return defense.get(type); }
        public int getEnchantmentValue() { return enchantment; }
        public net.minecraft.sounds.SoundEvent getEquipSound() { return sound.get(); }
        public Ingredient getRepairIngredient() { return repair.get(); }
        public String getName() { return "aether_ii:" + name; }
        public float getToughness() { return toughness; }
        public float getKnockbackResistance() { return resistance; }
    }

    public static final Material BEAST_PELT = new Material("beast_pelt", Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
        map.put(ArmorItem.Type.BOOTS, 1);
        map.put(ArmorItem.Type.LEGGINGS, 2);
        map.put(ArmorItem.Type.CHESTPLATE, 3);
        map.put(ArmorItem.Type.HELMET, 1);
    }), 15, AetherIISoundEvents.ITEM_ARMOR_EQUIP_BEAST_PELT,
            () -> Ingredient.of(AetherIITags.Items.BEAST_PELT_REPAIRING), AetherIIEquipmentAssets.BEAST_PELT, true, 0.0F, 0.0F);
    public static final Material BURRUKAI_PLATE = new Material("burrukai_plate", Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
        map.put(ArmorItem.Type.BOOTS, 1);
        map.put(ArmorItem.Type.LEGGINGS, 4);
        map.put(ArmorItem.Type.CHESTPLATE, 5);
        map.put(ArmorItem.Type.HELMET, 2);
    }), 15, AetherIISoundEvents.ITEM_ARMOR_EQUIP_BURRUKAI_PLATE,
            () -> Ingredient.of(AetherIITags.Items.BURRUKAI_PLATE_REPAIRING), AetherIIEquipmentAssets.BURRUKAI_PLATE, true, 0.0F, 0.0F);
    public static final Material ZANITE = new Material("zanite", Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
        map.put(ArmorItem.Type.BOOTS, 2);
        map.put(ArmorItem.Type.LEGGINGS, 5);
        map.put(ArmorItem.Type.CHESTPLATE, 6);
        map.put(ArmorItem.Type.HELMET, 2);
    }), 9, AetherIISoundEvents.ITEM_ARMOR_EQUIP_ZANITE,
            () -> Ingredient.of(AetherIITags.Items.ZANITE_REPAIRING), AetherIIEquipmentAssets.ZANITE, false, 0.0F, 0.0F);
    public static final Material ARKENIUM = new Material("arkenium", Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
        map.put(ArmorItem.Type.BOOTS, 2);
        map.put(ArmorItem.Type.LEGGINGS, 5);
        map.put(ArmorItem.Type.CHESTPLATE, 6);
        map.put(ArmorItem.Type.HELMET, 2);
    }), 10, AetherIISoundEvents.ITEM_ARMOR_EQUIP_ARKENIUM,
            () -> Ingredient.of(AetherIITags.Items.ARKENIUM_REPAIRING), AetherIIEquipmentAssets.ARKENIUM, false, 1.0F, 0.0F);
    public static final Material GRAVITITE = new Material("gravitite", Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
        map.put(ArmorItem.Type.BOOTS, 3);
        map.put(ArmorItem.Type.LEGGINGS, 6);
        map.put(ArmorItem.Type.CHESTPLATE, 8);
        map.put(ArmorItem.Type.HELMET, 3);
    }), 10, AetherIISoundEvents.ITEM_ARMOR_EQUIP_GRAVITITE,
            () -> Ingredient.of(AetherIITags.Items.GRAVITITE_REPAIRING), AetherIIEquipmentAssets.GRAVITITE, false, 2.0F, 0.0F);

    public static final Material SENTRY = new Material("sentry", Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
        map.put(ArmorItem.Type.BOOTS, 2);
        map.put(ArmorItem.Type.LEGGINGS, 5);
        map.put(ArmorItem.Type.CHESTPLATE, 6);
        map.put(ArmorItem.Type.HELMET, 2);
    }), 9, AetherIISoundEvents.ITEM_ARMOR_EQUIP_SENTRY,
            () -> Ingredient.of(AetherIITags.Items.SENTRY_BOOTS_REPAIRING), AetherIIEquipmentAssets.SENTRY, false, 0.0F, 0.0F);
    public static final Material NEPTUNE = new Material("neptune", Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
        map.put(ArmorItem.Type.BOOTS, 2);
        map.put(ArmorItem.Type.LEGGINGS, 5);
        map.put(ArmorItem.Type.CHESTPLATE, 6);
        map.put(ArmorItem.Type.HELMET, 2);
    }), 10, AetherIISoundEvents.ITEM_ARMOR_EQUIP_NEPTUNE,
            () -> Ingredient.of(AetherIITags.Items.NEPTUNE_REPAIRING), AetherIIEquipmentAssets.NEPTUNE, false, 1.0F, 0.0F);
    public static int durability(ArmorMaterial material) {
        if (material == BEAST_PELT || material == BURRUKAI_PLATE) return 5;
        if (material == ZANITE || material == ARKENIUM) return 15;
        return 33;
    }
}
