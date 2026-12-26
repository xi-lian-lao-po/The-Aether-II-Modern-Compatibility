package com.aetherteam.aetherii.mixin.mixins.client.sodium;

import net.minecraft.core.SectionPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Invoker;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.world.cloned.ChunkRenderContext", remap = false)
public interface SodiumContextAccessor {
    @Invoker("getOrigin")
    SectionPos aether_ii$getOrigin();
}
