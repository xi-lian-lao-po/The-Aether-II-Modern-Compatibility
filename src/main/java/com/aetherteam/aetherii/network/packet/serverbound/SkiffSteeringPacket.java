package com.aetherteam.aetherii.network.packet.serverbound;
import com.aetherteam.aetherii.network.AetherIIPacketHandler;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.entity.vehicle.CloudSkiff;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;

public record SkiffSteeringPacket(int entityID, CloudSkiff.SteeringState steeringState) {
    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "skiff_steering");

    public static final StreamCodec<FriendlyByteBuf, SkiffSteeringPacket> STREAM_CODEC = StreamCodec.of((b, v) -> {
        AetherIIPacketHandler.INT.encode(b, v.entityID());
        CloudSkiff.SteeringState.STREAM_CODEC.encode(b, v.steeringState());
    }, b -> new SkiffSteeringPacket(AetherIIPacketHandler.INT.decode(b), CloudSkiff.SteeringState.STREAM_CODEC.decode(b)));

    public static void execute(SkiffSteeringPacket payload, NetworkEvent.Context context) {
        Player sender = context.getSender();
        if (sender.level().getServer() != null && sender.level().getEntity(payload.entityID()) instanceof CloudSkiff skiff && sender.getVehicle() != null && sender.getVehicle().equals(skiff)) {
            skiff.setSteeringState(payload.steeringState());
        }
    }
}
