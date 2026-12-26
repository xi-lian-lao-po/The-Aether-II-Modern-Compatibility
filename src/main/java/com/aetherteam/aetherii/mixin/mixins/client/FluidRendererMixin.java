package com.aetherteam.aetherii.mixin.mixins.client;

import com.aetherteam.aetherii.AetherIITags;
import com.aetherteam.aetherii.mixin.mixins.client.accessor.RenderSectionRegionAccessor;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.chunk.RenderChunkRegion;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import org.spongepowered.asm.mixin.injection.At;
import net.minecraft.client.renderer.block.LiquidBlockRenderer;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(LiquidBlockRenderer.class)
public class FluidRendererMixin {
    @WrapOperation(method = "tesselate", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/block/LiquidBlockRenderer;vertex(Lcom/mojang/blaze3d/vertex/VertexConsumer;FFFFFFFFFI)V"))
    private void fadeVertex(LiquidBlockRenderer renderer, VertexConsumer vertices, float x, float y, float z,
                            float red, float green, float blue, float alpha, float u, float v, int light,
                            Operation<Void> original, @Local(argsOnly = true) BlockAndTintGetter level,
                            @Local(argsOnly = true) BlockPos pos) {
        int offset = pos.getY() - level.getMinBuildHeight();
        if (offset < 8 && level instanceof RenderChunkRegion region &&
                ((RenderSectionRegionAccessor) region).aether_ii$getLevel().getBiome(pos).is(AetherIITags.Biomes.THE_AETHER)) {
            alpha = (offset + (y - (pos.getY() & 15) > 0.005F ? 1 : 0)) / 8.0F;
        }
        original.call(renderer, vertices, x, y, z, red, green, blue, alpha, u, v, light);
    }
}
