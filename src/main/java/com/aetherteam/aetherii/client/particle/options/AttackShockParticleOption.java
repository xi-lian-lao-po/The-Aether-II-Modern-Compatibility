package com.aetherteam.aetherii.client.particle.options;

import com.aetherteam.aetherii.client.particle.AetherIIParticleTypes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;

public record AttackShockParticleOption(float rotation, float shade) implements ParticleOptions {
    public static final MapCodec<AttackShockParticleOption> CODEC = RecordCodecBuilder.mapCodec((instance) -> instance.group(
            Codec.FLOAT.fieldOf("rotation").forGetter(AttackShockParticleOption::rotation),
            Codec.FLOAT.fieldOf("shade").forGetter(AttackShockParticleOption::shade)
    ).apply(instance, AttackShockParticleOption::new));
    public static final ParticleOptions.Deserializer<AttackShockParticleOption> DESERIALIZER = new ParticleOptions.Deserializer<>() {
        @Override
        public AttackShockParticleOption fromCommand(ParticleType<AttackShockParticleOption> type, com.mojang.brigadier.StringReader reader)
                throws com.mojang.brigadier.exceptions.CommandSyntaxException {
            reader.expect(' ');
            var rotation = reader.readFloat();
            reader.expect(' ');
            var shade = reader.readFloat();
            return new AttackShockParticleOption(rotation, shade);
        }

        @Override
        public AttackShockParticleOption fromNetwork(ParticleType<AttackShockParticleOption> type, net.minecraft.network.FriendlyByteBuf buffer) {
            return new AttackShockParticleOption(buffer.readFloat(), buffer.readFloat());
        }
    };

    @Override
    public void writeToNetwork(net.minecraft.network.FriendlyByteBuf buffer) {
        buffer.writeFloat(rotation);
        buffer.writeFloat(shade);
    }

    @Override
    public String writeToString() {
        return net.minecraft.core.registries.BuiltInRegistries.PARTICLE_TYPE.getKey(getType()) + " " + rotation + " " + shade;
    }

    @Override
    public ParticleType<?> getType() {
        return AetherIIParticleTypes.SHOCK_ATTACK.get();
    }
}
