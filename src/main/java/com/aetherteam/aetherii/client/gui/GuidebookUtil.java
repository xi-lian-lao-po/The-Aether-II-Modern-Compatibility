package com.aetherteam.aetherii.client.gui;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.client.gui.GuiGraphics;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import com.aetherteam.aetherii.client.gui.component.toast.GuidebookToast;
import com.aetherteam.aetherii.network.packet.clientbound.GuidebookNotification;
import net.minecraft.client.Minecraft;

public class GuidebookUtil {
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
            Vector3f translation = new Vector3f(0, entity.getBbHeight() / 2 + offset * scale, 0);
            InventoryScreen.renderEntityInInventory(graphics, (x0 + x1) / 2F, (y0 + y1) / 2F,
                    size / scale, translation, rotation, camera, entity);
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
