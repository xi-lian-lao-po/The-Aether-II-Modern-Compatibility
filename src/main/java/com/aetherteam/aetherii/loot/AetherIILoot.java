package com.aetherteam.aetherii.loot;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.entity.passive.Kirrid;
import com.aetherteam.aetherii.entity.passive.Sheepuff;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.Util;

import java.util.*;

public class AetherIILoot {
    private static final Set<ResourceLocation> LOOT_TABLES = new HashSet<>();
    public static final Set<ResourceLocation> IMMUTABLE_LOOT_TABLES = Collections.unmodifiableSet(LOOT_TABLES);

    // 实体
    public static final ResourceLocation ENTITIES_HIGHFIELDS_KIRRID_WOOL_UNDYED = register("entities/kirrid/highfields/undyed");
    public static final ResourceLocation ENTITIES_MAGNETIC_KIRRID_WOOL_UNDYED = register("entities/kirrid/magnetic/undyed");
    public static final ResourceLocation ENTITIES_ARCTIC_KIRRID_WOOL_UNDYED = register("entities/kirrid/arctic/undyed");

    public static final Map<Kirrid.KirridColor, ResourceLocation> ENTITIES_HIGHFIELDS_KIRRID_WOOL_BY_DYE = Util.make(new EnumMap<>(Kirrid.KirridColor.class), (map) -> makeKirridColorMap(map, "entities/kirrid/highfields"));
    public static final Map<Kirrid.KirridColor, ResourceLocation> ENTITIES_MAGNETIC_KIRRID_WOOL_BY_DYE = Util.make(new EnumMap<>(Kirrid.KirridColor.class), (map) -> makeKirridColorMap(map, "entities/kirrid/magnetic"));
    public static final Map<Kirrid.KirridColor, ResourceLocation> ENTITIES_ARCTIC_KIRRID_WOOL_BY_DYE = Util.make(new EnumMap<>(Kirrid.KirridColor.class), (map) -> makeKirridColorMap(map, "entities/kirrid/arctic"));

    public static final Map<Sheepuff.SheepuffColor, ResourceLocation> ENTITIES_SHEEPUFF_WOOL_BY_DYE = Util.make(new EnumMap<>(Sheepuff.SheepuffColor.class), (map) -> makeSheepuffColorMap(map, "entities/sheepuff"));

    public static final ResourceLocation SHEARING_HIGHFIELDS_KIRRID_WOOL_UNDYED = register("shearing/kirrid/highfields/undyed");
    public static final ResourceLocation SHEARING_MAGNETIC_KIRRID_WOOL_UNDYED = register("shearing/kirrid/magnetic/undyed");
    public static final ResourceLocation SHEARING_ARCTIC_KIRRID_WOOL_UNDYED = register("shearing/kirrid/arctic/undyed");
    // 剪毛
    public static final Map<Kirrid.KirridColor, ResourceLocation> SHEARING_HIGHFIELDS_KIRRID_WOOL_BY_DYE = Util.make(new EnumMap<>(Kirrid.KirridColor.class), (map) -> makeKirridColorMap(map, "shearing/kirrid/highfields"));
    public static final Map<Kirrid.KirridColor, ResourceLocation> SHEARING_MAGNETIC_KIRRID_WOOL_BY_DYE = Util.make(new EnumMap<>(Kirrid.KirridColor.class), (map) -> makeKirridColorMap(map, "shearing/kirrid/magnetic"));
    public static final Map<Kirrid.KirridColor, ResourceLocation> SHEARING_ARCTIC_KIRRID_WOOL_BY_DYE = Util.make(new EnumMap<>(Kirrid.KirridColor.class), (map) -> makeKirridColorMap(map, "shearing/kirrid/arctic"));

    public static final Map<Sheepuff.SheepuffColor, ResourceLocation> SHEARING_SHEEPUFF_WOOL_BY_DYE = Util.make(new EnumMap<>(Sheepuff.SheepuffColor.class), (map) -> makeSheepuffColorMap(map, "shearing/sheepuff"));

    public static final ResourceLocation SHEARING_HIGHFIELDS_KIRRID = register("shearing/kirrid/highfields");
    public static final ResourceLocation SHEARING_MAGNETIC_KIRRID = register("shearing/kirrid/magnetic");
    public static final ResourceLocation SHEARING_ARCTIC_KIRRID = register("shearing/kirrid/arctic");

    public static final ResourceLocation SHEARING_SHEEPUFF = register("shearing/sheepuff");

