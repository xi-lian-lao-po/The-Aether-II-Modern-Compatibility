package com.aetherteam.aetherii.mixin.mixins.client.sodium;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Invoker;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.world.cloned.ChunkRenderContext", remap = false)
public interface SodiumContextAccessor {
    @Invoker("getOrigin")
    net.minecraft.core.SectionPos aether_ii$getOrigin();
}
