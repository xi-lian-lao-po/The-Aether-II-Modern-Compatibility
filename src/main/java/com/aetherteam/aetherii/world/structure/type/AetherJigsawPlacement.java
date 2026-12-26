package com.aetherteam.aetherii.world.structure.type;
import com.aetherteam.aetherii.world.structure.type.AetherJigsawStructure.*;
import com.aetherteam.aetherii.world.structure.pool.AetherPoolElement;

import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.Pools;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;

import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;

import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.ArrayList;
import net.minecraft.world.level.levelgen.structure.pools.*;

final class AetherJigsawPlacement {
    private final Structure.GenerationContext context;
    private final PoolAliasLookup aliases;
    private final int depth;
    private final LiquidSettings liquids;
    private final Registry<StructureTemplatePool> pools;
    private final StructureTemplateManager templates;
    private final RandomSource random;
    private final java.util.NavigableMap<Integer, java.util.ArrayDeque<Pending>> pending = new java.util.TreeMap<>();

    private StructurePoolElement withLiquids(StructurePoolElement element) {
        return element instanceof AetherPoolElement pool ? pool.withDefault(liquids) : element;
    }

    AetherJigsawPlacement(Structure.GenerationContext context, PoolAliasLookup aliases, int depth, LiquidSettings liquids) {
        this.context = context;
        this.aliases = aliases;
        this.depth = depth;
        this.liquids = liquids;
        pools = context.registryAccess().registryOrThrow(Registries.TEMPLATE_POOL);
        templates = context.structureTemplateManager();
        random = context.random();
    }

    static AABB bounds(BlockPos center, AetherJigsawStructure.MaxDistance radius, LevelHeightAccessor level, DimensionPadding padding) {
        int h = radius.horizontal();
        int v = radius.vertical();
        return new AABB(center.getX() - h, Math.max(center.getY() - v, level.getMinBuildHeight() + padding.bottom()), center.getZ() - h,
                center.getX() + h + 1, Math.min(center.getY() + v + 1, level.getMaxBuildHeight() - padding.top()), center.getZ() + h + 1);
    }

    Optional<Structure.GenerationStub> start(Holder<StructureTemplatePool> start, Optional<ResourceLocation> name,
            BlockPos pos, Optional<Heightmap.Types> projection, AetherJigsawStructure.MaxDistance radius, DimensionPadding padding) {
        Rotation rotation = Rotation.getRandom(random);
        var pool = start.unwrapKey().flatMap(key -> pools.getOptional(aliases.lookup(key))).orElse(start.value());
        var element = pool.getRandomTemplate(random);
        if (element == EmptyPoolElement.INSTANCE) return Optional.empty();
        BlockPos offset = BlockPos.ZERO;
        if (name.isPresent()) {
            var connector = element.getShuffledJigsawBlocks(templates, pos, rotation, random).stream()
                    .filter(info -> info.nbt() != null && name.get().equals(ResourceLocation.tryParse(info.nbt().getString("name"))))
                    .findFirst();
            if (connector.isEmpty()) return Optional.empty();
            offset = connector.get().pos().subtract(pos);
        }
        BlockPos origin = pos.subtract(offset);
        BoundingBox box = element.getBoundingBox(templates, origin, rotation);
        var root = new PoolElementStructurePiece(templates, withLiquids(element), origin, element.getGroundLevelDelta(), rotation, box);
        int x = (box.minX() + box.maxX()) / 2;
        int z = (box.minZ() + box.maxZ()) / 2;
        LevelHeightAccessor level = context.heightAccessor();
        int y = projection.map(type -> pos.getY() + context.chunkGenerator().getFirstFreeHeight(x, z, type, level, context.randomState()))
                .orElse(origin.getY());
        root.move(0, y - box.minY() - root.getGroundLevelDelta(), 0);
        if (padding != DimensionPadding.ZERO && (box.minY() < level.getMinBuildHeight() + padding.bottom() || box.maxY() >= level.getMaxBuildHeight() - padding.top())) {
            return Optional.empty();
        }
        BlockPos center = new BlockPos(x, y + offset.getY(), z);
        return Optional.of(new Structure.GenerationStub(center, builder -> {
            if (depth == 0) return;
            builder.addPiece(root);
            Space space = new Space(bounds(center, radius, level, padding));
            space.exclude(box);
            expand(new Pending(root, space, 0), builder);
            while (!pending.isEmpty()) {
                var queue = pending.lastEntry().getValue();
                var next = queue.removeFirst();
                if (queue.isEmpty()) pending.pollLastEntry();
                expand(next, builder);
            }
        }));
    }

