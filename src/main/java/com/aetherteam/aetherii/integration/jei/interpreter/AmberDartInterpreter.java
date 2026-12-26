package com.aetherteam.aetherii.integration.jei.interpreter;

import com.aetherteam.aetherii.effect.buildup.EffectBuildupPresets;
import com.aetherteam.aetherii.item.ItemDefaults;
import com.aetherteam.aetherii.item.components.BuildupContents;
import mezz.jei.api.ingredients.subtypes.IIngredientSubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import net.minecraft.world.item.ItemStack;

public class AmberDartInterpreter implements IIngredientSubtypeInterpreter<ItemStack> {
    private Object getSubtypeData(ItemStack stack, UidContext context) {
        return ItemDefaults.getOrDefault(stack, ItemDefaults.BUILDUP_CONTENTS, new BuildupContents(EffectBuildupPresets.VULNERABILITY));
    }

    @Override
    public String apply(ItemStack stack, UidContext context) {
        return String.valueOf(getSubtypeData(stack, context));
    }
}
