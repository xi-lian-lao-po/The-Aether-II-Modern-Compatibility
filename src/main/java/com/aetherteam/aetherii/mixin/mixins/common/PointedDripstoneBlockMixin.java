package com.aetherteam.aetherii.mixin.mixins.common;

import com.aetherteam.aetherii.block.natural.AbstractPointedStoneBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DripstoneThickness;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PointedDripstoneBlock.class)
public class PointedDripstoneBlockMixin {
    @Inject(method = "createDripstone(Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;Lnet/minecraft/world/level/block/state/properties/DripstoneThickness;)V", at = @At("HEAD"), cancellable = true)
    private static void aetherII$createDripstone(LevelAccessor level, BlockPos pos, Direction direction, DripstoneThickness thickness, CallbackInfo ci) {
        BlockState source = level.getBlockState(pos.relative(direction.getOpposite()));
        if (source.getBlock() instanceof AbstractPointedStoneBlock abstractPointedStoneBlock) {
            abstractPointedStoneBlock.createDripstone(level, pos, direction, thickness);
            ci.cancel();
        }
    }

    // 合成 lambda 在生产 SRG 与官方映射开发环境的方法名不同，同时声明两者并保留内部调用重映射。
    @Redirect(method = {
            "m_202021_(Lnet/minecraft/core/Direction;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z",
            "lambda$findTip$3(Lnet/minecraft/core/Direction;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z"
    }, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z", remap = true), remap = false)
    private static boolean lambda$findTip$3(BlockState instance, Block block) {
        if (block == Blocks.POINTED_DRIPSTONE) {
            return instance.is(block) || instance.getBlock() instanceof AbstractPointedStoneBlock;
        } else {
            return instance.is(block);
        }
    }

    @Redirect(method = {
            "m_202013_(Lnet/minecraft/core/Direction;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z",
            "lambda$findRootBlock$5(Lnet/minecraft/core/Direction;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z"
    }, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z", remap = true), remap = false)
    private static boolean lambda$findRootBlock$5(BlockState instance, Block block) {
        if (block == Blocks.POINTED_DRIPSTONE) {
            return instance.is(block) || instance.getBlock() instanceof AbstractPointedStoneBlock;
        } else {
            return instance.is(block);
        }
    }

    @Redirect(method = {
            "m_154244_(Lnet/minecraft/world/level/block/state/BlockState;)Z",
            "lambda$findRootBlock$6(Lnet/minecraft/world/level/block/state/BlockState;)Z"
    }, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z", remap = true), remap = false)
    private static boolean lambda$findRootBlock$6(BlockState instance, Block block) {
        if (block == Blocks.POINTED_DRIPSTONE) {
            return instance.is(block) || instance.getBlock() instanceof AbstractPointedStoneBlock;
        } else {
            return instance.is(block);
        }
    }

    @Redirect(method = "isTip(Lnet/minecraft/world/level/block/state/BlockState;Z)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"))
    private static boolean isTip(BlockState instance, Block block) {
        if (block == Blocks.POINTED_DRIPSTONE) {
            return instance.is(block) || (instance.getBlock() instanceof AbstractPointedStoneBlock);
        } else {
            return instance.is(block);
        }
    }

    @Redirect(method = "isStalactiteStartPos(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"))
    private static boolean isStalactiteStartPos(BlockState instance, Block block) {
        if (block == Blocks.POINTED_DRIPSTONE) {
            return instance.is(block) || instance.getBlock() instanceof AbstractPointedStoneBlock;
        } else {
            return instance.is(block);
        }
    }

    @Redirect(method = "isPointedDripstoneWithDirection(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"))
    private static boolean isPointedDripstoneWithDirection(BlockState instance, Block block) {
        if (block == Blocks.POINTED_DRIPSTONE) {
            return instance.is(block) || instance.getBlock() instanceof AbstractPointedStoneBlock;
        } else {
            return instance.is(block);
        }
    }

    @Inject(method = "spawnDripParticle(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/material/Fluid;)V", at = @At("HEAD"), cancellable = true)
    private static void aetherII$spawnDripParticle(Level level, BlockPos pos, BlockState state, Fluid fluid, CallbackInfo ci) {
        if (state.getBlock() instanceof AbstractPointedStoneBlock && fluid.isSame(Fluids.EMPTY)) {
            ci.cancel();
        }
    }
}
