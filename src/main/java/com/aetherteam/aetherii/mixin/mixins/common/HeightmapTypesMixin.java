package com.aetherteam.aetherii.mixin.mixins.common;

import com.aetherteam.aetherii.AetherIITags;
import java.util.function.Predicate;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Heightmap.Types.class)
public class HeightmapTypesMixin {
    @Shadow @Final @Mutable
    private Predicate<BlockState> isOpaque;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void aetherII$leaves(CallbackInfo ci) {
        if (((Enum<?>) (Object) this).name().equals("MOTION_BLOCKING_NO_LEAVES")) {
            this.isOpaque = this.isOpaque.or(state -> state.is(AetherIITags.Blocks.LEAVES));
        }
    }
}
