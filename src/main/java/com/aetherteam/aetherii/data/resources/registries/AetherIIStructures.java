package com.aetherteam.aetherii.data.resources.registries;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.data.resources.registries.pools.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.Structure;

public class AetherIIStructures {
    public static final ResourceKey<Structure> OUTPOST = createKey("outpost");
    public static final ResourceKey<Structure> CAMP_HIGHFIELDS = createKey("camp_highfields");
    public static final ResourceKey<Structure> CAMP_MAGNETIC = createKey("camp_magnetic");
    public static final ResourceKey<Structure> CAMP_ARCTIC = createKey("camp_arctic");
    public static final ResourceKey<Structure> WATCHTOWER = createKey("watchtower");
    public static final ResourceKey<Structure> ANIMAL_DEN = createKey("animal_den");
    public static final ResourceKey<Structure> VERADEXIAN_RUINS_TEMPERATE = createKey("veradexian_ruins_temperate");
    public static final ResourceKey<Structure> VERADEXIAN_RUINS_ARCTIC = createKey("veradexian_ruins_arctic");
    public static final ResourceKey<Structure> VERADEXIAN_LIBRARY_TEMPERATE = createKey("veradexian_library_temperate");
    public static final ResourceKey<Structure> VERADEXIAN_LIBRARY_ARCTIC = createKey("veradexian_library_arctic");
    public static final ResourceKey<Structure> VERADEXIAN_AQUEDUCT = createKey("veradexian_aqueduct");
    public static final ResourceKey<Structure> BREXALLEN_RUINS = createKey("brexallen_ruins");
    public static final ResourceKey<Structure> UNDERCLOUD_MINESHAFT = createKey("undercloud_mineshaft");
    public static final ResourceKey<Structure> ANCIENT_HENGE = createKey("ancient_henge");
    public static final ResourceKey<Structure> IRRADIATED_BUNKER_REMNANTS = createKey("irradiated_bunker_remnants");
    public static final ResourceKey<Structure> IRRADIATED_SETTLEMENT_REMNANTS = createKey("irradiated_settlement_remnants");
    public static final ResourceKey<Structure> SENTRY_RUINS = createKey("sentry_ruins");
    public static final ResourceKey<Structure> INFECTED_GUARDIAN_TREE = createKey("infected_guardian_tree");

    private static ResourceKey<Structure> createKey(String name) {
        return ResourceKey.create(Registries.STRUCTURE, ResourceLocation.fromNamespaceAndPath(AetherII.MODID, name));
    }

}
