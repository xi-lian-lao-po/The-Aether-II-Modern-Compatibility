package com.aetherteam.aetherii.mixin.mixins.common;

import com.aetherteam.aetherii.attachment.AetherIIDataAttachments;
import com.aetherteam.aetherii.compat.forge.AetherIIAttachments;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.ItemLike;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Mob.class)
public class LeashableMixin {
    @Redirect(method = "dropLeash(ZZ)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;spawnAtLocation(Lnet/minecraft/world/level/ItemLike;)Lnet/minecraft/world/entity/item/ItemEntity;"))
    private ItemEntity aetherII$dropLeash(Mob instance, ItemLike item) {
        if (AetherIIAttachments.get(instance, AetherIIDataAttachments.LASSO_CONNECTION)) {
            AetherIIAttachments.set(instance, AetherIIDataAttachments.LASSO_CONNECTION, false);
            return null;
        } else {
            return instance.spawnAtLocation(item);
        }
    }
}
