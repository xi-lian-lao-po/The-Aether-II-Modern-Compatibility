package com.aetherteam.aetherii.mixin.mixins.client.sodium;

import com.aetherteam.aetherii.AetherIITags;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.Holder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@org.spongepowered.asm.mixin.Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.world.biome.LevelBiomeSlice", remap = false)
public class LevelBiomeSliceMixin {
    @com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation(method = "copyBiomeData(Lnet/minecraft/world/level/Level;Lnet/caffeinemc/mods/sodium/client/world/cloned/ChunkRenderContext;)V",
            at = @At(value = "INVOKE", target = "Lnet/caffeinemc/mods/sodium/client/world/biome/LevelBiomeSlice;copySectionBiomeData(Lnet/caffeinemc/mods/sodium/client/world/cloned/ChunkRenderContext;IIILnet/minecraft/core/Holder;)V"))
    private void aetherii$protectBoundarySections(@org.spongepowered.asm.mixin.injection.Coerce Object instance,
            @org.spongepowered.asm.mixin.injection.Coerce Object context, int x, int y, int z, Holder<Biome> defaultBiome,
            com.llamalad7.mixinextras.injector.wrapoperation.Operation<Void> original, @Local(argsOnly = true) Level level) {
        if (defaultBiome.is(AetherIITags.Biomes.THE_AETHER)) {
            var origin = ((SodiumContextAccessor) context).aether_ii$getOrigin();
            if (origin.getY() - 1 + y < level.getMinSection()) {
                defaultBiome = level.getBiome(origin.center());
            }
        }
        original.call(instance, context, x, y, z, defaultBiome);
    }
}
