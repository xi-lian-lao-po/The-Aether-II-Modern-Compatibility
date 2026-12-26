package com.aetherteam.aetherii.mixin.mixins.client;

import com.aetherteam.aetherii.api.entity.CustomPickItemEntity;
import com.aetherteam.aetherii.compat.forge.AetherIINetwork;
import com.aetherteam.aetherii.network.packet.serverbound.PickEntityPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Minecraft.class)
public class PickEntityMixin {
    @Redirect(method = "pickBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getPickedResult(Lnet/minecraft/world/phys/HitResult;)Lnet/minecraft/world/item/ItemStack;", remap = false))
    private ItemStack pickEntity(Entity entity, HitResult hit) {
        if (entity instanceof CustomPickItemEntity) {
            AetherIINetwork.sendToServer(new PickEntityPacket(entity.getId(), Screen.hasControlDown()));
            return ItemStack.EMPTY;
        }
        return entity.getPickedResult(hit);
    }
}
