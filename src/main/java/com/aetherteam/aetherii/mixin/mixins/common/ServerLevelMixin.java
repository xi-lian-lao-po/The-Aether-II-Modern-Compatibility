package com.aetherteam.aetherii.mixin.mixins.common;

import com.aetherteam.aetherii.AetherIITags;
import com.aetherteam.aetherii.block.AetherIIBlocks;
import com.aetherteam.aetherii.block.natural.AetherGrassBlock;
import com.aetherteam.aetherii.block.natural.Snowable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ServerLevel.class)
public class ServerLevelMixin {
    @Redirect(method = "tickChunk", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/biome/Biome;shouldFreeze(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;)Z"))
    private boolean aetherII$freeze(Biome biome, LevelReader level, BlockPos pos) {
        if (!biome.shouldFreeze(level, pos)) return false;
        if (!level.getBiome(pos.above()).is(AetherIITags.Biomes.ARCTIC_ICE)) return true;
        ((ServerLevel) (Object) this).setBlockAndUpdate(pos, AetherIIBlocks.ARCTIC_ICE.get().defaultBlockState());
        return false;
    }

    @Redirect(method = "tickChunk", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/biome/Biome;shouldSnow(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;)Z"))
    private boolean aetherII$snow(Biome biome, LevelReader level, BlockPos heightmapPos) {
        ServerLevel serverLevel = (ServerLevel) (Object) this;
        BlockPos belowHeightmapPos = heightmapPos.below();
        Holder<Biome> biomeHolder = serverLevel.getBiome(heightmapPos);

        if (biomeHolder.is(AetherIITags.Biomes.ARCTIC_ICE)) {
            Biome.Precipitation precipitation = biome.getPrecipitationAt(belowHeightmapPos);
            if (serverLevel.isRaining() && precipitation != Biome.Precipitation.NONE) {
                int i = serverLevel.getGameRules().getInt(GameRules.RULE_SNOW_ACCUMULATION_HEIGHT);
                if (i > 0 && AetherGrassBlock.shouldSnow(biome, serverLevel, heightmapPos)) {
                    BlockState blockState = serverLevel.getBlockState(heightmapPos);
                    if (blockState.is(AetherIIBlocks.ARCTIC_SNOW.get())) {
                        int layers = blockState.getValue(SnowLayerBlock.LAYERS);
                        if (layers < Math.min(i, 8)) {
                            BlockState blockstate1 = blockState.setValue(SnowLayerBlock.LAYERS, layers + 1);
                            Block.pushEntitiesUp(blockState, blockstate1, serverLevel, heightmapPos);
                            serverLevel.setBlockAndUpdate(heightmapPos, blockstate1);
                        }
                    } else if (AetherGrassBlock.plantNotSnowed(blockState) && blockState.getBlock() instanceof Snowable snowable) {
                        serverLevel.setBlockAndUpdate(heightmapPos, snowable.setSnowy(blockState));
                    } else {
                        serverLevel.setBlockAndUpdate(heightmapPos, AetherIIBlocks.ARCTIC_SNOW.get().defaultBlockState());
                    }
                }

            }
            // 原版在此调用后继续处理下方方块的降水事件。
            return false;
        }
        return biome.shouldSnow(level, heightmapPos);
    }
}
