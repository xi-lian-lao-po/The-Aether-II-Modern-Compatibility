package com.aetherteam.aetherii.item;

import com.aetherteam.aetherii.item.components.AetherIIDataComponents;
import java.util.ArrayList;
import java.util.Optional;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;

public final class BeastPeltBundleItem extends BundleItem {
    public BeastPeltBundleItem(Properties properties) {
        super(properties);
    }

    public record Preview(BundleContents contents, int selected) implements TooltipComponent {}

    public static int visibleCount(BundleContents contents) {
        int size = contents.size();
        // 四列三行，超出时为其余物品数量预留一格，末行右对齐。
        return size <= 12 ? size : 11 - Math.floorMod(-size, 4);
    }

    public static int selected(ItemStack stack) {
        int index = stack.getOrDefault(AetherIIDataComponents.BUNDLE_SELECTION.get(), -1);
        return index >= 0 && index < visibleCount(stack.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY)) ? index : -1;
    }

    public static void select(ItemStack stack, int index) {
        if (index < 0) stack.remove(AetherIIDataComponents.BUNDLE_SELECTION.get());
        else stack.set(AetherIIDataComponents.BUNDLE_SELECTION.get(), index);
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        var contents = stack.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
        return contents.isEmpty() ? super.getTooltipImage(stack) : Optional.of(new Preview(contents, selected(stack)));
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack stack, ItemStack carried, Slot slot, ClickAction action, Player player, SlotAccess access) {
        int index = selected(stack);
        if (index >= 0 && slot.allowModification(player)) {
            if (action == ClickAction.SECONDARY && carried.isEmpty() && stack.getCount() == 1 && index > 0) {
                // 旧版取出逻辑从首位移除。仅在取出的一刻调整顺序，其余物品相对次序不变。
                var items = new ArrayList<>(stack.get(DataComponents.BUNDLE_CONTENTS).itemCopyStream().toList());
                items.addFirst(items.remove(index));
                stack.set(DataComponents.BUNDLE_CONTENTS, new BundleContents(items));
            }
            select(stack, -1);
        }
        return super.overrideOtherStackedOnMe(stack, carried, slot, action, player, access);
    }
}
