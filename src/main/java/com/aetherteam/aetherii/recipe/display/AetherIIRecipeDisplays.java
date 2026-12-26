package com.aetherteam.aetherii.recipe.display;

public enum AetherIIRecipeDisplays {
    AMBER_HOURGLASS(AmberHourglassRecipeDisplay.class),
    ALTAR(AltarRecipeDisplay.class),
    ALKAHEST_PURIFIER(AlkahestPurifierRecipeDisplay.class);

    public final Class<? extends RecipeDisplay> type;

    AetherIIRecipeDisplays(Class<? extends RecipeDisplay> type) {
        this.type = type;
    }
}
