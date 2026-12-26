package com.aetherteam.aetherii.entity.variant;

import com.aetherteam.aetherii.entity.variant.PriorityProvider.Selector;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.List;

public record SpawnPrioritySelectors(List<Selector<SpawnContext, SpawnCondition>> selectors) {
    private static final Codec<Selector<SpawnContext, SpawnCondition>> SELECTOR = RecordCodecBuilder.create(instance -> instance.group(
            SpawnCondition.CODEC.optionalFieldOf("condition").forGetter(Selector::condition),
            Codec.INT.fieldOf("priority").forGetter(Selector::priority)
    ).apply(instance, Selector::new));

    public static final Codec<SpawnPrioritySelectors> CODEC = SELECTOR.listOf().xmap(SpawnPrioritySelectors::new, SpawnPrioritySelectors::selectors);
}
