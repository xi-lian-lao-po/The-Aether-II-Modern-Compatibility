package com.aetherteam.aetherii.client.gui.component.toast;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.compat.forge.GuiSpriteHelper;
import com.aetherteam.aetherii.network.packet.clientbound.GuidebookNotification;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class GuidebookToast implements Toast {
    private static final ResourceLocation BACKGROUND_SPRITE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "toast/guidebook");
    private final GuidebookNotification.Type type;
    private final GuidebookNotification.Icons icon;
    private long lastChanged;
    private boolean changed;
    private Toast.Visibility wantedVisibility = Toast.Visibility.HIDE;

    public GuidebookToast(GuidebookNotification.Type type, GuidebookNotification.Icons icon) {
        this.type = type;
        this.icon = icon;
    }

    @Override
    public Visibility render(GuiGraphics guiGraphics, ToastComponent toastManager, long timeSinceLastVisible) {
        Font font = toastManager.getMinecraft().font;
        if (this.changed) {
            this.lastChanged = timeSinceLastVisible;
            this.changed = false;
        }
        this.wantedVisibility = (double) (timeSinceLastVisible - this.lastChanged) >= 5000.0 * toastManager.getNotificationDisplayTimeMultiplier() ? Toast.Visibility.HIDE : Toast.Visibility.SHOW;

        GuiSpriteHelper.blitSprite(guiGraphics, BACKGROUND_SPRITE, 0, 0, this.width(), this.height());
        GuiSpriteHelper.blitSprite(guiGraphics, this.type.sprite(), 0, 0, this.width(), this.height());
        GuiSpriteHelper.blitSprite(guiGraphics, this.icon.sprite(), 6, 8, 22, 16);
        guiGraphics.drawString(font, Component.translatable(this.icon.title()), 32, 7, -13423317, false);
        guiGraphics.drawString(font, Component.translatable("gui.aether_ii.toast.guidebook.description"), 32, 18, -724497, false);
        return this.wantedVisibility;
    }
}
