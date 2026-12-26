package com.aetherteam.aetherii.network.packet.clientbound;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.attachment.AetherIIDataAttachments;
import com.aetherteam.aetherii.entity.passive.Aerbunny;
import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 根据先前保存的数据恢复飞兔骑乘。 */
public record RemountAerbunnyPacket(int vehicleID, int aerbunnyID) implements CustomPacketPayload {
    public static final Type<RemountAerbunnyPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "remount_aerbunny"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RemountAerbunnyPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT,
            RemountAerbunnyPacket::vehicleID,
            ByteBufCodecs.INT,
            RemountAerbunnyPacket::aerbunnyID,
            RemountAerbunnyPacket::new);

    @Override
    public Type<RemountAerbunnyPacket> type() {
        return TYPE;
    }

    public static void execute(RemountAerbunnyPacket payload, IPayloadContext context) {
        ClientHandler.execute(payload, context);
    }

    private static final class ClientHandler {
        private static void execute(RemountAerbunnyPacket payload, IPayloadContext context) {
            if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null) {
                Level level = Minecraft.getInstance().player.level();
                if (level.getEntity(payload.vehicleID()) instanceof Player player && level.getEntity(payload.aerbunnyID()) instanceof Aerbunny aerbunny) {
                    aerbunny.startRiding(player, true, false);
                    player.getData(AetherIIDataAttachments.AERBUNNY_MOUNT).setMountedAerbunny(aerbunny);
                }
            }
        }
    }
}
