package com.aetherteam.aetherii.client.particle.options;

import com.aetherteam.aetherii.client.particle.AetherIIParticleTypes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;

public record AttackStabParticleOption(float shade) implements ParticleOptions {
    public static final MapCodec<AttackStabParticleOption> CODEC = RecordCodecBuilder.mapCodec((instance) -> instance.group(
            Codec.FLOAT.fieldOf("shade").forGetter(AttackStabParticleOption::shade)
    ).apply(instance, AttackStabParticleOption::new));
    public static final ParticleOptions.Deserializer<AttackStabParticleOption> DESERIALIZER = new ParticleOptions.Deserializer<>() {
        @Override
        public AttackStabParticleOption fromCommand(ParticleType<AttackStabParticleOption> type, com.mojang.brigadier.StringReader reader)
                throws com.mojang.brigadier.exceptions.CommandSyntaxException {
            reader.expect(' ');
            var shade = reader.readFloat();
            return new AttackStabParticleOption(shade);
        }

        @Override
        public AttackStabParticleOption fromNetwork(ParticleType<AttackStabParticleOption> type, net.minecraft.network.FriendlyByteBuf buffer) {
            return new AttackStabParticleOption(buffer.readFloat());
        }
    };

    @Override
    public void writeToNetwork(net.minecraft.network.FriendlyByteBuf buffer) {
        buffer.writeFloat(shade);
    }

    @Override
    public String writeToString() {
        return net.minecraft.core.registries.BuiltInRegistries.PARTICLE_TYPE.getKey(getType()) + " " + shade;
    }

    @Override
    public ParticleType<?> getType() {
        return AetherIIParticleTypes.STAB_ATTACK.get();
    }
}
