package com.aetherteam.aetherii.integration.jei;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.block.AetherIIBlocks;
import com.aetherteam.aetherii.client.AetherIIClientCaches;
import com.aetherteam.aetherii.client.gui.screen.guidebook.Guidebook;
import com.aetherteam.aetherii.client.gui.screen.guidebook.GuidebookEquipmentScreen;
import com.aetherteam.aetherii.client.gui.screen.inventory.*;
import com.aetherteam.aetherii.integration.jei.categories.block.*;
import com.aetherteam.aetherii.integration.jei.categories.item.AlkahestPurifierRecipeCategory;
import com.aetherteam.aetherii.integration.jei.categories.item.AltarRecipeCategory;
import com.aetherteam.aetherii.integration.jei.categories.item.AmberHourglassRecipeCategory;
import com.aetherteam.aetherii.integration.jei.interpreter.AmberDartInterpreter;
import com.aetherteam.aetherii.integration.jei.interpreter.HealingStoneInterpreter;
import com.aetherteam.aetherii.inventory.menu.*;
import com.aetherteam.aetherii.item.AetherIIItems;
import com.aetherteam.aetherii.recipe.recipes.AetherIIRecipeTypes;
import java.util.List;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.handlers.IGlobalGuiHandler;
import mezz.jei.api.gui.handlers.IGuiProperties;
import mezz.jei.api.registration.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.resources.ResourceLocation;

