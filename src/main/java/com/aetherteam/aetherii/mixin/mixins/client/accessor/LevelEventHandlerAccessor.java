package com.aetherteam.aetherii.mixin.mixins.client.accessor;

import java.util.Map;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LevelRenderer.class)
public interface LevelEventHandlerAccessor {
    @Accessor("playingRecords")
    Map<BlockPos, SoundInstance> aether_ii$getPlayingJukeboxSongs();
}
