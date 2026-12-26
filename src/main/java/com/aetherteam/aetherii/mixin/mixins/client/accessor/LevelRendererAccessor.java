package com.aetherteam.aetherii.mixin.mixins.client.accessor;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.server.level.BlockDestructionProgress;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LevelRenderer.class)
public interface LevelRendererAccessor {
    @Accessor("renderBuffers")
    RenderBuffers aether_ii$getRenderBuffers();

    @Accessor("destroyingBlocks")
    Int2ObjectMap<BlockDestructionProgress> aether_ii$getDestroyingBlocks();
}
