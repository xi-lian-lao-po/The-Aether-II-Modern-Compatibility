package com.aetherteam.aetherii.item.equipment;

import net.neoforged.neoforge.common.SimpleTier;
import net.minecraft.world.item.crafting.Ingredient;

import com.aetherteam.aetherii.AetherIITags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Tier;

public class AetherIIToolMaterials {
    public static final Tier SKYROOT = new SimpleTier(BlockTags.INCORRECT_FOR_WOODEN_TOOL, 59, 2.0F, 0.0F, 15, () -> Ingredient.of(AetherIITags.Items.SKYROOT_REPAIRING));
    public static final Tier HOLYSTONE = new SimpleTier(BlockTags.INCORRECT_FOR_STONE_TOOL, 131, 4.0F, 1.0F, 5, () -> Ingredient.of(AetherIITags.Items.HOLYSTONE_REPAIRING));
    public static final Tier ZANITE = new SimpleTier(BlockTags.INCORRECT_FOR_IRON_TOOL, 250, 6.0F, 2.0F, 14, () -> Ingredient.of(AetherIITags.Items.ZANITE_REPAIRING));
    public static final Tier ARKENIUM = new SimpleTier(BlockTags.INCORRECT_FOR_IRON_TOOL, 1561, 6.0F, 2.0F, 14, () -> Ingredient.of(AetherIITags.Items.ARKENIUM_REPAIRING));
    public static final Tier GRAVITITE = new SimpleTier(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 1561, 8.0F, 3.0F, 10, () -> Ingredient.of(AetherIITags.Items.GRAVITITE_REPAIRING));

    public static final Tier HAMMER_OF_DEMOLITION = new SimpleTier(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 1561, 6.0F, 2.0F, 15, () -> Ingredient.of(AetherIITags.Items.HAMMER_OF_DEMOLITION_REPAIRING));
}