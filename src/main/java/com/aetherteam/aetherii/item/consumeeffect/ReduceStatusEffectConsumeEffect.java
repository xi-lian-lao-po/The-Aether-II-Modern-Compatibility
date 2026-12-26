package com.aetherteam.aetherii.item.consumeeffect;

import com.aetherteam.aetherii.compat.forge.AetherIIAttachments;
import com.aetherteam.aetherii.attachment.AetherIIDataAttachments;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import java.util.Map;

public record ReduceStatusEffectConsumeEffect(Map<Holder<MobEffect>, Integer> effects) implements ConsumeEffect {
    public static final MapCodec<ReduceStatusEffectConsumeEffect> CODEC = RecordCodecBuilder.mapCodec((instance) -> instance.group(
            Codec.unboundedMap(BuiltInRegistries.MOB_EFFECT.holderByNameCodec(), Codec.INT).fieldOf("effects").forGetter(ReduceStatusEffectConsumeEffect::effects)
    ).apply(instance, ReduceStatusEffectConsumeEffect::new));
    public static final StreamCodec<FriendlyByteBuf, ReduceStatusEffectConsumeEffect> STREAM_CODEC = com.aetherteam.aetherii.compat.forge.CompatCodecs.fromCodec(CODEC.codec());

    @Override
    public Type<ReduceStatusEffectConsumeEffect> getType() {
        return AetherIIConsumeEffectTypes.REDUCE_EFFECT_BUILDUP.get();
    }

    @Override
    public boolean apply(Level level, ItemStack itemStack, LivingEntity livingEntity) {
        boolean flag = false;
        for (Map.Entry<Holder<MobEffect>, Integer> entry : this.effects().entrySet()) {
            AetherIIAttachments.get(livingEntity, AetherIIDataAttachments.EFFECTS_SYSTEM).reduceBuildup(entry.getKey(), entry.getValue());
            flag = true;
        }
        return flag;
    }
}
