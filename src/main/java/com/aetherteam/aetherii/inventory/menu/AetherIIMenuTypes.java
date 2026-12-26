package com.aetherteam.aetherii.inventory.menu;

import com.aetherteam.aetherii.compat.forge.RegistryCompat;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public class AetherIIMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENU_TYPES = RegistryCompat.create(net.minecraft.core.registries.Registries.MENU);

    public static final RegistryObject<MenuType<GuidebookEquipmentMenu>> GUIDEBOOK = MENU_TYPES.register("guidebook", () -> IForgeMenuType.create(GuidebookEquipmentMenu::new));
    public static final RegistryObject<MenuType<SkyrootCraftingMenu>> SKYROOT_CRAFTING_TABLE = register("skyroot_crafting_table", SkyrootCraftingMenu::new);
    public static final RegistryObject<MenuType<HolystoneFurnaceMenu>> HOLYSTONE_FURNACE = register("holystone_furnace", HolystoneFurnaceMenu::new);
    public static final RegistryObject<MenuType<HolystoneSmokerMenu>> HOLYSTONE_SMOKER = register("holystone_smoker", HolystoneSmokerMenu::new);
    public static final RegistryObject<MenuType<ArtisansBenchMenu>> ARTISANS_BENCH = register("artisans_bench", ArtisansBenchMenu::new);
    public static final RegistryObject<MenuType<AmberHourglassMenu>> AMBER_HOURGLASS = register("amber_hourglass", AmberHourglassMenu::new);
    public static final RegistryObject<MenuType<AltarMenu>> ALTAR = register("altar", AltarMenu::new);
    public static final RegistryObject<MenuType<ArkeniumForgeMenu>> ARKENIUM_FORGE = register("arkenium_forge", ArkeniumForgeMenu::new);
    public static final RegistryObject<MenuType<AlkahestPurifierMenu>> ALKAHEST_PURIFIER = register("alkahest_purifier", AlkahestPurifierMenu::new);

    private static<T extends AbstractContainerMenu> RegistryObject<MenuType<T>> register(String name, MenuType.MenuSupplier<T> menu) {
        return MENU_TYPES.register(name, () -> new MenuType<>(menu, FeatureFlags.VANILLA_SET));
    }
}
