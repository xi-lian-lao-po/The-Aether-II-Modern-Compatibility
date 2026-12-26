package com.aetherteam.aetherii.compat.cumulus.client.gui.screen;

import com.aetherteam.aetherii.compat.cumulus.MenuEvents;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.renderer.PanoramaRenderer;
import net.minecraft.sounds.Music;

// 自定义标题页继承此类，由目标版本现有的标题页钩子切换全景和音乐。
public class MenuTitleScreen extends TitleScreen {
    private PanoramaRenderer panorama;

    public MenuTitleScreen() { super(true); }

    @Override
    public Music getBackgroundMusic() {
        var menu = MenuEvents.activeMenu();
        return menu != null && menu.screen() == this ? menu.music() : super.getBackgroundMusic();
    }

    // 目标版本把全景绘制内联到标题页，替换本实例的渲染器以保留原版淡入及界面叠层。
    @Override
    protected void init() {
        var menu = MenuEvents.activeMenu();
        if (menu != null && menu.screen() == this && panorama == null) {
            panorama = new PanoramaRenderer(menu.panorama().get());
            net.minecraftforge.fml.util.ObfuscationReflectionHelper.setPrivateValue(
                    TitleScreen.class, this, panorama, "f_96729_");
        }
        super.init();
    }
}
