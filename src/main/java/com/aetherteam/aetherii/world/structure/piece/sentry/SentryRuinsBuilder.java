package com.aetherteam.aetherii.world.structure.piece.sentry;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.AetherIITags;
import com.aetherteam.aetherii.world.BlockLogicUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

import javax.annotation.Nullable;
import java.util.*;
import java.util.stream.Collectors;

/** 用有向图记录青铜地牢房间连接和距起始房间的路径长度 */
public class SentryRuinsBuilder {
    public static final Map<String, SimpleWeightedRandomList.Builder<RoomProvider<?>>> ROOM_OPTIONS_BUILDER = Map.ofEntries(
            Map.entry("boss_room", new SimpleWeightedRandomList.Builder<>()),
            Map.entry("chest_room", new SimpleWeightedRandomList.Builder<>()),
            Map.entry("lobby", new SimpleWeightedRandomList.Builder<>()),
            Map.entry("square_tunnel", new SimpleWeightedRandomList.Builder<>()),
            Map.entry("staircase", new SimpleWeightedRandomList.Builder<>()),
            Map.entry("surface_ruin", new SimpleWeightedRandomList.Builder<>())
    );
    private static Map<String, SimpleWeightedRandomList<RoomProvider<?>>> ROOM_OPTIONS;
    
    static {
        ROOM_OPTIONS_BUILDER.get("boss_room").add((manager, pos, rotation, processorList) -> new SentryRuinsBossRoom(manager, "boss_room", pos, rotation, processorList), 1);
        ROOM_OPTIONS_BUILDER.get("chest_room")
                .add((manager, pos, rotation, processorList) -> new SentryRuinsRoom(manager, "rooms/lounge", pos, rotation, processorList), 1)
                .add((manager, pos, rotation, processorList) -> new SentryRuinsRoom(manager, "rooms/material_deposit", pos, rotation, processorList), 1)
                .add((manager, pos, rotation, processorList) -> new SentryRuinsRoom(manager, "rooms/cold_storage", pos, rotation, processorList), 1)
                .add((manager, pos, rotation, processorList) -> new SentryRuinsRoom(manager, "rooms/testing", pos, rotation, processorList), 1)
                .add((manager, pos, rotation, processorList) -> new SentryRuinsRoom(manager, "rooms/workshop", pos, rotation, processorList), 1)
                .add((manager, pos, rotation, processorList) -> new SentryRuinsRoom(manager, "rooms/forge", pos, rotation, processorList), 1);
        ROOM_OPTIONS_BUILDER.get("lobby").add((manager, pos, rotation, processorList) -> new SentryRuinsRoom(manager, "lobby", pos, rotation, processorList), 1);
        ROOM_OPTIONS_BUILDER.get("square_tunnel").add((manager, pos, rotation, processorList) -> new SentryRuinsRoom(manager, "square_tunnel", pos, rotation, processorList), 1);
        ROOM_OPTIONS_BUILDER.get("staircase").add((manager, pos, rotation, processorList) -> new SentryRuinsRoom(manager, "staircase", pos, rotation, processorList), 1);
        ROOM_OPTIONS_BUILDER.get("surface_ruin")
                .add((manager, pos, rotation, processorList) -> new SentryRuinsRoom(manager, "surface_ruins/ruin_01", pos, rotation, processorList), 1)
                .add((manager, pos, rotation, processorList) -> new SentryRuinsRoom(manager, "surface_ruins/ruin_02", pos, rotation, processorList), 1)
                .add((manager, pos, rotation, processorList) -> new SentryRuinsRoom(manager, "surface_ruins/ruin_03", pos, rotation, processorList), 1);
    }

    private final Structure.GenerationContext context;
    private final StructureTemplateManager manager;
    private final RandomSource random;
    private final SentryRuinsProcessorSettings processors;

    private final int nodeWidth;
    private final int edgeWidth;
    private final int edgeLength;
    private final int maxSize;

