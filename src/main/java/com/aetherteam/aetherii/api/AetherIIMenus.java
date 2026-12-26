package com.aetherteam.aetherii.api;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.client.gui.screen.menu.AetherIITitleScreen;
import com.aetherteam.aetherii.compat.cumulus.api.*;
import net.minecraft.client.renderer.CubeMap;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

@CumulusEntrypoint
public class AetherIIMenus implements MenuInitializer {
    // 图标
    private static final ResourceLocation AETHER_II_ICON = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/gui/menu_api/menu_icon_aether_ii.png");

    // 名称
    private static final Component AETHER_II_NAME = Component.translatable("aether_ii.menu_title.the_aether_ii");

    // 全景图
    public static final ResourceLocation AETHER_II_PANORAMA = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/gui/title/panorama/panorama"); // 由客户端入口注册

    // 菜单
    public static final Menu AETHER_II = new Menu(AETHER_II_ICON, AETHER_II_NAME, new AetherIITitleScreen(), new Menu.Properties().music(AetherIITitleScreen.MENU).panorama(() -> new CubeMap(AETHER_II_PANORAMA)));

    @Override
    public void registerMenus(MenuRegisterCallback menuRegisterCallback) {
        menuRegisterCallback.registerMenu(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "the_aether_ii"), AETHER_II);
    }
}
