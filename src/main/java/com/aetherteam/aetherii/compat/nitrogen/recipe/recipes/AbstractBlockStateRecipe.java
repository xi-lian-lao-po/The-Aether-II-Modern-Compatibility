package com.aetherteam.aetherii.compat.nitrogen.recipe.recipes;

import com.aetherteam.aetherii.compat.nitrogen.recipe.BlockPropertyPair;
import com.aetherteam.aetherii.compat.nitrogen.recipe.BlockStateIngredient;
import com.aetherteam.aetherii.compat.nitrogen.recipe.BlockStateRecipeUtil;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.commands.CacheableFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

import java.util.Optional;

public abstract class AbstractBlockStateRecipe implements BlockStateRecipe {
    protected final RecipeType<? extends AbstractBlockStateRecipe> type;
    protected final BlockStateIngredient ingredient;
    protected final BlockPropertyPair result;
    protected final Optional<CacheableFunction> function;
    private final Optional<ResourceLocation> functionId;
    private String group = "";

    public AbstractBlockStateRecipe(RecipeType<? extends AbstractBlockStateRecipe> type, BlockStateIngredient ingredient, BlockPropertyPair result, Optional<ResourceLocation> functionId) {
        this.type = type;
        this.ingredient = ingredient;
        this.result = result;
        this.functionId = functionId;
        this.function = BlockStateRecipeUtil.buildFunction(this.functionId);
    }

    public boolean set(Level level, BlockPos pos, BlockState oldState) {
        if (this.matches(level, pos, oldState)) {
            BlockState newState = this.getResultState(oldState);
            level.setBlockAndUpdate(pos, newState);
            BlockStateRecipeUtil.executeFunction(level, pos, this.getFunction());
            return true;
        }
        return false;
    }

    public boolean matches(Level level, BlockPos pos, BlockState state) {
        return this.getIngredient().test(state);
    }

    @Override
    public BlockState getResultState(BlockState originalState) {
        BlockState resultState = this.getResult().block().withPropertiesOf(originalState);
        if (this.getResult().properties().isPresent()) {
            for (Property.Value<?> propertyEntry : this.getResult().properties().get()) {
                resultState = BlockStateRecipeUtil.setHelper(propertyEntry, resultState);
            }
        }
        return resultState;
    }

    @Override
    public RecipeType<? extends AbstractBlockStateRecipe> getType() {
        return this.type;
    }

    @Override
    public BlockStateIngredient getIngredient() {
        return this.ingredient;
    }

    @Override
    public BlockPropertyPair getResult() {
        return this.result;
    }

    @Override
    public Optional<CacheableFunction> getFunction() {
        return this.function;
    }

    @Override
    public Optional<ResourceLocation> getFunctionId() {
        return this.functionId;
    }

    @Override
    public boolean showNotification() {
        return false;
    }

    @Override
    public String getGroup() {
        return group;
    }

    public void setGroup(String group) {
        this.group = group;
    }

    public static <T extends AbstractBlockStateRecipe> MapCodec<T> codec(AbstractBlockStateRecipe.Factory<T> factory) {
        return RecordCodecBuilder.mapCodec(i -> i.group(
                BlockStateIngredient.CODEC.fieldOf("ingredient").forGetter(AbstractBlockStateRecipe::getIngredient),
                BlockPropertyPair.CODEC.fieldOf("result").forGetter(AbstractBlockStateRecipe::getResult),
                ResourceLocation.CODEC.optionalFieldOf("mcfunction").forGetter(AbstractBlockStateRecipe::getFunctionId),
                Codec.STRING.optionalFieldOf("group", "").forGetter(AbstractBlockStateRecipe::getGroup)
        ).apply(i, factory::createGrouped));
    }

    public static <T extends AbstractBlockStateRecipe> StreamCodec<RegistryFriendlyByteBuf, T> streamCodec(AbstractBlockStateRecipe.Factory<T> factory) {
        return StreamCodec.composite(
            BlockStateIngredient.CONTENTS_STREAM_CODEC, AbstractBlockStateRecipe::getIngredient,
            BlockPropertyPair.STREAM_CODEC, AbstractBlockStateRecipe::getResult,
            ByteBufCodecs.optional(ResourceLocation.STREAM_CODEC), AbstractBlockStateRecipe::getFunctionId,
            ByteBufCodecs.STRING_UTF8, AbstractBlockStateRecipe::getGroup,
            factory::createGrouped);
    }

    public interface Factory<T extends AbstractBlockStateRecipe> {
        T create(BlockStateIngredient ingredient, BlockPropertyPair result, Optional<ResourceLocation> functionId);

        default T createGrouped(BlockStateIngredient ingredient, BlockPropertyPair result, Optional<ResourceLocation> functionId, String group) {
            T recipe = create(ingredient, result, functionId);
            recipe.setGroup(group);
            return recipe;
        }
    }
}
