package com.aetherteam.aetherii.mixin.mixins.client;

import com.aetherteam.aetherii.network.packet.serverbound.ClearAccessoriesPacket;
import com.aetherteam.aetherii.attachment.AetherIIDataAttachments;
import com.aetherteam.aetherii.network.packet.serverbound.ClearCurrencyPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.neoforged.neoforge.network.PacketDistributor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CreativeModeInventoryScreen.class)
public class CreativeModeInventoryScreenMixin {
    @Inject(method = "slotClicked(Lnet/minecraft/world/inventory/Slot;IILnet/minecraft/world/inventory/ClickType;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/InventoryMenu;getItems()Lnet/minecraft/core/NonNullList;"))
    public void slotClicked(Slot slot, int slotId, int buttonNum, ClickType containerInput, CallbackInfo ci) {
        PacketDistributor.sendToServer(new ClearAccessoriesPacket());
        PacketDistributor.sendToServer(new ClearCurrencyPacket());
        if (Minecraft.getInstance().player != null) {
            Minecraft.getInstance().player.getData(AetherIIDataAttachments.CURRENCY).setAmount(0);
        }
    }
}
