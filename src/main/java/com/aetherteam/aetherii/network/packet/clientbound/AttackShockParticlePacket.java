package com.aetherteam.aetherii.network.packet.clientbound;
import com.aetherteam.aetherii.network.AetherIIPacketHandler;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.client.particle.options.AttackShockParticleOption;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent;
import org.joml.Vector3f;

public record AttackShockParticlePacket(Vector3f targetPos, float playerRot) {
    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "attack_shock_particles");

    public static final StreamCodec<FriendlyByteBuf, AttackShockParticlePacket> STREAM_CODEC = StreamCodec.of((b, v) -> {
        AetherIIPacketHandler.VECTOR3F.encode(b, v.targetPos());
        AetherIIPacketHandler.FLOAT.encode(b, v.playerRot());
    }, b -> new AttackShockParticlePacket(AetherIIPacketHandler.VECTOR3F.decode(b), AetherIIPacketHandler.FLOAT.decode(b)));

    public static void execute(AttackShockParticlePacket payload, NetworkEvent.Context context) {
        ClientHandler.execute(payload, context);
    }

    private static final class ClientHandler {
        private static void execute(AttackShockParticlePacket payload, NetworkEvent.Context context) {
            if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null) {
                float shade = Minecraft.getInstance().level.getRandom().nextFloat() * 0.15F + 0.85F;
                for (Direction direction : Direction.Plane.HORIZONTAL) {
                    float rotation = direction.toYRot() + payload.playerRot() - 45.0F;
                    Vec3 position = new Vec3(0, 0, -1).yRot(-(rotation * Mth.DEG_TO_RAD));
                    Minecraft.getInstance().level.addParticle(new AttackShockParticleOption(rotation, shade), payload.targetPos().x() + position.x(), payload.targetPos().y() + 0.05F, payload.targetPos().z() + position.z(), position.x() / 15.0F, 0, position.z() / 15.0F);
                }
            }
        }
    }
}
