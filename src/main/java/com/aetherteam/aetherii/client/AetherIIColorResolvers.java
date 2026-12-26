package com.aetherteam.aetherii.client;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.block.AetherIIBlocks;
import com.aetherteam.aetherii.block.natural.IrradiatedLeavesBlock;
import com.aetherteam.aetherii.client.event.hooks.BiomeHooks;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

import java.awt.*;
import java.util.List;

public class AetherIIColorResolvers {
    public static final int AETHER_GRASS_COLOR = 0xb5ffd0;
    public static final int AETHER_TALL_GRASS_COLOR = 0xb5ffd0;

    public static final ColorResolver GRASS_COLORS = BiomeHooks::getColor;

    public static void registerColorResolvers(RegisterColorHandlersEvent.ColorResolvers event) {
        event.register(GRASS_COLORS);
    }

    public static void registerBlockColor(RegisterColorHandlersEvent.Block event) {
        event.register(colors(irradiatedLeaves()),
                AetherIIBlocks.IRRADIATED_SKYROOT_LEAVES.get(),
                AetherIIBlocks.IRRADIATED_SKYPLANE_LEAVES.get(),
                AetherIIBlocks.IRRADIATED_SKYBIRCH_LEAVES.get(),
                AetherIIBlocks.IRRADIATED_SKYPINE_LEAVES.get(),
                AetherIIBlocks.IRRADIATED_WISPROOT_LEAVES.get(),
                AetherIIBlocks.IRRADIATED_WISPTOP_LEAVES.get(),
                AetherIIBlocks.IRRADIATED_GREATROOT_LEAVES.get(),
                AetherIIBlocks.IRRADIATED_GREATOAK_LEAVES.get(),
                AetherIIBlocks.IRRADIATED_GREATBOA_LEAVES.get());

        event.register(colors(
                grassBlockColor(0, AETHER_GRASS_COLOR, 5.0F, 6.0F),
                grassBlockColor(1, AETHER_GRASS_COLOR, 5.0F, 6.0F),
                grassBlockColor(2, AETHER_GRASS_COLOR, 5.0F, 6.0F)
        ), AetherIIBlocks.AETHER_GRASS_BLOCK.get());

        event.register(colors(
                grassColor(0, AETHER_TALL_GRASS_COLOR, 5.0F, 6.0F),
                grassColor(1, AETHER_TALL_GRASS_COLOR, 5.0F, 6.0F),
                grassColor(2, AETHER_TALL_GRASS_COLOR, 5.0F, 6.0F)
        ), AetherIIBlocks.SHORT_AETHER_GRASS.get(), AetherIIBlocks.MEDIUM_AETHER_GRASS.get(), AetherIIBlocks.TALL_AETHER_GRASS.get());

        event.register(colors(
                fernColor(AETHER_TALL_GRASS_COLOR)
        ), AetherIIBlocks.AETHER_FERN.get(), AetherIIBlocks.POTTED_AETHER_FERN.get());
    }

    private interface BlockTintSource {
        int color(BlockState state);
        int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos);

