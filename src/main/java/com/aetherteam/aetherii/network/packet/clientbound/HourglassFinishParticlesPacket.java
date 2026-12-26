package com.aetherteam.aetherii.network.packet.clientbound;
import com.aetherteam.aetherii.network.AetherIIPacketHandler;

import com.aetherteam.aetherii.AetherII;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.network.NetworkEvent;

public record HourglassFinishParticlesPacket(BlockPos pos) {
    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "hourglass_finish_particles");

    public static final StreamCodec<FriendlyByteBuf, HourglassFinishParticlesPacket> STREAM_CODEC = StreamCodec.of((b, v) -> {
        AetherIIPacketHandler.POS.encode(b, v.pos());
    }, b -> new HourglassFinishParticlesPacket(AetherIIPacketHandler.POS.decode(b)));

    public static void execute(HourglassFinishParticlesPacket payload, NetworkEvent.Context context) {
        ClientHandler.execute(payload, context);
    }

    private static final class ClientHandler {
        private static void execute(HourglassFinishParticlesPacket payload, NetworkEvent.Context context) {
            if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null) {
                for (int i = 0; i < 20; i++) {
                    float radius = 0.2F;
                    float x = radius * Mth.cos(Mth.PI);
                    float y = 1.0F;
                    float z = radius * Mth.sin(Mth.PI);
                    float deltaX = z * Mth.cos(i) - x * Mth.sin(i);
                    float deltaZ = x * Mth.cos(i) + z * Mth.sin(i);
                    Minecraft.getInstance().level.addParticle(new DustParticleOptions(net.minecraft.world.phys.Vec3.fromRGB24(0xFFD84D).toVector3f(), 0.5F), payload.pos().getX() + deltaX + 0.5, payload.pos().getY() + y, payload.pos().getZ() + deltaZ + 0.5, 0.0, 0.25, 0.0);
                }
            }
        }
    }
}
