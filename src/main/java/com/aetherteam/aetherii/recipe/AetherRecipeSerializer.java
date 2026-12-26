package com.aetherteam.aetherii.recipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.google.gson.JsonObject;
import com.aetherteam.aetherii.compat.forge.CompatCodecs;
import net.minecraft.resources.ResourceLocation;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;

public record AetherRecipeSerializer<T extends Recipe<?>>(MapCodec<T> codec,
        StreamCodec<FriendlyByteBuf, T> streamCodec, java.util.function.BiFunction<T, ResourceLocation, T> bind) implements RecipeSerializer<T> {
    public static final Codec<Ingredient> INGREDIENT = net.minecraft.util.ExtraCodecs.JSON.xmap(Ingredient::fromJson, Ingredient::toJson);
    public static final Codec<ItemStack> STACK = net.minecraft.util.ExtraCodecs.JSON.xmap(
            value -> {
                JsonObject obj = value.getAsJsonObject();
                if (!obj.has("item") && obj.has("id")) {
                    obj = obj.deepCopy();
                    obj.add("item", obj.remove("id"));
                }
                return net.minecraftforge.common.crafting.CraftingHelper.getItemStack(obj, true);
            }, stack -> {
                JsonObject result = new JsonObject();
                result.addProperty("item", net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
                result.addProperty("count", stack.getCount());
                if (stack.hasTag()) result.addProperty("nbt", stack.getTag().toString());
                return result;
            });

    public static <V> StreamCodec<FriendlyByteBuf, V> stream(Codec<V> codec) {
        return StreamCodec.of((buf, value) -> buf.writeUtf(CompatCodecs.require(codec.encodeStart(JsonOps.INSTANCE, value)).toString(), 1048576),
                buf -> CompatCodecs.require(codec.parse(JsonOps.INSTANCE, com.google.gson.JsonParser.parseString(buf.readUtf(1048576)))));
    }

    @Override
    public T fromJson(ResourceLocation id, JsonObject root) {
        return bind.apply(CompatCodecs.require(codec.codec().parse(JsonOps.INSTANCE, root)), id);
    }
    @Override
    public T fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
        return bind.apply(streamCodec.decode(buffer), id);
    }
    @Override
    public void toNetwork(FriendlyByteBuf buffer, T value) {
        streamCodec.encode(buffer, value);
    }

    public static net.minecraft.data.recipes.FinishedRecipe finish(ResourceLocation id, Recipe<?> recipe,
            net.minecraft.advancements.Advancement.Builder advancement, ResourceLocation advancementId) {
        return new net.minecraft.data.recipes.FinishedRecipe() {
            @Override public ResourceLocation getId() { return id; }
            @Override public RecipeSerializer<?> getType() { return recipe.getSerializer(); }
            @Override public ResourceLocation getAdvancementId() { return advancementId; }
            @Override public JsonObject serializeAdvancement() {
                return advancement == null ? null : advancement.serializeToJson();
            }
            @Override @SuppressWarnings("unchecked")
            public void serializeRecipeData(JsonObject output) {
                var serializer = (AetherRecipeSerializer<Recipe<?>>) recipe.getSerializer();
                var root = CompatCodecs.require(serializer.codec().codec().encodeStart(JsonOps.INSTANCE, recipe)).getAsJsonObject();
                root.entrySet().forEach(entry -> output.add(entry.getKey(), entry.getValue()));
            }
        };
    }
}
