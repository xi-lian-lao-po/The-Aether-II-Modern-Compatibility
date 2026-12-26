package com.aetherteam.aetherii.mixin.mixins.client;

import com.aetherteam.aetherii.api.entity.CustomPickItemEntity;
import com.aetherteam.aetherii.network.packet.serverbound.PickEntityPacket;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.network.PacketDistributor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Minecraft.class)
public class PickEntityMixin {
    @WrapOperation(method = "pickBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getPickedResult(Lnet/minecraft/world/phys/HitResult;)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack pickEntity(Entity entity, HitResult hit, Operation<ItemStack> original) {
        if (entity instanceof CustomPickItemEntity) {
            PacketDistributor.sendToServer(new PickEntityPacket(entity.getId(), Screen.hasControlDown()));
            return ItemStack.EMPTY;
        }
        return original.call(entity, hit);
    }
}
