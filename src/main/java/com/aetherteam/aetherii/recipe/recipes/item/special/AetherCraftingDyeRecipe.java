package com.aetherteam.aetherii.recipe.recipes.item.special;

import net.minecraft.world.inventory.CraftingContainer;
import com.aetherteam.aetherii.recipe.AetherRecipeSerializer;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

public record AetherCraftingDyeRecipe(CraftingBookCategory category, String group, Ingredient target,
                                      Ingredient dye, ItemStack result, net.minecraft.resources.ResourceLocation getId) implements CraftingRecipe {
    private AetherCraftingDyeRecipe(CraftingBookCategory category, String group, Ingredient target, Ingredient dye, ItemStack result) {
        this(category, group, target, dye, result, null);
    }
    private static final MapCodec<AetherCraftingDyeRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            CraftingBookCategory.CODEC.optionalFieldOf("category", CraftingBookCategory.MISC).forGetter(AetherCraftingDyeRecipe::category),
            Codec.STRING.optionalFieldOf("group", "").forGetter(AetherCraftingDyeRecipe::group),
            AetherRecipeSerializer.INGREDIENT.fieldOf("target").forGetter(AetherCraftingDyeRecipe::target),
            AetherRecipeSerializer.INGREDIENT.fieldOf("dye").forGetter(AetherCraftingDyeRecipe::dye),
            AetherRecipeSerializer.STACK.fieldOf("result").forGetter(AetherCraftingDyeRecipe::result)
    ).apply(i, AetherCraftingDyeRecipe::new));
    public static final RecipeSerializer<AetherCraftingDyeRecipe> SERIALIZER =
            new AetherRecipeSerializer<>(CODEC, AetherRecipeSerializer.stream(CODEC.codec()), (r, id) -> new AetherCraftingDyeRecipe(r.category, r.group, r.target, r.dye, r.result, id));

    @Override
    public boolean matches(CraftingContainer input, Level level) {
        return findTarget(input) >= 0;
    }

    private int findTarget(CraftingContainer input) {
        int slot = -1;
        boolean hasDye = false;
        for (int i = 0; i < input.getContainerSize(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) continue;
            if (target.test(stack)) {
                if (slot >= 0) return -1;
                slot = i;
            } else if (stack.getItem() instanceof DyeItem && dye.test(stack)) {
                hasDye = true;
            } else {
                return -1;
            }
        }
        return hasDye ? slot : -1;
    }

    @Override
    public ItemStack assemble(CraftingContainer input, net.minecraft.core.RegistryAccess registries) {
        int slot = findTarget(input);
        if (slot < 0) return ItemStack.EMPTY;
        ItemStack original = input.getItem(slot);
        ItemStack output = result.copy();
        if (original.hasTag()) {
            var tag = original.getTag().copy();
            if (output.hasTag()) tag.merge(output.getTag());
            output.setTag(tag);
        }
        var display = original.getTagElement("display");
        Integer previous = display != null && display.contains("color", 99) ? display.getInt("color") : null;
        int red = 0, green = 0, blue = 0, brightness = 0, count = 0;
        // 原有颜色作为一份染料参与混合，每个非空染料格只计一次。
        for (int i = 0; i < input.getContainerSize(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty() || (i == slot && previous == null)) continue;
            int color;
            if (i == slot) {
                color = previous;
            } else {
                float[] channels = ((DyeItem) stack.getItem()).getDyeColor().getTextureDiffuseColors();
                color = Math.round(channels[0] * 255) << 16 | Math.round(channels[1] * 255) << 8 | Math.round(channels[2] * 255);
            }
            int r = color >> 16 & 255, g = color >> 8 & 255, b = color & 255;
            red += r;
            green += g;
            blue += b;
            brightness += Math.max(r, Math.max(g, b));
            count++;
        }
        // 与原版一致，先对各通道做整数平均，再按平均亮度恢复饱和度。
        red /= count;
        green /= count;
        blue /= count;
        float average = (float) brightness / count;
        float peak = Math.max(red, Math.max(green, blue));
        int rgb = peak == 0 ? 0 : (int) (red * average / peak) << 16
                | (int) (green * average / peak) << 8 | (int) (blue * average / peak);
        var components = new net.minecraft.nbt.CompoundTag();
        components.putInt("minecraft:dyed_color", rgb);
        output.getOrCreateTag().merge(com.aetherteam.aetherii.compat.forge.ItemComponentsCompat.toTag(components));
        return output;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() { return NonNullList.of(Ingredient.EMPTY, target, dye); }
    @Override
    public String getGroup() { return group; }
    @Override
    public ItemStack getResultItem(net.minecraft.core.RegistryAccess registries) { return result.copy(); }
    @Override
    public boolean canCraftInDimensions(int width, int height) { return width * height >= 2; }
    @Override
    public RecipeSerializer<?> getSerializer() { return SERIALIZER; }
}
