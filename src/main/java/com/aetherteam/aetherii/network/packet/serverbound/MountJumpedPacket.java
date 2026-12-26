package com.aetherteam.aetherii.network.packet.serverbound;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.entity.passive.MountableAetherAnimal;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record MountJumpedPacket(int entityID) implements CustomPacketPayload {
    public static final Type<MountJumpedPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "mount_jumped"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MountJumpedPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, MountJumpedPacket::entityID,
            MountJumpedPacket::new
    );

    @Override
    public Type<MountJumpedPacket> type() {
        return TYPE;
    }

    public static void execute(MountJumpedPacket payload, IPayloadContext context) {
        Player sender = context.player();
        if (sender.level().getServer() != null && sender.level().getEntity(payload.entityID()) instanceof MountableAetherAnimal mountableAetherAnimal && sender.getVehicle() != null && sender.getVehicle().equals(mountableAetherAnimal)) {
            if (mountableAetherAnimal.isControlledByLocalInstance() && !((com.aetherteam.aetherii.mixin.mixins.common.accessor.LivingEntityAccessor) mountableAetherAnimal).aether$isJumping()) {
                mountableAetherAnimal.setMountJumping(true);
                mountableAetherAnimal.setEntityOnGround(false);
            }
        }
    }
}
