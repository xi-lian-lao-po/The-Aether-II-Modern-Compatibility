package com.aetherteam.aetherii.client;

import com.aetherteam.aetherii.item.BeastPeltBundleItem;
import com.aetherteam.aetherii.network.packet.serverbound.BundleSelectionPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.component.BundleContents;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.network.PacketDistributor;

final class BundleSelection {
    private static Slot hovered;
    private static AbstractContainerMenu menu;
    private static double remainder;

    static void scroll(ScreenEvent.MouseScrolled.Pre event) {
        var player = Minecraft.getInstance().player;
        if (player == null || player.isSpectator() || !(event.getScreen() instanceof AbstractContainerScreen<?> screen)) return;
        Slot slot = screen.getSlotUnderMouse();
        if (slot == null || !slot.isActive() || !(slot.getItem().getItem() instanceof BeastPeltBundleItem)
                || !slot.allowModification(player)) return;
        var stack = slot.getItem();
        int count = BeastPeltBundleItem.visibleCount(stack.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY));
        if (count == 0) return;
        var current = player.containerMenu;
        // 创造物品栏会包装实际槽位，按栈身份找回同步菜单中的索引。
        Slot target = current.slots.stream().filter(candidate -> candidate.getItem() == stack).findFirst().orElse(null);
        if (target == null) return;
        event.setCanceled(true);
        if (hovered != target || menu != current) {
            clear();
            hovered = target;
            menu = current;
        }
        double delta = event.getScrollDeltaY() == 0 ? -event.getScrollDeltaX() : event.getScrollDeltaY();
        if (delta * remainder < 0) remainder = 0;
        remainder += delta;
        int steps = (int) remainder;
        if (steps == 0) return;
        remainder -= steps;
        int previous = BeastPeltBundleItem.selected(stack);
        int next = Math.floorMod(Math.max(-1, previous - Integer.signum(steps)), count);
        if (previous != next) sync(next);
    }

    static void afterRender(ScreenEvent.Render.Post event) {
        if (hovered == null) return;
        if (event.getScreen() instanceof AbstractContainerScreen<?> screen && screen.getSlotUnderMouse() != null
                && screen.getSlotUnderMouse().getItem() == hovered.getItem()) return;
        clear();
    }

    static void clear() {
        var player = Minecraft.getInstance().player;
        if (hovered != null && player != null && menu == player.containerMenu
                && BeastPeltBundleItem.selected(hovered.getItem()) >= 0) sync(-1);
        remainder = 0;
        hovered = null;
        menu = null;
    }

    private static void sync(int index) {
        BeastPeltBundleItem.select(hovered.getItem(), index);
        PacketDistributor.sendToServer(new BundleSelectionPacket(menu.containerId, hovered.index, index));
    }

    record Tooltip(BeastPeltBundleItem.Preview preview) implements ClientTooltipComponent {
        @Override
        public int getHeight() {
            return Math.min(3, (preview.contents().size() + 3) / 4) * 20 + (preview.selected() < 0 ? 2 : 14);
        }

        @Override
        public int getWidth(Font font) {
            return preview.selected() < 0 ? 80 : Math.max(80, font.width(preview.contents().getItemUnsafe(preview.selected()).getHoverName()));
        }

        @Override
        public void renderImage(Font font, int x, int y, GuiGraphics graphics) {
            var contents = preview.contents();
            int visible = BeastPeltBundleItem.visibleCount(contents);
            int bottom = y + (Math.min(3, (contents.size() + 3) / 4) - 1) * 20;
            int center = x + getWidth(font) / 2;
            for (int i = 0; i < visible; i++) {
                int left = center + 20 - i % 4 * 20;
                int top = bottom - i / 4 * 20;
                graphics.fill(left, top, left + 20, top + 20, 0x99504038);
                graphics.renderOutline(left, top, 20, 20, i == preview.selected() ? 0xffffffff : 0xff886644);
                var item = contents.getItemUnsafe(i);
                graphics.renderItem(item, left + 2, top + 2);
                graphics.renderItemDecorations(font, item, left + 2, top + 2);
            }
            if (visible < contents.size()) {
                int extra = 0;
                for (int i = visible; i < contents.size(); i++) extra += contents.getItemUnsafe(i).getCount();
                graphics.drawCenteredString(font, "+" + extra, center - 30, y + 6, 0xffffffff);
            }
            if (preview.selected() >= 0)
                graphics.drawCenteredString(font, contents.getItemUnsafe(preview.selected()).getHoverName(), center, bottom + 22, 0xffffffff);
        }
    }
}
