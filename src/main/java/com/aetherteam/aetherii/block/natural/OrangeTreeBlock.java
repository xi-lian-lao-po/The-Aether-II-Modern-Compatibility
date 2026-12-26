package com.aetherteam.aetherii.block.natural;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.CommonHooks;

import javax.annotation.Nullable;

public class OrangeTreeBlock extends AetherBushBlock implements BonemealableBlock {
    public static final int SINGLE_AGE_MAX = 1;
    public static final int DOUBLE_AGE_MAX = 4;

    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
    public static final IntegerProperty AGE = BlockStateProperties.AGE_4;

    private static final VoxelShape AGE_0_BOTTOM_SHAPE = Block.box(4.0D, 0.0D, 4.0D, 12.0D, 10.0D, 12.0D);
    private static final VoxelShape AGE_1_BOTTOM_SHAPE = Block.box(4.0D, 0.0D, 4.0D, 12.0D, 15.0D, 12.0D);
    private static final VoxelShape AGE_2_TOP_SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 10.0D, 14.0D);
    private static final VoxelShape GENERAL_TOP_SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 14.0D, 14.0D);
    private static final VoxelShape GENERAL_BOTTOM_SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 16.0D, 14.0D);

    public OrangeTreeBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(HALF, DoubleBlockHalf.LOWER).setValue(AGE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HALF, AGE);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        int age = state.getValue(AGE);
        DoubleBlockHalf doubleBlockHalf = state.getValue(HALF);
        if (doubleBlockHalf == DoubleBlockHalf.LOWER) { // 按树龄选择橙树下半部形状
            switch(age) {
                case 0 -> {
                    return AGE_0_BOTTOM_SHAPE;
                }
                case 1 -> {
                    return AGE_1_BOTTOM_SHAPE;
                }
                default -> {
                    return GENERAL_BOTTOM_SHAPE;
                }
            }
        } else { // 按树龄选择橙树上半部形状
            if (age == 2) {
                return AGE_2_TOP_SHAPE;
            } else {
                return GENERAL_TOP_SHAPE;
            }
        }
    }

    /** 同步双格植物的上下状态 */
    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor levelReader, BlockPos pos, BlockPos neighborPos) {
        DoubleBlockHalf doubleBlockHalf = state.getValue(HALF);
        if (direction.getAxis() != Direction.Axis.Y || doubleBlockHalf == DoubleBlockHalf.LOWER != (direction == Direction.UP) || neighborState.is(this) && neighborState.getValue(HALF) != doubleBlockHalf) {
            return doubleBlockHalf == DoubleBlockHalf.LOWER && direction == Direction.DOWN && !state.canSurvive(levelReader, pos) ? Blocks.AIR.defaultBlockState() : super.updateShape(state, direction, neighborState, levelReader, pos, neighborPos);
        } else {
            return Blocks.AIR.defaultBlockState();
        }
    }

    /** 仅未成熟的橙树需要随机刻 */
    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return state.getValue(AGE) < DOUBLE_AGE_MAX;
    }

    /** 随机推进橙树生长阶段 */
    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        DoubleBlockHalf doubleBlockHalf = state.getValue(HALF);
        int age = state.getValue(AGE);
        if (age < DOUBLE_AGE_MAX && level.getRawBrightness(pos.above(), 0) >= 9 && CommonHooks.canCropGrow(level, pos, state, random.nextInt(15) == 0)) { // 检查橙树生长条件
            age += 1;
            BlockState blockState = state.setValue(AGE, age);
            if (age > SINGLE_AGE_MAX && doubleBlockHalf == DoubleBlockHalf.LOWER) { // 双格形态生长
                OrangeTreeBlock.placeAt(level, blockState, pos, 2);
            } else { // 单格形态生长
                level.setBlock(pos, blockState, 2);
            }
            level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(blockState));
            CommonHooks.fireCropGrowPost(level, pos, state);
        }
    }

    /** 沿用双格植物存活条件 */
    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (state.getValue(HALF) != DoubleBlockHalf.UPPER) {
            return super.canSurvive(state, level, pos);
        } else {
            BlockState blockstate = level.getBlockState(pos.below());
            if (state.getBlock() != this) return super.canSurvive(state, level, pos); // 生成和放置时方块可能尚未写入世界
            return blockstate.is(this) && blockstate.getValue(HALF) == DoubleBlockHalf.LOWER;
        }
    }

    /** 处理双格植物破坏 */
    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        DoubleBlockHalf doubleBlockHalf = state.getValue(HALF);
        int age = state.getValue(AGE);
        if (age > SINGLE_AGE_MAX) {
            if (!level.isClientSide()) {
                preventCreativeDropFromBottomPart(level, pos, state, player);
                if (!player.isCreative()) {
                    if (doubleBlockHalf == DoubleBlockHalf.LOWER) {
                        pos = pos.above();
                    }
                    dropResources(state.setValue(HALF, DoubleBlockHalf.LOWER), level, pos, null, player, player.getMainHandItem());
                }
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    /** 同步破坏整株橙树 */
    @Override
    public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, ItemStack tool) {
        DoubleBlockHalf doubleBlockHalf = state.getValue(HALF);
        int age = state.getValue(AGE);
        if (age > SINGLE_AGE_MAX) { // 破坏双格形态
            super.playerDestroy(level, player, pos, Blocks.AIR.defaultBlockState(), blockEntity, tool); // 整株替换为空气
            if (age == DOUBLE_AGE_MAX) { // 结果时仅采收并回退树龄
                if (doubleBlockHalf == DoubleBlockHalf.UPPER) {
                    pos = pos.below();
                }
                OrangeTreeBlock.placeAt(level, state.setValue(AGE, age - 1), pos, 2);
            }
        } else { // 破坏单格形态
            super.playerDestroy(level, player, pos, state, blockEntity, tool);
        }
    }

    @Override
    public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player, boolean willHarvest, FluidState fluid) {
        DoubleBlockHalf doubleBlockHalf = state.getValue(HALF);
        int age = state.getValue(AGE);
        if (doubleBlockHalf == DoubleBlockHalf.UPPER && age == DOUBLE_AGE_MAX) {
            return true;
        }
        return super.onDestroyedByPlayer(state, level, pos, player, willHarvest, fluid);
    }

    /** 爆炸后回到未结果阶段 */
    @Override
    public void onBlockExploded(BlockState state, Level level, BlockPos pos, Explosion explosion) {
        super.onBlockExploded(state, level, pos, explosion);
        int age = state.getValue(AGE);
        if (age == DOUBLE_AGE_MAX) {
            OrangeTreeBlock.placeAt(level, state.setValue(AGE, age - 1), pos, 2);
        }
    }

    /** 避免创造模式额外掉落 */
    protected static void preventCreativeDropFromBottomPart(Level level, BlockPos pos, BlockState state, Player player) {
        DoubleBlockHalf doubleBlockHalf = state.getValue(HALF);
        if (doubleBlockHalf == DoubleBlockHalf.UPPER) {
            BlockPos blockPos = pos.below();
            BlockState blockState = level.getBlockState(blockPos);
            if (blockState.is(state.getBlock()) && blockState.getValue(HALF) == DoubleBlockHalf.LOWER) {
                level.setBlock(blockPos, blockState.getFluidState().is(Fluids.WATER) ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState(), 35);
                level.levelEvent(player, 2001, blockPos, Block.getId(blockState));
            }
        }
    }

    /** 同时放置上下两格 */
    public static void placeAt(LevelAccessor level, BlockState state, BlockPos pos, int flags) {
        BlockPos abovePos = pos.above();
        level.setBlock(pos, state.setValue(HALF, DoubleBlockHalf.LOWER), flags);
        level.setBlock(abovePos, state.setValue(HALF, DoubleBlockHalf.UPPER), flags);
    }

    /** 推进一阶段树龄 */
    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        DoubleBlockHalf doubleBlockHalf = state.getValue(HALF);
        int i = Math.min(DOUBLE_AGE_MAX, state.getValue(AGE) + 1);
        if (i > SINGLE_AGE_MAX && (level.isEmptyBlock(pos.above()) || level.getBlockState(pos.above()).is(this))) { // 双格形态生长
            if (doubleBlockHalf == DoubleBlockHalf.UPPER) {
                pos = pos.below();
            }
            OrangeTreeBlock.placeAt(level, state.setValue(AGE, i), pos, 2);
        } else { // 单格形态生长
            level.setBlock(pos, state.setValue(AGE, i), 2);
        }
    }

    /** 骨粉必定生效 */
    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return random.nextFloat() <= 0.75F;
    }

    /** 仅未成熟时允许施加骨粉 */
    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return state.getValue(AGE) < DOUBLE_AGE_MAX;
    }

    /** 上下两格共享随机种子 */
    @SuppressWarnings("deprecation")
    @Override
    public long getSeed(BlockState state, BlockPos pos) {
        return Mth.getSeed(pos.getX(), pos.below(state.getValue(HALF) == DoubleBlockHalf.LOWER ? 0 : 1).getY(), pos.getZ());
    }
}