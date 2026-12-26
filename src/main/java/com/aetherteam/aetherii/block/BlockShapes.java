package com.aetherteam.aetherii.block;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.EnumMap;
import java.util.Map;

public final class BlockShapes {
    public static Map<Direction, VoxelShape> rotateHorizontal(VoxelShape north) {
        Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);
        Direction facing = Direction.NORTH;
        shapes.put(facing, north);
        for (int i = 1; i < 4; i++) {
            VoxelShape rotated = Shapes.empty();
            for (var box : shapes.get(facing).toAabbs()) {
                rotated = Shapes.or(rotated, Shapes.box(1 - box.maxZ, box.minY, box.minX, 1 - box.minZ, box.maxY, box.maxX));
            }
            facing = facing.getClockWise();
            shapes.put(facing, rotated);
        }
        return shapes;
    }
}
