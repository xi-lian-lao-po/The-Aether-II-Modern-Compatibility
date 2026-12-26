package com.aetherteam.aetherii.item;

import com.aetherteam.aetherii.item.ItemDefaults;
import com.aetherteam.aetherii.compat.forge.AetherIIItemData;
import com.aetherteam.aetherii.item.components.AetherIIDataComponents;
import java.util.ArrayList;
import java.util.Optional;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.ItemStack;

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
        int index = ItemDefaults.getOrDefault(stack, AetherIIDataComponents.BUNDLE_SELECTION.get(), -1);
        return index >= 0 && index < visibleCount(contents(stack)) ? index : -1;
    }

    public static void select(ItemStack stack, int index) {
        if (index < 0) AetherIIItemData.remove(stack, AetherIIDataComponents.BUNDLE_SELECTION.get());
        else AetherIIItemData.set(stack, AetherIIDataComponents.BUNDLE_SELECTION.get(), index);
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        var contents = contents(stack);
        return contents.isEmpty() ? super.getTooltipImage(stack) : Optional.of(new Preview(contents, selected(stack)));
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack stack, ItemStack carried, Slot slot, ClickAction action, Player player, SlotAccess access) {
        int index = selected(stack);
        if (index >= 0 && slot.allowModification(player)) {
            if (action == ClickAction.SECONDARY && carried.isEmpty() && stack.getCount() == 1 && index > 0) {
                // 旧版取出逻辑从首位移除。仅在取出的一刻调整顺序，其余物品相对次序不变。
                var items = new ArrayList<>(contents(stack).items());
                items.add(0, items.remove(index));
                var entries = new net.minecraft.nbt.ListTag();
                for (var item : items) entries.add(item.save(new net.minecraft.nbt.CompoundTag()));
                stack.getOrCreateTag().put("Items", entries);
            }
            select(stack, -1);
        }
        return super.overrideOtherStackedOnMe(stack, carried, slot, action, player, access);
    }

    public record BundleContents(java.util.List<ItemStack> items) {
        public boolean isEmpty() { return items.isEmpty(); }
        public int size() { return items.size(); }
        public ItemStack getItemUnsafe(int index) { return items.get(index); }
    }

    public static BundleContents contents(ItemStack stack) {
        var items = new ArrayList<ItemStack>();
        if (stack.hasTag()) {
            var entries = stack.getTag().getList("Items", 10);
            for (int i = 0; i < entries.size(); i++) items.add(ItemStack.of(entries.getCompound(i)));
        }
        return new BundleContents(java.util.List.copyOf(items));
    }

    @Override
    public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientItemExtensions> consumer) {
        com.aetherteam.aetherii.client.AetherIIClientExtensions.initializeItem(com.aetherteam.aetherii.item.ItemDefaults.registrationPath(), consumer);
    }
}
