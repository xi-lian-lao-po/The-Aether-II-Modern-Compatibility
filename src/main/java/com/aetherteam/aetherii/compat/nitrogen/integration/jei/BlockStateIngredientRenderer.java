package com.aetherteam.aetherii.compat.nitrogen.integration.jei;

import com.aetherteam.aetherii.compat.nitrogen.recipe.BlockPropertyPair;
import com.aetherteam.aetherii.compat.nitrogen.recipe.BlockStateRecipeUtil;
import com.mojang.math.Axis;
import java.util.*;
import mezz.jei.api.ingredients.IIngredientRenderer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;

public record BlockStateIngredientRenderer(BlockPropertyPair... pairs) implements IIngredientRenderer<ItemStack> {
    private static BlockState state(BlockPropertyPair pair) {
        var state = pair.block().defaultBlockState();
        if (pair.properties().isPresent())
            for (var value : pair.properties().get()) state = BlockStateRecipeUtil.setHelper(value, state);
        return state;
    }

    public static ItemStack displayStack(BlockPropertyPair pair) {
        var level = Minecraft.getInstance().level;
        var stack = level == null ? new ItemStack(pair.block()) : pair.block().getCloneItemStack(level, BlockPos.ZERO, state(pair));
        return stack.isEmpty() ? new ItemStack(Blocks.STONE) : stack;
    }

    private BlockPropertyPair match(ItemStack stack) {
        for (var pair : pairs) {
            if (!(pair.block() instanceof LiquidBlock) && displayStack(pair).getItem() == stack.getItem()) return pair;
        }
        throw new IllegalArgumentException("Unknown JEI block ingredient: " + stack);
    }

    @Override
    public void render(GuiGraphics graphics, ItemStack stack) {
        var pose = graphics.pose();
        pose.pushPose();
        try {
            pose.translate(8, 8, 150);
            pose.scale(10, -10, 10);
            pose.mulPose(Axis.XP.rotationDegrees(30));
            pose.mulPose(Axis.YP.rotationDegrees(225));
            pose.translate(-0.5, -0.5, -0.5);
            Minecraft.getInstance().getBlockRenderer().renderSingleBlock(state(match(stack)), pose,
                    graphics.bufferSource(), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            graphics.flush();
        } finally {
            pose.popPose();
        }
    }

    // 当前接口仍要求实现双参数方法，带玩家上下文的重载由此共用展示逻辑。
    @Override
    @SuppressWarnings("removal")
    public List<Component> getTooltip(ItemStack stack, TooltipFlag flag) {
        return tooltip(stack, Minecraft.getInstance().player, flag);
    }

    @Override
    public List<Component> getTooltip(ItemStack stack, Item.TooltipContext context,
                                      net.minecraft.world.entity.player.Player player, TooltipFlag flag) {
        return tooltip(stack, player, flag);
    }

    private List<Component> tooltip(ItemStack stack, net.minecraft.world.entity.player.Player player, TooltipFlag flag) {
        var pair = match(stack);
        var lines = new ArrayList<Component>();
        lines.add(Component.empty().append(pair.block().getName()).withStyle(stack.getRarity().getStyleModifier()));
        if (flag.isAdvanced()) lines.add(Component.literal(BuiltInRegistries.BLOCK.getKey(pair.block()).toString())
                .withStyle(ChatFormatting.DARK_GRAY));
        if (player != null && !stack.getItem().isEnabled(player.level().enabledFeatures()))
            lines.add(Component.translatable("item.disabled").withStyle(ChatFormatting.RED));
        pair.properties().filter(values -> !values.isEmpty()).ifPresent(values -> {
            lines.add(Component.translatableWithFallback("gui.aether_ii.jei.properties.tooltip", "Properties").withStyle(ChatFormatting.GRAY));
            for (var entry : values) lines.add(Component.literal(entry.property().getName() + ": "
                    + BlockStateRecipeUtil.getName(entry.property(), entry.value())).withStyle(ChatFormatting.DARK_GRAY));
        });
        return lines;
    }
}