    private final List<StructurePiece> nodes = new ArrayList<>();
    private final Map<StructurePiece, Map<Direction, Connection>> edges = new HashMap<>();

    public SentryRuinsBuilder(Structure.GenerationContext context, int maxSize, SentryRuinsProcessorSettings processors) {
        this.context = context;
        this.manager = context.structureTemplateManager();
        this.random = context.random();
        this.processors = processors;

        Vec3i nodeSize = context.structureTemplateManager().getOrCreate(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "sentry_ruins/rooms/lounge")).getSize();
        this.nodeWidth = nodeSize.getX();

        Vec3i edgeSize = context.structureTemplateManager().getOrCreate(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "sentry_ruins/square_tunnel")).getSize();
        this.edgeWidth = edgeSize.getX();
        this.edgeLength = edgeSize.getZ();

        this.maxSize = Math.max(3, maxSize);
    }

    public void initializeDungeon(BlockPos startPos, Rotation rotation, Structure.GenerationContext genContext, StructurePiecesBuilder builder, int surfaceRuinOffset) {
        ROOM_OPTIONS = ROOM_OPTIONS_BUILDER.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, (e) -> e.getValue().build()));

        SentryRuinsPiece bossRoom = this.chooseRoom("boss_room", startPos, rotation, this.processors.bossSettings());
        Direction direction = bossRoom.getOrientation();
        if (direction != null) {
            BlockPos pos = BlockLogicUtil.tunnelFromEvenSquareRoom(bossRoom.getBoundingBox(), direction, this.edgeWidth);
            SentryRuinsPiece hallway = this.chooseRoom("square_tunnel", pos, bossRoom.getRotation(), this.processors.roomSettings());
            pos = BlockLogicUtil.tunnelFromEvenSquareRoom(hallway.getBoundingBox(), direction, this.nodeWidth);
            SentryRuinsPiece defaultRoom = this.chooseRoom("chest_room", pos, hallway.getRotation(), this.processors.roomSettings());

            this.nodes.add(bossRoom);
            this.nodes.add(defaultRoom);
            new Connection(bossRoom, defaultRoom, hallway, direction);

            ChunkPos chunkPos = genContext.chunkPos();

            for (int i = 2; i < this.maxSize - 1; ++i) {
                this.propagateRooms(defaultRoom, chunkPos, false, 0);
            }

            if (this.propagateRooms(defaultRoom, chunkPos, true, 0)) {
                this.buildSurfaceStaircase(genContext.heightAccessor(), genContext.chunkGenerator(), genContext.randomState(), surfaceRuinOffset);
            }

            this.populatePiecesBuilder(builder);
        }
    }

    /** 递归遍历房间图添加片段 */
    private boolean propagateRooms(StructurePiece currentNode, ChunkPos chunkPos, boolean placeLobby, int iteration) {
        Rotation rotation = currentNode.getRotation();
        List<Rotation> rotations = new ArrayList<>(3);
        rotations.add(rotation.getRotated(Rotation.COUNTERCLOCKWISE_90));
        rotations.add(rotation);
        rotations.add(rotation.getRotated(Rotation.CLOCKWISE_90));
        String roomName = placeLobby ? "lobby" : "chest_room";

        // 向各方向尝试生成房间
        for (int i = 3; i > 0; i--) {
            rotation = rotations.remove(this.random.nextInt(i));
            Direction direction = rotation.rotate(Direction.SOUTH);
            if (this.hasConnection(currentNode, direction)) {
                if (propagateRooms(this.edges.get(currentNode).get(direction).end, chunkPos, placeLobby, iteration + 1)) {
                    return true;
                }
            } else {
                BlockPos pos = BlockLogicUtil.tunnelFromEvenSquareRoom(currentNode.getBoundingBox(), direction, this.edgeWidth);

                SentryRuinsPiece hallway = this.chooseRoom("square_tunnel", pos, rotation, this.processors.roomSettings());
                pos = BlockLogicUtil.tunnelFromEvenSquareRoom(hallway.getBoundingBox(), direction, this.nodeWidth);
                SentryRuinsPiece room = this.chooseRoom(roomName, pos, rotation, this.processors.roomSettings());
                StructurePiece collisionPiece = StructurePiece.findCollisionPiece(this.nodes, room.getBoundingBox());

                if ((this.isCloseToCenter(chunkPos, room.templatePosition()) && isCoveredAtPos(room.getBoundingBox(), this.context.chunkGenerator(), this.context.heightAccessor(), this.context.randomState()))
                        || (iteration == this.nodes.size() - 2 && placeLobby)) {
                    if (collisionPiece == null) {
                        new Connection(currentNode, room, hallway, direction);
                        this.nodes.add(room);
                        return true;
                    } else if (!(collisionPiece instanceof SentryRuinsBossRoom)) { // 遇到已有片段时补齐缺失连接
                        boolean flag = this.edges.computeIfAbsent(collisionPiece, piece -> new HashMap<>()).values().stream()
                                .map(Connection::endPiece).anyMatch(piece -> piece == currentNode);
                        if (!flag) {
                            new Connection(currentNode, room, hallway, direction);
                        }
                    }
                }
            }
        }
        return false;
    }

    @Nullable
    @SuppressWarnings("SameParameterValue")
    private StructurePiece seekLastRoomNode(int minWidth) {
        for (int i = this.nodes.size() - 1; i >= 0; i--) {
            StructurePiece piece = this.nodes.get(i);
            BoundingBox box = piece.getBoundingBox();
            if (box.getXSpan() > minWidth && box.getZSpan() > minWidth) {
                return piece;
            }
        }

        return null;
    }

    private void buildSurfaceStaircase(LevelHeightAccessor level, ChunkGenerator chunkGenerator, RandomState randomState, int surfaceRuinOffset) {
        final int shrink = 3;
        StructurePiece lobby = this.seekLastRoomNode(shrink * 2);
        if (lobby == null) return; 

        BoundingBox lobbyBounds = lobby.getBoundingBox();
        BlockPos lobbyCenter = lobbyBounds.getCenter();
        Rotation lobbyRotation = lobby.getRotation();
        int topSurfaceY = chunkGenerator.getFirstOccupiedHeight(lobbyCenter.getX(), lobbyCenter.getZ(), Heightmap.Types.OCEAN_FLOOR_WG, level, randomState);

        for (int i = 0; i <= (topSurfaceY - lobbyBounds.maxY() + surfaceRuinOffset) / 6; i++) {
            SentryRuinsPiece staircase = this.chooseRoom("staircase", staircasePos(lobbyBounds, lobbyRotation, lobbyBounds.maxY() + 1 + i * 6, 0), lobbyRotation, this.processors.staircaseSettings());
            this.nodes.add(staircase);


        }
        for (int i = 0; i <= (topSurfaceY - lobbyBounds.maxY() + surfaceRuinOffset) / 6; i++) {
            if (i++ >= (topSurfaceY - lobbyBounds.maxY() + surfaceRuinOffset - 6) / 6) {
                SentryRuinsPiece surfaceRuin = this.chooseRoom("surface_ruin", staircasePos(lobbyBounds, lobbyRotation, lobbyBounds.maxY() + 1 + i * 6, 1), lobbyRotation, this.processors.bossSettings());
                this.nodes.add(surfaceRuin);
            }
        }
    }

    public BlockPos staircasePos(BoundingBox lobbyBounds, Rotation lobbyRotation, int y, int offset) {
        if (lobbyRotation == Rotation.NONE) {
            return new BlockPos(lobbyBounds.minX() + 9 - offset, y, lobbyBounds.minZ() + 6 - offset);
        }
        else if (lobbyRotation == Rotation.CLOCKWISE_90) {
            return new BlockPos(lobbyBounds.minX() + 9 + offset, y, lobbyBounds.minZ() + 9 - offset);
        }
        else if (lobbyRotation == Rotation.CLOCKWISE_180) {
            return new BlockPos(lobbyBounds.minX() + 16 + offset, y, lobbyBounds.minZ() + 9 + offset);
        }
        return new BlockPos(lobbyBounds.minX() + 6 - offset, y, lobbyBounds.minZ() + 16 + offset);
    }

    public SentryRuinsPiece chooseRoom(String name, BlockPos pos, Rotation rotation, Holder<StructureProcessorList> processors) {
        SimpleWeightedRandomList<RoomProvider<?>> list = ROOM_OPTIONS.get(name);
        if (list != null) {
            Optional<RoomProvider<?>> option = list.getRandomValue(this.random);
            if (option.isPresent()) {
                return option.get().provide(this.manager, pos, rotation, processors);
            }
        }
        return new SentryRuinsRoom(this.manager, name, pos, rotation, processors);
    }

    /** 将全部片段加入结构以供生成 */
    public void populatePiecesBuilder(StructurePiecesBuilder builder) {
        StructurePiece bossRoom = this.nodes.removeFirst();
        this.nodes.forEach(builder::addPiece);
        this.edges.values().forEach(map -> map.values().forEach(connection -> builder.addPiece(connection.hallway)));
        // 最后添加通道，避免挖入首领房间
        builder.addPiece(bossRoom);
    }

    /** 检查房间指定方向是否已有通道 */
    private boolean hasConnection(StructurePiece node, Direction direction) {
        Map<Direction, Connection> map = this.edges.get(node);
        return map != null && map.containsKey(direction);
    }

    /** 检查房间距离是否在三个区块以内 */
    private boolean isCloseToCenter(ChunkPos chunkPos, BlockPos pos) {
        ChunkPos currentChunk = new ChunkPos(pos);
        return chunkPos.getChessboardDistance(currentChunk) <= 3;
    }

    /** 检查房间四角是否均被覆盖 */
    public static boolean isCoveredAtPos(BoundingBox room, ChunkGenerator chunkGenerator, LevelHeightAccessor heightAccessor, RandomState randomState) {
        int minX = room.minX() - 1;
        int minZ = room.minZ() - 1;
        int maxX = room.maxX() + 1;
        int maxZ = room.maxZ() + 1;

        NoiseColumn[] columns = {
                chunkGenerator.getBaseColumn(minX, minZ, heightAccessor, randomState),
                chunkGenerator.getBaseColumn(minX, maxZ, heightAccessor, randomState),
                chunkGenerator.getBaseColumn(maxX, minZ, heightAccessor, randomState),
                chunkGenerator.getBaseColumn(maxX, maxZ, heightAccessor, randomState)
        };

        return isSolidInColumns(columns, room.minY() - 1, room.maxY() + 1);
    }

    /** 检查噪声列中是否存在空气 */
    public static boolean isSolidInColumns(NoiseColumn[] columns, int minY, int maxY) {
        for (NoiseColumn column : columns) {
            for (int y = minY; y <= maxY; ++y) {
                if (column.getBlock(y).isAir() || column.getBlock(y).is(AetherIITags.Blocks.NON_SENTRY_RUINS_SPAWNABLE)) {
                    return false;
                }
            }
        }
        return true;
    }

    @FunctionalInterface
    public interface RoomProvider<T extends SentryRuinsPiece> {
        T provide(StructureTemplateManager manager, BlockPos pos, Rotation rotation, Holder<StructureProcessorList> processors);
    }

    /** 单向连接，遍历时不允许回退 */
    private class Connection {
        public final StructurePiece start;
        public final StructurePiece end;
        public final StructurePiece hallway;

        /** 创建连接并写入映射 */
        public Connection(StructurePiece start, StructurePiece end, StructurePiece hallway, Direction direction) {
            this.start = start;
            this.end = end;
            this.hallway = hallway;
            SentryRuinsBuilder.this.edges.computeIfAbsent(start, piece -> new HashMap<>()).put(direction, this);
        }

        public StructurePiece endPiece() {
            return this.end;
        }
    }
}