package com.aetherteam.aetherii.item.components;

import com.aetherteam.aetherii.effect.buildup.EffectBuildupPresets;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor.ARGB32;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.TooltipFlag;
import java.util.function.Consumer;

public record BuildupContents(EffectBuildupPresets.Preset preset, int amount) {
    public static final Codec<BuildupContents> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            EffectBuildupPresets.Preset.CODEC.fieldOf("preset").forGetter(BuildupContents::preset),
            Codec.INT.fieldOf("amount").forGetter(BuildupContents::amount)
    ).apply(instance, BuildupContents::new));
    public static final StreamCodec<FriendlyByteBuf, BuildupContents> STREAM_CODEC = com.aetherteam.aetherii.compat.forge.CompatCodecs.fromCodec(CODEC);
    public static final int DEFAULT_COLOR = -13083194;

    public BuildupContents(EffectBuildupPresets.Preset preset) {
        this(preset, 55);
    }

    public void addToTooltip(net.minecraft.world.level.Level tooltipContext, Consumer<Component> consumer, TooltipFlag tooltipFlag) {
        MobEffectInstance instance = this.preset().createMobEffectInstance();
        MobEffect holder = instance.getEffect();
        int i = instance.getAmplifier();
        MutableComponent buildup = Component.translatable("aether_ii.tooltip.item.effect_buildup", i > 0 ? Component.translatable("potion.withAmplifier", Component.translatable(holder.getDescriptionId()), Component.translatable("potion.potency." + i)) : Component.translatable(holder.getDescriptionId()));
        Component full = Component.translatable("aether_ii.tooltip.item.effect_buildup.inflicts", buildup.withStyle(ChatFormatting.WHITE)).withStyle(ChatFormatting.GOLD);
        consumer.accept(full);
    }

    public Component getName(String name) {
        ResourceLocation location = BuiltInRegistries.MOB_EFFECT.getKey(this.preset().type().value());
        if (location != null) {
            return Component.translatable(name + location.getPath());
        }
        return Component.translatable(name + ".invalid");
    }

    public int getColor() {
        int i1 = this.preset.type().value().getColor();
        int j1 = this.preset.amplifier() + 1;
        int i = j1 * ARGB32.red(i1);
        int j = j1 * ARGB32.green(i1);
        int k = j1 * ARGB32.blue(i1);
        return ARGB32.color(255, i / j1, j / j1, k / j1);
    }
}