    private record Pending(PoolElementStructurePiece piece, Space space, int depth) {}

    static final class Space {
        private VoxelShape free;

        Space(AABB bounds) {
            free = Shapes.create(bounds);
        }

        void exclude(BoundingBox box) {
            free = Shapes.joinUnoptimized(free, Shapes.create(AABB.of(box)), BooleanOp.ONLY_FIRST);
        }

        boolean fits(BoundingBox box) {
            return !Shapes.joinIsNotEmpty(free, Shapes.create(AABB.of(box).deflate(0.25)), BooleanOp.ONLY_SECOND);
        }
    }

    private void expand(Pending current, StructurePiecesBuilder builder) {
        var parent = current.piece();
        var element = parent.getElement();
        BoundingBox box = parent.getBoundingBox();
        boolean rigid = element.getProjection() == StructureTemplatePool.Projection.RIGID;
        // 朝内的连接点共享当前结构片的内部空间，朝外的连接点共享父级剩余空间。
        Space interior = null;
        connectors:
        for (var joint : element.getShuffledJigsawBlocks(templates, parent.getPosition(), parent.getRotation(), random)) {
            if (joint.nbt() == null) continue;
            var pool = pools.getHolder(aliases.lookup(net.minecraft.resources.ResourceKey.create(Registries.TEMPLATE_POOL, ResourceLocation.parse(joint.nbt().getString("pool"))))).orElse(null);
            if (pool == null || pool.value().size() == 0 && !pool.is(Pools.EMPTY)) continue;
            var fallback = pool.value().getFallback();
            if (fallback.value().size() == 0 && !fallback.is(Pools.EMPTY)) continue;
            BlockPos from = joint.pos();
            Direction facing = JigsawBlock.getFrontFacing(joint.state());
            BlockPos target = from.relative(facing);
            Space space = current.space();
            if (box.isInside(target)) {
                if (interior == null) interior = new Space(AABB.of(box));
                space = interior;
            }
            List<StructurePoolElement> options = new ArrayList<>();
            if (current.depth() < depth) options.addAll(pool.value().getShuffledTemplates(random));
            options.addAll(fallback.value().getShuffledTemplates(random));
            int parentY = from.getY() - box.minY();
            Integer surface = null;
            for (var candidate : options) {
                if (candidate == EmptyPoolElement.INSTANCE) break;
                boolean childRigid = candidate.getProjection() == StructureTemplatePool.Projection.RIGID;
                for (Rotation rotation : Rotation.getShuffled(random)) {
                    for (var mate : candidate.getShuffledJigsawBlocks(templates, BlockPos.ZERO, rotation, random)) {
                        if (!JigsawBlock.canAttach(joint, mate)) continue;
                        BlockPos origin = target.subtract(mate.pos());
                        BoundingBox childBox = candidate.getBoundingBox(templates, origin, rotation);
                        int localY = mate.pos().getY();
                        int delta = parentY - localY + facing.getStepY();
                        if ((!rigid || !childRigid) && surface == null) {
                            surface = context.chunkGenerator().getFirstFreeHeight(from.getX(), from.getZ(),
                                    Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
                        }
                        int base = rigid && childRigid ? box.minY() + delta : surface - localY;
                        int shift = base - childBox.minY();
                        childBox = childBox.moved(0, shift, 0);
                        if (!space.fits(childBox)) continue;
                        space.exclude(childBox);
                        int ground = childRigid ? parent.getGroundLevelDelta() - delta : candidate.getGroundLevelDelta();
                        var child = new PoolElementStructurePiece(templates, withLiquids(candidate), origin.offset(0, shift, 0),
                                ground, rotation, childBox);
                        int linkY = rigid ? from.getY() : childRigid ? base + localY : surface + delta / 2;
                        parent.addJunction(new JigsawJunction(target.getX(), linkY - parentY + parent.getGroundLevelDelta(),
                                target.getZ(), delta, candidate.getProjection()));
                        child.addJunction(new JigsawJunction(from.getX(), linkY - localY + ground, from.getZ(),
                                -delta, element.getProjection()));
                        builder.addPiece(child);
                        if (current.depth() < depth) {
                            pending.computeIfAbsent(joint.nbt().getInt("placement_priority"), key -> new java.util.ArrayDeque<>())
                                    .addLast(new Pending(child, space, current.depth() + 1));
                        }
                        continue connectors;
                    }
                }
            }
        }
    }
}
