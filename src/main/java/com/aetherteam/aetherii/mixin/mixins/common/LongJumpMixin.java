package com.aetherteam.aetherii.mixin.mixins.common;

import com.aetherteam.aetherii.block.AetherIIBlocks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.monster.breeze.LongJump;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LongJump.class)
public class LongJumpMixin {
    @org.spongepowered.asm.mixin.injection.Inject(method = "canJumpFromCurrentPosition", at = @At("HEAD"), cancellable = true)
    private static void checkGel(net.minecraft.server.level.ServerLevel level, net.minecraft.world.entity.monster.breeze.Breeze breeze,
                                 org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> cir) {
        if (level.getBlockState(breeze.getOnPos()).is(AetherIIBlocks.GEL_BLOCK.get())) cir.setReturnValue(false);
    }
}
