package com.aetherteam.aetherii.recipe.recipes.item.special;

import com.aetherteam.aetherii.recipe.AetherRecipeSerializer;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

public record AetherCraftingDyeRecipe(CraftingBookCategory category, String group, Ingredient target,
                                      Ingredient dye, ItemStack result) implements CraftingRecipe {
    private static final MapCodec<AetherCraftingDyeRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            CraftingBookCategory.CODEC.optionalFieldOf("category", CraftingBookCategory.MISC).forGetter(AetherCraftingDyeRecipe::category),
            Codec.STRING.optionalFieldOf("group", "").forGetter(AetherCraftingDyeRecipe::group),
            Ingredient.CODEC_NONEMPTY.fieldOf("target").forGetter(AetherCraftingDyeRecipe::target),
            Ingredient.CODEC_NONEMPTY.fieldOf("dye").forGetter(AetherCraftingDyeRecipe::dye),
            ItemStack.CODEC.fieldOf("result").forGetter(AetherCraftingDyeRecipe::result)
    ).apply(i, AetherCraftingDyeRecipe::new));
    public static final RecipeSerializer<AetherCraftingDyeRecipe> SERIALIZER =
            new AetherRecipeSerializer<>(CODEC, ByteBufCodecs.fromCodecWithRegistries(CODEC.codec()));

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return findTarget(input) >= 0;
    }

    private int findTarget(CraftingInput input) {
        int slot = -1;
        boolean hasDye = false;
        for (int i = 0; i < input.size(); i++) {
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
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        int slot = findTarget(input);
        if (slot < 0) return ItemStack.EMPTY;
        ItemStack original = input.getItem(slot);
        ItemStack output = original.transmuteCopy(result.getItem(), result.getCount());
        output.applyComponents(result.getComponentsPatch());
        DyedItemColor previous = original.get(DataComponents.DYED_COLOR);
        int red = 0, green = 0, blue = 0, brightness = 0, count = 0;
        // 原有颜色作为一份染料参与混合，每个非空染料格只计一次。
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty() || (i == slot && previous == null)) continue;
            int color = i == slot ? previous.rgb() : ((DyeItem) stack.getItem()).getDyeColor().getTextureDiffuseColor();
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
        output.set(DataComponents.DYED_COLOR, new DyedItemColor(rgb, previous == null || previous.showInTooltip()));
        return output;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() { return NonNullList.of(Ingredient.EMPTY, target, dye); }
    @Override
    public String getGroup() { return group; }
    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) { return result.copy(); }
    @Override
    public boolean canCraftInDimensions(int width, int height) { return width * height >= 2; }
    @Override
    public RecipeSerializer<?> getSerializer() { return SERIALIZER; }
}
