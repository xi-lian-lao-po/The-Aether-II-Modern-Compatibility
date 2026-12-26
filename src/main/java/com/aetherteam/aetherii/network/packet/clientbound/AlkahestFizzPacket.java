package com.aetherteam.aetherii.network.packet.clientbound;

import com.aetherteam.aetherii.AetherII;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ParticleUtils;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record AlkahestFizzPacket(BlockPos pos, Direction face, Vec3 motion) implements CustomPacketPayload {
    public static final Type<AlkahestFizzPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "alkahest_fizz"));

    public static final StreamCodec<RegistryFriendlyByteBuf, AlkahestFizzPacket> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC,
            AlkahestFizzPacket::pos,
            Direction.STREAM_CODEC,
            AlkahestFizzPacket::face,
            StreamCodec.of(net.minecraft.network.FriendlyByteBuf::writeVec3, net.minecraft.network.FriendlyByteBuf::readVec3),
            AlkahestFizzPacket::motion,
            AlkahestFizzPacket::new);

    @Override
    public Type<AlkahestFizzPacket> type() {
        return TYPE;
    }

    public static void execute(AlkahestFizzPacket payload, IPayloadContext context) {
        ClientHandler.execute(payload, context);
    }

    private static final class ClientHandler {
        private static void execute(AlkahestFizzPacket payload, IPayloadContext context) {
            if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null) {
                ParticleUtils.spawnParticlesOnBlockFace(context.player().level(), payload.pos().offset(payload.face().getOpposite().getNormal()), ParticleTypes.WHITE_SMOKE, UniformInt.of(10, 20), payload.face(), payload::motion, 0.5);
            }
        }
    }
}
