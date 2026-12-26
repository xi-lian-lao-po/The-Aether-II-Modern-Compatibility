package com.aetherteam.aetherii.client;

import com.aetherteam.aetherii.api.AetherIIMenus;
import com.aetherteam.aetherii.compat.cumulus.CumulusCompat;
import com.aetherteam.aetherii.client.gui.screen.guidebook.GuidebookEquipmentScreen;
import com.aetherteam.aetherii.client.gui.screen.inventory.*;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import com.aetherteam.aetherii.client.event.listeners.DimensionClientListener;
import com.aetherteam.aetherii.client.gui.screen.HolyIslesReceivingLevelScreen;
import com.aetherteam.aetherii.client.particle.AetherIIParticleFactories;
import com.aetherteam.aetherii.client.renderer.AetherIIDimensionRenderers;
import com.aetherteam.aetherii.client.renderer.AetherIIOverlays;
import com.aetherteam.aetherii.client.renderer.AetherIIRenderTypes;
import com.aetherteam.aetherii.client.renderer.AetherIIRenderers;
import com.aetherteam.aetherii.client.renderer.item.color.AetherIIItemTintSources;
import com.aetherteam.aetherii.client.renderer.item.properties.AetherIIItemModelProperties;
import com.aetherteam.aetherii.client.sprite.AetherIISpriteSourceTypes;
import com.aetherteam.aetherii.data.resources.registries.AetherIIDimensions;
import com.aetherteam.aetherii.inventory.menu.AetherIIMenuTypes;
import com.aetherteam.aetherii.item.AetherIIItems;
import com.aetherteam.aetherii.item.components.AetherIIDataComponents;
import com.aetherteam.aetherii.item.components.ArmorSet;
import com.aetherteam.aetherii.item.equipment.EquipmentUtil;
import com.aetherteam.aetherii.client.gui.screen.inventory.recipebook.MachineRecipeBook;
import com.aetherteam.aetherii.compat.nitrogen.event.listeners.TooltipListeners;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterDimensionTransitionScreenEvent;
import net.neoforged.neoforge.common.NeoForge;

public class AetherIIClient {
    public static void init(IEventBus modEventBus, net.neoforged.fml.ModContainer modContainer) {
        modEventBus.addListener(AetherIIClient::clientSetup);
        modEventBus.addListener(AetherIIClient::registerDimensionTransitionScreens);

        AetherIIClient.eventSetup(modEventBus);
    }

