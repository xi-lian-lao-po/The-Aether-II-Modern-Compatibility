package com.aetherteam.aetherii.recipe.recipes.item;

import com.aetherteam.aetherii.recipe.AetherRecipeSerializer;
import com.aetherteam.aetherii.AetherIITags;
import com.aetherteam.aetherii.block.AetherIIBlocks;
import com.aetherteam.aetherii.recipe.book.AetherIIRecipeBookCategories;
import com.aetherteam.aetherii.recipe.book.AltarBookCategory;
import com.aetherteam.aetherii.recipe.display.AltarRecipeDisplay;
import com.aetherteam.aetherii.recipe.recipes.AetherIIRecipeTypes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.core.NonNullList;
import com.aetherteam.aetherii.recipe.display.RecipeDisplay;
import com.aetherteam.aetherii.recipe.display.SlotDisplay;
import java.util.List;

public class AltarEnchantingRecipe implements Recipe<net.minecraft.world.Container> {
    private net.minecraft.resources.ResourceLocation id;
    @Override public net.minecraft.resources.ResourceLocation getId() { return java.util.Objects.requireNonNull(id); }
    public static final MapCodec<AltarEnchantingRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.BOOL.optionalFieldOf("show_notification", true).forGetter(AltarEnchantingRecipe::showNotification),
            AltarBookInfo.MAP_CODEC.forGetter(r -> r.bookInfo),
            AetherRecipeSerializer.INGREDIENT.fieldOf("ingredient").forGetter(AltarEnchantingRecipe::input),
            AetherRecipeSerializer.STACK.fieldOf("result").forGetter(AltarEnchantingRecipe::result),
            Codec.FLOAT.fieldOf("experience").orElse(0.0F).forGetter(AltarEnchantingRecipe::experience),
            Codec.INT.fieldOf("fuel_count").orElse(1).forGetter(AltarEnchantingRecipe::fuelCount),
            Codec.INT.fieldOf("processing_time").orElse(200).forGetter(AltarEnchantingRecipe::processingTime)
    ).apply(i, AltarEnchantingRecipe::new));
    public static final StreamCodec<FriendlyByteBuf, AltarEnchantingRecipe> STREAM_CODEC = AetherRecipeSerializer.stream(MAP_CODEC.codec());
    public static final RecipeSerializer<AltarEnchantingRecipe> SERIALIZER = new com.aetherteam.aetherii.recipe.AetherRecipeSerializer<>(MAP_CODEC, STREAM_CODEC, (recipe, id) -> { recipe.id = id; return recipe; });

    protected final AltarBookInfo bookInfo;
    protected final float experience;
    protected final int fuelCount;
    protected final int processingTime;

    public AltarEnchantingRecipe(boolean notifyPlayer, AltarBookInfo bookInfo, Ingredient ingredient, ItemStack result, float experience, int fuelCount, int processingTime) {
        this.notifyPlayer = notifyPlayer;
        this.ingredient = ingredient;
        this.result = result;
        this.bookInfo = bookInfo;
        this.experience = experience;
        this.fuelCount = fuelCount;
        this.processingTime = processingTime;
    }

    public float experience() {
        return this.experience;
    }

    public int fuelCount() {
        return this.fuelCount;
    }

    public int processingTime() {
        return this.processingTime;
    }

    @Override
    public String getGroup() {
        return this.bookInfo.group;
    }

    public AltarBookCategory category() {
        return this.bookInfo.category;
    }

    private final boolean notifyPlayer;
    private final Ingredient ingredient;
    private final ItemStack result;

    public Ingredient input() { return ingredient; }
    public ItemStack result() { return result.copy(); }
    @Override
    public boolean showNotification() { return notifyPlayer; }
    @Override
    public boolean matches(net.minecraft.world.Container input, net.minecraft.world.level.Level level) {
        return ingredient.test(input.getItem(0));
    }

    @Override
    public ItemStack assemble(net.minecraft.world.Container input, net.minecraft.core.RegistryAccess registries) {
        return result();
    }

    @Override
    public RecipeType<AltarEnchantingRecipe> getType() {
        return AetherIIRecipeTypes.ALTAR_ENCHANTING.get();
    }

    @Override
    public RecipeSerializer<AltarEnchantingRecipe> getSerializer() {
        return SERIALIZER;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) { return width > 0 && height > 0; }

    @Override
    public NonNullList<Ingredient> getIngredients() { return NonNullList.of(Ingredient.EMPTY, ingredient); }

    @Override
    public ItemStack getResultItem(net.minecraft.core.RegistryAccess registries) {
        return result();
    }

    public List<RecipeDisplay> display() {
        if (this.input().isSimple() && this.input().test(result)) {
            ItemStack input = result();
            input.setDamageValue(input.getMaxDamage());
            return List.of(new AltarRecipeDisplay(
                    new SlotDisplay.ItemStackSlotDisplay(input),
                    new SlotDisplay.TagSlotDisplay(AetherIITags.Items.ALTAR_FUEL),
                    new SlotDisplay.ItemStackSlotDisplay(this.result()),
                    new SlotDisplay.ItemSlotDisplay(AetherIIBlocks.ALTAR.get().asItem()),
                    this.fuelCount,
                    this.processingTime,
                    this.experience
            ));
        } else {
            return List.of(new AltarRecipeDisplay(
                    new SlotDisplay.Input(ingredient),
                    new SlotDisplay.TagSlotDisplay(AetherIITags.Items.ALTAR_FUEL),
                    new SlotDisplay.ItemStackSlotDisplay(this.result()),
                    new SlotDisplay.ItemSlotDisplay(AetherIIBlocks.ALTAR.get().asItem()),
                    this.fuelCount,
                    this.processingTime,
                    this.experience
            ));
        }
    }

    public AetherIIRecipeBookCategories recipeBookCategory() {
        return switch (this.category()) {
            case BLOCKS -> AetherIIRecipeBookCategories.ALTAR_BLOCKS;
            case FOOD -> AetherIIRecipeBookCategories.ALTAR_FOOD;
            case REPAIRING -> AetherIIRecipeBookCategories.ALTAR_REPAIRING;
            case MISC -> AetherIIRecipeBookCategories.ALTAR_MISC;
        };
    }

    public record AltarBookInfo(AltarBookCategory category, String group) {
        public static final MapCodec<AltarBookInfo> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                AltarBookCategory.CODEC.optionalFieldOf("category", AltarBookCategory.MISC).forGetter(AltarBookInfo::category),
                Codec.STRING.optionalFieldOf("group", "").forGetter(AltarBookInfo::group)
        ).apply(i, AltarBookInfo::new));
    }
}
