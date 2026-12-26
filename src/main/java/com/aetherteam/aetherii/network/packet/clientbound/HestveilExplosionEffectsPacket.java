package com.aetherteam.aetherii.network.packet.clientbound;
import com.aetherteam.aetherii.network.AetherIIPacketHandler;

import com.aetherteam.aetherii.AetherII;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent;

public record HestveilExplosionEffectsPacket(BlockPos pos) {
    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "hestveil_explosion_effects");

    public static final StreamCodec<FriendlyByteBuf, HestveilExplosionEffectsPacket> STREAM_CODEC = StreamCodec.of((b, v) -> {
        AetherIIPacketHandler.POS.encode(b, v.pos());
    }, b -> new HestveilExplosionEffectsPacket(AetherIIPacketHandler.POS.decode(b)));

    public static void execute(HestveilExplosionEffectsPacket payload, NetworkEvent.Context context) {
        ClientHandler.execute(payload, context);
    }

    private static final class ClientHandler {
        private static void execute(HestveilExplosionEffectsPacket payload, NetworkEvent.Context context) {
            if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null) {
                for (Entity entity : Minecraft.getInstance().level.getEntities(null, new AABB(payload.pos()))) {
                    if (entity instanceof LivingEntity livingEntity) {
                        double d10 = net.minecraft.world.item.enchantment.ProtectionEnchantment.getExplosionKnockbackAfterDampener(livingEntity, 0.225);
                        double d5 = (livingEntity.getX() - payload.pos().getX()) * d10;
                        double d7 = (livingEntity.getEyeY() - payload.pos().getY()) * d10 * 0.25;
                        double d9 = (livingEntity.getZ() - payload.pos().getZ()) * d10;
                        livingEntity.setDeltaMovement(livingEntity.getDeltaMovement().add(new Vec3(d5, d7, d9)));
                    }
                }
            }
        }
    }
}
