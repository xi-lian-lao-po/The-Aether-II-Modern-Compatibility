package com.aetherteam.aetherii.client;

import com.aetherteam.aetherii.api.AetherIIMenus;
import com.aetherteam.aetherii.compat.cumulus.CumulusCompat;
import com.aetherteam.aetherii.client.gui.screen.guidebook.GuidebookEquipmentScreen;
import com.aetherteam.aetherii.client.gui.screen.inventory.*;
import com.aetherteam.aetherii.client.event.listeners.DimensionClientListener;
import com.aetherteam.aetherii.client.gui.screen.HolyIslesReceivingLevelScreen;
import com.aetherteam.aetherii.client.particle.AetherIIParticleFactories;
import com.aetherteam.aetherii.client.renderer.AetherIIDimensionRenderers;
import com.aetherteam.aetherii.client.renderer.AetherIIOverlays;
import com.aetherteam.aetherii.client.renderer.AetherIIRenderers;
import com.aetherteam.aetherii.client.renderer.item.color.AetherIIItemTintSources;
import com.aetherteam.aetherii.client.renderer.item.properties.AetherIIItemModelProperties;
import com.aetherteam.aetherii.data.resources.registries.AetherIIDimensions;
import com.aetherteam.aetherii.inventory.menu.AetherIIMenuTypes;
import com.aetherteam.aetherii.item.AetherIIItems;
import com.aetherteam.aetherii.item.components.ArmorSet;
import com.aetherteam.aetherii.item.equipment.EquipmentUtil;
import com.aetherteam.aetherii.client.gui.screen.inventory.recipebook.MachineRecipeBook;
import com.aetherteam.aetherii.compat.nitrogen.event.listeners.TooltipListeners;
import net.minecraft.ChatFormatting;
import com.aetherteam.aetherii.client.AetherIIClientExtensions.ClientComponents;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import com.aetherteam.aetherii.compat.forge.GuiSpriteHelper;

import com.aetherteam.aetherii.compat.forge.AetherIIAttachments;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.AetherIIConfig;
import com.aetherteam.aetherii.attachment.AetherIIDataAttachments;
import com.aetherteam.aetherii.client.event.hooks.AudioHooks;
import com.aetherteam.aetherii.client.event.hooks.RenderHooks;
import com.aetherteam.aetherii.client.gui.screen.AlphaInfoScreen;
import com.aetherteam.aetherii.client.gui.screen.guidebook.Guidebook;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.datafixers.util.Either;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.Input;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.sounds.Music;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.client.event.*;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import java.util.List;
import java.util.UUID;

