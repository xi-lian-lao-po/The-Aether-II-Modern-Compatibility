package com.aetherteam.aetherii.entity.variant.spawning;

import com.aetherteam.aetherii.entity.variant.SpawnCondition;
import com.aetherteam.aetherii.entity.variant.SpawnContext;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.critereon.MinMaxBounds;

public record LightCheck(MinMaxBounds.Ints range) implements SpawnCondition {
    public static final MapCodec<LightCheck> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            com.mojang.serialization.Codec.PASSTHROUGH.xmap(dynamic -> MinMaxBounds.Ints.fromJson(dynamic.convert(com.mojang.serialization.JsonOps.INSTANCE).getValue()), (MinMaxBounds.Ints value) -> new com.mojang.serialization.Dynamic<>(com.mojang.serialization.JsonOps.INSTANCE, value.serializeToJson())).fieldOf("range").forGetter(LightCheck::range)
    ).apply(instance, LightCheck::new));

    @Override
    public boolean test(SpawnContext context) {
        int lightLevel = context.level().getLevel().isThundering()
                ? context.level().getMaxLocalRawBrightness(context.pos(), 10)
                : context.level().getMaxLocalRawBrightness(context.pos());
        return this.range().matches(lightLevel);
    }

    @Override
    public MapCodec<LightCheck> codec() {
        return MAP_CODEC;
    }
}
