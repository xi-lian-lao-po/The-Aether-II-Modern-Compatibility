package com.aetherteam.aetherii.mixin.mixins.client;

import com.aetherteam.aetherii.AetherIITags;
import com.aetherteam.aetherii.client.particle.AetherIIParticleTypes;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ClientLevel.class)
public class ClientLevelMixin {
    @ModifyVariable(method = "trySpawnDripParticles", at = @At("HEAD"), argsOnly = true)
    private ParticleOptions aetherII$drips(ParticleOptions particle, BlockPos pos, BlockState state,
                                            ParticleOptions original, boolean solid) {
        if (particle == ParticleTypes.DRIPPING_WATER && ((ClientLevel) (Object) this).getBiome(pos).is(AetherIITags.Biomes.THE_AETHER)) {
            return AetherIIParticleTypes.DRIPPING_WATER.get();
        }
        return particle;
    }
}
