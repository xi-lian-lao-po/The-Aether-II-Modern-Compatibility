package com.aetherteam.aetherii.client.gui;

import com.aetherteam.aetherii.client.gui.component.toast.GuidebookToast;
import com.aetherteam.aetherii.compat.forge.GuiSpriteHelper;
import com.aetherteam.aetherii.compat.forge.WidgetSprites;
import com.aetherteam.aetherii.network.packet.clientbound.GuidebookNotification;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Quaternionf;

public class GuidebookUtil {
    public static class SpriteButton extends ImageButton {
        private final WidgetSprites sprites;

        public SpriteButton(int x, int y, int width, int height,
                            WidgetSprites sprites, OnPress click) {
            super(x, y, width, height, 0, 0, sprites.enabled(), click);
            this.sprites = sprites;
        }

        @Override
        public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            RenderSystem.enableDepthTest();
            GuiSpriteHelper.blitSprite(graphics,
                    sprites.get(isActive(), isHoveredOrFocused()), getX(), getY(), width, height);
        }
    }

    public static void addGuidebookToast(GuidebookNotification.Type toastType, GuidebookNotification.Icons toastIcon) {
        GuidebookToast toast = new GuidebookToast(toastType, toastIcon);
        Minecraft.getInstance().getToasts().addToast(toast);
    }

    public static void preview(GuiGraphics graphics, LivingEntity entity, int x0, int y0, int x1, int y1,
                               float size, float offset, float body, float yaw, float pitch,
                               Quaternionf rotation, Quaternionf camera) {
        float oldBody = entity.yBodyRot;
        float oldYaw = entity.getYRot();
        float oldPitch = entity.getXRot();
        float oldHead = entity.yHeadRot;
        float oldHeadO = entity.yHeadRotO;
        graphics.enableScissor(x0, y0, x1, y1);
        try {
            entity.yBodyRot = body;
            entity.setYRot(body + yaw);
            entity.setXRot(pitch);
            entity.yHeadRot = entity.yHeadRotO = entity.getYRot();
            float scale = entity.getScale();
            float factor = size / scale;
            float offsetY = (entity.getBbHeight() / 2.0F + offset * scale) * factor;
            graphics.pose().pushPose();
            try {
                int pixels = Math.max(1, Math.round(factor));
                float ratio = factor / pixels;
                // 补偿原版在缩放前沿深度轴平移的五十个单位；垂直偏移在旋转前施加于屏幕坐标系（+Y 向下）。
                graphics.pose().translate((x0 + x1) / 2.0F, (y0 + y1) / 2.0F + offsetY, 50.0F * (1.0F - ratio));
                graphics.pose().scale(ratio, ratio, ratio);
                InventoryScreen.renderEntityInInventory(graphics, 0, 0, pixels, rotation, camera, entity);
            } finally {
                graphics.pose().popPose();
            }
        } finally {
            entity.yBodyRot = oldBody;
            entity.setYRot(oldYaw);
            entity.setXRot(oldPitch);
            entity.yHeadRot = oldHead;
            entity.yHeadRotO = oldHeadO;
            graphics.disableScissor();
        }
    }
}
