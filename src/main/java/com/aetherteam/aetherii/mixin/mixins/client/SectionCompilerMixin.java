package com.aetherteam.aetherii.mixin.mixins.client;

import com.aetherteam.aetherii.block.AetherIIBlocks;
import com.aetherteam.aetherii.block.natural.AetherGrassBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "net.minecraft.client.renderer.chunk.ChunkRenderDispatcher$RenderChunk$RebuildTask")
public class SectionCompilerMixin {
    @Redirect(method = "compile",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/block/BlockRenderDispatcher;renderBatched(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/BlockAndTintGetter;Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;ZLnet/minecraft/util/RandomSource;Lnet/minecraftforge/client/model/data/ModelData;Lnet/minecraft/client/renderer/RenderType;)V", remap = false))
    private void renderSnow(BlockRenderDispatcher renderer, BlockState state, BlockPos pos, BlockAndTintGetter level,
                            PoseStack pose, VertexConsumer vertices, boolean cull, RandomSource random, ModelData data,
                            RenderType layer) {
        renderer.renderBatched(state, pos, level, pose, vertices, cull, random, data, layer);
        if (AetherGrassBlock.plantIsSnowed(state)) {
            BlockState snow = AetherIIBlocks.ARCTIC_SNOW.get().defaultBlockState();
            renderer.renderBatched(snow, pos, level, pose, vertices, cull, random, ModelData.EMPTY, null);
        }
    }
}
