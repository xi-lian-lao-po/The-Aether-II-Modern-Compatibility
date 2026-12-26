package com.aetherteam.aetherii.recipe.display;

public record AlkahestPurifierRecipeDisplay(SlotDisplay ingredient, SlotDisplay fuel, SlotDisplay result, SlotDisplay byproduct, SlotDisplay craftingStation, int alkahestUsage, int duration, float experience) implements RecipeDisplay {}
