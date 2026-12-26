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

public record AltarParticlesPacket(BlockPos pos) {
    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "altar_particles");

    public static final StreamCodec<FriendlyByteBuf, AltarParticlesPacket> STREAM_CODEC = StreamCodec.of((b, v) -> {
        AetherIIPacketHandler.POS.encode(b, v.pos());
    }, b -> new AltarParticlesPacket(AetherIIPacketHandler.POS.decode(b)));

    public static void execute(AltarParticlesPacket payload, NetworkEvent.Context context) {
        ClientHandler.execute(payload, context);
    }

    private static final class ClientHandler {
        private static void execute(AltarParticlesPacket payload, NetworkEvent.Context context) {
            if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null) {
                for (int i = 0; i < 40; i++) {
                    float radius = 0.45F;
                    float x = radius * Mth.cos(Mth.PI);
                    float y = 1.2F;
                    float z = radius * Mth.sin(Mth.PI);
                    float deltaX = z * Mth.cos(i) - x * Mth.sin(i);
                    float deltaZ = x * Mth.cos(i) + z * Mth.sin(i);
                    Minecraft.getInstance().level.addParticle(new DustParticleOptions(net.minecraft.world.phys.Vec3.fromRGB24(14403138).toVector3f(), 1.0F), payload.pos().getX() + deltaX + 0.5, payload.pos().getY() + y, payload.pos().getZ() + deltaZ + 0.5, 0.0, 10.0, 0.0);
                    Minecraft.getInstance().level.addParticle(new DustParticleOptions(net.minecraft.world.phys.Vec3.fromRGB24(9721330).toVector3f(), 0.75F), payload.pos().getX() + deltaX + 0.5, payload.pos().getY() + y, payload.pos().getZ() + deltaZ + 0.5, 0.0, 1.0, 0.0);
                }
            }
        }
    }
}
