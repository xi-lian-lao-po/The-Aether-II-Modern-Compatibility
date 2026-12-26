package com.aetherteam.aetherii.client;

import com.aetherteam.aetherii.item.components.AetherIIDataComponents;
import com.aetherteam.aetherii.mixin.mixins.client.accessor.GuiAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public final class ClientFeedback {
    public static void currency(Player player, int amount) {
        GuiAccessor gui = (GuiAccessor) Minecraft.getInstance().gui;
        player.displayClientMessage(Component.translatable("aether_ii.tooltip.item.currency.amount", amount).withColor(15066623), true);
        if (gui.aether$getOverlayMessageString() != null && gui.aether$getOverlayMessageTime() > 0) {
            gui.aether$setOverlayMessageTime(30);
        }
    }

    public static void dungeonMarker(Level level, BlockPos pos, Block block, boolean invisible, ParticleOptions particle) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.gameMode == null || minecraft.gameMode.getPlayerMode() != GameType.CREATIVE
                || minecraft.player == null || minecraft.level == null) return;
        if (!(minecraft.player.getMainHandItem().getItem() instanceof BlockItem held) || held.getBlock() != block) return;
        var entity = level.getBlockEntity(pos);
        if (invisible || entity == null || !entity.collectComponents().has(AetherIIDataComponents.BLOCK_STATE.get())) {
            minecraft.level.addParticle(particle, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 0.0, 0.0, 0.0);
        }
    }
}
