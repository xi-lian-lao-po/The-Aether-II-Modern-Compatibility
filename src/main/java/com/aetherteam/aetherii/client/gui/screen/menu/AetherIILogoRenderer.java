package com.aetherteam.aetherii.client.gui.screen.menu;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.client.AetherIIColorResolvers.ARGB;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.LogoRenderer;
import net.minecraft.resources.ResourceLocation;

public class AetherIILogoRenderer extends LogoRenderer {
    private static final ResourceLocation AETHER_LOGO = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/gui/title/aether_ii.png");
    private final boolean keepLogoThroughFade;

    public AetherIILogoRenderer(boolean keepLogoThroughFade) {
        super(keepLogoThroughFade);
        this.keepLogoThroughFade = keepLogoThroughFade;
    }

    @Override
    public void renderLogo(GuiGraphics guiGraphics, int screenWidth, float transparency) {
        this.renderLogo(guiGraphics, screenWidth, transparency, 30);
    }

    @Override
    public void renderLogo(GuiGraphics guiGraphics, int screenWidth, float transparency, int height) {
        float f = this.keepLogoThroughFade ? 1.0F : transparency;
        int i = ARGB.white(f);
        int logoX = (int) ((screenWidth / 2.0F - (218.0F / 2.0F)));
        int logoY = 16;
        ARGB.tint(guiGraphics, i);
        guiGraphics.blit(AETHER_LOGO, logoX, logoY, 0, 0, 218, 70, 218, 70);
        guiGraphics.setColor(1, 1, 1, 1);
    }
}
