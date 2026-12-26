package com.aetherteam.aetherii.mixin.mixins.common;

import com.aetherteam.aetherii.block.AetherIIBlocks;
import net.minecraft.world.entity.ai.behavior.LongJumpToRandomPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LongJumpToRandomPos.class)
public class LongJumpToRandomPosMixin {
    @Redirect(method = "checkExtraStartConditions(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Mob;)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"))
    private boolean canJumpFromCurrentPosition(BlockState instance, Block block) {
        if (block == Blocks.HONEY_BLOCK) {
            return instance.is(block) || instance.is(AetherIIBlocks.GEL_BLOCK.get());
        } else {
            return instance.is(block);
        }
    }
}
