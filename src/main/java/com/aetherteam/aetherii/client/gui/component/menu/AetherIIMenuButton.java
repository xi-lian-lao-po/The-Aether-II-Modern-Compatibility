package com.aetherteam.aetherii.client.gui.component.menu;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.client.AetherIIColorResolvers.ARGB;
import com.aetherteam.aetherii.client.gui.screen.menu.AetherIITitleScreen;
import com.aetherteam.aetherii.compat.forge.GuiSpriteHelper;
import com.aetherteam.aetherii.compat.forge.WidgetSprites;
import com.aetherteam.aetherii.mixin.mixins.client.accessor.ButtonAccessor;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class AetherIIMenuButton extends Button {
    private static final WidgetSprites AETHER_WIDGETS = new WidgetSprites(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "title/button"), ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "title/button_highlighted"));
    private static final WidgetSprites MAKESHIP_WIDGETS = new WidgetSprites(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "title/makeship_button"), ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "title/makeship_button_highlighted"));
    public final int originalX;
    public final int originalY;
    public int hoverOffset;
    public int buttonCountOffset;
    public boolean serverButton;
    public boolean makeshipButton;

    public AetherIIMenuButton(AetherIITitleScreen screen, Builder builder) {
        super(builder);
        this.originalX = this.getX();
        this.originalY = this.getY();
        this.hoverOffset = 0;
    }

    public AetherIIMenuButton(AetherIITitleScreen screen, Button oldButton) {
        this(screen, new Builder(oldButton.getMessage(), ((ButtonAccessor) oldButton).aether_ii$getOnPress()).bounds(oldButton.getX(), oldButton.getY(), oldButton.getWidth(), oldButton.getHeight()).createNarration((button) -> ((ButtonAccessor) oldButton).callCreateNarrationMessage()));
        oldButton.visible = false;
        oldButton.active = false;
    }

    @Override
    public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        PoseStack poseStack = guiGraphics.pose();
        Minecraft minecraft = Minecraft.getInstance();
        Font font = minecraft.font;

        ResourceLocation location = !this.makeshipButton ? AETHER_WIDGETS.get(this.isActive(), this.isHoveredOrFocused()) : MAKESHIP_WIDGETS.get(this.isActive(), this.isHoveredOrFocused());

        if (!this.makeshipButton) {
            ARGB.tint(guiGraphics, ARGB.white(this.alpha));
            GuiSpriteHelper.blitSprite(guiGraphics, location, 200, 20, 0, 0, this.getX() + this.hoverOffset, this.getY(), 200, 20);
            guiGraphics.setColor(1, 1, 1, 1);
        } else {
            ARGB.tint(guiGraphics, ARGB.white(this.alpha));
            GuiSpriteHelper.blitSprite(guiGraphics, location, 900 / 7, 524 / 7, 0, 0, this.getX(), this.getY(), 900 / 7, 524 / 7);
            guiGraphics.setColor(1, 1, 1, 1);
        }

        poseStack.pushPose();
        float textX = this.getX() + 35 + this.hoverOffset;
        float textY = this.getY() + (this.height - 8) / 2.0F;
        poseStack.translate(textX, textY, 0);
        if (!this.makeshipButton) {
            guiGraphics.drawString(font, this.getMessage(), 0, 0, this.getTextColor(mouseX, mouseY) | Mth.ceil(this.alpha * 255.0F) << 24);
        }
        poseStack.popPose();
    }

    /** 根据鼠标悬停状态确定按钮文本颜色。 */
    public int getTextColor(int mouseX, int mouseY) {
        if (!this.serverButton) {
            return this.isMouseOver(mouseX, mouseY) ? 11391231 : 13948116;
        } else {
            return this.isMouseOver(mouseX, mouseY) ? 4407144 : 15457113;
        }
    }
}
