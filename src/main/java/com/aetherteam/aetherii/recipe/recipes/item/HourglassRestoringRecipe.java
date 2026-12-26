package com.aetherteam.aetherii.recipe.recipes.item;

import com.aetherteam.aetherii.recipe.AetherRecipeSerializer;
import com.aetherteam.aetherii.block.AetherIIBlocks;
import com.aetherteam.aetherii.recipe.book.AetherIIRecipeBookCategories;
import com.aetherteam.aetherii.recipe.book.AmberHourglassBookCategory;
import com.aetherteam.aetherii.recipe.display.slot.AmberFuel;
import com.aetherteam.aetherii.recipe.display.AmberHourglassRecipeDisplay;
import com.aetherteam.aetherii.recipe.input.SingleRecipeInputWithRandom;
import com.aetherteam.aetherii.recipe.recipes.AetherIIRecipeTypes;
import com.aetherteam.aetherii.recipe.recipes.OutputEntry;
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
import net.minecraft.world.level.Level;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class HourglassRestoringRecipe implements Recipe<net.minecraft.world.Container> {
    private net.minecraft.resources.ResourceLocation id;
    @Override public net.minecraft.resources.ResourceLocation getId() { return java.util.Objects.requireNonNull(id); }
    public static final MapCodec<HourglassRestoringRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.BOOL.optionalFieldOf("show_notification", true).forGetter(HourglassRestoringRecipe::showNotification),
            AmberHourglassBookInfo.MAP_CODEC.forGetter(r -> r.bookInfo),
            AetherRecipeSerializer.INGREDIENT.fieldOf("ingredient").forGetter(HourglassRestoringRecipe::ingredient),
            HourglassOutput.CODEC.fieldOf("results").forGetter(HourglassRestoringRecipe::results),
            Codec.FLOAT.fieldOf("experience").orElse(0.0F).forGetter(HourglassRestoringRecipe::experience),
            Codec.INT.fieldOf("processing_time").orElse(200).forGetter(HourglassRestoringRecipe::processingTime)
    ).apply(i, HourglassRestoringRecipe::new));
    public static final StreamCodec<FriendlyByteBuf, HourglassRestoringRecipe> STREAM_CODEC = AetherRecipeSerializer.stream(MAP_CODEC.codec());
    public static final RecipeSerializer<HourglassRestoringRecipe> SERIALIZER = new com.aetherteam.aetherii.recipe.AetherRecipeSerializer<>(MAP_CODEC, STREAM_CODEC, (recipe, id) -> { recipe.id = id; return recipe; });

    protected final boolean notifyPlayer;
    protected final AmberHourglassBookInfo bookInfo;
    private final Ingredient ingredient;
    private final HourglassOutput results;
    protected final float experience;
    protected final int processingTime;
    @Nullable

    public HourglassRestoringRecipe(boolean notifyPlayer, AmberHourglassBookInfo bookInfo, Ingredient ingredient, HourglassOutput results, float experience, int processingTime) {
        this.notifyPlayer = notifyPlayer;
        this.bookInfo = bookInfo;
        this.ingredient = ingredient;
        this.results = results;
        this.experience = experience;
        this.processingTime = processingTime;
    }

    @Override
    public boolean showNotification() {
        return this.notifyPlayer;
    }

    @Override
    public String getGroup() {
        return this.bookInfo.group;
    }

    public AmberHourglassBookCategory category() {
        return this.bookInfo.category;
    }

    public Ingredient ingredient() {
        return this.ingredient;
    }

    public HourglassOutput results() {
        return this.results;
    }

    public float experience() {
        return this.experience;
    }

    public int processingTime() {
        return this.processingTime;
    }

    @Override
    public boolean matches(net.minecraft.world.Container input, Level level) {
        return this.ingredient().test(input.getItem(0));
    }

    @Override
    public ItemStack assemble(net.minecraft.world.Container input, net.minecraft.core.RegistryAccess registries) {
        return assemble(input instanceof SingleRecipeInputWithRandom single ? single
                : new SingleRecipeInputWithRandom(input.getItem(0), net.minecraft.util.RandomSource.create()));
    }

    public ItemStack assemble(SingleRecipeInputWithRandom input) {
        return this.results.output1().process(input.randomSource());
    }

    public List<ItemStack> assembleOutputs(SingleRecipeInputWithRandom input) {
        List<ItemStack> outputs = new ArrayList<>();
        outputs.add(0, this.results.output1().process(input.randomSource()));
        outputs.add(1, this.results.output2().process(input.randomSource()));
        outputs.add(2, this.results.output3().process(input.randomSource()));
        return outputs;
    }

    @Override
    public RecipeType<HourglassRestoringRecipe> getType() {
        return AetherIIRecipeTypes.HOURGLASS_RESTORING.get();
    }

    @Override
    public RecipeSerializer<HourglassRestoringRecipe> getSerializer() {
        return SERIALIZER;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) { return width > 0 && height > 0; }

    @Override
    public NonNullList<Ingredient> getIngredients() { return NonNullList.of(Ingredient.EMPTY, ingredient); }

    @Override
    public ItemStack getResultItem(net.minecraft.core.RegistryAccess registries) {
        return java.util.stream.Stream.of(results.output1(), results.output2(), results.output3())
                .flatMap(entry -> entry.list().stream()).findFirst().orElse(ItemStack.EMPTY);
    }

    public List<RecipeDisplay> display() {
        List<SlotDisplay> results1 = this.results().output1().list().stream().map(SlotDisplay.ItemStackSlotDisplay::new).collect(Collectors.toUnmodifiableList());
        List<SlotDisplay> results2 = this.results().output2().list().stream().map(SlotDisplay.ItemStackSlotDisplay::new).collect(Collectors.toUnmodifiableList());
        List<SlotDisplay> results3 = this.results().output3().list().stream().map(SlotDisplay.ItemStackSlotDisplay::new).collect(Collectors.toUnmodifiableList());
        return List.of(new AmberHourglassRecipeDisplay(
                new SlotDisplay.Input(ingredient),
                AmberFuel.INSTANCE,
                new SlotDisplay.Composite(results1),
                new SlotDisplay.Composite(results2),
                new SlotDisplay.Composite(results3),
                new SlotDisplay.ItemSlotDisplay(AetherIIBlocks.AMBER_HOURGLASS.get().asItem()),
                this.processingTime,
                this.experience
        ));
    }

    public AetherIIRecipeBookCategories recipeBookCategory() {
        return switch (this.category()) {
            case RESTORATION -> AetherIIRecipeBookCategories.AMBER_HOURGLASS_RESTORATION;
            case UNCRAFTING -> AetherIIRecipeBookCategories.AMBER_HOURGLASS_UNCRAFTING;
        };
    }

    public record AmberHourglassBookInfo(AmberHourglassBookCategory category, String group) {
        public static final MapCodec<AmberHourglassBookInfo> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                AmberHourglassBookCategory.CODEC.optionalFieldOf("category", AmberHourglassBookCategory.RESTORATION).forGetter(AmberHourglassBookInfo::category),
                Codec.STRING.optionalFieldOf("group", "").forGetter(AmberHourglassBookInfo::group)
        ).apply(i, AmberHourglassBookInfo::new));
    }

    public record HourglassOutput(OutputEntry.BaseEntry output1, OutputEntry.BaseEntry output2, OutputEntry.BaseEntry output3) {
        public static final Codec<HourglassOutput> CODEC = RecordCodecBuilder.create(builder -> builder.group(
                OutputEntry.ENTRY_CODEC.fieldOf("output_1").forGetter(HourglassOutput::output1),
                OutputEntry.ENTRY_CODEC.fieldOf("output_2").forGetter(HourglassOutput::output2),
                OutputEntry.ENTRY_CODEC.fieldOf("output_3").forGetter(HourglassOutput::output3)
            ).apply(builder, HourglassOutput::new)
        );
        public static final StreamCodec<FriendlyByteBuf, HourglassOutput> STREAM_CODEC = AetherRecipeSerializer.stream(CODEC);
    }
}
