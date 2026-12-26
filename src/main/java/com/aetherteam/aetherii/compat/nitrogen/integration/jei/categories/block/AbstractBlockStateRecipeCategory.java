package com.aetherteam.aetherii.compat.nitrogen.integration.jei.categories.block;

import com.aetherteam.aetherii.compat.nitrogen.integration.jei.BlockStateIngredientRenderer;
import com.aetherteam.aetherii.compat.nitrogen.recipe.BlockPropertyPair;
import com.aetherteam.aetherii.compat.nitrogen.recipe.BlockStateIngredient;
import com.aetherteam.aetherii.compat.nitrogen.recipe.BlockStateRecipeUtil;
import com.aetherteam.aetherii.compat.nitrogen.recipe.recipes.AbstractBlockStateRecipe;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IPlatformFluidHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import mezz.jei.api.recipe.RecipeType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractBlockStateRecipeCategory<T extends AbstractBlockStateRecipe> extends AbstractRecipeCategory<T> {
    protected final IPlatformFluidHelper<?> fluidHelper;

    public AbstractBlockStateRecipeCategory(RecipeType<T> recipeType, Component name, IDrawable icon, IPlatformFluidHelper<?> fluidHelper) {
        super(recipeType, name, icon, 84, 28);
        this.fluidHelper = fluidHelper;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, T recipe, IFocusGroup focusGroup) {
        BlockStateIngredient recipeIngredients = recipe.getIngredient();
        BlockPropertyPair recipeResult = recipe.getResult();
        BlockPropertyPair[] pairs = recipeIngredients.getPairs();
        if (pairs != null) {

            List<Object> inputIngredients = new ArrayList<>();
            for (BlockPropertyPair pair : pairs) {
                if (pair.block() instanceof LiquidBlock liquidBlock) {
                    inputIngredients.add(this.fluidHelper.create(liquidBlock.defaultBlockState().getFluidState().getType().builtInRegistryHolder(), 1000));
                } else {
                    inputIngredients.add(BlockStateIngredientRenderer.displayStack(pair));
                }
            }
            builder.addSlot(RecipeIngredientRole.INPUT, 8, 6).setStandardSlotBackground().addIngredientsUnsafe(inputIngredients).addRichTooltipCallback((recipeSlotView, tooltip) -> this.populateAdditionalInformation(recipe, tooltip))
                .setCustomRenderer(VanillaTypes.ITEM_STACK, new BlockStateIngredientRenderer(pairs));

            Object outputIngredient;
            if (recipeResult.block() instanceof LiquidBlock liquidBlock) {
                outputIngredient = this.fluidHelper.create(liquidBlock.defaultBlockState().getFluidState().getType().builtInRegistryHolder(), 1000);
            } else {
                outputIngredient = BlockStateIngredientRenderer.displayStack(recipeResult);
            }
            builder.addSlot(RecipeIngredientRole.OUTPUT, 60, 6).setStandardSlotBackground().addIngredientsUnsafe(List.of(outputIngredient))
                .setCustomRenderer(VanillaTypes.ITEM_STACK, new BlockStateIngredientRenderer(recipeResult));
        }
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, T recipe, IFocusGroup focuses) {
        builder.addRecipeArrowWidget().setPosition(30, 6);
    }

    protected void populateAdditionalInformation(T recipe, ITooltipBuilder tooltip) {
    }
}
