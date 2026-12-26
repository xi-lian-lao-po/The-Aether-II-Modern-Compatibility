package com.aetherteam.aetherii.recipe.display.slot;

import com.aetherteam.aetherii.data.resources.registries.AetherIIDataMaps;
import com.aetherteam.aetherii.recipe.display.SlotDisplay;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import java.util.stream.Stream;

public enum AmberFuel implements SlotDisplay {
    INSTANCE;

    @Override
    public Stream<ItemStack> stacks() {
        return BuiltInRegistries.ITEM.stream().filter(item -> AetherIIDataMaps.amberHourglassFuel(new ItemStack(item)) > 0)
                .map(ItemStack::new);
    }
}
