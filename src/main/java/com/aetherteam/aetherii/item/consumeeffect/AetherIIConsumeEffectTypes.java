package com.aetherteam.aetherii.item.consumeeffect;

import net.minecraft.resources.ResourceKey;
import com.aetherteam.aetherii.compat.forge.RegistryCompat;
import com.aetherteam.aetherii.AetherII;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public class AetherIIConsumeEffectTypes {
    public static final DeferredRegister<ConsumeEffect.Type<?>> CONSUME_EFFECT_TYPE = RegistryCompat.create(ResourceKey.createRegistryKey(AetherII.id("consume_effect_type")));

    static {
        CONSUME_EFFECT_TYPE.makeRegistry(net.minecraftforge.registries.RegistryBuilder::new);
    }

    public static final RegistryObject<ConsumeEffect.Type<ReduceStatusEffectConsumeEffect>> REDUCE_EFFECT_BUILDUP = CONSUME_EFFECT_TYPE.register("reduce_effect_buildup", () -> new ConsumeEffect.Type<>(ReduceStatusEffectConsumeEffect.CODEC, ReduceStatusEffectConsumeEffect.STREAM_CODEC));
}
