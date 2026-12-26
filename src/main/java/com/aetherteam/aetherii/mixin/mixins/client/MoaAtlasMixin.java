package com.aetherteam.aetherii.mixin.mixins.client;

import com.aetherteam.aetherii.client.AetherIIAtlases;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.SpriteLoader;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.List;

@Mixin(SpriteLoader.class)
public abstract class MoaAtlasMixin {
    @Shadow @Final private ResourceLocation location;

    // 三张独立图集按实际帧尺寸申请层级，资源包提供更高分辨率时仍可使用完整层级。
    @ModifyVariable(method = "stitch", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int aetherII$moaMipLevel(int requested, @Local(argsOnly = true) List<SpriteContents> sprites) {
        if (!location.equals(AetherIIAtlases.MOA_EYES_SHEET) && !location.equals(AetherIIAtlases.MOA_FEATHER_SHEET)
                && !location.equals(AetherIIAtlases.MOA_KERATIN_SHEET)) return requested;
        for (var sprite : sprites) {
            requested = Math.min(requested, Integer.numberOfTrailingZeros(sprite.width() | sprite.height()));
        }
        return requested;
    }
}
