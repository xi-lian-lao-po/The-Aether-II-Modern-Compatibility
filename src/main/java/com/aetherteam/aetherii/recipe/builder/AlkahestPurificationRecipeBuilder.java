package com.aetherteam.aetherii.recipe.builder;

import com.aetherteam.aetherii.recipe.book.AlkahestPurifierBookCategory;
import com.aetherteam.aetherii.recipe.recipes.OutputEntry;
import com.aetherteam.aetherii.recipe.recipes.item.AlkahestPurificationRecipe;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.crafting.Ingredient;
import javax.annotation.Nullable;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public class AlkahestPurificationRecipeBuilder implements RecipeBuilder {
    private final RecipeCategory category;
    private final AlkahestPurifierBookCategory bookCategory;
    private final OutputEntry.BaseEntry results;
    private final OutputEntry.BaseEntry byproducts;
    private final Ingredient ingredient;
    private final float experience;
    private final int alkahestUsage;
    private final int processingTime;
    private final Map<String, net.minecraft.advancements.CriterionTriggerInstance> criteria = new LinkedHashMap<>();
    @Nullable
    private String group;

    public AlkahestPurificationRecipeBuilder(RecipeCategory category, AlkahestPurifierBookCategory bookCategory, OutputEntry.BaseEntry results, OutputEntry.BaseEntry byproducts, Ingredient ingredient, float experience, int alkahestUsage, int processingTime) {
        this.category = category;
        this.bookCategory = bookCategory;
        this.results = results;
        this.byproducts = byproducts;
        this.ingredient = ingredient;
        this.experience = experience;
        this.alkahestUsage = alkahestUsage;
        this.processingTime = processingTime;
    }

    public static AlkahestPurificationRecipeBuilder recipe(Ingredient ingredient, RecipeCategory category, AlkahestPurifierBookCategory bookCategory, OutputEntry.BaseEntry results, OutputEntry.BaseEntry byproducts, float experience, int alkahestUsage, int processingTime) {
        return new AlkahestPurificationRecipeBuilder(category, bookCategory, results, byproducts, ingredient, experience, alkahestUsage, processingTime);
    }

    @Override
    public AlkahestPurificationRecipeBuilder unlockedBy(String name, net.minecraft.advancements.CriterionTriggerInstance criterion) {
        this.criteria.put(name, criterion);
        return this;
    }

    @Override
    public AlkahestPurificationRecipeBuilder group(@Nullable String group) {
        this.group = group;
        return this;
    }

    @Override
    public void save(java.util.function.Consumer<net.minecraft.data.recipes.FinishedRecipe> output, ResourceLocation id) {
        this.ensureValid(id);
        Advancement.Builder builder = Advancement.Builder.recipeAdvancement().parent(new ResourceLocation("recipes/root")).addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(id)).rewards(AdvancementRewards.Builder.recipe(id)).requirements(net.minecraft.advancements.RequirementsStrategy.OR);
        this.criteria.forEach(builder::addCriterion);
        AlkahestPurificationRecipe recipe = new AlkahestPurificationRecipe(true, new AlkahestPurificationRecipe.AlkahestPurifierBookInfo(this.bookCategory, Objects.requireNonNullElse(this.group, "")), this.ingredient, this.results, this.byproducts, this.experience, this.alkahestUsage, this.processingTime);
        output.accept(com.aetherteam.aetherii.recipe.AetherRecipeSerializer.finish(id, recipe, builder, id.withPrefix("recipes/" + this.category.getFolderName() + "/")));
    }

    private void ensureValid(ResourceLocation id) {
        if (this.criteria.isEmpty()) {
            throw new IllegalStateException("No way of obtaining recipe " + id);
        }
    }

    @Override
    public net.minecraft.world.item.Item getResult() {
        return this.results.process(RandomSource.create()).getItem();
    }
}
