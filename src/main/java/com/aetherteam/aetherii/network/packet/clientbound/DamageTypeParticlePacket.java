package com.aetherteam.aetherii.network.packet.clientbound;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.client.particle.ConfigurableTrackingEmitter;
import com.aetherteam.aetherii.mixin.mixins.client.accessor.ParticleEngineAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent;

public record DamageTypeParticlePacket(int entityID, SimpleParticleType particleType) {
    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "spawn_damage_type_particle");

    public static final StreamCodec<FriendlyByteBuf, DamageTypeParticlePacket> STREAM_CODEC = StreamCodec.of((buf, packet) -> packet.write(buf),
            DamageTypeParticlePacket::decode);

    public void write(FriendlyByteBuf buf) {
        buf.writeInt(this.entityID());
        buf.writeResourceLocation(BuiltInRegistries.PARTICLE_TYPE.getKey(this.particleType()));
    }

    public static DamageTypeParticlePacket decode(FriendlyByteBuf buf) {
        int entityID = buf.readInt();
        SimpleParticleType particleType = (SimpleParticleType) BuiltInRegistries.PARTICLE_TYPE.get(buf.readResourceLocation());
        return new DamageTypeParticlePacket(entityID, particleType);
    }

    public static void execute(DamageTypeParticlePacket payload, NetworkEvent.Context context) {
        ClientHandler.execute(payload, context);
    }

    private static final class ClientHandler {
        private static void execute(DamageTypeParticlePacket payload, NetworkEvent.Context context) {
            if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null) {
                Entity entity = Minecraft.getInstance().player.level().getEntity(payload.entityID());
                if (entity != null) {
                    ((ParticleEngineAccessor) Minecraft.getInstance().particleEngine).aether_ii$getTrackingEmitters().add(new ConfigurableTrackingEmitter(Minecraft.getInstance().level, entity, payload.particleType(), 1, 8));
                }
            }
        }
    }
}
