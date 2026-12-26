package com.aetherteam.aetherii.recipe.display;

import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public interface SlotDisplay {
    Stream<ItemStack> stacks();

    record Input(Ingredient ingredient) implements SlotDisplay {
        public Stream<ItemStack> stacks() { return Arrays.stream(ingredient.getItems()).map(ItemStack::copy); }
    }

    record TagSlotDisplay(TagKey<Item> tag) implements SlotDisplay {
        public Stream<ItemStack> stacks() { return new Input(Ingredient.of(tag)).stacks(); }
    }

    record ItemStackSlotDisplay(ItemStack stack) implements SlotDisplay {
        public Stream<ItemStack> stacks() { return Stream.of(stack.copy()); }
    }

    record ItemSlotDisplay(ItemLike item) implements SlotDisplay {
        public Stream<ItemStack> stacks() { return Stream.of(new ItemStack(item)); }
    }

    record Composite(List<? extends SlotDisplay> entries) implements SlotDisplay {
        public Stream<ItemStack> stacks() { return entries.stream().flatMap(SlotDisplay::stacks); }
    }
}