@JeiPlugin
public class AetherIIJEIPlugin implements IModPlugin {
    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "jei");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new AlkahestPurifierRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new AltarRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new AmberHourglassRecipeCategory(registration.getJeiHelpers().getGuiHelper()));

        registration.addRecipeCategories(new AlkahestCorrosionRecipeCategory(registration.getJeiHelpers().getGuiHelper(), registration.getJeiHelpers().getPlatformFluidHelper()));
        registration.addRecipeCategories(new AmbrosiumConversionRecipeCategory(registration.getJeiHelpers().getGuiHelper(), registration.getJeiHelpers().getPlatformFluidHelper()));
        registration.addRecipeCategories(new DustIrradiationRecipeCategory(registration.getJeiHelpers().getGuiHelper(), registration.getJeiHelpers().getPlatformFluidHelper()));
        registration.addRecipeCategories(new IcestoneFreezingRecipeCategory(registration.getJeiHelpers().getGuiHelper(), registration.getJeiHelpers().getPlatformFluidHelper()));
        registration.addRecipeCategories(new SwetGelConversionRecipeCategory(registration.getJeiHelpers().getGuiHelper(), registration.getJeiHelpers().getPlatformFluidHelper()));

    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalysts(AlkahestPurifierRecipeCategory.ALKAHEST_PURIFICATION, AetherIIBlocks.ALKAHEST_PURIFIER.get());
        registration.addRecipeCatalysts(AltarRecipeCategory.ALTAR_ENCHANTING, AetherIIBlocks.ALTAR.get());
        registration.addRecipeCatalysts(AmberHourglassRecipeCategory.HOURGLASS_RESTORING, AetherIIBlocks.AMBER_HOURGLASS.get());

        registration.addRecipeCatalysts(AlkahestCorrosionRecipeCategory.ALKAHEST_CORROSION, AetherIIItems.ARKENIUM_ALKAHEST_CANISTER.get());
        registration.addRecipeCatalysts(AmbrosiumConversionRecipeCategory.AMBROSIUM_CONVERSION, AetherIIItems.AMBROSIUM_SHARD.get());
        registration.addRecipeCatalysts(DustIrradiationRecipeCategory.DUST_IRRADIATION, AetherIIItems.IRRADIATED_DUST.get());
        registration.addRecipeCatalysts(IcestoneFreezingRecipeCategory.ICESTONE_FREEZABLE, AetherIIBlocks.ICESTONE.get(), AetherIIBlocks.ICESTONE_STAIRS.get(), AetherIIBlocks.ICESTONE_SLAB.get(), AetherIIBlocks.ICESTONE_WALL.get());
        registration.addRecipeCatalysts(SwetGelConversionRecipeCategory.SWET_GEL_CONVERSION, AetherIIItems.SWET_GEL.get());

        registration.addRecipeCatalysts(RecipeTypes.CRAFTING, AetherIIBlocks.SKYROOT_CRAFTING_TABLE.get());
        registration.addRecipeCatalysts(RecipeTypes.SMELTING, AetherIIBlocks.HOLYSTONE_FURNACE.get());
        registration.addRecipeCatalysts(RecipeTypes.FUELING, AetherIIBlocks.HOLYSTONE_FURNACE.get());
        registration.addRecipeCatalysts(RecipeTypes.SMOKING, AetherIIBlocks.HOLYSTONE_SMOKER.get());
        registration.addRecipeCatalysts(RecipeTypes.FUELING, AetherIIBlocks.HOLYSTONE_SMOKER.get());
        registration.addRecipeCatalysts(RecipeTypes.STONECUTTING, AetherIIBlocks.ARTISANS_BENCH.get());
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(AlkahestPurifierRecipeCategory.ALKAHEST_PURIFICATION, AetherIIClientCaches.CLIENT_CACHES.getAllRecipesFor(AetherIIRecipeTypes.ALKAHEST_PURIFICATION.get()));
        registration.addRecipes(AltarRecipeCategory.ALTAR_ENCHANTING, AetherIIClientCaches.CLIENT_CACHES.getAllRecipesFor(AetherIIRecipeTypes.ALTAR_ENCHANTING.get()));
        registration.addRecipes(AmberHourglassRecipeCategory.HOURGLASS_RESTORING, AetherIIClientCaches.CLIENT_CACHES.getAllRecipesFor(AetherIIRecipeTypes.HOURGLASS_RESTORING.get()));

        registration.addRecipes(AlkahestCorrosionRecipeCategory.ALKAHEST_CORROSION, AetherIIClientCaches.CLIENT_CACHES.getAllRecipesFor(AetherIIRecipeTypes.ALKAHEST_CORROSION.get()));
        registration.addRecipes(AmbrosiumConversionRecipeCategory.AMBROSIUM_CONVERSION, AetherIIClientCaches.CLIENT_CACHES.getAllRecipesFor(AetherIIRecipeTypes.AMBROSIUM_ENCHANTING.get()));
        registration.addRecipes(DustIrradiationRecipeCategory.DUST_IRRADIATION, AetherIIClientCaches.CLIENT_CACHES.getAllRecipesFor(AetherIIRecipeTypes.DUST_IRRADIATION.get()));
        registration.addRecipes(IcestoneFreezingRecipeCategory.ICESTONE_FREEZABLE, AetherIIClientCaches.CLIENT_CACHES.getAllRecipesFor(AetherIIRecipeTypes.ICESTONE_FREEZABLE.get()));
        registration.addRecipes(SwetGelConversionRecipeCategory.SWET_GEL_CONVERSION, AetherIIClientCaches.CLIENT_CACHES.getAllRecipesFor(AetherIIRecipeTypes.SWET_GEL_CONVERSION.get()));
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addRecipeClickArea(SkyrootCraftingScreen.class, 88, 32, 28, 23, RecipeTypes.CRAFTING);
        registration.addRecipeClickArea(HolystoneFurnaceScreen.class, 78, 32, 28, 23, RecipeTypes.SMELTING, RecipeTypes.FUELING);
        registration.addRecipeClickArea(HolystoneSmokerScreen.class, 78, 32, 28, 23, RecipeTypes.SMOKING, RecipeTypes.FUELING);
        registration.addRecipeClickArea(AlkahestPurifierScreen.class, 119, 37, 18, 20, AlkahestPurifierRecipeCategory.ALKAHEST_PURIFICATION);
        registration.addRecipeClickArea(AltarScreen.class, 107, 58, 26, 16, AltarRecipeCategory.ALTAR_ENCHANTING);
        registration.addRecipeClickArea(AmberHourglassScreen.class, 41, 23, 28, 47, AmberHourglassRecipeCategory.HOURGLASS_RESTORING);
        registration.addRecipeClickArea(AmberHourglassScreen.class, 107, 23, 28, 47, AmberHourglassRecipeCategory.HOURGLASS_RESTORING);

        // 此版本会忽略空返回值并继续套用通用容器布局，装备页需声明完整书页区域并在首帧尺寸未初始化时兜底窗口尺寸。
        registration.addGuiScreenHandler(GuidebookEquipmentScreen.class, screen -> {
            var window = Minecraft.getInstance().getWindow();
            int fallbackWidth = window != null ? window.getGuiScaledWidth() : 2;
            int fallbackHeight = window != null ? window.getGuiScaledHeight() : 2;
            int width = Math.max(2, screen.width > 1 ? screen.width : fallbackWidth);
            int height = Math.max(2, screen.height > 1 ? screen.height : fallbackHeight);
            return new BookArea(screen.getClass(), width, height);
        });
        registration.addGlobalGuiHandler(new IGlobalGuiHandler() {
            @Override
            public List<Rect2i> getGuiExtraAreas() {
                Screen screen = Minecraft.getInstance().screen;
                if (screen instanceof Guidebook) {
                    var window = Minecraft.getInstance().getWindow();
                    int width = screen.width > 1 ? screen.width : (window != null ? window.getGuiScaledWidth() : 0);
                    int height = screen.height > 1 ? screen.height : (window != null ? window.getGuiScaledHeight() : 0);
                    if (width > 1 && height > 1) {
                        return List.of(new Rect2i(0, 0, width, height));
                    }
                }
                return List.of();
            }
        });
    }

    private record BookArea(Class<? extends Screen> screenClass, int screenWidth, int screenHeight) implements IGuiProperties {
        @Override public Class<? extends Screen> getScreenClass() { return screenClass; }
        @Override public int getScreenWidth() { return screenWidth; }
        @Override public int getScreenHeight() { return screenHeight; }
        @Override public int getGuiLeft() { return 0; }
        @Override public int getGuiTop() { return 0; }
        @Override public int getGuiXSize() { return screenWidth; }
        @Override public int getGuiYSize() { return screenHeight; }
    }

    @Override
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
        registration.addRecipeTransferHandler(SkyrootCraftingMenu.class, AetherIIMenuTypes.SKYROOT_CRAFTING_TABLE.get(), RecipeTypes.CRAFTING, 1, 9, 10, 36);
        registration.addRecipeTransferHandler(HolystoneFurnaceMenu.class, AetherIIMenuTypes.HOLYSTONE_FURNACE.get(), RecipeTypes.SMELTING, 0, 1, 3, 36);
        registration.addRecipeTransferHandler(HolystoneFurnaceMenu.class, AetherIIMenuTypes.HOLYSTONE_FURNACE.get(), RecipeTypes.FUELING, 1, 1, 3, 36);
        registration.addRecipeTransferHandler(HolystoneSmokerMenu.class, AetherIIMenuTypes.HOLYSTONE_SMOKER.get(), RecipeTypes.SMOKING, 0, 1, 3, 36);
        registration.addRecipeTransferHandler(HolystoneSmokerMenu.class, AetherIIMenuTypes.HOLYSTONE_SMOKER.get(), RecipeTypes.FUELING, 1, 1, 3, 36);

        registration.addRecipeTransferHandler(AlkahestPurifierMenu.class, AetherIIMenuTypes.ALKAHEST_PURIFIER.get(), AlkahestPurifierRecipeCategory.ALKAHEST_PURIFICATION, 0, 1, 7, 36);
        registration.addRecipeTransferHandler(AltarMenu.class, AetherIIMenuTypes.ALTAR.get(), AltarRecipeCategory.ALTAR_ENCHANTING, 0, 9, 10, 36);
        registration.addRecipeTransferHandler(AmberHourglassMenu.class, AetherIIMenuTypes.AMBER_HOURGLASS.get(), AmberHourglassRecipeCategory.HOURGLASS_RESTORING, 0, 2, 5, 36);
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        registration.registerSubtypeInterpreter(VanillaTypes.ITEM_STACK, AetherIIItems.AMBER_DARTS.get(), new AmberDartInterpreter());
        registration.registerSubtypeInterpreter(VanillaTypes.ITEM_STACK, AetherIIItems.HEALING_STONE.get(), new HealingStoneInterpreter());
    }
}
