package com.aetherteam.aetherii.compat.nitrogen.recipe.builder;

import com.aetherteam.aetherii.compat.nitrogen.recipe.BlockPropertyPair;
import com.aetherteam.aetherii.compat.nitrogen.recipe.BlockStateIngredient;
import com.aetherteam.aetherii.compat.nitrogen.recipe.recipes.AbstractBlockStateRecipe;
import net.minecraft.advancements.*;
import net.minecraft.advancements.AdvancementRewards;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import static com.aetherteam.aetherii.compat.forge.CompatCodecs.require;
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.FinishedRecipe;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.Property;
import java.util.*;

public final class BlockStateRecipeBuilder implements RecipeBuilder {
    private final BlockPropertyPair result;
    private final BlockStateIngredient ingredient;
    private final AbstractBlockStateRecipe.Factory<?> factory;
    private final Map<String, CriterionTriggerInstance> criteria = new LinkedHashMap<>();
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

    @Override public BlockStateRecipeBuilder unlockedBy(String name, CriterionTriggerInstance criterion) {
        criteria.put(name, criterion);
        return this;
    }

    @Override public void save(Consumer<FinishedRecipe> output) {
        save(output, result.typeHolder().unwrapKey().orElseThrow().location());
    }

    @Override public void save(Consumer<FinishedRecipe> output, ResourceLocation id) {
        var recipe = factory.create(ingredient, result, function);
        recipe.setGroup(group);
        recipe.setId(id);
        var advancement = Advancement.Builder.recipeAdvancement().parent(ROOT_RECIPE_ADVANCEMENT)
                .addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(id))
                .rewards(AdvancementRewards.Builder.recipe(id)).requirements(RequirementsStrategy.OR);
        criteria.forEach(advancement::addCriterion);
        boolean locked = !criteria.isEmpty();
        output.accept(new FinishedRecipe() {
            public ResourceLocation getId() { return id; }
            public net.minecraft.world.item.crafting.RecipeSerializer<?> getType() { return recipe.getSerializer(); }
            public void serializeRecipeData(JsonObject json) {
                json.add("ingredient", require(BlockStateIngredient.CODEC.encodeStart(JsonOps.INSTANCE, recipe.getIngredient())));
                json.add("result", require(BlockPropertyPair.CODEC.codec().encodeStart(JsonOps.INSTANCE, recipe.getResult())));
                recipe.getFunctionId().ifPresent(key -> json.addProperty("mcfunction", key.toString()));
                if (!recipe.getGroup().isEmpty()) json.addProperty("group", recipe.getGroup());
            }
            public JsonObject serializeAdvancement() { return locked ? advancement.serializeToJson() : null; }
            public ResourceLocation getAdvancementId() { return id.withPrefix("recipes/block/"); }
        });
    }
}
