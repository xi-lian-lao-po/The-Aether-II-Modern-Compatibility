package com.aetherteam.aetherii.mixin.mixins.client;

import com.aetherteam.aetherii.client.gui.screen.menu.CustomBranding;
import java.util.function.BiConsumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraftforge.internal.BrandingControl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(TitleScreen.class)
public class TitleScreenMixin {
    @Unique private int aetherII$alpha;

    @ModifyVariable(method = "render", at = @At("STORE"), index = 7)
    private int aetherII$rememberAlpha(int color) {
        return aetherII$alpha = color;
    }

    @Redirect(method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At(value = "INVOKE", target = "Lnet/minecraftforge/internal/BrandingControl;forEachLine(ZZLjava/util/function/BiConsumer;)V", remap = false))
    private void forEachLine(boolean includeMC, boolean reverse, BiConsumer<Integer, String> lineConsumer, GuiGraphics guiGraphics, int mouseX, int mouseY, float partial) {
        int i = aetherII$alpha;
        TitleScreen titleScreen = (TitleScreen) (Object) this;
        if (!(titleScreen instanceof CustomBranding customBranding) || !customBranding.forEachLineBranding(includeMC, reverse, lineConsumer, guiGraphics, i)) {
            BrandingControl.forEachLine(includeMC, reverse, lineConsumer);
        }
    }

    @Redirect(method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At(value = "INVOKE", target = "Lnet/minecraftforge/internal/BrandingControl;forEachAboveCopyrightLine(Ljava/util/function/BiConsumer;)V", remap = false))
    private void forEachLine(BiConsumer<Integer, String> lineConsumer, GuiGraphics guiGraphics, int mouseX, int mouseY, float partial) {
        int i = aetherII$alpha;
        TitleScreen titleScreen = (TitleScreen) (Object) this;
        if (!(titleScreen instanceof CustomBranding customBranding) || !customBranding.forEachAboveCopyrightLineBranding(lineConsumer, guiGraphics, i)) {
            BrandingControl.forEachAboveCopyrightLine(lineConsumer);
        }
    }
}
