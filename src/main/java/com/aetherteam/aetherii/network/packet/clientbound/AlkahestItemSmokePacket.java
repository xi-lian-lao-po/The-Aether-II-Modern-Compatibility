package com.aetherteam.aetherii.network.packet.clientbound;
import com.aetherteam.aetherii.network.AetherIIPacketHandler;

import com.aetherteam.aetherii.AetherII;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent;

public record AlkahestItemSmokePacket(Vec3 pos) {
    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "alkahest_item_smoke");

    public static final StreamCodec<FriendlyByteBuf, AlkahestItemSmokePacket> STREAM_CODEC = StreamCodec.of((b, v) -> {
        AetherIIPacketHandler.VEC.encode(b, v.pos());
    }, b -> new AlkahestItemSmokePacket(AetherIIPacketHandler.VEC.decode(b)));

    public static void execute(AlkahestItemSmokePacket payload, NetworkEvent.Context context) {
        ClientHandler.execute(payload, context);
    }

    static final class ClientHandler {
        // 两版烟雾粒子的运动、生命周期和缩放参数相同，白烟单独覆盖颜色。
        static void smoke(double x, double y, double z, double dx, double dy, double dz) {
            var particle = Minecraft.getInstance().particleEngine.createParticle(ParticleTypes.SMOKE, x, y, z, dx, dy, dz);
            if (particle != null) particle.setColor(0.7294118F, 0.69411767F, 0.7607843F);
        }

        private static void execute(AlkahestItemSmokePacket payload, NetworkEvent.Context context) {
            if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null) {
                for (int i = 0; i < 2; ++i) {
                    double d0 = Minecraft.getInstance().level.getRandom().nextGaussian() * 0.02;
                    double d1 = Minecraft.getInstance().level.getRandom().nextGaussian() * 0.02;
                    double d2 = Minecraft.getInstance().level.getRandom().nextGaussian() * 0.02;
                    smoke(payload.pos().x(), payload.pos().y(), payload.pos().z(), d0, d1, d2);
                }
            }
        }
    }
}
