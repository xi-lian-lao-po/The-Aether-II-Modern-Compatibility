package com.aetherteam.aetherii.network.packet.serverbound;
import com.aetherteam.aetherii.network.AetherIIPacketHandler;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.entity.vehicle.CloudSkiff;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;

public record SkiffParticlesPacket(int entityID) {
    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "skiff_particles");

    public static final StreamCodec<FriendlyByteBuf, SkiffParticlesPacket> STREAM_CODEC = StreamCodec.of((b, v) -> {
        AetherIIPacketHandler.INT.encode(b, v.entityID());
    }, b -> new SkiffParticlesPacket(AetherIIPacketHandler.INT.decode(b)));

    public static void execute(SkiffParticlesPacket payload, NetworkEvent.Context context) {
        Player sender = context.getSender();
        if (sender.level().getServer() != null && sender.level().getEntity(payload.entityID()) instanceof CloudSkiff skiff) {
            skiff.level().broadcastEntityEvent(skiff, (byte) CloudSkiff.PARTICLE_EVENT);
        }
    }
}
