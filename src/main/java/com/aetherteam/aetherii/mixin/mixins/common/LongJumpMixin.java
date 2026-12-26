package com.aetherteam.aetherii.mixin.mixins.common;

import com.aetherteam.aetherii.block.AetherIIBlocks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.behavior.LongJumpToRandomPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LongJumpToRandomPos.class)
public class LongJumpMixin {
    @Inject(method = "checkExtraStartConditions(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Mob;)Z", at = @At("HEAD"), cancellable = true)
    private void aetherII$checkGel(ServerLevel level, Mob mob,
                                 CallbackInfoReturnable<Boolean> cir) {
        // 此版本没有原版旋风人，兼容沿用通用长跳行为的移植实体。
        if (BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).getPath().equals("breeze")
                && level.getBlockState(mob.getOnPos()).is(AetherIIBlocks.GEL_BLOCK.get())) cir.setReturnValue(false);
    }
}
