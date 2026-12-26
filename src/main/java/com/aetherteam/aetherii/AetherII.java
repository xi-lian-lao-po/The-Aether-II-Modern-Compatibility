package com.aetherteam.aetherii;

import com.aetherteam.aetherii.advancement.AetherIIAdvancementSoundOverrides;
import com.aetherteam.aetherii.advancement.trigger.AetherIIAdvancementTriggers;
import com.aetherteam.aetherii.api.registries.AetherIIRegistries;
import com.aetherteam.aetherii.client.particle.AetherIIParticleTypes;
import com.aetherteam.aetherii.client.sound.AetherIISoundEvents;
import com.aetherteam.aetherii.command.AetherIICommands;
import com.aetherteam.aetherii.compat.forge.AetherIICapabilities;
import com.aetherteam.aetherii.compat.forge.AetherIIDataMaps;
import com.aetherteam.aetherii.compat.forge.AetherIINetwork;
import com.aetherteam.aetherii.effect.AetherIIMobEffects;
import com.aetherteam.aetherii.entity.AetherIIDataSerializers;
import com.aetherteam.aetherii.entity.AetherIIEntityTypes;
import com.aetherteam.aetherii.entity.ai.brain.memory.AetherIIMemoryModuleTypes;
import com.aetherteam.aetherii.entity.ai.brain.sensor.AetherIISensorTypes;
import com.aetherteam.aetherii.entity.attributes.AetherIIAttributes;
import com.aetherteam.aetherii.entity.variant.spawning.AetherIISpawnConditions;
import com.aetherteam.aetherii.loot.AetherIILootContexts;
import com.aetherteam.aetherii.loot.conditions.AetherIILootConditions;
import com.aetherteam.aetherii.loot.functions.AetherIILootFunctions;
import com.aetherteam.aetherii.loot.modifiers.AetherIILootModifiers;
import com.aetherteam.aetherii.network.AetherIIPacketHandler;
import com.aetherteam.aetherii.world.AetherIIIntProviderTypes;
import com.aetherteam.aetherii.world.AetherIIPoi;
import com.aetherteam.aetherii.world.density.AetherIIDensityFunctionTypes;
import com.aetherteam.aetherii.world.feature.AetherIIFeatures;
import com.aetherteam.aetherii.world.feature.modifier.filter.AetherIIPlacementModifierTypes;
import com.aetherteam.aetherii.world.feature.modifier.predicate.AetherIIBlockPredicateTypes;
import com.aetherteam.aetherii.world.structure.piece.AetherIIStructurePieceTypes;
import com.aetherteam.aetherii.world.structure.pool.AetherIIPoolElementTypes;
import com.aetherteam.aetherii.world.structure.processor.AetherIIStructureProcessorTypes;
import com.aetherteam.aetherii.world.structure.type.AetherIIStructureTypes;
import com.aetherteam.aetherii.world.surfacerule.AetherIISurfaceRules;
import com.aetherteam.aetherii.world.tree.decorator.AetherIITreeDecoratorTypes;
import com.aetherteam.aetherii.world.tree.foliage.AetherIIFoliagePlacerTypes;
import com.aetherteam.aetherii.world.tree.trunk.AetherIITrunkPlacerTypes;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.registries.DeferredRegister;
import org.slf4j.Logger;

public final class AetherII {
    public static final String MODID = "aether_ii";
    public static final Logger LOGGER = LogUtils.getLogger();
    public static final boolean DEBUG_MODE = false;

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }

    public static void init(IEventBus bus, ModContainer container) {
        AetherIIEnumExtensions.initCommon();
        AetherIINetwork.init();
        AetherIIPacketHandler.register();
        AetherIICapabilities.init(bus);
        AetherIIDataMaps.init();

        // 分片 1 内容：方块、物品、流体、壁画、菜单、配方、创造标签、配置与基础交互事件。
        AetherIIConfig.registerContent(bus);

        // 分片 2/3/4 模组总线注册项（不含已在 registerContent 中注册的条目）。
        DeferredRegister<?>[] registers = {
                AetherIIIntProviderTypes.INT_PROVIDER_TYPES,
                AetherIIAdvancementSoundOverrides.ADVANCEMENT_SOUND_OVERRIDES,
                AetherIIEntityTypes.ENTITY_TYPES,
                AetherIIAttributes.ATTRIBUTES,
                AetherIIMemoryModuleTypes.MEMORY_MODULE_TYPES,
                AetherIISensorTypes.SENSOR_TYPES,
                AetherIIMobEffects.EFFECTS,
                AetherIIDataSerializers.ENTITY_DATA_SERIALIZERS,
                AetherIIParticleTypes.PARTICLES,
                AetherIISoundEvents.SOUNDS,
                AetherIIRegistries.RECIPE_DISPLAYS,
                AetherIIRegistries.RECIPE_BOOK_CATEGORIES,
                AetherIIRegistries.SLOT_DISPLAYS,
                AetherIIPoi.POI,
                AetherIIFeatures.FEATURES,
                AetherIITreeDecoratorTypes.TREE_DECORATORS,
                AetherIIFoliagePlacerTypes.FOLIAGE_PLACERS,
                AetherIITrunkPlacerTypes.TRUNK_PLACERS,
                AetherIIStructureTypes.STRUCTURE_TYPES,
                AetherIIStructurePieceTypes.STRUCTURE_PIECE_TYPES,
                AetherIIStructureProcessorTypes.STRUCTURE_PROCESSOR_TYPES,
                AetherIIPoolElementTypes.POOL_ELEMENTS,
                AetherIIDensityFunctionTypes.DENSITY_FUNCTION_TYPES,
                AetherIILootFunctions.LOOT_FUNCTION_TYPES,
                AetherIILootConditions.LOOT_CONDITION_TYPES,
                AetherIILootModifiers.GLOBAL_LOOT_MODIFIERS,
                AetherIISurfaceRules.MATERIAL_RULES,
                AetherIIBlockPredicateTypes.BLOCK_PREDICATE_TYPES,
                AetherIIPlacementModifierTypes.PLACEMENT_MODIFIER_TYPES,
                AetherIISpawnConditions.SPAWN_CONDITION_TYPES
        };
        for (DeferredRegister<?> register : registers) {
            register.register(bus);
        }

        // 模组总线生命周期与动态注册表监听。
        bus.addListener(AetherIIRegistries::registerDataPackRegistries);
        bus.addListener(AetherIIEntityTypes::registerEntityAttributes);
        bus.addListener(AetherIIEntityTypes::registerSpawnPlacements);
        bus.addListener(AetherIIAttributes::registerEntityAttributes);
        bus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(() -> {
            AetherIIAdvancementTriggers.register();
            AetherIILootContexts.init();
        }));

        // 游戏运行总线事件监听（先初始化附件与主监听，再挂接效果专属行为和指令）。
        IEventBus forgeBus = MinecraftForge.EVENT_BUS;
        AetherIIEventListeners.listen(forgeBus);
        AetherIIMobEffects.registerUniqueBehaviors(forgeBus);
        forgeBus.addListener(AetherIICommands::registerCommands);
    }
}
