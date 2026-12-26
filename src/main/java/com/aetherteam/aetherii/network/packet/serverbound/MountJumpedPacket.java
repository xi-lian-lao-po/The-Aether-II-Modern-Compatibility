package com.aetherteam.aetherii.network.packet.serverbound;
import com.aetherteam.aetherii.network.AetherIIPacketHandler;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.entity.passive.MountableAetherAnimal;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;

public record MountJumpedPacket(int entityID) {
    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "mount_jumped");

    public static final StreamCodec<FriendlyByteBuf, MountJumpedPacket> STREAM_CODEC = StreamCodec.of((b, v) -> {
        AetherIIPacketHandler.INT.encode(b, v.entityID());
    }, b -> new MountJumpedPacket(AetherIIPacketHandler.INT.decode(b)));

    public static void execute(MountJumpedPacket payload, NetworkEvent.Context context) {
        Player sender = context.getSender();
        if (sender.level().getServer() != null && sender.level().getEntity(payload.entityID()) instanceof MountableAetherAnimal mountableAetherAnimal && sender.getVehicle() != null && sender.getVehicle().equals(mountableAetherAnimal)) {
            if (mountableAetherAnimal.isControlledByLocalInstance() && !((com.aetherteam.aetherii.mixin.mixins.common.accessor.LivingEntityAccessor) mountableAetherAnimal).aether$isJumping()) {
                mountableAetherAnimal.setMountJumping(true);
                mountableAetherAnimal.setEntityOnGround(false);
            }
        }
    }
}
