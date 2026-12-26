package com.aetherteam.aetherii.mixin.mixins.common;

import com.aetherteam.aetherii.item.BeastPeltBundleItem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerMenu.class)
public abstract class BundleMenuMixin {
    @Inject(method = "clicked", at = @At("HEAD"))
    private void aether_ii$resetSelection(int index, int button, ClickType type, Player player, CallbackInfo ci) {
        if (type != ClickType.QUICK_MOVE && type != ClickType.SWAP && type != ClickType.THROW) return;
        var menu = (AbstractContainerMenu) (Object) this;
        if (index < 0 || index >= menu.slots.size()) return;
        var stack = menu.getSlot(index).getItem();
        if (stack.getItem() instanceof BeastPeltBundleItem && BeastPeltBundleItem.selected(stack) >= 0)
            BeastPeltBundleItem.select(stack, -1);
    }
}
