package com.aetherteam.aetherii.network.packet.clientbound;
import com.aetherteam.aetherii.network.AetherIIPacketHandler;

import com.aetherteam.aetherii.AetherII;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent;

public record SetVehiclePacket(int passengerID, int vehicleID) {
    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "set_mount");

    public static final StreamCodec<FriendlyByteBuf, SetVehiclePacket> STREAM_CODEC = StreamCodec.of((b, v) -> {
        AetherIIPacketHandler.INT.encode(b, v.passengerID());
        AetherIIPacketHandler.INT.encode(b, v.vehicleID());
    }, b -> new SetVehiclePacket(AetherIIPacketHandler.INT.decode(b), AetherIIPacketHandler.INT.decode(b)));

    public static void execute(SetVehiclePacket payload, NetworkEvent.Context context) {
        ClientHandler.execute(payload, context);
    }

    private static final class ClientHandler {
        private static void execute(SetVehiclePacket payload, NetworkEvent.Context context) {
            if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null) {
                Entity passenger = Minecraft.getInstance().player.level().getEntity(payload.passengerID());
                Entity vehicle = Minecraft.getInstance().player.level().getEntity(payload.vehicleID());
                if (passenger != null && vehicle != null) {
                    passenger.startRiding(vehicle, true);
                }
            }
        }
    }
}
