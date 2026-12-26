package com.aetherteam.aetherii.mixin.mixins.client.sodium;

import com.aetherteam.aetherii.AetherIITags;
import net.minecraft.core.Holder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.world.biome.LevelBiomeSlice", remap = false)
public abstract class LevelBiomeSliceMixin {
    @Unique private Level aetherII$source;

    @Shadow(remap = false)
    protected abstract void copySectionBiomeData(@Coerce Object context, int x, int y, int z, Holder<Biome> defaultBiome);

    @Inject(method = "copyBiomeData", at = @At("HEAD"), remap = false)
    private void aetherII$begin(Level source, @Coerce Object context, CallbackInfo ci) {
        this.aetherII$source = source;
    }

    @Inject(method = "copyBiomeData", at = @At("RETURN"), remap = false)
    private void aetherII$end(CallbackInfo ci) {
        this.aetherII$source = null;
    }

    // 避免使用 @ModifyArgs 触发 Forge 1.20.1 模块类加载器缺失 Args$N 合成类的问题。
    @Redirect(method = "copyBiomeData(Lnet/minecraft/world/level/Level;Lnet/caffeinemc/mods/sodium/client/world/cloned/ChunkRenderContext;)V",
            at = @At(value = "INVOKE", target = "Lnet/caffeinemc/mods/sodium/client/world/biome/LevelBiomeSlice;copySectionBiomeData(Lnet/caffeinemc/mods/sodium/client/world/cloned/ChunkRenderContext;IIILnet/minecraft/core/Holder;)V"),
            remap = false)
    private void aetherii$protectBoundarySections(@Coerce Object instance, @Coerce Object context, int x, int y, int z, Holder<Biome> defaultBiome) {
        Level level = this.aetherII$source;
        if (level != null && defaultBiome.is(AetherIITags.Biomes.THE_AETHER)) {
            var origin = ((SodiumContextAccessor) context).aether_ii$getOrigin();
            if (origin.getY() - 1 + y < level.getMinSection()) {
                defaultBiome = level.getBiome(origin.center());
            }
        }
        this.copySectionBiomeData(context, x, y, z, defaultBiome);
    }
}
