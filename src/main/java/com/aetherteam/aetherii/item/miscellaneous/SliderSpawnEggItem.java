package com.aetherteam.aetherii.item.miscellaneous;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import java.util.Objects;

public class SliderSpawnEggItem extends net.minecraftforge.common.ForgeSpawnEggItem {

    public SliderSpawnEggItem(java.util.function.Supplier<? extends net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob>> type, Item.Properties properties) {
        super(type, 0xFFFFFF, 0xFFFFFF, properties);
    }

    /** 调整刷怪蛋对方块的使用行为 */

    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (level instanceof ServerLevel) {
            ItemStack itemStack = context.getItemInHand();
            BlockPos pos = context.getClickedPos();
            Direction direction = context.getClickedFace();
            BlockState state = level.getBlockState(pos);
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof net.minecraft.world.level.block.entity.SpawnerBlockEntity || blockEntity instanceof com.aetherteam.aetherii.blockentity.CustomSpawnerBlockEntity) {
                EntityType<?> entityType = this.getType(itemStack.getTag());
                if (blockEntity instanceof net.minecraft.world.level.block.entity.SpawnerBlockEntity spawner) {
                    spawner.setEntityId(entityType, level.getRandom());
                } else {
                    ((com.aetherteam.aetherii.blockentity.CustomSpawnerBlockEntity) blockEntity).setEntityId(entityType, level.getRandom());
                }
                level.sendBlockUpdated(pos, state, state, 3);
                level.gameEvent(context.getPlayer(), GameEvent.BLOCK_CHANGE, pos);
                itemStack.shrink(1);
            } else {
                BlockPos relativePos;
                if (state.getCollisionShape(level, pos).isEmpty()) {
                    relativePos = pos;
                } else {
                    relativePos = pos.relative(direction);
                }

                Vec3 clickLoc = context.getClickLocation();
                BlockPos roundedPos = new BlockPos((int) Math.round(clickLoc.x()), relativePos.getY(), (int) Math.round(clickLoc.z()));
                EntityType<?> entitytype = this.getType(itemStack.getTag());
                if (entitytype.spawn((ServerLevel) level, itemStack, context.getPlayer(), roundedPos, MobSpawnType.SPAWN_EGG, true, !Objects.equals(pos, relativePos) && direction == Direction.UP) != null) {
                    itemStack.shrink(1);
                    level.gameEvent(context.getPlayer(), GameEvent.ENTITY_PLACE, pos);
                }

            }
        }
        return InteractionResult.SUCCESS;
    }
}