        default int colorAsTerrainParticle(BlockState state, BlockAndTintGetter level, BlockPos pos) {
            return colorInWorld(state, level, pos);
        }
    }

    private static BlockColor colors(BlockTintSource... sources) {
        return (state, level, pos, index) -> {
            if (index < 0) return sources[0].colorAsTerrainParticle(state, level, pos);
            if (index >= sources.length) return -1;
            return level == null || pos == null ? sources[index].color(state) : sources[index].colorInWorld(state, level, pos);
        };
    }

    public static BlockTintSource irradiatedLeaves() {
        return new BlockTintSource() {
            private static final int BOTTOM_COLOR = 0xFFF68D;
            private static final int TOP_COLOR = 0xFFFFFF;

            public int color(BlockState state) {
                float shade = state.getValue(IrradiatedLeavesBlock.SHADE);
                float shadeMax = 7.0F;

                Color bottom = new Color(BOTTOM_COLOR);
                Color top = new Color(TOP_COLOR);

                int resultRed = bottom.getRed() + (int) ((shade / shadeMax) * (top.getRed() - bottom.getRed()));
                int resultGreen = bottom.getGreen() + (int) ((shade / shadeMax) * (top.getGreen() - bottom.getGreen()));
                int resultBlue = bottom.getBlue() + (int) ((shade / shadeMax) * (top.getBlue() - bottom.getBlue()));

                return new Color(resultRed, resultGreen, resultBlue).getRGB();
            }

            public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
                return this.color(state);
            }
        };
    }

    public static BlockTintSource grassBlockColor(int tintIndex, int defaultColor, float darkSaturationOffset, float lightSaturationOffset) {
        return new BlockTintSource() {
            public int color(BlockState state) {
                return createTriTintGrassColor(tintIndex, defaultColor, darkSaturationOffset, lightSaturationOffset);
            }

            public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
                return createTriTintGrassColor(tintIndex, getAverageColor(level, pos, GRASS_COLORS, defaultColor), darkSaturationOffset, lightSaturationOffset);
            }

            @Override
            public int colorAsTerrainParticle(BlockState state, BlockAndTintGetter level, BlockPos pos) {
                return -1;
            }
        };
    }

    public static BlockTintSource grassColor(int tintIndex, int defaultColor, float darkSaturationOffset, float lightSaturationOffset) {
        return new BlockTintSource() {
            public int color(BlockState state) {
                return createTriTintGrassColor(tintIndex, defaultColor, darkSaturationOffset, lightSaturationOffset);
            }

            public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
                return createTriTintGrassColor(tintIndex, getAverageColor(level, pos, GRASS_COLORS, defaultColor), darkSaturationOffset, lightSaturationOffset);
            }

            @Override
            public int colorAsTerrainParticle(BlockState state, BlockAndTintGetter level, BlockPos pos) {
                return BlockTintSource.super.colorAsTerrainParticle(state, level, pos);
            }
        };
    }

    public static BlockTintSource fernColor(int defaultColor) {
        return new BlockTintSource() {
            public int color(BlockState state) {
                return defaultColor;
            }

            public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
                return getAverageColor(level, pos, GRASS_COLORS, defaultColor);
            }
        };
    }

    public static int createTriTintGrassColor(int tintIndex, int defaultColor, float darkSaturationOffset, float lightSaturationOffset) {
        Color midColor = new Color(defaultColor);

        float[] hsb = Color.RGBtoHSB(midColor.getRed(), midColor.getGreen(), midColor.getBlue(), null);
        float hue = hsb[0];
        float saturation = hsb[1];
        float brightness = hsb[2];

        Color darkColor = Color.getHSBColor(hue, saturation + (darkSaturationOffset / 100.0F), brightness);
        Color lightColor = Color.getHSBColor(hue, saturation - (lightSaturationOffset / 100.0F), brightness);

        switch (tintIndex) {
            case 0 -> {
                return darkColor.getRGB();
            }
            case 1 -> {
                return midColor.getRGB();
            }
            case 2 -> {
                return lightColor.getRGB();
            }
            default -> {
                return defaultColor;
            }
        }
    }

    private static int getAverageColor(BlockAndTintGetter level, BlockPos blockPos, ColorResolver colorResolver, int defaultColor) {
        if (level != null && blockPos != null) {
            try {
                return level.getBlockTint(blockPos, colorResolver);
            } catch (Exception e) {
                AetherII.LOGGER.error("Failed to get Aether Grass color, this is not intended! Ignoring exception and using default color", e);
            }
        }
        return defaultColor;
    }

    public static final class ARGB {
        public static int red(int c) { return (c >> 16) & 255; }
        public static int green(int c) { return (c >> 8) & 255; }
        public static int blue(int c) { return c & 255; }
        public static float redFloat(int c) { return red(c) / 255F; }
        public static float greenFloat(int c) { return green(c) / 255F; }
        public static float blueFloat(int c) { return blue(c) / 255F; }
        public static float alphaFloat(int c) { return (c >>> 24) / 255F; }
        public static int opaque(int c) { return c | 0xff000000; }
        public static int multiply(int a, int b) { return net.minecraft.util.FastColor.ARGB32.multiply(a, b); }
        public static int srgbLerp(float f, int a, int b) { return net.minecraft.util.FastColor.ARGB32.lerp(f, a, b); }
        public static int white(float a) { return colorFromFloat(a, 1, 1, 1); }
        public static int colorFromFloat(float a, float r, float g, float b) {
            return net.minecraft.util.FastColor.ARGB32.colorFromFloat(a, r, g, b);
        }
        public static int scaleRGB(int c, float f) { return scaleRGB(c, f, f, f); }
        public static int scaleRGB(int c, float r, float g, float b) {
            return colorFromFloat(alphaFloat(c), redFloat(c) * r, greenFloat(c) * g, blueFloat(c) * b);
        }
        public static org.joml.Vector3f vector3fFromRGB24(int c) {
            return new org.joml.Vector3f(redFloat(c), greenFloat(c), blueFloat(c));
        }
        public static void tint(net.minecraft.client.gui.GuiGraphics graphics, int c) {
            graphics.setColor(redFloat(c), greenFloat(c), blueFloat(c), alphaFloat(c));
        }
    }
}
