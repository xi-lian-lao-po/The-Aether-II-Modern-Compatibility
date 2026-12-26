package com.aetherteam.aetherii.advancement.predicate;

import com.mojang.serialization.MapCodec;
import net.minecraft.advancements.critereon.EntitySubPredicate;

public class AetherIIEntitySubPredicates {
    private static <T extends EntitySubPredicate> EntitySubPredicate.Type type(MapCodec<T> codec) {
        return json -> com.aetherteam.aetherii.compat.forge.CompatCodecs.require(
                codec.codec().parse(com.mojang.serialization.JsonOps.INSTANCE, json));
    }

    public static final EntitySubPredicate.Type AND = type(AndPredicate.CODEC);
    public static final EntitySubPredicate.Type ON_GROUND = type(OnGroundPredicate.CODEC);
    public static final EntitySubPredicate.Type ALIVE = type(AlivePredicate.CODEC);
    public static final EntitySubPredicate.Type ARMOR_SET = type(ArmorSetPredicate.CODEC);
    public static final EntitySubPredicate.Type EFFECT_BUILDUP = type(EffectBuildupPredicate.CODEC);
    public static final EntitySubPredicate.Type KIRRID = type(KirridPredicate.CODEC);
    public static final EntitySubPredicate.Type SHEEPUFF = type(SheepuffPredicate.CODEC);

    public static void register() {
        // 原版使用不可变双向表，保留全部旧映射并一次替换，访问转换器解除字段的只读限制。
        var types = com.google.common.collect.HashBiMap.create(EntitySubPredicate.Types.TYPES);
        types.put("aether_ii:and", AND);
        types.put("aether_ii:on_ground", ON_GROUND);
        types.put("aether_ii:alive", ALIVE);
        types.put("aether_ii:armor_set", ARMOR_SET);
        types.put("aether_ii:effect_buildup", EFFECT_BUILDUP);
        types.put("aether_ii:kirrid", KIRRID);
        types.put("aether_ii:sheepuff", SHEEPUFF);
        EntitySubPredicate.Types.TYPES = com.google.common.collect.ImmutableBiMap.copyOf(types);
    }
}
