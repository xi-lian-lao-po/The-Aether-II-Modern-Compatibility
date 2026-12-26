package com.aetherteam.aetherii.network.packet.serverbound;
import com.aetherteam.aetherii.network.AetherIIPacketHandler;
import com.aetherteam.aetherii.compat.forge.AetherIIAttachments;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.attachment.AetherIIDataAttachments;
import com.aetherteam.aetherii.attachment.player.GuidebookDiscoveryAttachment;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;

public record CheckEffectsEntryPacket(MobEffect effect) {
    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "check_effects_entry");

    public static final StreamCodec<FriendlyByteBuf, CheckEffectsEntryPacket> STREAM_CODEC = StreamCodec.of((b, v) -> {
        AetherIIPacketHandler.registry(net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT).encode(b, v.effect());
    }, b -> new CheckEffectsEntryPacket(AetherIIPacketHandler.registry(net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT).decode(b)));

    public static void execute(CheckEffectsEntryPacket payload, NetworkEvent.Context context) {
        Player playerEntity = context.getSender();
        if (playerEntity != null && playerEntity.level().getServer() != null && playerEntity instanceof ServerPlayer serverPlayer) {
            GuidebookDiscoveryAttachment attachment = AetherIIAttachments.get(serverPlayer, AetherIIDataAttachments.GUIDEBOOK_DISCOVERY);
            attachment.getEffectsEntries().forEach((entry) -> {
                if (entry.getEffect().value() == payload.effect()) {
                    entry.getClientValues().values().forEach((info) -> {
                        if (info.isVisible()) {
                            info.view();
                        }
                    });
                }
            });
        }
    }
}
