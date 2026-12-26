package com.aetherteam.aetherii.network.packet.clientbound;
import com.aetherteam.aetherii.network.AetherIIPacketHandler;

import com.aetherteam.aetherii.AetherII;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ParticleUtils;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent;

public record FreezingParticlePacket(Block block, BlockPos pos) {
    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "freezing_particles");

    public static final StreamCodec<FriendlyByteBuf, FreezingParticlePacket> STREAM_CODEC = StreamCodec.of((b, v) -> {
        AetherIIPacketHandler.registry(net.minecraft.core.registries.BuiltInRegistries.BLOCK).encode(b, v.block());
        AetherIIPacketHandler.POS.encode(b, v.pos());
    }, b -> new FreezingParticlePacket(AetherIIPacketHandler.registry(net.minecraft.core.registries.BuiltInRegistries.BLOCK).decode(b), AetherIIPacketHandler.POS.decode(b)));

    public static void execute(FreezingParticlePacket payload, NetworkEvent.Context context) {
        ClientHandler.execute(payload, context);
    }

    private static final class ClientHandler {
        private static void execute(FreezingParticlePacket payload, NetworkEvent.Context context) {
            if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null) {
                for (Direction direction : Direction.values()) {
                    for (int i = 0; i < 25; i++) {
                        ParticleUtils.spawnParticleOnFace(net.minecraft.client.Minecraft.getInstance().player.level(), payload.pos(), direction, new BlockParticleOption(ParticleTypes.BLOCK, payload.block().defaultBlockState()), Vec3.ZERO, 0.5F);
                    }
                }
            }
        }
    }
}
