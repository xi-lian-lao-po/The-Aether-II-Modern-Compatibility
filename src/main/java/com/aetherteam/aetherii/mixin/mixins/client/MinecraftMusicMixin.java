package com.aetherteam.aetherii.mixin.mixins.client;

import com.aetherteam.aetherii.client.AetherIIClientEventListeners;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.Music;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public class MinecraftMusicMixin {
    // 1.20.1 无 SelectMusicEvent，通过情景音乐返回点接入圣岛与菜单曲目切换逻辑。
    @Inject(method = "getSituationalMusic", at = @At("RETURN"), cancellable = true)
    private void aether_ii$onMusicSelected(CallbackInfoReturnable<Music> cir) {
        Music original = cir.getReturnValue();
        Music selected = AetherIIClientEventListeners.onMusicSelected(original);
        if (selected != original) {
            cir.setReturnValue(selected);
        }
    }
}
