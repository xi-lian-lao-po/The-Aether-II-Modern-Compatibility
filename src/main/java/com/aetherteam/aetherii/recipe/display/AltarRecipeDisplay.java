package com.aetherteam.aetherii.recipe.display;

public record AltarRecipeDisplay(SlotDisplay ingredient, SlotDisplay fuel, SlotDisplay result, SlotDisplay craftingStation, int fuelCount, int duration, float experience) implements RecipeDisplay {}
