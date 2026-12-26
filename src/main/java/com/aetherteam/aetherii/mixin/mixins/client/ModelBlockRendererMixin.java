package com.aetherteam.aetherii.mixin.mixins.client;

import com.aetherteam.aetherii.block.natural.AetherLeavesBlock;
import com.aetherteam.aetherii.client.renderer.AetherIIRenderers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ItemBlockRenderTypes.class)
public class ModelBlockRendererMixin {
    @Shadow private static boolean renderCutout;

    @Inject(method = "getRenderLayers", at = @At("HEAD"), cancellable = true)
    private static void renderLayers(BlockState state, CallbackInfoReturnable<ChunkRenderTypeSet> cir) {
        if (!renderCutout && state.getBlock() instanceof AetherLeavesBlock) {
            cir.setReturnValue(ChunkRenderTypeSet.of(RenderType.cutoutMipped()));
        } else if (!renderCutout && AetherIIRenderers.isFastBlock(state)) {
            cir.setReturnValue(ChunkRenderTypeSet.of(RenderType.solid()));
        }
    }
}
