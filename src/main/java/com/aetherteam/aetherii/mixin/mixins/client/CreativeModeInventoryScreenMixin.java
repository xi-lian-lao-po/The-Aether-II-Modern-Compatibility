package com.aetherteam.aetherii.mixin.mixins.client;

import com.aetherteam.aetherii.attachment.AetherIIDataAttachments;
import com.aetherteam.aetherii.compat.forge.AetherIIAttachments;
import com.aetherteam.aetherii.compat.forge.AetherIINetwork;
import com.aetherteam.aetherii.network.packet.serverbound.ClearAccessoriesPacket;
import com.aetherteam.aetherii.network.packet.serverbound.ClearCurrencyPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CreativeModeInventoryScreen.class)
public class CreativeModeInventoryScreenMixin {
    @Shadow private Slot destroyItemSlot;

    // 在遍历物品栏前只发送一次清空请求。
    @Inject(method = "slotClicked(Lnet/minecraft/world/inventory/Slot;IILnet/minecraft/world/inventory/ClickType;)V", at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen;destroyItemSlot:Lnet/minecraft/world/inventory/Slot;", ordinal = 0))
    public void slotClicked(Slot slot, int slotId, int buttonNum, ClickType containerInput, CallbackInfo ci) {
        if (slot == null || slot != destroyItemSlot || containerInput != ClickType.QUICK_MOVE) return;
        AetherIINetwork.sendToServer(new ClearAccessoriesPacket());
        AetherIINetwork.sendToServer(new ClearCurrencyPacket());
        if (Minecraft.getInstance().player != null) {
            AetherIIAttachments.get(Minecraft.getInstance().player, AetherIIDataAttachments.CURRENCY).setAmount(0);
        }
    }
}
