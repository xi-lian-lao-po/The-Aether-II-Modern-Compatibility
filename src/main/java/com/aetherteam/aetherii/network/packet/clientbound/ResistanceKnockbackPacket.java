package com.aetherteam.aetherii.network.packet.clientbound;
import com.aetherteam.aetherii.network.AetherIIPacketHandler;

import com.aetherteam.aetherii.AetherII;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkEvent;

public record ResistanceKnockbackPacket(int sourceID, int targetID) {
    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "resistance_knockback");

    public static final StreamCodec<FriendlyByteBuf, ResistanceKnockbackPacket> STREAM_CODEC = StreamCodec.of((b, v) -> {
        AetherIIPacketHandler.INT.encode(b, v.sourceID());
        AetherIIPacketHandler.INT.encode(b, v.targetID());
    }, b -> new ResistanceKnockbackPacket(AetherIIPacketHandler.INT.decode(b), AetherIIPacketHandler.INT.decode(b)));

    public static void execute(ResistanceKnockbackPacket payload, NetworkEvent.Context context) {
        ClientHandler.execute(payload, context);
    }

    private static final class ClientHandler {
        private static void execute(ResistanceKnockbackPacket payload, NetworkEvent.Context context) {
            if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null) {
                Level level = Minecraft.getInstance().player.level();
                Entity entity = level.getEntity(payload.targetID());
                if (level.getEntity(payload.sourceID()) instanceof LivingEntity source && entity != null) {
                    source.knockback(0.75 / (1 + source.distanceTo(entity)), -Mth.sin(source.getYRot() * Mth.DEG_TO_RAD), Mth.cos(source.getYRot() * Mth.DEG_TO_RAD));
                }
            }
        }
    }
}
