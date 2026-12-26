package com.aetherteam.aetherii.mixin.mixins.common;

import com.aetherteam.aetherii.block.ShelfBlock;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ComparatorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ComparatorBlock.class)
public abstract class ComparatorBlockMixin {
    // 直接读取与隔着导体读取都取信号源朝向比较器的一面。
    @WrapOperation(method = "getInputSignal", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getAnalogOutputSignal(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)I"))
    private int aether_ii$readShelf(BlockState source, Level level, BlockPos pos, Operation<Integer> original,
                                    Level comparatorLevel, BlockPos comparatorPos, BlockState comparator) {
        if (source.getBlock() instanceof ShelfBlock shelf) {
            return shelf.getAnalogOutputSignal(source, level, pos, comparator.getValue(BlockStateProperties.HORIZONTAL_FACING).getOpposite());
        }
        return original.call(source, level, pos);
    }
}
