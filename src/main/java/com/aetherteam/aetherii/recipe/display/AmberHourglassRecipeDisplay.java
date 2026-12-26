package com.aetherteam.aetherii.recipe.display;

public record AmberHourglassRecipeDisplay(SlotDisplay ingredient, SlotDisplay fuel, SlotDisplay result1, SlotDisplay result2, SlotDisplay result3, SlotDisplay craftingStation, int duration, float experience) implements RecipeDisplay {}
