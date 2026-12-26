package com.aetherteam.aetherii.block.portal;

import com.aetherteam.aetherii.client.particle.AetherIIParticleTypes;
import com.aetherteam.aetherii.data.resources.registries.AetherIIDimensions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.BlockUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import javax.annotation.Nullable;
import java.util.Optional;

public class AetherPortalBlock extends Block {
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
    protected static final VoxelShape X_AXIS_AABB = Block.box(0.0, 0.0, 6.0, 16.0, 16.0, 10.0);
    protected static final VoxelShape Z_AXIS_AABB = Block.box(6.0, 0.0, 0.0, 10.0, 16.0, 16.0);

    public AetherPortalBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.getStateDefinition().any().setValue(AXIS, Direction.Axis.X));
    }

    @Override
    public void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS);
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (entity.isPassenger() || entity.isVehicle() || !entity.canChangeDimensions()) return;
        if (entity.isOnPortalCooldown()) {
            entity.setPortalCooldown();
            return;
        }
        if (level.isClientSide) {
            clientInside.add(entity);
            return;
        }
        if (!(level instanceof ServerLevel server)) return;
        long now = level.getGameTime();
        var visit = visits.computeIfAbsent(entity, ignored -> new Visit());
        if (visit.tick == now) return;
        visit.duration = (int) Math.max(0, visit.duration - Math.max(0, now - visit.tick - 1) * 4);
        visit.tick = now;
        if (visit.duration++ < getPortalTransitionTime(server, entity)) return;
        visits.remove(entity);
        DimensionTransition exit = getPortalDestination(server, entity, pos.immutable());
        if (exit == null) return;
        entity.setPortalCooldown();
        Entity moved = entity.changeDimension(exit.level(), exit);
        if (moved != null) {
            moved.setPortalCooldown();
            exit.after().accept(moved);
        }
    }

    public int getPortalTransitionTime(ServerLevel pLevel, Entity pEntity) {
        return this.getLevelPortalTransitionTime(pLevel, pEntity);
    }

    private int getLevelPortalTransitionTime(ServerLevel level, Entity entity) {
        return entity instanceof Player player ? (player.getAbilities().invulnerable ? 1 : player.getPortalWaitTime()) : 0;
    }

    @Nullable
    public DimensionTransition getPortalDestination(ServerLevel pLevel, Entity pEntity, BlockPos pPos) {
        ResourceKey<Level> resourcekey = pLevel.dimension() == AetherIIDimensions.AETHER_HOLY_ISLES_LEVEL ? Level.OVERWORLD : AetherIIDimensions.AETHER_HOLY_ISLES_LEVEL;
        ServerLevel serverlevel = pLevel.getServer().getLevel(resourcekey);
        if (serverlevel == null) {
            return null;
        } else {
            WorldBorder worldborder = serverlevel.getWorldBorder();
            double d0 = DimensionType.getTeleportationScale(pLevel.dimensionType(), serverlevel.dimensionType());
            int yOffset = resourcekey == AetherIIDimensions.AETHER_HOLY_ISLES_LEVEL ? 64 : -64;
            BlockPos blockpos = worldborder.clampToBounds(pEntity.getX() * d0, pEntity.getY() + yOffset, pEntity.getZ() * d0);
            return this.getExitPortal(serverlevel, pEntity, pPos, blockpos, worldborder);
        }
    }

    @Nullable
    private DimensionTransition getExitPortal(ServerLevel pLevel, Entity pEntity, BlockPos pPos, BlockPos pExitPos, WorldBorder pWorldBorder) {
        AetherPortalForcer portalForcer = new AetherPortalForcer(pLevel);
        Optional<BlockPos> optional = portalForcer.findClosestPortalPosition(pExitPos, pWorldBorder);
        BlockUtil.FoundRectangle blockutil$foundrectangle;
        DimensionTransition.PostDimensionTransition after;
        if (optional.isPresent()) {
            BlockPos blockpos = optional.get();
            BlockState blockstate = pLevel.getBlockState(blockpos);
            blockutil$foundrectangle = BlockUtil.getLargestRectangleAround(
                    blockpos,
                    blockstate.getValue(BlockStateProperties.HORIZONTAL_AXIS),
                    21,
                    Direction.Axis.Y,
                    21,
                    p_351970_ -> pLevel.getBlockState(p_351970_) == blockstate
            );
            after = AetherPortalForcer.PLAY_PORTAL_SOUND.then(moved -> DimensionTransition.ticket(moved, blockpos));
        } else {
            Direction.Axis direction$axis = pEntity.level().getBlockState(pPos).getOptionalValue(AXIS).orElse(Direction.Axis.X);
            Optional<BlockUtil.FoundRectangle> optional1 = portalForcer.createPortal(pExitPos, direction$axis, true);
            if (optional1.isEmpty()) {
                com.mojang.logging.LogUtils.getLogger().error("Unable to create a portal, likely target out of worldborder");
                return null;
            }

            blockutil$foundrectangle = optional1.get();
            after = AetherPortalForcer.PLAY_PORTAL_SOUND.then(DimensionTransition.PLACE_PORTAL_TICKET);
        }

        return getDimensionTransitionFromExit(pEntity, pPos, blockutil$foundrectangle, pLevel, after);
    }

    private static DimensionTransition getDimensionTransitionFromExit(Entity pEntity, BlockPos pPos, BlockUtil.FoundRectangle pRectangle, ServerLevel pLevel, DimensionTransition.PostDimensionTransition pPostDimensionTransition) {
        BlockState blockstate = pEntity.level().getBlockState(pPos);
        Direction.Axis direction$axis;
        Vec3 vec3;
        if (blockstate.hasProperty(BlockStateProperties.HORIZONTAL_AXIS)) {
            direction$axis = blockstate.getValue(BlockStateProperties.HORIZONTAL_AXIS);
            BlockUtil.FoundRectangle blockutil$foundrectangle = BlockUtil.getLargestRectangleAround(
                    pPos, direction$axis, 21, Direction.Axis.Y, 21, p_351016_ -> pEntity.level().getBlockState(p_351016_) == blockstate
            );
            vec3 = AetherPortalShape.getRelativePosition(blockutil$foundrectangle, direction$axis, pEntity.position(), pEntity.getDimensions(pEntity.getPose()));
        } else {
            direction$axis = Direction.Axis.X;
            vec3 = new Vec3(0.5, 0.0, 0.0);
        }

        return createDimensionTransition(pLevel, pRectangle, direction$axis, vec3, pEntity, pEntity.getDeltaMovement(), pEntity.getYRot(), pEntity.getXRot(), pPostDimensionTransition);
    }

    private static DimensionTransition createDimensionTransition(ServerLevel pLevel, BlockUtil.FoundRectangle pRectangle, Direction.Axis pAxis, Vec3 pOffset, Entity pEntity, Vec3 pSpeed, float pYRot, float pXRot, DimensionTransition.PostDimensionTransition pPostDimensionTransition) {
        BlockPos blockpos = pRectangle.minCorner;
        BlockState blockstate = pLevel.getBlockState(blockpos);
        Direction.Axis direction$axis = blockstate.getOptionalValue(BlockStateProperties.HORIZONTAL_AXIS).orElse(Direction.Axis.X);
        double d0 = pRectangle.axis1Size;
        double d1 = pRectangle.axis2Size;
        EntityDimensions entitydimensions = pEntity.getDimensions(pEntity.getPose());
        int i = pAxis == direction$axis ? 0 : 90;
        Vec3 vec3 = pAxis == direction$axis ? pSpeed : new Vec3(pSpeed.z, pSpeed.y, -pSpeed.x);
        double d2 = (double)entitydimensions.width / 2.0 + (d0 - (double)entitydimensions.width) * pOffset.x();
        double d3 = (d1 - (double)entitydimensions.height) * pOffset.y();
        double d4 = 0.5 + pOffset.z();
        boolean flag = direction$axis == Direction.Axis.X;
        Vec3 vec31 = new Vec3((double)blockpos.getX() + (flag ? d2 : d4), (double)blockpos.getY() + d3, (double)blockpos.getZ() + (flag ? d4 : d2));
        Vec3 vec32 = AetherPortalShape.findCollisionFreePosition(vec31, pLevel, pEntity, entitydimensions);
        return new DimensionTransition(pLevel, vec32, vec3, pYRot + (float) i, pXRot, pPostDimensionTransition);
    }

    /** 沿用传送门动画刻 */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(100) == 0) {
            PortalClientUtil.playAmbientSound(pos);
        }
        for (int i = 0; i < 4; ++i) {
            double x = pos.getX() + random.nextDouble();
            double y = pos.getY() + random.nextDouble();
            double z = pos.getZ() + random.nextDouble();
            double xSpeed = (random.nextFloat() - 0.5) * 0.5;
            double ySpeed = (random.nextFloat() - 0.5) * 0.5;
            double zSpeed = (random.nextFloat() - 0.5) * 0.5;
            int j = random.nextInt(2) * 2 - 1;
            if (!level.getBlockState(pos.west()).is(this) && !level.getBlockState(pos.east()).is(this)) {
                x = pos.getX() + 0.5 + 0.25 * j;
                xSpeed = random.nextFloat() * 2.0F * j;
            } else {
                z = pos.getZ() + 0.5 + 0.25 * j;
                zSpeed = random.nextFloat() * 2.0F * j;
            }
            level.addParticle(AetherIIParticleTypes.AETHER_PORTAL.get(), x, y, z, xSpeed, ySpeed, zSpeed);
        }
    }

    @SuppressWarnings("deprecation")
    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return switch (rotation) {
            case COUNTERCLOCKWISE_90, CLOCKWISE_90 -> switch (state.getValue(AXIS)) {
                case Z -> state.setValue(AXIS, Direction.Axis.X);
                case X -> state.setValue(AXIS, Direction.Axis.Z);
                default -> state;
            };
            default -> state;
        };
    }

    @SuppressWarnings("deprecation")
    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (state.getValue(AXIS) == Direction.Axis.Z) {
            return Z_AXIS_AABB;
        } else {
            return X_AXIS_AABB;
        }
    }

    @SuppressWarnings("deprecation")
    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor levelReader, BlockPos pos, BlockPos neighborPos) {
        Direction.Axis directionAxis = direction.getAxis();
        Direction.Axis blockAxis = state.getValue(AXIS);
        boolean flag = blockAxis != directionAxis && directionAxis.isHorizontal();
        return !flag && !neighborState.is(this) && !(AetherPortalShape.findAnyShape(levelReader, pos, blockAxis).isComplete()) ? Blocks.AIR.defaultBlockState() : super.updateShape(state, direction, neighborState, levelReader, pos, neighborPos);
    }

    @SuppressWarnings("deprecation")
    @Override
    public ItemStack getCloneItemStack(net.minecraft.world.level.BlockGetter level, BlockPos pos, BlockState state) {
        return ItemStack.EMPTY;
    }

    private static final class Visit {
        long tick = -1;
        int duration;
    }

    private static final java.util.Map<Entity, Visit> visits = new java.util.WeakHashMap<>();
    private static final java.util.Set<Entity> clientInside = java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());
    public static boolean consumeInside(Entity entity) { return clientInside.remove(entity); }

    public record DimensionTransition(ServerLevel level, Vec3 pos, Vec3 speed, float yaw, float pitch,
                                      PostDimensionTransition after) implements net.minecraftforge.common.util.ITeleporter {
        @Override
        public net.minecraft.world.level.portal.PortalInfo getPortalInfo(Entity entity, ServerLevel world, java.util.function.Function<ServerLevel, net.minecraft.world.level.portal.PortalInfo> vanilla) {
            return new net.minecraft.world.level.portal.PortalInfo(pos, speed, yaw, pitch);
        }
        @Override public boolean playTeleportSound(net.minecraft.server.level.ServerPlayer player, ServerLevel oldLevel, ServerLevel newLevel) { return false; }

        public static void ticket(Entity entity, BlockPos pos) {
            if (entity.level() instanceof ServerLevel server) {
                server.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(pos), 3, pos);
            }
        }
        public static final PostDimensionTransition PLACE_PORTAL_TICKET = entity -> ticket(entity, entity.blockPosition());
        public interface PostDimensionTransition extends java.util.function.Consumer<Entity> {
            default PostDimensionTransition then(PostDimensionTransition next) {
                return entity -> { accept(entity); next.accept(entity); };
            }
        }
    }
}
