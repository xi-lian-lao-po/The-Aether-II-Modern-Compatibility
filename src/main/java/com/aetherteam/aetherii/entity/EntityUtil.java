package com.aetherteam.aetherii.entity;

import com.aetherteam.aetherii.mixin.mixins.common.accessor.EntityAccessor;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceKey;

public final class EntityUtil {
    /** 在实体间复制旋转角 */
    public static void copyRotations(Entity entity, Entity source) {
        entity.setYRot((float) Mth.rotLerp(1.0 / 3.0, source.getYRot(), source.yRotO));
        entity.setXRot((float) Mth.rotLerp(1.0 / 3.0, source.getXRot(), source.xRotO));
        entity.setYBodyRot((float) Mth.rotLerp(1.0 / 3.0, source.getYRot(), source.yRotO));
        entity.setYHeadRot((float) Mth.rotLerp(1.0 / 3.0, source.getYRot(), source.yRotO));
    }

    /** 生成移动特效所用的爆炸粒子 */
    public static void spawnMovementExplosionParticles(Entity entity) {
        RandomSource random = ((EntityAccessor) entity).aether_ii$getRandom();
        double d0 = random.nextGaussian() * 0.02;
        double d1 = random.nextGaussian() * 0.02;
        double d2 = random.nextGaussian() * 0.02;
        double d3 = 10.0;
        double x = entity.getX() + ((double) random.nextFloat() * entity.getBbWidth() * 2.0) - entity.getBbWidth() - d0 * d3;
        double y = entity.getY() + ((double) random.nextFloat() * entity.getBbHeight()) - d1 * d3;
        double z = entity.getZ() + ((double) random.nextFloat() * entity.getBbWidth() * 2.0) - entity.getBbWidth() - d2 * d3;
        entity.level().addParticle(ParticleTypes.POOF, x, y, z, d0, d1, d2);
    }

    @SuppressWarnings("unchecked")
    public static <T extends Entity> T clone(final T entity) {
        CompoundTag input = new CompoundTag();
        if (!entity.save(input)) return null;
        return (T) EntityType.create(input, entity.level()).orElse(null);
    }

    public static long animationTime(AnimationState state, int tick) {
        state.updateTime(tick, 1.0F);
        return state.getAccumulatedTime();
    }

    public static DyeColor mixDyes(ServerLevel level, DyeColor first, DyeColor second) {
        var input = CraftingInput.of(2, 1, java.util.List.of(new ItemStack(DyeItem.byColor(first)), new ItemStack(DyeItem.byColor(second))));
        return level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level)
                .map(recipe -> recipe.value().assemble(input, level.registryAccess()).getItem())
                .filter(DyeItem.class::isInstance).map(DyeItem.class::cast).map(DyeItem::getDyeColor)
                .orElseGet(() -> level.random.nextBoolean() ? first : second);
    }

    public static boolean dropLoot(Entity source, ServerLevel level, ResourceKey<LootTable> key, LootContextParamSet type,
                                   java.util.function.BiConsumer<ServerLevel, ItemStack> drop) {
        LootParams params = new LootParams.Builder(level).withParameter(LootContextParams.THIS_ENTITY, source)
                .withParameter(LootContextParams.ORIGIN, source.position()).create(type);
        var items = level.getServer().reloadableRegistries().getLootTable(key).getRandomItems(params);
        items.forEach(stack -> drop.accept(level, stack));
        return !items.isEmpty();
    }
}
