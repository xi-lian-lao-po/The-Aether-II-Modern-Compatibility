package com.aetherteam.aetherii.mixin.mixins.client.sodium;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Invoker;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.model.quad.ModelQuad", remap = false)
public interface SodiumQuadAccessor {
    @Invoker("getY")
    float aether_ii$getY(int vertex);
}
