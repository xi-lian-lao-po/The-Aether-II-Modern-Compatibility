package com.aetherteam.aetherii.api.registries;

import com.aetherteam.aetherii.recipe.display.AetherIIRecipeDisplays;
import com.aetherteam.aetherii.recipe.display.slot.AetherIISlotDisplays;
import com.aetherteam.aetherii.recipe.book.AetherIIRecipeBookCategories;
import net.minecraftforge.registries.DeferredRegister;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.api.AdvancementSoundOverride;
import com.aetherteam.aetherii.api.ItemReinforcement;
import com.aetherteam.aetherii.api.Mural;
import com.aetherteam.aetherii.api.guidebook.BestiaryEntry;
import com.aetherteam.aetherii.api.guidebook.EffectsEntry;
import com.aetherteam.aetherii.api.guidebook.ExplorationEntry;
import com.aetherteam.aetherii.api.guidebook.RewardWrapper;
import com.aetherteam.aetherii.api.styles.StyleDesign;
import com.aetherteam.aetherii.api.styles.StyleMaterial;

import com.aetherteam.aetherii.entity.variant.GlitterwingVariant;
import com.aetherteam.aetherii.entity.variant.ShroudwingVariant;
import com.aetherteam.aetherii.entity.variant.SkyrootLizardVariant;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

public class AetherIIRegistries {
    public static final ResourceKey<Registry<AdvancementSoundOverride>> ADVANCEMENT_SOUND_OVERRIDE = createRegistryKey("advancement_sound_override");
    public static final ResourceKey<Registry<BestiaryEntry>> BESTIARY_ENTRY = createRegistryKey("bestiary_entry");
    public static final ResourceKey<Registry<EffectsEntry>> EFFECTS_ENTRY = createRegistryKey("effects_entry");
    public static final ResourceKey<Registry<ExplorationEntry>> EXPLORATION_ENTRY = createRegistryKey("exploration_entry");
    public static final ResourceKey<Registry<StyleDesign>> STYLE_DESIGN = createRegistryKey("style_design");
    public static final ResourceKey<Registry<StyleMaterial>> STYLE_MATERIAL = createRegistryKey("style_material");
    public static final ResourceKey<Registry<ItemReinforcement>> ITEM_REINFORCEMENT = createRegistryKey("item_reinforcement");
    public static final ResourceKey<Registry<SkyrootLizardVariant>> SKYROOT_LIZARD_VARIANT = createRegistryKey("skyroot_lizard_variant");
    public static final ResourceKey<Registry<GlitterwingVariant>> GLITTERWING_VARIANT = createRegistryKey("glitterwing_variant");
    public static final ResourceKey<Registry<ShroudwingVariant>> SHROUDWING_VARIANT = createRegistryKey("shroudwing_variant");
    public static final ResourceKey<Registry<RewardWrapper>> REWARD_WRAPPER = createRegistryKey("reward_wrapper");
    public static final ResourceKey<Registry<Mural>> MURAL = createRegistryKey("mural");

    public static void registerDataPackRegistries(net.minecraftforge.registries.DataPackRegistryEvent.NewRegistry event) {
        event.dataPackRegistry(AetherIIRegistries.BESTIARY_ENTRY, BestiaryEntry.DIRECT_CODEC, BestiaryEntry.DIRECT_CODEC);
        event.dataPackRegistry(AetherIIRegistries.EFFECTS_ENTRY, EffectsEntry.DIRECT_CODEC, EffectsEntry.DIRECT_CODEC);
        event.dataPackRegistry(AetherIIRegistries.EXPLORATION_ENTRY, ExplorationEntry.DIRECT_CODEC, ExplorationEntry.DIRECT_CODEC);
        event.dataPackRegistry(AetherIIRegistries.STYLE_DESIGN, StyleDesign.DIRECT_CODEC, StyleDesign.DIRECT_CODEC);
        event.dataPackRegistry(AetherIIRegistries.STYLE_MATERIAL, StyleMaterial.DIRECT_CODEC, StyleMaterial.DIRECT_CODEC);
        event.dataPackRegistry(AetherIIRegistries.ITEM_REINFORCEMENT, ItemReinforcement.DIRECT_CODEC, ItemReinforcement.DIRECT_CODEC);
        event.dataPackRegistry(AetherIIRegistries.SKYROOT_LIZARD_VARIANT, SkyrootLizardVariant.DIRECT_CODEC, SkyrootLizardVariant.DIRECT_CODEC);
        event.dataPackRegistry(AetherIIRegistries.GLITTERWING_VARIANT, GlitterwingVariant.DIRECT_CODEC, GlitterwingVariant.DIRECT_CODEC);
        event.dataPackRegistry(AetherIIRegistries.SHROUDWING_VARIANT, ShroudwingVariant.DIRECT_CODEC, ShroudwingVariant.DIRECT_CODEC);
        event.dataPackRegistry(AetherIIRegistries.REWARD_WRAPPER, RewardWrapper.DIRECT_CODEC, RewardWrapper.DIRECT_CODEC);
    }

    private static <T> ResourceKey<Registry<T>> createRegistryKey(String name) {
        return ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, name));
    }

    public static final DeferredRegister<AetherIIRecipeDisplays> RECIPE_DISPLAYS = registerValues("recipe_display", AetherIIRecipeDisplays.values());
    public static final DeferredRegister<AetherIIRecipeBookCategories> RECIPE_BOOK_CATEGORIES = registerValues("recipe_book_category", AetherIIRecipeBookCategories.values());
    public static final DeferredRegister<com.aetherteam.aetherii.recipe.display.slot.AmberFuel> SLOT_DISPLAYS = localRegistry("slot_display");

    static {
        SLOT_DISPLAYS.register("amber_fuel", () -> AetherIISlotDisplays.AMBER_FUEL);
    }

    private static <T extends Enum<T>> DeferredRegister<T> registerValues(String name, T[] values) {
        DeferredRegister<T> register = localRegistry(name);
        for (T value : values) {
            register.register(value.name().toLowerCase(java.util.Locale.ROOT), () -> value);
        }
        return register;
    }

    private static <T> DeferredRegister<T> localRegistry(String name) {
        DeferredRegister<T> register = DeferredRegister.create(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, name), AetherII.MODID);
        register.makeRegistry(net.minecraftforge.registries.RegistryBuilder::new);
        return register;
    }
}
