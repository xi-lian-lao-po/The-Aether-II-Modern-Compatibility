package com.aetherteam.aetherii.compat.nitrogen.recipe.builder;

import com.aetherteam.aetherii.compat.nitrogen.recipe.BlockPropertyPair;
import com.aetherteam.aetherii.compat.nitrogen.recipe.BlockStateIngredient;
import com.aetherteam.aetherii.compat.nitrogen.recipe.recipes.AbstractBlockStateRecipe;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.Property;
import java.util.*;

public final class BlockStateRecipeBuilder implements RecipeBuilder {
    private final BlockPropertyPair result;
    private final BlockStateIngredient ingredient;
    private final AbstractBlockStateRecipe.Factory<?> factory;
    private final Map<String, Criterion<?>> criteria = new LinkedHashMap<>();
    private Optional<ResourceLocation> function = Optional.empty();
    private String group = "";

    public BlockStateRecipeBuilder(BlockPropertyPair result, BlockStateIngredient ingredient,
                                   AbstractBlockStateRecipe.Factory<?> factory) {
        this.result = result;
        this.ingredient = ingredient;
        this.factory = factory;
    }

    public static BlockStateRecipeBuilder recipe(BlockStateIngredient ingredient, Block result,
                                                  AbstractBlockStateRecipe.Factory<?> factory) {
        return recipe(ingredient, result, Optional.empty(), factory);
    }

    public static BlockStateRecipeBuilder recipe(BlockStateIngredient ingredient, Block result,
                                                  Optional<HashSet<Property.Value<?>>> properties,
                                                  AbstractBlockStateRecipe.Factory<?> factory) {
        return recipe(ingredient, BlockPropertyPair.of(result, properties), factory);
    }

    public static BlockStateRecipeBuilder recipe(BlockStateIngredient ingredient, BlockPropertyPair result,
                                                  AbstractBlockStateRecipe.Factory<?> factory) {
        return new BlockStateRecipeBuilder(result, ingredient, factory);
    }

    @Override public BlockStateRecipeBuilder group(String group) {
        this.group = Objects.requireNonNullElse(group, "");
        return this;
    }

    public BlockStateRecipeBuilder function(Optional<ResourceLocation> function) {
        this.function = function;
        return this;
    }

    public BlockPropertyPair getResultPair() { return result; }
    public BlockStateIngredient getIngredient() { return ingredient; }
    @Override public Item getResult() { return result.block().asItem(); }

    @Override public BlockStateRecipeBuilder unlockedBy(String name, Criterion<?> criterion) {
        criteria.put(name, criterion);
        return this;
    }

    @Override public void save(RecipeOutput output) {
        save(output, result.typeHolder().unwrapKey().orElseThrow().location());
    }

    @Override public void save(RecipeOutput output, ResourceLocation id) {
        var recipe = factory.create(ingredient, result, function);
        recipe.setGroup(group);
        if (criteria.isEmpty()) {
            output.accept(id, recipe, null);
            return;
        }
        var advancement = output.advancement().addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(id))
                .rewards(AdvancementRewards.Builder.recipe(id)).requirements(AdvancementRequirements.Strategy.OR);
        criteria.forEach(advancement::addCriterion);
        output.accept(id, recipe, advancement.build(id.withPrefix("recipes/block/")));
    }
}
