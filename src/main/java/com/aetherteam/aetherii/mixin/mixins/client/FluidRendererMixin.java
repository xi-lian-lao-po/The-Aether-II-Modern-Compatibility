package com.aetherteam.aetherii.mixin.mixins.client;

import com.aetherteam.aetherii.AetherIITags;
import com.aetherteam.aetherii.mixin.mixins.client.accessor.RenderSectionRegionAccessor;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.block.LiquidBlockRenderer;
import net.minecraft.client.renderer.chunk.RenderChunkRegion;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LiquidBlockRenderer.class)
public abstract class FluidRendererMixin {
    // Forge 1.20.1 补丁新增带 alpha 参数的 vertex 重载，在 SRG 运行时保持原方法名。
    @Shadow(remap = false)
    protected abstract void vertex(VertexConsumer consumer, double x, double y, double z,
                                   float r, float g, float b, float a, float u, float v, int light);

    @Redirect(method = "tesselate", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/block/LiquidBlockRenderer;vertex(Lcom/mojang/blaze3d/vertex/VertexConsumer;DDDFFFFFFI)V",
            remap = false))
    private void fadeVertex(LiquidBlockRenderer renderer, VertexConsumer vertices, double x, double y, double z,
                            float red, float green, float blue, float alpha, float u, float v, int light, BlockAndTintGetter level,
                            BlockPos pos, VertexConsumer out, BlockState state,
                            FluidState fluid) {
        int offset = pos.getY() - level.getMinBuildHeight();
        if (offset < 8 && level instanceof RenderChunkRegion region &&
                ((RenderSectionRegionAccessor) region).aether_ii$getLevel().getBiome(pos).is(AetherIITags.Biomes.THE_AETHER)) {
            alpha = (offset + (y - (pos.getY() & 15) > 0.005F ? 1 : 0)) / 8.0F;
        }
        this.vertex(vertices, x, y, z, red, green, blue, alpha, u, v, light);
    }
}