public class AetherIIClientEventListeners {
    public static void init(IEventBus modBus) {
        IEventBus bus = net.minecraftforge.common.MinecraftForge.EVENT_BUS;
        listen(bus);
        bus.addListener(AetherIIRenderers::submitCustomGeometryRendering);
        bus.addListener(DimensionClientListener::onRenderFog);
        bus.addListener(DimensionClientListener::onFogColorComputed);
        bus.addListener(AetherIIDimensionRenderers::unload);
        bus.addListener(AetherIIClientEventListeners::onLevelUnload);
        modBus.addListener(AetherIIClientEventListeners::clientSetup);
        modBus.addListener(AetherIIColorResolvers::registerColorResolvers);
        modBus.addListener(AetherIIColorResolvers::registerBlockColor);
        modBus.addListener(AetherIIParticleFactories::registerParticleFactories);
        modBus.addListener(AetherIIOverlays::registerOverlays);
        modBus.addListener(AetherIIRenderers::registerAddLayer);
        modBus.addListener(AetherIIRenderers::registerEntityRenderers);
        modBus.addListener(AetherIIRenderers::registerLayerDefinition);
        modBus.addListener(AetherIIRenderers::registerBakedModels);
        modBus.addListener(AetherIIDimensionRenderers::registerDimensionEffect);
        modBus.addListener(AetherIIRenderPipelines::registerShaders);
        modBus.addListener(AetherIIItemDecorators::registerItemDecorators);
        modBus.addListener(AetherIIClientTooltips::registerClientTooltipComponents);
        modBus.addListener(MachineRecipeBook::registerCategories);
        modBus.addListener(AetherIIRenderers::registerItemModels);
        modBus.addListener(AetherIIRenderers::registerSpecialModelRenderers);
        modBus.addListener(AetherIIItemModelProperties::register);
        modBus.addListener(AetherIIItemTintSources::registerTintSources);
        modBus.addListener(AetherIIClientCaches::registerReloadListeners);
        modBus.addListener(AetherIIKeyMappings::registerKeyMappings);
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            registerMenuScreens();
            CumulusCompat.registerInitializer(new AetherIIMenus());
            registerTooltipOverrides();
        });
    }

    private static void registerMenuScreens() {
        MenuScreens.register(AetherIIMenuTypes.GUIDEBOOK.get(), GuidebookEquipmentScreen::new);
        MenuScreens.register(AetherIIMenuTypes.SKYROOT_CRAFTING_TABLE.get(), SkyrootCraftingScreen::new);
        MenuScreens.register(AetherIIMenuTypes.HOLYSTONE_FURNACE.get(), HolystoneFurnaceScreen::new);
        MenuScreens.register(AetherIIMenuTypes.HOLYSTONE_SMOKER.get(), HolystoneSmokerScreen::new);
        MenuScreens.register(AetherIIMenuTypes.AMBER_HOURGLASS.get(), AmberHourglassScreen::new);
        MenuScreens.register(AetherIIMenuTypes.ALTAR.get(), AltarScreen::new);
        MenuScreens.register(AetherIIMenuTypes.ARTISANS_BENCH.get(), ArtisansBenchScreen::new);
        MenuScreens.register(AetherIIMenuTypes.ARKENIUM_FORGE.get(), ArkeniumForgeScreen::new);
        MenuScreens.register(AetherIIMenuTypes.ALKAHEST_PURIFIER.get(), AlkahestPurifierScreen::new);
    }

    private static boolean leavingHolyIsles;

    private static void onLevelUnload(net.minecraftforge.event.level.LevelEvent.Unload event) {
        if (event.getLevel() instanceof net.minecraft.client.multiplayer.ClientLevel level) {
            leavingHolyIsles = level.dimension().equals(AetherIIDimensions.AETHER_HOLY_ISLES_LEVEL);
        }
    }

    public static void listen(IEventBus bus) {
        // 界面
        bus.addListener(BundleSelection::scroll);
        bus.addListener(BundleSelection::afterRender);
        bus.addListener(AetherIIClientEventListeners::onGuiOpen);
        bus.addListener(AetherIIClientEventListeners::onGuiInitializePost);
        bus.addListener(AetherIIClientEventListeners::onGuiClose);
        bus.addListener(AetherIIClientEventListeners::onRenderBossBar);

        // 物品提示
        bus.addListener(EventPriority.LOWEST, AetherIIClientEventListeners::onAddTooltipsLowest);
        bus.addListener(AetherIIClientEventListeners::onGatherTooltipComponents);

        // 实体
        bus.addListener(AetherIIClientEventListeners::doRenderNameTag);

        // 音频
        bus.addListener(AetherIIClientEventListeners::onPlaySound);

        // 输入
        bus.addListener(AetherIIClientEventListeners::onMouseInputPost);
        bus.addListener(AetherIIClientEventListeners::onMovementInputUpdate);

        // 数据包
        bus.addListener(AetherIIClientEventListeners::onDatapackSync);
        bus.addListener(AetherIIClientEventListeners::onReceiveRecipes);
    }

    public static void onGuiOpen(ScreenEvent.Opening event) {
        Screen screen = event.getNewScreen();
        if (screen instanceof net.minecraft.client.gui.screens.ReceivingLevelScreen && !(screen instanceof HolyIslesReceivingLevelScreen)) {
            var level = Minecraft.getInstance().level;
            if (leavingHolyIsles || level != null && level.dimension().equals(AetherIIDimensions.AETHER_HOLY_ISLES_LEVEL)) {
                event.setNewScreen(new HolyIslesReceivingLevelScreen());
            }
            leavingHolyIsles = false;
        } else if (screen instanceof net.minecraft.client.gui.screens.TitleScreen) {
            leavingHolyIsles = false;
        }

        Screen storedScreen = RenderHooks.openStoredGuidebookScreen(screen);
        if (storedScreen != null) {
            event.setNewScreen(storedScreen);
        }

    }

    public static void onGuiInitializePost(ScreenEvent.Init.Post event) {
        Screen screen = event.getScreen();
        List<GuiEventListener> listeners = event.getListenersList();

        Button inventoryAccessoryButton = RenderHooks.setupAccessoryButton(screen);
        if (inventoryAccessoryButton != null) {
            event.addListener(inventoryAccessoryButton);
        }

        Button outpostRespawnButton = RenderHooks.setupOutpostRespawnButton(screen, listeners);
        if (outpostRespawnButton != null) {
            event.addListener(outpostRespawnButton);
        }

        if (screen instanceof Guidebook) {
            String spriteName = AetherIIConfig.COMMON.yellow_alpha_button.get() ? "alpha_info_yellow" : "alpha_info";
            Button button = new Button(Button.builder(Component.empty(),  (b) -> {
                Minecraft.getInstance().setScreen(new AlphaInfoScreen(screen));
                AetherIIConfig.COMMON.yellow_alpha_button.set(false);
            }).size(22, 22)) {
                @Override
                public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partial) {
                    super.renderWidget(graphics, mouseX, mouseY, partial);
                    GuiSpriteHelper.blitSprite(graphics, AetherII.id("icon/" + spriteName), getX() + 4, getY() + 4, 14, 14);
                }
            };
            button.setPosition((screen.width / 2) + 54, (screen.height / 2) + 101);
            button.setTooltip(Tooltip.create(Component.literal("Alpha Info")));
            event.addListener(button);
        }
    }

    public static void onGuiClose(ScreenEvent.Closing event) {
        BundleSelection.clear();
        Screen screen = event.getScreen();

        RenderHooks.storeGuidebookScreen(screen);
    }

    public static void onRenderBossBar(CustomizeGuiOverlayEvent.BossEventProgress event) {
        GuiGraphics guiGraphics = event.getGuiGraphics();
        LerpingBossEvent bossEvent = event.getBossEvent();
        UUID bossUUID = bossEvent.getId();
        if (RenderHooks.isAetherBossBar(bossUUID)) {
            RenderHooks.drawBossHealthBar(guiGraphics, event.getX(), event.getY(), bossEvent);
            event.setIncrement(event.getIncrement() + 13);
        }
    }

    public static void onAddTooltipsLowest(ItemTooltipEvent event) {
        ItemStack itemStack = event.getItemStack();
        List<Component> itemTooltips = event.getToolTip();
        TooltipFlag flag = event.getFlags();

        RenderHooks.addReinforcementTooltip(itemStack, itemTooltips, flag);
    }

    public static void onGatherTooltipComponents(RenderTooltipEvent.GatherComponents event) {
        ItemStack itemStack = event.getItemStack();
        List<Either<FormattedText, TooltipComponent>> tooltipElements = event.getTooltipElements();

        RenderHooks.addCharmTooltip(itemStack, tooltipElements);
    }

    public static void doRenderNameTag(RenderNameTagEvent event) {
        var renderState = event.getEntity();
        PoseStack poseStack = event.getPoseStack();

        RenderHooks.offsetNameTag(renderState, poseStack);
    }

    public static void onPlaySound(PlaySoundEvent event) {
        SoundEngine soundEngine = event.getEngine();
        SoundInstance sound = event.getOriginalSound();
        if (AudioHooks.preventAmbientPortalSound(soundEngine, sound) || AudioHooks.preventMusicDuringPortal(soundEngine, sound)) {
            event.setSound(null);
        }
        AudioHooks.overrideActivatedPortalSound(soundEngine, sound);
    }

    public static Music onMusicSelected(Music original) {
        Music music = AudioHooks.getSituationalMusic();
        return music == null ? original : music;
    }

    public static void onMouseInputPost(InputEvent.MouseButton.Post event) {
        Player player = Minecraft.getInstance().player;
        int button = event.getButton();
        int action = event.getAction();
        boolean isUseItem = button == Minecraft.getInstance().options.keyUse.getKey().getValue();

        if (player != null) {
            AetherIIAttachments.get(player, AetherIIDataAttachments.PLAYER).mouseInput(player, isUseItem, action);
        }
    }

    public static void onMovementInputUpdate(MovementInputUpdateEvent event) {
        Player player = event.getEntity();
        Input input = event.getInput();

        AetherIIAttachments.get(player, AetherIIDataAttachments.PLAYER).movementInput(player, input.jumping, input.up || input.down || input.left || input.right);
    }

    public static void onDatapackSync(OnDatapackSyncEvent event) {
        AetherIIClientCaches.onDatapackSync(event);
    }

    public static void onReceiveRecipes(RecipesUpdatedEvent event) {
        AetherIIClientCaches.onReceiveRecipes(event);
    }

    public static void registerTooltipOverrides() {
        TooltipListeners.TooltipPredicate setBonusPredicate = (player, itemStack, components, context, component) -> {
            if (player != null && component.getString().contains("%s")) {
                ArmorSet armorSet = ClientComponents.get(itemStack, ClientComponents.ARMOR_SET);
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

        TooltipListeners.PREDICATES.put(AetherIIItems.BEAST_PELT_HELMET.getHolder().orElseThrow(), setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.BEAST_PELT_CHESTPLATE.getHolder().orElseThrow(), setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.BEAST_PELT_LEGGINGS.getHolder().orElseThrow(), setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.BEAST_PELT_BOOTS.getHolder().orElseThrow(), setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.BEAST_PELT_GLOVES.getHolder().orElseThrow(), setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.BURRUKAI_PLATE_HELMET.getHolder().orElseThrow(), setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.BURRUKAI_PLATE_CHESTPLATE.getHolder().orElseThrow(), setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.BURRUKAI_PLATE_LEGGINGS.getHolder().orElseThrow(), setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.BURRUKAI_PLATE_BOOTS.getHolder().orElseThrow(), setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.BURRUKAI_PLATE_GLOVES.getHolder().orElseThrow(), setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.ZANITE_HELMET.getHolder().orElseThrow(), setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.ZANITE_CHESTPLATE.getHolder().orElseThrow(), setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.ZANITE_LEGGINGS.getHolder().orElseThrow(), setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.ZANITE_BOOTS.getHolder().orElseThrow(), setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.ZANITE_GLOVES.getHolder().orElseThrow(), setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.ARKENIUM_HELMET.getHolder().orElseThrow(), setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.ARKENIUM_CHESTPLATE.getHolder().orElseThrow(), setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.ARKENIUM_LEGGINGS.getHolder().orElseThrow(), setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.ARKENIUM_BOOTS.getHolder().orElseThrow(), setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.ARKENIUM_GLOVES.getHolder().orElseThrow(), setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.GRAVITITE_HELMET.getHolder().orElseThrow(), setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.GRAVITITE_CHESTPLATE.getHolder().orElseThrow(), setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.GRAVITITE_LEGGINGS.getHolder().orElseThrow(), setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.GRAVITITE_BOOTS.getHolder().orElseThrow(), setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.GRAVITITE_GLOVES.getHolder().orElseThrow(), setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.NEPTUNE_HELMET.getHolder().orElseThrow(), setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.NEPTUNE_CHESTPLATE.getHolder().orElseThrow(), setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.NEPTUNE_LEGGINGS.getHolder().orElseThrow(), setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.NEPTUNE_BOOTS.getHolder().orElseThrow(), setBonusPredicate);
        TooltipListeners.PREDICATES.put(AetherIIItems.NEPTUNE_GLOVES.getHolder().orElseThrow(), setBonusPredicate);
    }
}
