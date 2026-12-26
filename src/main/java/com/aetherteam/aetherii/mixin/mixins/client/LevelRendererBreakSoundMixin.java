package com.aetherteam.aetherii.mixin.mixins.client;

import com.aetherteam.aetherii.client.AetherIIClientExtensions;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;

@Mixin(LevelRenderer.class)
public class LevelRendererBreakSoundMixin {
    @Shadow
    @Nullable
    private ClientLevel level;

    // 1.20.1 的 IClientBlockExtensions 无 playBreakSound，在破坏事件 2001 保留粒子并按扩展决定是否跳过破坏音。
    @Inject(method = "levelEvent", at = @At("HEAD"), cancellable = true)
    private void aether_ii$handleUnstableBreakSound(int type, BlockPos pos, int data, CallbackInfo ci) {
        if (type == 2001 && this.level != null) {
            BlockState state = Block.stateById(data);
            if (!state.isAir() && !AetherIIClientExtensions.playBreakSound(state, this.level, pos)) {
                this.level.addDestroyBlockEffect(pos, state);
                ci.cancel();
            }
        }
    }
}