    // 箱子
    public static final ResourceLocation CHESTS_MOA_FEATHERS = register("chests/moa_feathers");

    public static final ResourceLocation CHESTS_CAMP_SELECTOR = register("chests/camp/selector");
    public static final ResourceLocation CHESTS_CAMP_FARMER = register("chests/camp/farmer");
    public static final ResourceLocation CHESTS_CAMP_HUNTER = register("chests/camp/hunter");
    public static final ResourceLocation CHESTS_CAMP_FLETCHER = register("chests/camp/fletcher");

    public static final ResourceLocation CHESTS_WATCHTOWER = register("chests/watchtower/common");

    public static final ResourceLocation CHESTS_ANIMAL_DEN = register("chests/animal_den");

    public static final ResourceLocation VASES_VERADEXIAN_RUINS = register("vases/veradexian_ruins/common");
    public static final ResourceLocation CHESTS_VERADEXIAN_LIBRARY = register("chests/veradexian_library/common");
    public static final ResourceLocation CHESTS_VERADEXIAN_LIBRARY_VAULTS = register("chests/veradexian_library/vaults");

    public static final ResourceLocation VASES_BREXALLEN_RUINS = register("vases/brexallen_ruins/common");
    public static final ResourceLocation CHESTS_BREXALLEN_RUINS = register("chests/brexallen_ruins/common");

    public static final ResourceLocation VASES_UNDERCLOUD_MINESHAFT = register("vases/undercloud_mineshaft/common");
    public static final ResourceLocation CHESTS_UNDERCLOUD_MINESHAFT = register("chests/undercloud_mineshaft/common");

    public static final ResourceLocation VASES_ANCIENT_HENGE = register("vases/ancient_henge/common");

    public static final ResourceLocation CHESTS_IRRADIATED_REMNANTS = register("chests/irradiated_remnants");

    public static final ResourceLocation CHESTS_DUNGEONS_IRRADIATED_ITEMS = register("chests/dungeons/irradiated_items");
    public static final ResourceLocation CHESTS_DUNGEONS_MUSIC_DISCS = register("chests/dungeons/music_discs");

    public static final ResourceLocation CHESTS_DUNGEONS_SENTRY_RUINS_COMMON = register("chests/dungeons/sentry_ruins/common");
    public static final ResourceLocation CHESTS_DUNGEONS_SENTRY_RUINS_RARE = register("chests/dungeons/sentry_ruins/rare");
    public static final ResourceLocation CHESTS_DUNGEONS_SENTRY_RUINS_MATERIAL_DEPOSIT = register("chests/dungeons/sentry_ruins/material_deposit");
    public static final ResourceLocation CHESTS_DUNGEONS_SENTRY_RUINS_COLD_STORAGE = register("chests/dungeons/sentry_ruins/cold_storage");
    public static final ResourceLocation CHESTS_DUNGEONS_SENTRY_RUINS_BOSS = register("chests/dungeons/sentry_ruins/boss");

    // 礼物
    public static final ResourceLocation TAEGORE_DIGGING = register("gameplay/taegore_digging");
    public static final ResourceLocation PRISMALLARD_LAY = register("gameplay/prismallard_lay");

    // 剥皮
    public static final ResourceLocation STRIP_MOSSY_WISPROOT_BASE = register("stripping/strip_mossy_wisproot_base");
    public static final ResourceLocation STRIP_MOSSY_WISPROOT = register("stripping/strip_mossy_wisproot");
    public static final ResourceLocation STRIP_AMBEROOT_DEPOSIT = register("stripping/strip_amberoot_deposit");

    private static ResourceLocation register(String id) {
        return register(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, id));
    }

    private static ResourceLocation register(ResourceLocation id) {
        if (LOOT_TABLES.add(id)) {
            return id;
        } else {
            throw new IllegalArgumentException(id + " is already a registered built-in loot table");
        }
    }

    private static void makeKirridColorMap(EnumMap<Kirrid.KirridColor, ResourceLocation> map, String name) {
        for (Kirrid.KirridColor color : Kirrid.KirridColor.values()) {
            map.put(color, register(name + "/" + color.name().toLowerCase(Locale.ROOT)));
        }
    }

    private static void makeSheepuffColorMap(EnumMap<Sheepuff.SheepuffColor, ResourceLocation> map, String name) {
        for (Sheepuff.SheepuffColor color : Sheepuff.SheepuffColor.values()) {
            map.put(color, register(name + "/" + color.name().toLowerCase(Locale.ROOT)));
        }
    }
}