    public static void registerMenuScreens(RegisterMenuScreensEvent event) {
        event.register(AetherIIMenuTypes.GUIDEBOOK.get(), GuidebookEquipmentScreen::new);
        event.register(AetherIIMenuTypes.SKYROOT_CRAFTING_TABLE.get(), SkyrootCraftingScreen::new);
        event.register(AetherIIMenuTypes.HOLYSTONE_FURNACE.get(), HolystoneFurnaceScreen::new);
        event.register(AetherIIMenuTypes.HOLYSTONE_SMOKER.get(), HolystoneSmokerScreen::new);
        event.register(AetherIIMenuTypes.AMBER_HOURGLASS.get(), AmberHourglassScreen::new);
        event.register(AetherIIMenuTypes.ALTAR.get(), AltarScreen::new);
        event.register(AetherIIMenuTypes.ARTISANS_BENCH.get(), ArtisansBenchScreen::new);
        event.register(AetherIIMenuTypes.ARKENIUM_FORGE.get(), ArkeniumForgeScreen::new);
        event.register(AetherIIMenuTypes.ALKAHEST_PURIFIER.get(), AlkahestPurifierScreen::new);
    }
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            CumulusCompat.registerInitializer(new AetherIIMenus());
            registerTooltipOverrides();
        });
    }

    public static void eventSetup(IEventBus neoBus) {
        IEventBus bus = NeoForge.EVENT_BUS;

        AetherIIClientEventListeners.listen(bus);

        bus.addListener(AetherIIRenderers::submitCustomGeometryRendering);
        bus.addListener(DimensionClientListener::onRenderFog);
        bus.addListener(DimensionClientListener::onFogColorComputed);
        bus.addListener(AetherIIDimensionRenderers::unload);

        neoBus.addListener(AetherIIClient::registerMenuScreens);
        neoBus.addListener(AetherIIColorResolvers::registerColorResolvers);
        neoBus.addListener(AetherIIColorResolvers::registerBlockColor);
        neoBus.addListener(AetherIIParticleFactories::registerParticleFactories);
        neoBus.addListener(AetherIIOverlays::registerOverlays);
        neoBus.addListener(AetherIIRenderers::registerAddLayer);
        neoBus.addListener(AetherIIRenderers::registerEntityRenderers);
        neoBus.addListener(AetherIIRenderers::registerLayerDefinition);
        neoBus.addListener(AetherIIRenderers::registerBakedModels);
        neoBus.addListener(AetherIIDimensionRenderers::registerDimensionEffect);
        neoBus.addListener(AetherIIRenderPipelines::registerShaders);
        neoBus.addListener(AetherIIItemDecorators::registerItemDecorators);
        neoBus.addListener(AetherIIClientTooltips::registerClientTooltipComponents);
        neoBus.addListener(AetherIIClientExtensions::registerClientItemExtensions);
        neoBus.addListener(AetherIIRenderTypes::registerRenderBuffers);
        neoBus.addListener(MachineRecipeBook::registerCategories);
        neoBus.addListener(AetherIIAtlases::registerAtlases);
        neoBus.addListener(AetherIISpriteSourceTypes::registerSpriteSourceTypes);
        neoBus.addListener(AetherIIRenderers::registerItemModels);
        neoBus.addListener(AetherIIRenderers::registerSpecialModelRenderers);
        neoBus.addListener(AetherIIItemModelProperties::register);
        neoBus.addListener(AetherIIItemTintSources::registerTintSources);
        neoBus.addListener(AetherIIClientCaches::registerReloadListeners);
        neoBus.addListener(AetherIIKeyMappings::registerKeyMappings);
    }


    public static void registerDimensionTransitionScreens(RegisterDimensionTransitionScreenEvent event) {
        event.registerIncomingEffect(AetherIIDimensions.AETHER_HOLY_ISLES_LEVEL, HolyIslesReceivingLevelScreen::new);
        event.registerOutgoingEffect(AetherIIDimensions.AETHER_HOLY_ISLES_LEVEL, HolyIslesReceivingLevelScreen::new);
    }

    public static void registerTooltipOverrides() {
        TooltipListeners.TooltipPredicate setBonusPredicate = (player, itemStack, components, context, component) -> {
            if (player != null && component.getString().contains("%s")) {
                ArmorSet armorSet = itemStack.get(AetherIIDataComponents.ARMOR_SET);
                if (armorSet != null) {
                    int currentEquipmentCount = EquipmentUtil.getArmorCount(player, armorSet.armor());
                    Component finalComponent;
                    if (currentEquipmentCount >= 3) {
                        finalComponent = Component.literal("3/3").withStyle(ChatFormatting.WHITE);
                    } else {
                        finalComponent = Component.literal(currentEquipmentCount + "/3").withStyle(ChatFormatting.GRAY);
                    }
                    return Component.translatable(component.getString(), finalComponent);
                }
            }
            return component;
        };

        TooltipListeners.PREDICATES.put(AetherIIItems.BEAST_PELT_HELMET, setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.BEAST_PELT_CHESTPLATE, setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.BEAST_PELT_LEGGINGS, setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.BEAST_PELT_BOOTS, setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.BEAST_PELT_GLOVES, setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.BURRUKAI_PLATE_HELMET, setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.BURRUKAI_PLATE_CHESTPLATE, setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.BURRUKAI_PLATE_LEGGINGS, setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.BURRUKAI_PLATE_BOOTS, setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.BURRUKAI_PLATE_GLOVES, setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.ZANITE_HELMET, setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.ZANITE_CHESTPLATE, setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.ZANITE_LEGGINGS, setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.ZANITE_BOOTS, setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.ZANITE_GLOVES, setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.ARKENIUM_HELMET, setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.ARKENIUM_CHESTPLATE, setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.ARKENIUM_LEGGINGS, setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.ARKENIUM_BOOTS, setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.ARKENIUM_GLOVES, setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.GRAVITITE_HELMET, setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.GRAVITITE_CHESTPLATE, setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.GRAVITITE_LEGGINGS, setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.GRAVITITE_BOOTS, setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.GRAVITITE_GLOVES, setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.NEPTUNE_HELMET, setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.NEPTUNE_CHESTPLATE, setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.NEPTUNE_LEGGINGS, setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.NEPTUNE_BOOTS, setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.NEPTUNE_GLOVES, setBonusPredicate);
    }
}