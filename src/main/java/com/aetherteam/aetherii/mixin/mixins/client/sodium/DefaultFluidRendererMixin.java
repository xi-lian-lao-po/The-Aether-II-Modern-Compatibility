package com.aetherteam.aetherii.mixin.mixins.client.sodium;

import com.aetherteam.aetherii.AetherIITags;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.DefaultFluidRenderer")
public class DefaultFluidRendererMixin {

    @Final
    @Shadow(remap = false)
    private int[] quadColors;

    @Inject(method = "updateQuad(Lnet/caffeinemc/mods/sodium/client/model/quad/ModelQuadViewMutable;Lnet/caffeinemc/mods/sodium/client/world/LevelSlice;Lnet/minecraft/core/BlockPos;Lnet/caffeinemc/mods/sodium/client/model/light/LightPipeline;Lnet/minecraft/core/Direction;Lnet/caffeinemc/mods/sodium/client/model/quad/properties/ModelQuadFacing;FLnet/caffeinemc/mods/sodium/client/model/color/ColorProvider;Lnet/minecraft/world/level/material/FluidState;)V", at = @At("TAIL"), remap = false)
    private void aetherii$updateQuadAlpha(@Coerce Object quad, @Coerce Object level, BlockPos pos,
            @Coerce Object lighter, Direction dir,
            @Coerce Object facing, float brightness, @Coerce Object colorProvider, FluidState fluidState,
            CallbackInfo ci) {

        ClientLevel clientLevel = Minecraft.getInstance().level;
        boolean aetherEffects = clientLevel != null && clientLevel.getBiome(pos).is(AetherIITags.Biomes.THE_AETHER);
        if (aetherEffects) {
            int bottomY = clientLevel.getMinBuildHeight();
            int currentY = pos.getY();
            int range = 8;
            float opacityStep = 1.0F / range;
            int max = bottomY + range;

            if (currentY < max) {
                float offsetY = currentY - bottomY;

                SodiumQuadAccessor quadView = (SodiumQuadAccessor) quad;

                for (int i = 0; i < 4; i++) {
                    float y = quadView.aether_ii$getY(i);
                    boolean isUpperVertex = y > 0.005F;
                    float trueAlpha = isUpperVertex ? opacityStep * (offsetY + 1) : opacityStep * offsetY;

                    trueAlpha = Math.max(0.0F, Math.min(1.0F, trueAlpha));

                    int abgr = this.quadColors[i];
                    int origAlpha = (abgr >> 24) & 0xFF;
                    int newAlpha = (int) (origAlpha * trueAlpha);

                    newAlpha = Math.max(0, Math.min(255, newAlpha));

                    this.quadColors[i] = (abgr & 0x00FFFFFF) | (newAlpha << 24);
                }
            }
        }
    }
}
