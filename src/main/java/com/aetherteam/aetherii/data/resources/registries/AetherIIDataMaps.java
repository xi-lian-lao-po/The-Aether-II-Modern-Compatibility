package com.aetherteam.aetherii.data.resources.registries;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;

public final class AetherIIDataMaps {
    public static int amberHourglassFuel(net.minecraft.world.item.ItemStack stack) {
        return com.aetherteam.aetherii.compat.forge.AetherIIDataMaps.amberHourglassFuel(stack);
    }
    public static java.util.Optional<Item> bucketReplacement(Item item) {
        return com.aetherteam.aetherii.compat.forge.AetherIIDataMaps.bucketReplacement(item);
    }
    public static java.util.Optional<net.minecraft.world.level.block.Block> infectedBlock(net.minecraft.world.level.block.Block block) {
        return com.aetherteam.aetherii.compat.forge.AetherIIDataMaps.infectedBlock(block);
    }
    public static int grassColor(net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome> biome, int fallback) {
        return com.aetherteam.aetherii.compat.forge.AetherIIDataMaps.grassColor(biome, fallback);
    }
}
