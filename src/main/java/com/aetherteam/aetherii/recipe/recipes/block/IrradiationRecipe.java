package com.aetherteam.aetherii.recipe.recipes.block;

import com.aetherteam.aetherii.recipe.recipes.AetherIIRecipeTypes;
import com.aetherteam.aetherii.compat.nitrogen.recipe.BlockPropertyPair;
import com.aetherteam.aetherii.compat.nitrogen.recipe.BlockStateIngredient;
import com.aetherteam.aetherii.compat.nitrogen.recipe.recipes.AbstractBlockStateRecipe;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import javax.annotation.Nullable;
import java.util.Optional;

public class IrradiationRecipe extends AbstractBlockStateRecipe implements MatchEventRecipe {
    public static final MapCodec<IrradiationRecipe> MAP_CODEC = AbstractBlockStateRecipe.codec(IrradiationRecipe::new);
    public static final StreamCodec<FriendlyByteBuf, IrradiationRecipe> STREAM_CODEC = AbstractBlockStateRecipe.streamCodec(IrradiationRecipe::new);
    public static final RecipeSerializer<IrradiationRecipe> SERIALIZER = AbstractBlockStateRecipe.serializer(IrradiationRecipe::new);

    public IrradiationRecipe(BlockStateIngredient ingredient, BlockPropertyPair result, Optional<ResourceLocation> function) {
        super(AetherIIRecipeTypes.DUST_IRRADIATION.get(), ingredient, result, function);
    }

    @Override
    public boolean matches(@Nullable Player player, Level level, BlockPos pos, @Nullable ItemStack stack, BlockState oldState, BlockState newState, RecipeType<?> recipeType) {
        return this.matches(level, pos, oldState) && MatchEventRecipe.super.matches(player, level, pos, stack, oldState, newState, recipeType);
    }

    @Override
    public RecipeSerializer<IrradiationRecipe> getSerializer() {
        return SERIALIZER;
    }
}
