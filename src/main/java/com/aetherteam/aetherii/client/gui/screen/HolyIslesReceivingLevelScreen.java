package com.aetherteam.aetherii.client.gui.screen;

import com.aetherteam.aetherii.attachment.AetherIIDataAttachments;
import com.aetherteam.aetherii.block.AetherIIBlocks;
import com.aetherteam.aetherii.compat.forge.AetherIIAttachments;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;

public class HolyIslesReceivingLevelScreen extends ReceivingLevelScreen {
    private boolean isInAetherPortal;
    private float portalIntensity;
    private float oPortalIntensity;

    public HolyIslesReceivingLevelScreen() {
        super();
        if (Minecraft.getInstance().player != null) {
            var data = AetherIIAttachments.get(Minecraft.getInstance().player, AetherIIDataAttachments.PLAYER);
            this.isInAetherPortal = data.getPortalIntensity() > 0 || data.getOldPortalIntensity() > 0;
            this.portalIntensity = data.getPortalIntensity();
            this.oPortalIntensity = data.getOldPortalIntensity();
        }
    }

    @Override
    public void renderDirtBackground(GuiGraphics guiGraphics) {
        if (this.isInAetherPortal) {
            guiGraphics.blit(0, 0, 0, guiGraphics.guiWidth(), guiGraphics.guiHeight(), Minecraft.getInstance().getBlockRenderer().getBlockModel(AetherIIBlocks.AETHER_PORTAL.get().defaultBlockState()).getParticleIcon());
        } else {
            super.renderDirtBackground(guiGraphics);
        }
    }

    @Override
    public void onClose() {
        if (Minecraft.getInstance().player != null && this.isInAetherPortal) {
            var data = AetherIIAttachments.get(Minecraft.getInstance().player, AetherIIDataAttachments.PLAYER);
            data.portalIntensity = this.portalIntensity;
            data.oPortalIntensity = this.oPortalIntensity;
        }
        super.onClose();
    }
}
