package com.aetherteam.aetherii.recipe.recipes.item;

import com.aetherteam.aetherii.recipe.AetherRecipeSerializer;
import com.aetherteam.aetherii.AetherIITags;
import com.aetherteam.aetherii.block.AetherIIBlocks;
import com.aetherteam.aetherii.item.AetherIIItems;
import com.aetherteam.aetherii.recipe.book.AetherIIRecipeBookCategories;
import com.aetherteam.aetherii.recipe.book.AlkahestPurifierBookCategory;
import com.aetherteam.aetherii.recipe.display.AlkahestPurifierRecipeDisplay;
import com.aetherteam.aetherii.recipe.input.SingleRecipeInputWithRandom;
import com.aetherteam.aetherii.recipe.recipes.AetherIIRecipeTypes;
import com.aetherteam.aetherii.recipe.recipes.OutputEntry;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.Util;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.core.NonNullList;
import com.aetherteam.aetherii.recipe.display.RecipeDisplay;
import com.aetherteam.aetherii.recipe.display.SlotDisplay;
import net.minecraft.world.level.Level;
import javax.annotation.Nullable;
import java.util.List;
import java.util.stream.Collectors;

public class AlkahestPurificationRecipe implements Recipe<net.minecraft.world.Container> {
    private net.minecraft.resources.ResourceLocation id;
    @Override public net.minecraft.resources.ResourceLocation getId() { return java.util.Objects.requireNonNull(id); }
    public static final MapCodec<AlkahestPurificationRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.BOOL.optionalFieldOf("show_notification", true).forGetter(AlkahestPurificationRecipe::showNotification),
            AlkahestPurifierBookInfo.MAP_CODEC.forGetter(r -> r.bookInfo),
            AetherRecipeSerializer.INGREDIENT.fieldOf("ingredient").forGetter(AlkahestPurificationRecipe::ingredient),
            OutputEntry.ENTRY_CODEC.fieldOf("results").forGetter(AlkahestPurificationRecipe::results),
            OutputEntry.ENTRY_CODEC.fieldOf("byproducts").forGetter(AlkahestPurificationRecipe::byproducts),
            Codec.FLOAT.fieldOf("experience").orElse(0.0F).forGetter(AlkahestPurificationRecipe::experience),
            Codec.INT.fieldOf("alkahest_usage").orElse(1).forGetter(AlkahestPurificationRecipe::alkahestUsage),
            Codec.INT.fieldOf("processing_time").orElse(200).forGetter(AlkahestPurificationRecipe::processingTime)
    ).apply(i, AlkahestPurificationRecipe::new));
    public static final StreamCodec<FriendlyByteBuf, AlkahestPurificationRecipe> STREAM_CODEC = AetherRecipeSerializer.stream(MAP_CODEC.codec());
    public static final RecipeSerializer<AlkahestPurificationRecipe> SERIALIZER = new com.aetherteam.aetherii.recipe.AetherRecipeSerializer<>(MAP_CODEC, STREAM_CODEC, (recipe, id) -> { recipe.id = id; return recipe; });

    protected final boolean notifyPlayer;
    protected final AlkahestPurifierBookInfo bookInfo;
    protected final Ingredient ingredient;
    protected final OutputEntry.BaseEntry results;
    protected final OutputEntry.BaseEntry byproducts;
    protected final float experience;
    protected final int alkahestUsage;
    protected final int processingTime;
    @Nullable

    public AlkahestPurificationRecipe(boolean notifyPlayer, AlkahestPurifierBookInfo bookInfo, Ingredient ingredient, OutputEntry.BaseEntry results, OutputEntry.BaseEntry byproducts, float experience, int alkahestUsage, int processingTime) {
        this.notifyPlayer = notifyPlayer;
        this.bookInfo = bookInfo;
        this.ingredient = ingredient;
        this.results = results;
        this.byproducts = byproducts;
        this.experience = experience;
        this.alkahestUsage = alkahestUsage;
        this.processingTime = processingTime;
    }

    public boolean showNotification() {
        return this.notifyPlayer;
    }

    @Override
    public String getGroup() {
        return this.bookInfo.group;
    }

    public AlkahestPurifierBookCategory category() {
        return this.bookInfo.category;
    }

    public Ingredient ingredient() {
        return this.ingredient;
    }

    public OutputEntry.BaseEntry results() {
        return this.results;
    }

    public OutputEntry.BaseEntry byproducts() {
        return this.byproducts;
    }

    public float experience() {
        return this.experience;
    }

    public int alkahestUsage() {
        return this.alkahestUsage;
    }

    public int processingTime() {
        return this.processingTime;
    }

    @Override
    public boolean matches(net.minecraft.world.Container singleRecipeInput, Level level) {
        return this.ingredient().test(singleRecipeInput.getItem(0));
    }

    @Override
    public ItemStack assemble(net.minecraft.world.Container input, net.minecraft.core.RegistryAccess registries) {
        return assemble(input instanceof SingleRecipeInputWithRandom single ? single
                : new SingleRecipeInputWithRandom(input.getItem(0), net.minecraft.util.RandomSource.create()));
    }

    public ItemStack assemble(SingleRecipeInputWithRandom singleRecipeInput) {
        return this.results().process(singleRecipeInput.randomSource());
    }

    @Override
    public RecipeType<AlkahestPurificationRecipe> getType() {
        return AetherIIRecipeTypes.ALKAHEST_PURIFICATION.get();
    }

    @Override
    public RecipeSerializer<AlkahestPurificationRecipe> getSerializer() {
        return SERIALIZER;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) { return width > 0 && height > 0; }

    @Override
    public NonNullList<Ingredient> getIngredients() { return NonNullList.of(Ingredient.EMPTY, ingredient); }

    @Override
    public ItemStack getResultItem(net.minecraft.core.RegistryAccess registries) {
        return results.list().stream().findFirst().orElse(ItemStack.EMPTY);
    }

    public List<RecipeDisplay> display() {
        SlotDisplay resultDisplay = new SlotDisplay.Composite(this.results().list().stream().map(SlotDisplay.ItemStackSlotDisplay::new).collect(Collectors.toUnmodifiableList()));
        ItemStack[] inputs = ingredient.getItems();
        if (inputs.length > 0 && inputs[0].is(AetherIITags.Items.IRRADIATED_ITEM)) {
            ItemStack preview = inputs[0].copy();
            ResourceLocation location = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(preview.getItem()).withSuffix("_result");
            preview.setHoverName(Component.translatable(Util.makeDescriptionId("item", location)));
            resultDisplay = new SlotDisplay.ItemStackSlotDisplay(preview);
        }
        return List.of(new AlkahestPurifierRecipeDisplay(
                new SlotDisplay.Input(ingredient),
                new SlotDisplay.ItemSlotDisplay(AetherIIItems.ARKENIUM_ALKAHEST_CANISTER.get()),
                resultDisplay,
                new SlotDisplay.Composite(this.byproducts().list().stream().map(SlotDisplay.ItemStackSlotDisplay::new).collect(Collectors.toUnmodifiableList())),
                new SlotDisplay.ItemSlotDisplay(AetherIIBlocks.ALKAHEST_PURIFIER.get().asItem()),
                this.alkahestUsage,
                this.processingTime,
                this.experience
        ));
    }

    public AetherIIRecipeBookCategories recipeBookCategory() {
        return switch (this.category()) {
            case ITEMS -> AetherIIRecipeBookCategories.ALKAHEST_PURIFIER_ITEMS;
            case BLOCKS -> AetherIIRecipeBookCategories.ALKAHEST_PURIFIER_BLOCKS;
        };
    }

    public record AlkahestPurifierBookInfo(AlkahestPurifierBookCategory category, String group) {
        public static final MapCodec<AlkahestPurifierBookInfo> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                AlkahestPurifierBookCategory.CODEC.optionalFieldOf("category", AlkahestPurifierBookCategory.ITEMS).forGetter(AlkahestPurifierBookInfo::category),
                Codec.STRING.optionalFieldOf("group", "").forGetter(AlkahestPurifierBookInfo::group)
        ).apply(i, AlkahestPurifierBookInfo::new));
    }
}
