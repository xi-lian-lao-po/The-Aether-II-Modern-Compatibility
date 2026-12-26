package com.aetherteam.aetherii.recipe;

import com.aetherteam.aetherii.compat.forge.RegistryCompat;
import com.aetherteam.aetherii.recipe.recipes.item.special.AetherCraftingDyeRecipe;
import com.aetherteam.aetherii.recipe.recipes.block.*;
import com.aetherteam.aetherii.recipe.recipes.item.AlkahestPurificationRecipe;
import com.aetherteam.aetherii.recipe.recipes.item.AltarEnchantingRecipe;
import com.aetherteam.aetherii.recipe.recipes.item.HourglassRestoringRecipe;
import com.aetherteam.aetherii.recipe.recipes.item.special.LootRepairRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public class AetherIIRecipeSerializers {
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = RegistryCompat.create(net.minecraft.core.registries.Registries.RECIPE_SERIALIZER);

    public static final RegistryObject<RecipeSerializer<AmbrosiumRecipe>> AMBROSIUM_ENCHANTING = RECIPE_SERIALIZERS.register("ambrosium_enchanting", () -> AmbrosiumRecipe.SERIALIZER);
    public static final RegistryObject<RecipeSerializer<IrradiationRecipe>> DUST_IRRADIATION = RECIPE_SERIALIZERS.register("dust_irradiation", () -> IrradiationRecipe.SERIALIZER);
    public static final RegistryObject<RecipeSerializer<AlkahestCorrosionRecipe>> ALKAHEST_CORROSION = RECIPE_SERIALIZERS.register("alkahest_corrosion", () -> AlkahestCorrosionRecipe.SERIALIZER);
    public static final RegistryObject<RecipeSerializer<SwetGelRecipe>> SWET_GEL_CONVERSION = RECIPE_SERIALIZERS.register("swet_gel_conversion", () -> SwetGelRecipe.SERIALIZER);
    public static final RegistryObject<RecipeSerializer<IcestoneFreezableRecipe>> ICESTONE_FREEZABLE = RECIPE_SERIALIZERS.register("icestone_freezable", () -> IcestoneFreezableRecipe.SERIALIZER);
    public static final RegistryObject<RecipeSerializer<AccessoryFreezableRecipe>> ACCESSORY_FREEZABLE = RECIPE_SERIALIZERS.register("accessory_freezable", () -> AccessoryFreezableRecipe.SERIALIZER);

    public static final RegistryObject<RecipeSerializer<HourglassRestoringRecipe>> HOURGLASS_RESTORING = RECIPE_SERIALIZERS.register("hourglass_restoring", () -> HourglassRestoringRecipe.SERIALIZER);
    public static final RegistryObject<RecipeSerializer<AltarEnchantingRecipe>> ALTAR_ENCHANTING = RECIPE_SERIALIZERS.register("altar_enchanting", () -> AltarEnchantingRecipe.SERIALIZER);
    public static final RegistryObject<RecipeSerializer<AlkahestPurificationRecipe>> ALKAHEST_PURIFICATION = RECIPE_SERIALIZERS.register("alkahest_purification", () -> AlkahestPurificationRecipe.SERIALIZER);

    public static final RegistryObject<RecipeSerializer<LootRepairRecipe>> LOOT_REPAIR = RECIPE_SERIALIZERS.register("loot_repair", () -> LootRepairRecipe.SERIALIZER);

    public static final RegistryObject<RecipeSerializer<AetherCraftingDyeRecipe>> CRAFTING_DYE =
            RECIPE_SERIALIZERS.register("crafting_dye", () -> AetherCraftingDyeRecipe.SERIALIZER);
}
