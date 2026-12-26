package com.aetherteam.aetherii.network.packet.serverbound;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.entity.passive.Moa;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;

public record MoaFlyModeChangePacket(int entityID) {
    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "moa_fly_mode");

    public static final StreamCodec<FriendlyByteBuf, MoaFlyModeChangePacket> STREAM_CODEC = StreamCodec.of((buf, packet) -> packet.write(buf),
            MoaFlyModeChangePacket::decode);

    public void write(FriendlyByteBuf buf) {
        buf.writeInt(this.entityID());
    }

    public static MoaFlyModeChangePacket decode(FriendlyByteBuf buf) {
        int entityID = buf.readInt();
        return new MoaFlyModeChangePacket(entityID);
    }

    public static void execute(MoaFlyModeChangePacket payload, NetworkEvent.Context context) {
        Player playerEntity = context.getSender();
        if (playerEntity.level().getServer() != null && playerEntity.level().getEntity(payload.entityID()) instanceof Moa moa && playerEntity.getVehicle() != null && playerEntity.getVehicle().equals(moa)) {
            if (!moa.onGround()) {
                moa.changeFlyMode();
            }
        }
    }
}
