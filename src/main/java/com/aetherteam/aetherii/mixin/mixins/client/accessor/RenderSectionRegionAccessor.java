package com.aetherteam.aetherii.mixin.mixins.client.accessor;

import net.minecraft.world.level.Level;
import net.minecraft.client.renderer.chunk.RenderChunkRegion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RenderChunkRegion.class)
public interface RenderSectionRegionAccessor {
    @Accessor("level")
    Level aether_ii$getLevel();
}
