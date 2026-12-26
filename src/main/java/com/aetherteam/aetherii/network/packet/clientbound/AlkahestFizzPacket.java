package com.aetherteam.aetherii.network.packet.clientbound;
import com.aetherteam.aetherii.network.AetherIIPacketHandler;

import com.aetherteam.aetherii.AetherII;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent;

public record AlkahestFizzPacket(BlockPos pos, Direction face, Vec3 motion) {
    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "alkahest_fizz");

    public static final StreamCodec<FriendlyByteBuf, AlkahestFizzPacket> STREAM_CODEC = StreamCodec.of((b, v) -> {
        AetherIIPacketHandler.POS.encode(b, v.pos());
        AetherIIPacketHandler.DIRECTION.encode(b, v.face());
        AetherIIPacketHandler.VEC.encode(b, v.motion());
    }, b -> new AlkahestFizzPacket(AetherIIPacketHandler.POS.decode(b), AetherIIPacketHandler.DIRECTION.decode(b), AetherIIPacketHandler.VEC.decode(b)));

    public static void execute(AlkahestFizzPacket payload, NetworkEvent.Context context) {
        ClientHandler.execute(payload, context);
    }

    private static final class ClientHandler {
        private static void execute(AlkahestFizzPacket payload, NetworkEvent.Context context) {
            if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null) {
                var face = payload.face();
                var center = payload.pos().relative(face.getOpposite()).getCenter();
                var random = Minecraft.getInstance().level.random;
                int count = UniformInt.of(10, 20).sample(random);
                int x = face.getStepX(), y = face.getStepY(), z = face.getStepZ();
                for (int i = 0; i < count; ++i) {
                    AlkahestItemSmokePacket.ClientHandler.smoke(
                            center.x + (x == 0 ? random.nextDouble() - 0.5 : x * 0.5),
                            center.y + (y == 0 ? random.nextDouble() - 0.5 : y * 0.5),
                            center.z + (z == 0 ? random.nextDouble() - 0.5 : z * 0.5),
                            x == 0 ? payload.motion().x : 0, y == 0 ? payload.motion().y : 0, z == 0 ? payload.motion().z : 0);
                }
            }
        }
    }
}
