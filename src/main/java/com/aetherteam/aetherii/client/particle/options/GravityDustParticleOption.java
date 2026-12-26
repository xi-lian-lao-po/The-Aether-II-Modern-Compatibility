package com.aetherteam.aetherii.client.particle.options;

import com.aetherteam.aetherii.client.particle.AetherIIParticleTypes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.*;
import com.aetherteam.aetherii.client.AetherIIColorResolvers.ARGB;
import org.joml.Vector3f;

public class GravityDustParticleOption extends DustParticleOptionsBase {
    public static final MapCodec<GravityDustParticleOption> CODEC = RecordCodecBuilder.mapCodec((instance) -> instance.group(
            com.mojang.serialization.Codec.INT.fieldOf("color").forGetter((option) -> option.color),
            Codec.FLOAT.fieldOf("gravity").forGetter(GravityDustParticleOption::getGravity),
            Codec.floatRange(0.01F, 4.0F).fieldOf("scale").forGetter(GravityDustParticleOption::getScale)
    ).apply(instance, GravityDustParticleOption::new));
    public static final ParticleOptions.Deserializer<GravityDustParticleOption> DESERIALIZER = new ParticleOptions.Deserializer<>() {
        @Override
        public GravityDustParticleOption fromCommand(ParticleType<GravityDustParticleOption> type, com.mojang.brigadier.StringReader reader)
                throws com.mojang.brigadier.exceptions.CommandSyntaxException {
            reader.expect(' ');
            var color = reader.readInt();
            reader.expect(' ');
            var gravity = reader.readFloat();
            reader.expect(' ');
            var scale = reader.readFloat();
            return new GravityDustParticleOption(color, gravity, scale);
        }

        @Override
        public GravityDustParticleOption fromNetwork(ParticleType<GravityDustParticleOption> type, net.minecraft.network.FriendlyByteBuf buffer) {
            return new GravityDustParticleOption(buffer.readInt(), buffer.readFloat(), buffer.readFloat());
        }
    };

    @Override
    public void writeToNetwork(net.minecraft.network.FriendlyByteBuf buffer) {
        buffer.writeInt(color);
        buffer.writeFloat(gravity);
        buffer.writeFloat(getScale());
    }

    @Override
    public String writeToString() {
        return net.minecraft.core.registries.BuiltInRegistries.PARTICLE_TYPE.getKey(getType()) + " " + color + " " + gravity + " " + getScale();
    }
    private final int color;
    private final float gravity;

    public GravityDustParticleOption(int color, float gravity, float scale) {
        super(ARGB.vector3fFromRGB24(color), scale);
        this.color = color;
        this.gravity = gravity;
    }

    public ParticleType<GravityDustParticleOption> getType() {
        return AetherIIParticleTypes.GRAVITY_DUST.get();
    }

    public Vector3f getColor() {
        return ARGB.vector3fFromRGB24(this.color);
    }

    public float getGravity() {
        return this.gravity;
    }
}
