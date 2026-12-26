package com.aetherteam.aetherii;

import com.aetherteam.aetherii.client.AetherIIArmPoseTransformers;
import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.item.Rarity;

public final class AetherIIEnumExtensions {
    // 调用静态方法确保所有公共常量在读取数据包前完成扩展。
    public static void initCommon() {}
    public static void initClient() { Client.load(); }

    public static final Rarity CURRENCY = Rarity.create("AETHER_II_MODERN_COMPAT_CURRENCY", style -> Style.EMPTY.withColor(12566527));
    public static final Rarity TREASURE = Rarity.create("AETHER_II_MODERN_COMPAT_TREASURE", style -> Style.EMPTY.withColor(16765952));
    public static final Rarity UPGRADED = Rarity.create("AETHER_II_MODERN_COMPAT_UPGRADED", style -> Style.EMPTY.withColor(11730876));
    public static final RecipeBookType AMBER_HOURGLASS = RecipeBookType.create("AETHER_II_MODERN_COMPAT_AMBER_HOURGLASS");
    public static final RecipeBookType ALTAR = RecipeBookType.create("AETHER_II_MODERN_COMPAT_ALTAR");
    public static final RecipeBookType ALKAHEST_PURIFIER = RecipeBookType.create("AETHER_II_MODERN_COMPAT_ALKAHEST_PURIFIER");
    public static final MobCategory AETHER_MOA = MobCategory.create("AETHER_II_MODERN_COMPAT_AETHER_MOA", "aether_ii_modern_compat:aether_moa", 10, true, true, 128);
    public static final MobCategory AETHER_PLANT_HAZARD = MobCategory.create("AETHER_II_MODERN_COMPAT_AETHER_PLANT_HAZARD", "aether_ii_modern_compat:aether_plant_hazard", 11, false, false, 128);
    public static final MobCategory AETHER_WATER_SURFACE_CREATURE = MobCategory.create("AETHER_II_MODERN_COMPAT_AETHER_WATER_SURFACE_CREATURE", "aether_ii_modern_compat:aether_water_surface_creature", 20, true, false, 128);
    public static final MobCategory AETHER_DARKNESS_HAZARD = MobCategory.create("AETHER_II_MODERN_COMPAT_AETHER_DARKNESS_HAZARD", "aether_ii_modern_compat:aether_darkness_hazard", 25, false, false, 128);
    public static final MobCategory AETHER_DARKNESS_MONSTER = MobCategory.create("AETHER_II_MODERN_COMPAT_AETHER_DARKNESS_MONSTER", "aether_ii_modern_compat:aether_darkness_monster", 28, false, false, 128);
    public static final MobCategory AETHER_BLIGHT_MONSTER = MobCategory.create("AETHER_II_MODERN_COMPAT_AETHER_BLIGHT_MONSTER", "aether_ii_modern_compat:aether_blight_monster", 21, false, false, 128);
    public static final MobCategory AETHER_SKY_HAZARD = MobCategory.create("AETHER_II_MODERN_COMPAT_AETHER_SKY_HAZARD", "aether_ii_modern_compat:aether_sky_hazard", 3, false, false, 128);
    public static final MobCategory AETHER_DUNGEON_MONSTER = MobCategory.create("AETHER_II_MODERN_COMPAT_AETHER_DUNGEON_MONSTER", "aether_ii_modern_compat:aether_dungeon_monster", 50, false, false, 128);
    public static final MobCategory AETHER_AMBIENT = MobCategory.create("AETHER_II_MODERN_COMPAT_AETHER_AMBIENT", "aether_ii_modern_compat:aether_ambient", 10, true, false, 96);
    public static final MobCategory AETHER_AERWHALE = MobCategory.create("AETHER_II_MODERN_COMPAT_AETHER_AERWHALE", "aether_ii_modern_compat:aether_aerwhale", 1, true, false, 128);

    public static final class Client {
        private static void load() {}
        public static final ArmPose DART_SHOOTER_ARM_POSE = ArmPose.create("AETHER_II_MODERN_COMPAT_DART_SHOOTER_ARM_POSE", true, AetherIIArmPoseTransformers.DART_SHOOTER_TRANSFORMER);
        public static final ArmPose GLIDING_ARM_POSE = ArmPose.create("AETHER_II_MODERN_COMPAT_GLIDING_ARM_POSE", true, AetherIIArmPoseTransformers.GLIDING_TRANSFORMER);
        public static final ArmPose SKIFF_SAILING_ARM_POSE = ArmPose.create("AETHER_II_MODERN_COMPAT_SKIFF_SAILING_ARM_POSE", true, AetherIIArmPoseTransformers.SKIFF_SAILING_TRANSFORMER);
    }
}
