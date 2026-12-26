package com.aetherteam.aetherii.network.packet.clientbound;
import com.aetherteam.aetherii.network.AetherIIPacketHandler;
import com.aetherteam.aetherii.compat.forge.AetherIIAttachments;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.attachment.AetherIIDataAttachments;
import com.aetherteam.aetherii.entity.passive.Aerbunny;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkEvent;

/** 根据先前保存的数据恢复飞兔骑乘。 */
public record RemountAerbunnyPacket(int vehicleID, int aerbunnyID) {
    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "remount_aerbunny");

    public static final StreamCodec<FriendlyByteBuf, RemountAerbunnyPacket> STREAM_CODEC = StreamCodec.of((b, v) -> {
        AetherIIPacketHandler.INT.encode(b, v.vehicleID());
        AetherIIPacketHandler.INT.encode(b, v.aerbunnyID());
    }, b -> new RemountAerbunnyPacket(AetherIIPacketHandler.INT.decode(b), AetherIIPacketHandler.INT.decode(b)));

    public static void execute(RemountAerbunnyPacket payload, NetworkEvent.Context context) {
        ClientHandler.execute(payload, context);
    }

    private static final class ClientHandler {
        private static void execute(RemountAerbunnyPacket payload, NetworkEvent.Context context) {
            if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null) {
                Level level = Minecraft.getInstance().player.level();
                if (level.getEntity(payload.vehicleID()) instanceof Player player && level.getEntity(payload.aerbunnyID()) instanceof Aerbunny aerbunny) {
                    aerbunny.startRiding(player, true, false);
                    AetherIIAttachments.get(player, AetherIIDataAttachments.AERBUNNY_MOUNT).setMountedAerbunny(aerbunny);
                }
            }
        }
    }
}
