package com.aetherteam.aetherii.block;

import com.aetherteam.aetherii.event.FreezeEvent;
import com.aetherteam.aetherii.network.packet.clientbound.FreezingParticlePacket;
import com.aetherteam.aetherii.compat.nitrogen.recipe.BlockStateRecipeUtil;
import net.minecraft.commands.CacheableFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Optional;

public interface FreezingBehavior<T> {
    /** 通知邻居并同步客户端 */
    int FLAG_SHELL = 1 | 2;
    /** 仅同步客户端，阻止邻居连锁更新 */
    int FLAG_VOLUME = 1 | 2 | 16;

    /** 遍历四分之一圆并对称冻结 */
    default int freezeBlocks(Level level, BlockPos origin, T source, float radius) {
        float radiusSq = radius * radius;

        int blocksFrozen = 0;

        for (int x = (int) radius; x >= 0; x--) {

            boolean firstXZ = true; // 横坐标变化时重置
            for (int z = (int) radius; z >= 0; z--) {
                int xzLengthSq = x * x + z * z;

                if (xzLengthSq > radiusSq)
                    continue; // 跳过后续处理，避免重复冻结

                blocksFrozen += this.quarters(level, origin, x, 0, z, source, firstXZ ? FLAG_SHELL : FLAG_VOLUME); // 仅冻结中心水平面
                firstXZ = false;

                boolean firstY = true; // 任一水平坐标变化时重置
                for (int y = (int) radius; y >= 0; y--) { // 补齐球形范围的其他高度

                    if (xzLengthSq + y * y > radiusSq)
                        continue; // 跳过后续处理，避免重复冻结

                    int placementFlag = firstY ? FLAG_SHELL : FLAG_VOLUME;
                    blocksFrozen += this.quarters(level, origin, x, y, z, source, placementFlag); // 处理正向区域
                    blocksFrozen += this.quarters(level, origin, x, -y, z, source, placementFlag); // 处理负向区域
                    firstY = false;
                }
            }
        }

        // 单独更新中心
        return this.freezeFromRecipe(level, origin, origin, source, FLAG_SHELL) + blocksFrozen;
    }

    /** 对称处理四个象限 */
    private int quarters(Level level, BlockPos origin, int dX, int dY, int dZ, T source, int flag) {
        return this.freezeFromRecipe(level, origin.offset(dX, dY, dZ), origin, source, flag)
                + this.freezeFromRecipe(level, origin.offset(-dZ, dY, dX), origin, source, flag)
                + this.freezeFromRecipe(level, origin.offset(-dX, dY, -dZ), origin, source, flag)
                + this.freezeFromRecipe(level, origin.offset(dZ, dY, -dX), origin, source, flag);
    }

    /** 方块替换前的冻结处理 */
    int freezeFromRecipe(Level level, BlockPos pos, BlockPos origin, T source, int flag);

    /** 冻结事件未取消时替换方块并安排更新 */
    default int freezeBlockAt(Level level, BlockPos pos, BlockPos origin, BlockState oldBlockState, BlockState newBlockState, Optional<CacheableFunction> function, T source, int flag) {
        FreezeEvent event = this.onFreeze(level, pos, origin, oldBlockState, newBlockState, source);
        if (!event.isCanceled()) {
            level.setBlock(pos, newBlockState, flag);
            if (newBlockState.isRandomlyTicking()) {
                level.scheduleTick(pos, newBlockState.getBlock(), Mth.nextInt(level.getRandom(), 60, 120));
            }
            PacketDistributor.sendToAllPlayers(new FreezingParticlePacket(newBlockState.getBlock(), pos));
            BlockStateRecipeUtil.executeFunction(level, pos, function);
            return 1;
        }
        return 0;
    }

    /** 子类冻结事件入口 */
    FreezeEvent onFreeze(LevelAccessor level, BlockPos pos, BlockPos origin, BlockState oldBlockState, BlockState newBlockState, T source);
}
