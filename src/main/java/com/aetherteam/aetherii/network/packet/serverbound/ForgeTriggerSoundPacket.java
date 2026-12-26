package com.aetherteam.aetherii.network.packet.serverbound;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.inventory.menu.ArkeniumForgeMenu;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;

public record ForgeTriggerSoundPacket() {
    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "forge_trigger_sound");

    public static final StreamCodec<FriendlyByteBuf, ForgeTriggerSoundPacket> STREAM_CODEC = StreamCodec.of((buf, packet) -> packet.write(buf),
            ForgeTriggerSoundPacket::decode);

    public void write(FriendlyByteBuf buf) {

    }

    public static ForgeTriggerSoundPacket decode(FriendlyByteBuf buf) {
        return new ForgeTriggerSoundPacket();
    }

    public static void execute(ForgeTriggerSoundPacket payload, NetworkEvent.Context context) {
        Player playerEntity = context.getSender();
        if (playerEntity.containerMenu instanceof ArkeniumForgeMenu menu) {
            if (menu.stillValid(playerEntity)) {
                menu.playSound();
            }
        }
    }
}
