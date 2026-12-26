package com.aetherteam.aetherii.mixin.mixins.client;

import com.aetherteam.aetherii.client.renderer.entity.AerwhaleRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MobRenderer.class)
public abstract class AerwhaleLeashMixin {
    @Inject(method = "renderLeash", at = @At("HEAD"), cancellable = true)
    private void aether_ii$renderQuadLeash(Mob subject, float partial, PoseStack poses, MultiBufferSource buffers,
                                           Entity holder, CallbackInfo ci) {
        if (AerwhaleRenderer.renderQuadLeash(subject, holder, partial, poses, buffers)) ci.cancel();
    }
}
