package com.aetherteam.aetherii.recipe.builder;

import com.aetherteam.aetherii.recipe.book.AltarBookCategory;
import com.aetherteam.aetherii.recipe.recipes.item.AltarEnchantingRecipe;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import javax.annotation.Nullable;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public class AltarEnchantingRecipeBuilder implements RecipeBuilder {
    private final RecipeCategory category;
    private final AltarBookCategory bookCategory;
    private final ItemStack result;
    private final Ingredient ingredient;
    private final float experience;
    private final int fuelCount;
    private final int processingTime;
    private final Map<String, net.minecraft.advancements.CriterionTriggerInstance> criteria = new LinkedHashMap<>();
    @Nullable
    private String group;

    public AltarEnchantingRecipeBuilder(RecipeCategory category, AltarBookCategory bookCategory, ItemStack result, Ingredient ingredient, float experience, int fuelCount, int processingTime) {
        this.category = category;
        this.bookCategory = bookCategory;
        this.result = result;
        this.ingredient = ingredient;
        this.experience = experience;
        this.fuelCount = fuelCount;
        this.processingTime = processingTime;
    }

    public static AltarEnchantingRecipeBuilder enchanting(Ingredient ingredient, RecipeCategory category, AltarBookCategory bookCategory, ItemStack result, float experience, int fuelCount, int processingTime) {
        return new AltarEnchantingRecipeBuilder(category, bookCategory, result, ingredient, experience, fuelCount, processingTime);
    }

    @Override
    public AltarEnchantingRecipeBuilder unlockedBy(String name, net.minecraft.advancements.CriterionTriggerInstance criterion) {
        this.criteria.put(name, criterion);
        return this;
    }

    @Override
    public AltarEnchantingRecipeBuilder group(@Nullable String group) {
        this.group = group;
        return this;
    }

    @Override
    public void save(java.util.function.Consumer<net.minecraft.data.recipes.FinishedRecipe> recipeOutput, String id) {
        RecipeBuilder.super.save(recipeOutput, id);
    }

    @Override
    public void save(java.util.function.Consumer<net.minecraft.data.recipes.FinishedRecipe> output, ResourceLocation id) {
        this.ensureValid(id);
        Advancement.Builder builder = Advancement.Builder.recipeAdvancement().parent(new ResourceLocation("recipes/root")).addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(id)).rewards(AdvancementRewards.Builder.recipe(id)).requirements(net.minecraft.advancements.RequirementsStrategy.OR);
        this.criteria.forEach(builder::addCriterion);
        AltarEnchantingRecipe recipe = new AltarEnchantingRecipe(true, new AltarEnchantingRecipe.AltarBookInfo(this.bookCategory, Objects.requireNonNullElse(this.group, "")), this.ingredient, this.result, this.experience, this.fuelCount, this.processingTime);
        output.accept(com.aetherteam.aetherii.recipe.AetherRecipeSerializer.finish(id, recipe, builder, id.withPrefix("recipes/" + this.category.getFolderName() + "/")));
    }

    private void ensureValid(ResourceLocation id) {
        if (this.criteria.isEmpty()) {
            throw new IllegalStateException("No way of obtaining recipe " + id);
        }
    }

    @Override
    public net.minecraft.world.item.Item getResult() {
        return this.result.getItem();
    }
}
