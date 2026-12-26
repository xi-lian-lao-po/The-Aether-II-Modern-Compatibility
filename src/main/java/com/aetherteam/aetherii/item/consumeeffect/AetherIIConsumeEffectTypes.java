package com.aetherteam.aetherii.item.consumeeffect;

import com.aetherteam.aetherii.AetherII;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class AetherIIConsumeEffectTypes {
    public static final DeferredRegister<ConsumeEffect.Type<?>> CONSUME_EFFECT_TYPE = DeferredRegister.create(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "consume_effect_type"), AetherII.MODID);

    static {
        CONSUME_EFFECT_TYPE.makeRegistry(builder -> builder.sync(true));
    }

    public static final DeferredHolder<ConsumeEffect.Type<?>, ConsumeEffect.Type<ReduceStatusEffectConsumeEffect>> REDUCE_EFFECT_BUILDUP = CONSUME_EFFECT_TYPE.register("reduce_effect_buildup", () -> new ConsumeEffect.Type<>(ReduceStatusEffectConsumeEffect.CODEC, ReduceStatusEffectConsumeEffect.STREAM_CODEC));
}
