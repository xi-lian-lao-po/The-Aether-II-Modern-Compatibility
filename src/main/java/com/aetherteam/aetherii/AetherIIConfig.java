package com.aetherteam.aetherii;

import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.eventbus.api.IEventBus;
import com.aetherteam.aetherii.block.AetherIIDispenseBehaviors;
import com.aetherteam.aetherii.block.AetherIICauldronInteractions;
import com.aetherteam.aetherii.data.ReloadListeners;
import com.aetherteam.aetherii.item.EquipmentAttributes;
import com.aetherteam.aetherii.recipe.AetherIIRecipeSerializers;
import com.aetherteam.aetherii.recipe.recipes.AetherIIRecipeTypes;
import com.aetherteam.aetherii.inventory.menu.AetherIIMenuTypes;
import com.aetherteam.aetherii.item.AetherIICreativeTabs;
import com.aetherteam.aetherii.item.consumeeffect.AetherIIConsumeEffectTypes;
import com.aetherteam.aetherii.blockentity.AetherIIBlockEntityTypes;
import com.aetherteam.aetherii.item.AetherIIItems;
import com.aetherteam.aetherii.block.AetherIIBlocks;
import com.aetherteam.aetherii.block.AetherIIFluids;
import com.aetherteam.aetherii.block.AetherIIFluidTypes;
import com.aetherteam.aetherii.data.resources.registries.AetherIIMurals;
import com.aetherteam.aetherii.data.resources.registries.AetherIIDimensions;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.ForgeConfigSpec.ConfigValue;
import org.apache.commons.lang3.tuple.Pair;

public class AetherIIConfig {
    public static class Server {
        public final ConfigValue<Boolean> disable_aether_portal;
        public final ConfigValue<String> portal_destination_dimension_ID;
        public final ConfigValue<String> portal_return_dimension_ID;

        public Server(ForgeConfigSpec.Builder builder) {
            builder.push("Modpack");
            disable_aether_portal = builder
                    .comment("禁止使用常规方式创建天境传送门。")
                    .translation("config.aether_ii.server.modpack.disable_aether_portal")
                    .define("Disables Aether Portal creation", false);
            portal_destination_dimension_ID = builder
                    .comment("指定天境传送门的目标维度。")
                    .translation("config.aether_ii.server.modpack.portal_destination_dimension_ID")
                    .define("Sets portal destination dimension", AetherIIDimensions.AETHER_HOLY_ISLES_LEVEL.location().toString());
            portal_return_dimension_ID = builder
                    .comment("指定天境传送门的返回维度。")
                    .translation("config.aether_ii.server.modpack.portal_return_dimension_ID")
                    .define("Sets portal return dimension", Level.OVERWORLD.location().toString());
            builder.pop();
        }
    }

    public static class Common {
        public final ConfigValue<Boolean> start_with_portal;
        public final ConfigValue<Boolean> spawn_in_aether;
        public final ConfigValue<Boolean> show_alpha_message;
        public final ConfigValue<Boolean> yellow_alpha_button;
        public final ConfigValue<Boolean> experimental_dungeon_content;

        public Common(ForgeConfigSpec.Builder builder) {
            builder.push("Gameplay");
            start_with_portal = builder
                    .comment("创建世界时向玩家提供天境传送门框架。")
                    .translation("config.aether_ii.common.gameplay.start_with_portal")
                    .define("Gives player Aether Portal Frame item", false);
            spawn_in_aether = builder
                    .comment("让玩家在天境出生，建议搭配整合包出生点配置使用。")
                    .translation("config.aether_ii.common.gameplay.spawn_in_aether")
                    .define("Spawns the player in the Aether", false);
            show_alpha_message = builder
                    .comment("首次进入世界时显示天境二的测试版说明。")
                    .translation("config.aether_ii.common.gameplay.show_alpha_message")
                    .define("Alpha Message", true);
            yellow_alpha_button = builder
                    .comment("首次点击前以黄色图标突出指南书中的测试版说明。")
                    .translation("config.aether_ii.common.gameplay.yellow_alpha_button")
                    .define("Yellow Alpha Button", true);
            experimental_dungeon_content = builder
                    .comment("在创造模式物品栏显示受感染守护树地下城的实验性方块。")
                    .translation("config.aether_ii.common.gameplay.experimental_dungeon_content")
                    .define("Enables experimental dungeon content", false);
            builder.pop();
        }
    }

    public static final ForgeConfigSpec SERVER_SPEC;
    public static final Server SERVER;

    public static final ForgeConfigSpec COMMON_SPEC;
    public static final Common COMMON;

    static {
        final Pair<Server, ForgeConfigSpec> serverSpecPair = new ForgeConfigSpec.Builder().configure(Server::new);
        SERVER_SPEC = serverSpecPair.getRight();
        SERVER = serverSpecPair.getLeft();

        final Pair<Common, ForgeConfigSpec> commonSpecPair = new ForgeConfigSpec.Builder().configure(Common::new);
        COMMON_SPEC = commonSpecPair.getRight();
        COMMON = commonSpecPair.getLeft();
        com.hp.compat.aether_ii_modern_compat.pack.LocalPack.hideEmptyDungeonTabWhen(() -> !COMMON.experimental_dungeon_content.get());
    }

    // 枚举扩展初始化之后，由主入口统一接入本分片。
    public static void registerContent(IEventBus modBus) {
        AetherIIMurals.MURALS.register(modBus);
        AetherIIFluidTypes.FLUID_TYPES.register(modBus);
        AetherIIFluids.FLUIDS.register(modBus);
        AetherIIBlocks.BLOCKS.register(modBus);
        AetherIIItems.ITEMS.register(modBus);
        AetherIIBlockEntityTypes.BLOCK_ENTITY_TYPES.register(modBus);
        AetherIIConsumeEffectTypes.CONSUME_EFFECT_TYPE.register(modBus);
        AetherIICreativeTabs.CREATIVE_MODE_TABS.register(modBus);
        AetherIIMenuTypes.MENU_TYPES.register(modBus);
        AetherIIRecipeTypes.RECIPE_TYPES.register(modBus);
        AetherIIRecipeSerializers.RECIPE_SERIALIZERS.register(modBus);
        AetherIIGameEvents.GAME_EVENTS.register(modBus);
        EquipmentAttributes.register(modBus);
        modBus.addListener(AetherIIBlockEntityTypes::registerValidBlockEntityTypes);
        modBus.addListener(AetherIICreativeTabs::addCreativeModTabContents);
        modBus.addListener(AetherIIConfig::setupContent);
        AetherIIBlocks.registerWoodTypes();
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, SERVER_SPEC);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, COMMON_SPEC);

        IEventBus forgeBus = MinecraftForge.EVENT_BUS;
        AetherIIItems.registerEquipmentAbilities(forgeBus);
        forgeBus.addListener(ReloadListeners::registerReloadListeners);
        forgeBus.addListener(AetherIIItems::registerTooltipAppenders);
    }

    private static void setupContent(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            AetherIIBlocks.registerPots();
            AetherIIBlocks.registerFlammability();
            AetherIIBlocks.registerFluidInteractions();
            AetherIICauldronInteractions.registerCauldronInteractions();
            AetherIIDispenseBehaviors.registerDispenserBehaviors();
        });
    }
}
