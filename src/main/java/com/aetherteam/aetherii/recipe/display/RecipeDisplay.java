package com.aetherteam.aetherii.recipe.display;

public interface RecipeDisplay {
    SlotDisplay ingredient();
    SlotDisplay fuel();
    SlotDisplay craftingStation();
    int duration();
    float experience();
}
