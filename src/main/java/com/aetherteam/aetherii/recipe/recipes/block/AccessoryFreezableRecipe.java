package com.aetherteam.aetherii.recipe.recipes.block;

import com.aetherteam.aetherii.recipe.recipes.AetherIIRecipeTypes;
import com.aetherteam.aetherii.compat.nitrogen.recipe.BlockPropertyPair;
import com.aetherteam.aetherii.compat.nitrogen.recipe.BlockStateIngredient;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.biome.Biome;
import java.util.Optional;

public class AccessoryFreezableRecipe extends AbstractBiomeParameterRecipe {
    public static final MapCodec<AccessoryFreezableRecipe> MAP_CODEC = AbstractBiomeParameterRecipe.biomeCodec(AccessoryFreezableRecipe::new);
    public static final StreamCodec<FriendlyByteBuf, AccessoryFreezableRecipe> STREAM_CODEC = AbstractBiomeParameterRecipe.biomeStreamCodec(AccessoryFreezableRecipe::new);
    public static final RecipeSerializer<AccessoryFreezableRecipe> SERIALIZER = new com.aetherteam.aetherii.recipe.AetherRecipeSerializer<>(MAP_CODEC, STREAM_CODEC, (recipe, id) -> { recipe.setId(id); return recipe; });

    public AccessoryFreezableRecipe(Optional<Either<ResourceKey<Biome>, TagKey<Biome>>> biome, BlockStateIngredient ingredient, BlockPropertyPair result, Optional<ResourceLocation> function) {
        super(AetherIIRecipeTypes.ACCESSORY_FREEZABLE.get(), biome, ingredient, result, function);
    }

    public AccessoryFreezableRecipe(BlockStateIngredient ingredient, BlockPropertyPair result, Optional<ResourceLocation> function) {
        this(Optional.empty(), ingredient, result, function);
    }

    @Override
    public RecipeSerializer<AccessoryFreezableRecipe> getSerializer() {
        return SERIALIZER;
    }
}
