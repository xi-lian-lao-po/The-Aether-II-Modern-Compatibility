package com.aetherteam.aetherii.data.resources.registries;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.AetherIIStats;
import com.aetherteam.aetherii.AetherIITags;
import com.aetherteam.aetherii.api.guidebook.BestiaryEntry;
import com.aetherteam.aetherii.api.registries.AetherIIRegistries;
import com.aetherteam.aetherii.block.AetherIIBlocks;
import com.aetherteam.aetherii.entity.AetherIIEntityTypes;
import com.aetherteam.aetherii.entity.attributes.EffectResistanceAttribute;
import com.aetherteam.aetherii.item.AetherIIItems;
import com.google.common.collect.ImmutableMap;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.Item;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class AetherIIBestiaryEntries {
    public static final ResourceKey<BestiaryEntry> FLYING_COW = createKey("flying_cow");
    public static final ResourceKey<BestiaryEntry> SHEEPUFF = createKey("sheepuff");
    public static final ResourceKey<BestiaryEntry> PHYG = createKey("phyg");
    public static final ResourceKey<BestiaryEntry> AERBUNNY = createKey("aerbunny");
    public static final ResourceKey<BestiaryEntry> HIGHFIELDS_TAEGORE = createKey("highfields_taegore");
    public static final ResourceKey<BestiaryEntry> MAGNETIC_TAEGORE = createKey("magnetic_taegore");
    public static final ResourceKey<BestiaryEntry> ARCTIC_TAEGORE = createKey("arctic_taegore");
    public static final ResourceKey<BestiaryEntry> HIGHFIELDS_BURRUKAI = createKey("highfields_burrukai");
    public static final ResourceKey<BestiaryEntry> MAGNETIC_BURRUKAI = createKey("magnetic_burrukai");
    public static final ResourceKey<BestiaryEntry> ARCTIC_BURRUKAI = createKey("arctic_burrukai");
    public static final ResourceKey<BestiaryEntry> HIGHFIELDS_KIRRID = createKey("highfields_kirrid");
    public static final ResourceKey<BestiaryEntry> MAGNETIC_KIRRID = createKey("magnetic_kirrid");
    public static final ResourceKey<BestiaryEntry> ARCTIC_KIRRID = createKey("arctic_kirrid");
    public static final ResourceKey<BestiaryEntry> PRISMALLARD = createKey("prismallard");
    public static final ResourceKey<BestiaryEntry> MOA = createKey("moa");
    public static final ResourceKey<BestiaryEntry> SKYROOT_LIZARD = createKey("skyroot_lizard");
    public static final ResourceKey<BestiaryEntry> GLITTERWING = createKey("glitterwing");
    public static final ResourceKey<BestiaryEntry> SHROUDWING = createKey("shroudwing");
    public static final ResourceKey<BestiaryEntry> AECHOR_PLANT = createKey("aechor_plant");
    public static final ResourceKey<BestiaryEntry> CARRION_SPROUT = createKey("carrion_sprout");
    public static final ResourceKey<BestiaryEntry> ZEPHYR = createKey("zephyr");
    public static final ResourceKey<BestiaryEntry> BLUE_SWET = createKey("blue_swet");
    public static final ResourceKey<BestiaryEntry> GOLDEN_SWET = createKey("golden_swet");
    public static final ResourceKey<BestiaryEntry> SKEPHID = createKey("skephid");
    public static final ResourceKey<BestiaryEntry> TEMPEST = createKey("tempest");
    public static final ResourceKey<BestiaryEntry> COCKATRICE = createKey("cockatrice");
    public static final ResourceKey<BestiaryEntry> ARKENIUM_TALUTON = createKey("arkenium_taluton");
    public static final ResourceKey<BestiaryEntry> GRAVITITE_TALUTON = createKey("gravitite_taluton");
    public static final ResourceKey<BestiaryEntry> MIMIC = createKey("mimic");
    public static final ResourceKey<BestiaryEntry> DETONATION_SENTRY = createKey("detonation_sentry");
    public static final ResourceKey<BestiaryEntry> SENTRY_GOLEM = createKey("sentry_golem");
    public static final ResourceKey<BestiaryEntry> SLIDER = createKey("slider");
    public static final ResourceKey<BestiaryEntry> BLADESHROOM_HUNTER = createKey("bladeshroom_hunter");

    public static final List<Holder<EntityType<?>>> ENTRY_ORDER = List.of(
            net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.HIGHFIELDS_TAEGORE.get()), net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.MAGNETIC_TAEGORE.get()), net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.ARCTIC_TAEGORE.get()),
            net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.HIGHFIELDS_KIRRID.get()), net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.MAGNETIC_KIRRID.get()), net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.ARCTIC_KIRRID.get()),
            net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.HIGHFIELDS_BURRUKAI.get()), net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.MAGNETIC_BURRUKAI.get()), net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.ARCTIC_BURRUKAI.get()),
            net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.PHYG.get()), net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.SHEEPUFF.get()), net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.FLYING_COW.get()), net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.AERBUNNY.get()), net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.PRISMALLARD.get()),
            net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.SKYROOT_LIZARD.get()), net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.GLITTERWING.get()), net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.SHROUDWING.get()),
            net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.MOA.get()),
            net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.BLUE_SWET.get()), net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.GOLDEN_SWET.get()), net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.AECHOR_PLANT.get()), net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.CARRION_SPROUT.get()),
            net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.SKEPHID.get()), net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.ZEPHYR.get()),
            net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.TEMPEST.get()), net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.COCKATRICE.get()),
            net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.ARKENIUM_TALUTON.get()), net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.GRAVITITE_TALUTON.get()),
            net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.MIMIC.get()), net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.DETONATION_SENTRY.get()), net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.SENTRY_GOLEM.get()), net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.SLIDER.get())
    );

    public static final Map<ResourceKey<BestiaryEntry>, Holder<EntityType<?>>> ENTITIES = Map.ofEntries(
            Map.entry(FLYING_COW, net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.FLYING_COW.get())),
            Map.entry(SHEEPUFF, net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.SHEEPUFF.get())),
            Map.entry(PHYG, net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.PHYG.get())),
            Map.entry(AERBUNNY, net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.AERBUNNY.get())),
            Map.entry(HIGHFIELDS_TAEGORE, net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.HIGHFIELDS_TAEGORE.get())),
            Map.entry(MAGNETIC_TAEGORE, net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.MAGNETIC_TAEGORE.get())),
            Map.entry(ARCTIC_TAEGORE, net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.ARCTIC_TAEGORE.get())),
            Map.entry(HIGHFIELDS_BURRUKAI, net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.HIGHFIELDS_BURRUKAI.get())),
            Map.entry(MAGNETIC_BURRUKAI, net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.MAGNETIC_BURRUKAI.get())),
            Map.entry(ARCTIC_BURRUKAI, net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.ARCTIC_BURRUKAI.get())),
            Map.entry(HIGHFIELDS_KIRRID, net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.HIGHFIELDS_KIRRID.get())),
            Map.entry(MAGNETIC_KIRRID, net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.MAGNETIC_KIRRID.get())),
            Map.entry(ARCTIC_KIRRID, net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.ARCTIC_KIRRID.get())),
            Map.entry(PRISMALLARD, net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.PRISMALLARD.get())),
            Map.entry(MOA, net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.MOA.get())),
            Map.entry(SKYROOT_LIZARD, net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.SKYROOT_LIZARD.get())),
            Map.entry(GLITTERWING, net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.GLITTERWING.get())),
            Map.entry(SHROUDWING, net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.SHROUDWING.get())),
            Map.entry(AECHOR_PLANT, net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.AECHOR_PLANT.get())),
            Map.entry(CARRION_SPROUT, net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.CARRION_SPROUT.get())),
            Map.entry(ZEPHYR, net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.ZEPHYR.get())),
            Map.entry(BLUE_SWET, net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.BLUE_SWET.get())),
            Map.entry(GOLDEN_SWET, net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.GOLDEN_SWET.get())),
            Map.entry(SKEPHID, net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.SKEPHID.get())),
            Map.entry(TEMPEST, net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.TEMPEST.get())),
            Map.entry(COCKATRICE, net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.COCKATRICE.get())),
            Map.entry(ARKENIUM_TALUTON, net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.ARKENIUM_TALUTON.get())),
            Map.entry(GRAVITITE_TALUTON, net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.GRAVITITE_TALUTON.get())),
            Map.entry(MIMIC, net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.MIMIC.get())),
            Map.entry(DETONATION_SENTRY, net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.DETONATION_SENTRY.get())),
            Map.entry(SENTRY_GOLEM, net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.SENTRY_GOLEM.get())),
            Map.entry(SLIDER, net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.SLIDER.get()))

    );
    public static final List<Holder<EntityType<?>>> NAMED = List.of(
            net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.HIGHFIELDS_TAEGORE.get()),
            net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.MAGNETIC_TAEGORE.get()),
            net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.ARCTIC_TAEGORE.get()),
            net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.HIGHFIELDS_BURRUKAI.get()),
            net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.MAGNETIC_BURRUKAI.get()),
            net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.ARCTIC_BURRUKAI.get()),
            net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.HIGHFIELDS_KIRRID.get()),
            net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.MAGNETIC_KIRRID.get()),
            net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.ARCTIC_KIRRID.get())
    );
    public static final Map<Holder<EntityType<?>>, Double> SCALED = Map.ofEntries(
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.ZEPHYR.get()), 1.0)
    );
    public static final Map<Holder<EntityType<?>>, ImmutableMap<Attribute, Double>> ATTRIBUTES = Map.ofEntries(
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.AERBUNNY.get()), AetherIIStats.AERBUNNY),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.HIGHFIELDS_TAEGORE.get()), AetherIIStats.HIGHFIELDS_TAEGORE),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.MAGNETIC_TAEGORE.get()), AetherIIStats.MAGNETIC_TAEGORE),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.ARCTIC_TAEGORE.get()), AetherIIStats.ARCTIC_TAEGORE),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.HIGHFIELDS_BURRUKAI.get()), AetherIIStats.HIGHFIELDS_BURRUKAI),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.MAGNETIC_BURRUKAI.get()), AetherIIStats.MAGNETIC_BURRUKAI),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.ARCTIC_BURRUKAI.get()), AetherIIStats.ARCTIC_BURRUKAI),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.HIGHFIELDS_KIRRID.get()), AetherIIStats.HIGHFIELDS_KIRRID),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.MAGNETIC_KIRRID.get()), AetherIIStats.MAGNETIC_KIRRID),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.ARCTIC_KIRRID.get()), AetherIIStats.ARCTIC_KIRRID),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.MOA.get()), AetherIIStats.MOA),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.PRISMALLARD.get()), AetherIIStats.PRISMALLARD),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.SKYROOT_LIZARD.get()), AetherIIStats.SKYROOT_LIZARD),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.GLITTERWING.get()), AetherIIStats.GLITTERWING),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.SHROUDWING.get()), AetherIIStats.SHROUDWING),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.AECHOR_PLANT.get()), AetherIIStats.AECHOR_PLANT),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.CARRION_SPROUT.get()), AetherIIStats.CARRION_SPROUT),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.ZEPHYR.get()), AetherIIStats.ZEPHYR),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.TEMPEST.get()), AetherIIStats.TEMPEST),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.COCKATRICE.get()), AetherIIStats.COCKATRICE),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.BLUE_SWET.get()), AetherIIStats.SWET),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.GOLDEN_SWET.get()), AetherIIStats.SWET),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.SKEPHID.get()), AetherIIStats.SKEPHID),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.ARKENIUM_TALUTON.get()), AetherIIStats.ARKENIUM_TALUTON),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.GRAVITITE_TALUTON.get()), AetherIIStats.GRAVITITE_TALUTON),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.MIMIC.get()), AetherIIStats.MIMIC),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.DETONATION_SENTRY.get()), AetherIIStats.DETONATION_SENTRY),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.SENTRY_GOLEM.get()), AetherIIStats.SENTRY_GOLEM),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.SLIDER.get()), AetherIIStats.SLIDER)

    );
    public static final Map<Holder<EntityType<?>>, List<BestiaryEntry.LootDisplay>> LOOT = Map.ofEntries(
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.FLYING_COW.get()), List.of(BestiaryEntry.LootDisplay.item(AetherIIItems.BURRUKAI_RIB_CUT.getHolder().orElseThrow(), 1.0, 1, 2))),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.SHEEPUFF.get()), List.of(BestiaryEntry.LootDisplay.item(AetherIIItems.KIRRID_LOIN.getHolder().orElseThrow(), 1.0, 1, 2), BestiaryEntry.LootDisplay.block(AetherIIBlocks.WHITE_CLOUDWOOL.getHolder().orElseThrow(), 1.0, 1, 1))),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.PHYG.get()), List.of(BestiaryEntry.LootDisplay.item(AetherIIItems.RAW_TAEGORE_MEAT.getHolder().orElseThrow(), 1.0, 1, 2))),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.HIGHFIELDS_TAEGORE.get()), List.of(BestiaryEntry.LootDisplay.item(AetherIIItems.RAW_TAEGORE_MEAT.getHolder().orElseThrow(), 1.0, 1, 3), BestiaryEntry.LootDisplay.item(AetherIIItems.BEAST_PELT.getHolder().orElseThrow(), 1.0, 1, 3))),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.MAGNETIC_TAEGORE.get()), List.of(BestiaryEntry.LootDisplay.item(AetherIIItems.RAW_TAEGORE_MEAT.getHolder().orElseThrow(), 1.0, 1, 3), BestiaryEntry.LootDisplay.item(AetherIIItems.BEAST_PELT.getHolder().orElseThrow(), 1.0, 1, 3))),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.ARCTIC_TAEGORE.get()), List.of(BestiaryEntry.LootDisplay.item(AetherIIItems.RAW_TAEGORE_MEAT.getHolder().orElseThrow(), 1.0, 1, 3), BestiaryEntry.LootDisplay.item(AetherIIItems.BEAST_PELT.getHolder().orElseThrow(), 1.0, 1, 3))),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.HIGHFIELDS_BURRUKAI.get()), List.of(BestiaryEntry.LootDisplay.item(AetherIIItems.BURRUKAI_RIB_CUT.getHolder().orElseThrow(), 1.0, 1, 3), BestiaryEntry.LootDisplay.item(AetherIIItems.BEAST_PELT.getHolder().orElseThrow(), 1.0, 0, 2), BestiaryEntry.LootDisplay.item(AetherIIItems.BURRUKAI_PLATE.getHolder().orElseThrow(), 1.0, 1, 3))),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.MAGNETIC_BURRUKAI.get()), List.of(BestiaryEntry.LootDisplay.item(AetherIIItems.BURRUKAI_RIB_CUT.getHolder().orElseThrow(), 1.0, 1, 3), BestiaryEntry.LootDisplay.item(AetherIIItems.BEAST_PELT.getHolder().orElseThrow(), 1.0, 0, 2), BestiaryEntry.LootDisplay.item(AetherIIItems.BURRUKAI_PLATE.getHolder().orElseThrow(), 1.0, 1, 3))),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.ARCTIC_BURRUKAI.get()), List.of(BestiaryEntry.LootDisplay.item(AetherIIItems.BURRUKAI_RIB_CUT.getHolder().orElseThrow(), 1.0, 1, 3), BestiaryEntry.LootDisplay.item(AetherIIItems.BEAST_PELT.getHolder().orElseThrow(), 1.0, 0, 2), BestiaryEntry.LootDisplay.item(AetherIIItems.BURRUKAI_PLATE.getHolder().orElseThrow(), 1.0, 1, 3))),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.HIGHFIELDS_KIRRID.get()), List.of(BestiaryEntry.LootDisplay.item(AetherIIItems.KIRRID_LOIN.getHolder().orElseThrow(), 1.0, 1, 3), BestiaryEntry.LootDisplay.block(AetherIIBlocks.CLOUDWOOL.getHolder().orElseThrow(), 1.0, 1, 3))),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.MAGNETIC_KIRRID.get()), List.of(BestiaryEntry.LootDisplay.item(AetherIIItems.KIRRID_LOIN.getHolder().orElseThrow(), 1.0, 1, 3), BestiaryEntry.LootDisplay.block(AetherIIBlocks.CLOUDWOOL.getHolder().orElseThrow(), 1.0, 1, 3))),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.ARCTIC_KIRRID.get()), List.of(BestiaryEntry.LootDisplay.item(AetherIIItems.KIRRID_LOIN.getHolder().orElseThrow(), 1.0, 1, 3), BestiaryEntry.LootDisplay.block(AetherIIBlocks.CLOUDWOOL.getHolder().orElseThrow(), 1.0, 1, 3))),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.MOA.get()), List.of(BestiaryEntry.LootDisplay.item(AetherIIItems.MOA_FEATHER.getHolder().orElseThrow(), 1.0, 0, 2))),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.PRISMALLARD.get()), List.of(BestiaryEntry.LootDisplay.item(AetherIIItems.PRISMALLARD_LEG.getHolder().orElseThrow(), 1.0, 1, 2), BestiaryEntry.LootDisplay.item(AetherIIItems.PRISMALLARD_FEATHER.getHolder().orElseThrow(), 1.0, 1, 2))),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.AECHOR_PLANT.get()), List.of(BestiaryEntry.LootDisplay.item(AetherIIItems.AECHOR_PETAL.getHolder().orElseThrow(), 1.0, 1, 3), BestiaryEntry.LootDisplay.block(AetherIIBlocks.AECHOR_CUTTING.getHolder().orElseThrow(), 1.0, 0, 1))),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.CARRION_SPROUT.get()), List.of(BestiaryEntry.LootDisplay.item(AetherIIItems.WYNDBERRY.getHolder().orElseThrow(), 1.0, 1, 3), BestiaryEntry.LootDisplay.block(AetherIIBlocks.CARRION_CUTTING.getHolder().orElseThrow(), 1.0, 0, 1))),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.ZEPHYR.get()), List.of(BestiaryEntry.LootDisplay.block(AetherIIBlocks.COLD_AERCLOUD.getHolder().orElseThrow(), 1.0, 1, 3), BestiaryEntry.LootDisplay.block(AetherIIBlocks.BLUE_AERCLOUD.getHolder().orElseThrow(), 0.1111, 1, 2))),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.BLUE_SWET.get()), List.of(BestiaryEntry.LootDisplay.item(AetherIIItems.SWET_GEL.getHolder().orElseThrow(), 1.0, 1, 3), BestiaryEntry.LootDisplay.item(AetherIIItems.SWET_SUGAR.getHolder().orElseThrow(), 1.0, 0, 1))),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.GOLDEN_SWET.get()), List.of(BestiaryEntry.LootDisplay.item(AetherIIItems.SWET_GEL.getHolder().orElseThrow(), 1.0, 1, 3), BestiaryEntry.LootDisplay.item(AetherIIItems.SWET_SUGAR.getHolder().orElseThrow(), 1.0, 2, 3))),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.SKEPHID.get()), List.of(BestiaryEntry.LootDisplay.item(AetherIIItems.CLOUDTWINE.getHolder().orElseThrow(), 1.0, 1, 2))),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.TEMPEST.get()), List.of(BestiaryEntry.LootDisplay.block(AetherIIBlocks.STORM_AERCLOUD.getHolder().orElseThrow(), 1.0, 1, 3))),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.COCKATRICE.get()), List.of(BestiaryEntry.LootDisplay.item(AetherIIItems.COCKATRICE_FEATHER.getHolder().orElseThrow(), 1.0, 1, 3))),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.ARKENIUM_TALUTON.get()), List.of(BestiaryEntry.LootDisplay.block(AetherIIBlocks.HOLYSTONE.getHolder().orElseThrow(), 1.0, 0, 2))),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.GRAVITITE_TALUTON.get()), List.of(BestiaryEntry.LootDisplay.block(AetherIIBlocks.HOLYSTONE.getHolder().orElseThrow(), 1.0, 0, 2))),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.MIMIC.get()), List.of()),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.DETONATION_SENTRY.get()), List.of()),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.SENTRY_GOLEM.get()), List.of()),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.SLIDER.get()), List.of())

    );
    public static final Map<Holder<EntityType<?>>, TagKey<Item>> FED = Map.ofEntries(
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.FLYING_COW.get()), AetherIITags.Items.FLYING_COW_FOOD),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.SHEEPUFF.get()), AetherIITags.Items.SHEEPUFF_FOOD),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.PHYG.get()), AetherIITags.Items.PHYG_FOOD),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.AERBUNNY.get()), AetherIITags.Items.AERBUNNY_FOOD),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.HIGHFIELDS_TAEGORE.get()), AetherIITags.Items.TAEGORE_FOOD),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.MAGNETIC_TAEGORE.get()), AetherIITags.Items.TAEGORE_FOOD),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.ARCTIC_TAEGORE.get()), AetherIITags.Items.TAEGORE_FOOD),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.HIGHFIELDS_BURRUKAI.get()), AetherIITags.Items.BURRUKAI_FOOD),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.MAGNETIC_BURRUKAI.get()), AetherIITags.Items.BURRUKAI_FOOD),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.ARCTIC_BURRUKAI.get()), AetherIITags.Items.BURRUKAI_FOOD),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.HIGHFIELDS_KIRRID.get()), AetherIITags.Items.KIRRID_FOOD),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.MAGNETIC_KIRRID.get()), AetherIITags.Items.KIRRID_FOOD),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.ARCTIC_KIRRID.get()), AetherIITags.Items.KIRRID_FOOD),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.MOA.get()), AetherIITags.Items.MOA_FOOD),
            Map.entry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(AetherIIEntityTypes.PRISMALLARD.get()), AetherIITags.Items.PRISMALLARD_FOOD)
    );

    private static ResourceKey<BestiaryEntry> createKey(String name) {
        return ResourceKey.create(AetherIIRegistries.BESTIARY_ENTRY, ResourceLocation.fromNamespaceAndPath(AetherII.MODID, name));
    }

    public static Registry<BestiaryEntry> getRegistry(RegistryAccess registryAccess) {
        return registryAccess.registryOrThrow(AetherIIRegistries.BESTIARY_ENTRY);
    }

    public static List<BestiaryEntry.EffectResistanceDisplay> getEffectResistances(Holder<EntityType<?>> holder) {
        ArrayList<BestiaryEntry.EffectResistanceDisplay> effectResistances = new ArrayList<>();
        if (ATTRIBUTES.containsKey(holder)) {
            for (Map.Entry<Attribute, Double> attribute : ATTRIBUTES.get(holder).entrySet()) {
                if (attribute.getKey() instanceof EffectResistanceAttribute) {
                    effectResistances.add(new BestiaryEntry.EffectResistanceDisplay(net.minecraft.core.registries.BuiltInRegistries.ATTRIBUTE.wrapAsHolder(attribute.getKey()), attribute.getValue().intValue()));
                }
            }
        }
        return effectResistances;
    }

    public static Map<EntityType<?>, TagKey<Item>> getFedEntityTypes() {
         return AetherIIBestiaryEntries.FED.entrySet().stream().collect(Collectors.toMap((e) -> e.getKey().value(), Map.Entry::getValue));
    }
}
