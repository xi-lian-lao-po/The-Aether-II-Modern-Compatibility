package com.aetherteam.aetherii.effect.buildup;

import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;
import com.aetherteam.aetherii.effect.AetherIIMobEffects;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

import java.util.ArrayList;
import java.util.List;

public class EffectBuildupPresets {
    public static List<Preset> PRESETS = new ArrayList<>();

    public static Preset VULNERABILITY = register(new Preset(AetherIIMobEffects.VULNERABILITY.getHolder().orElseThrow(), 1000, 0, false, true, false, 2));
    public static Preset WOUND = register(new Preset(AetherIIMobEffects.WOUND.getHolder().orElseThrow(), 1, 0, false, true, false, 2));
    public static Preset STUN = register(new Preset(AetherIIMobEffects.STUN.getHolder().orElseThrow(), 250, 0, false, true, false, 2));
    public static Preset AMBROSIUM_POISONING = register(new Preset(AetherIIMobEffects.AMBROSIUM_POISONING.getHolder().orElseThrow(), 3600, 0, false, true, false, 2));
    public static Preset FRACTURE = register(new Preset(AetherIIMobEffects.FRACTURE.getHolder().orElseThrow(), 500, 0, false, true, false, 1));
    public static Preset TOXIN = register(new Preset(AetherIIMobEffects.TOXIN.getHolder().orElseThrow(), 600, 0, false, true, false, 2));
    public static Preset VENOM = register(new Preset(AetherIIMobEffects.VENOM.getHolder().orElseThrow(), 400, 0, false, true, false, 2));
    public static Preset CHARGED = register(new Preset(AetherIIMobEffects.CHARGED.getHolder().orElseThrow(), 1000, 0, false, true, false, 2));
    public static Preset WEBBED = register(new Preset(AetherIIMobEffects.WEBBED.getHolder().orElseThrow(), 400, 0, false, true, false, 2));
    public static Preset IMMOLATION = register(new Preset(AetherIIMobEffects.IMMOLATION.getHolder().orElseThrow(), 100, 0, false, true, false, 2));
    public static Preset FROSTBITE = register(new Preset(AetherIIMobEffects.FROSTBITE.getHolder().orElseThrow(), 600, 0, false, true, false, 2));
    public static Preset FUNGAL_ROT = register(new Preset(AetherIIMobEffects.FUNGAL_ROT.getHolder().orElseThrow(), 600, 0, false, true, false, 2));
    public static Preset CRYSTALLIZED = register(new Preset(AetherIIMobEffects.CRYSTALLIZED.getHolder().orElseThrow(), 600, 0, false, true, false, 2));

    private static Preset register(Preset preset) {
        PRESETS.add(preset);
        return preset;
    }

    public record Preset(Holder<MobEffect> type, int duration, int amplifier, boolean ambient, boolean visible, boolean showIcon, int buildupReductionRate) {
        public static final Codec<EffectBuildupPresets.Preset> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                BuiltInRegistries.MOB_EFFECT.holderByNameCodec().fieldOf("type").forGetter(Preset::type),
                Codec.INT.fieldOf("duration").forGetter(Preset::duration),
                Codec.INT.fieldOf("amplifier").forGetter(Preset::amplifier),
                Codec.BOOL.fieldOf("ambient").forGetter(Preset::ambient),
                Codec.BOOL.fieldOf("visible").forGetter(Preset::visible),
                Codec.BOOL.fieldOf("show_icon").forGetter(Preset::showIcon),
                Codec.INT.fieldOf("buildup_reduction_rate").forGetter(Preset::buildupReductionRate)
        ).apply(instance, EffectBuildupPresets.Preset::new));
        public static final StreamCodec<FriendlyByteBuf, EffectBuildupPresets.Preset> STREAM_CODEC = new StreamCodec<>() {
            @Override
            public Preset decode(FriendlyByteBuf buf) {
                return new Preset(BuiltInRegistries.MOB_EFFECT.getHolder(buf.readVarInt()).orElseThrow(), buf.readInt(), buf.readInt(), buf.readBoolean(), buf.readBoolean(), buf.readBoolean(), buf.readInt());
            }

            @Override
            public void encode(FriendlyByteBuf buf, Preset value) {
                buf.writeVarInt(MobEffect.getId(value.type().value()));
                buf.writeInt(value.duration()).writeInt(value.amplifier()).writeBoolean(value.ambient()).writeBoolean(value.visible()).writeBoolean(value.showIcon()).writeInt(value.buildupReductionRate());
            }
        };

        public MobEffectInstance createMobEffectInstance() {
            return new MobEffectInstance(this.type().value(), this.duration(), this.amplifier(), this.ambient(), this.visible(), this.showIcon());
        }
    }
}
