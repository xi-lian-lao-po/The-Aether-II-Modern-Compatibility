package com.aetherteam.aetherii.entity.ai.controller;

import com.aetherteam.aetherii.AetherIITags;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class FlightMovement {
    private FlightMovement() {}

    public static void travel(Mob mob, Vec3 input, float speed) {
        if (mob.isControlledByLocalInstance()) {
            double drag = mob.isInWater() ? 0.8F : mob.isInLava() ? 0.5 : 0.91F;
            mob.moveRelative(speed, input);
            mob.move(MoverType.SELF, mob.getDeltaMovement());
            mob.setDeltaMovement(mob.getDeltaMovement().scale(drag));
        }
        mob.calculateEntityAnimation(false);
    }

    public static boolean canReach(Mob mob, Vec3 delta, boolean careful) {
        AABB start = mob.getBoundingBox();
        AABB end = start.move(delta);
        boolean inCloud = mob.level().getBlockState(mob.blockPosition()).is(AetherIITags.Blocks.AERCLOUDS);
        if (careful && !BlockPos.betweenClosedStream(end.inflate(1.0)).allMatch(pos ->
                passable(mob, pos, null, null, true, inCloud))) return false;
        Vec3 from = start.getCenter();
        Vec3 to = from.add(delta);
        // 长距离斜飞分段枚举，避免扫描起点与终点之间整个长方体。
        double span = Math.max(Math.abs(delta.y), Math.max(Math.abs(delta.x), Math.abs(delta.z)));
        int count = Math.max(1, (int) Math.ceil(span / 3.0));
        Vec3 step = delta.scale(1.0 / count);
        for (int i = 0; i < count; i++) {
            AABB segment = start.move(step.scale(i)).expandTowards(step);
            if (!BlockPos.betweenClosedStream(segment).allMatch(pos -> {
                AABB cube = new AABB(pos);
                return start.intersects(cube) || !crosses(start, cube, from, to)
                        || passable(mob, pos, from, to, careful, inCloud);
            })) return false;
        }
        return true;
    }

    private static boolean passable(Mob mob, BlockPos pos, Vec3 from, Vec3 to, boolean careful, boolean inCloud) {
        var level = mob.level();
        var state = level.getBlockState(pos);
        if (state.isAir()) return true;
        if (careful) {
            var fluid = level.getFluidState(pos);
            if (!fluid.isEmpty() && (from == null || crosses(mob.getBoundingBox(),
                    new AABB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + fluid.getHeight(level, pos), pos.getZ() + 1), from, to))) {
                if (fluid.is(FluidTags.WATER)) return from != null && mob.isInWater();
                if (fluid.is(FluidTags.LAVA)) return from != null && mob.isInLava();
            }
            if (!inCloud && state.is(AetherIITags.Blocks.AERCLOUDS)) return false;
        }
        var shape = state.getCollisionShape(level, pos);
        if (from == null) return shape.isEmpty();
        for (AABB box : shape.toAabbs()) {
            if (crosses(mob.getBoundingBox(), box.move(pos), from, to)) return false;
        }
        return true;
    }

    // 把移动包围盒的各轴半长加到障碍物上，再检测中心线段与扩张盒的交点。
    static boolean crosses(AABB moving, AABB obstacle, Vec3 from, Vec3 to) {
        AABB expanded = obstacle.inflate(moving.getXsize() / 2, moving.getYsize() / 2, moving.getZsize() / 2);
        return expanded.contains(from) || expanded.contains(to) || expanded.clip(from, to).isPresent();
    }
}
