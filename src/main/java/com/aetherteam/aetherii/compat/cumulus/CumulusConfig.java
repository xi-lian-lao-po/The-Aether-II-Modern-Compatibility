package com.aetherteam.aetherii.compat.cumulus;

import net.minecraftforge.common.ForgeConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

public class CumulusConfig {
    public static class Client {
        public final ForgeConfigSpec.ConfigValue<Boolean> enable_menu_api;
        public final ForgeConfigSpec.ConfigValue<String> active_menu;
        public final ForgeConfigSpec.ConfigValue<Boolean> enable_menu_list_button;

        public Client(ForgeConfigSpec.Builder builder) {
            builder.push("Menu");
            this.enable_menu_api = builder
                    .comment("启用标题菜单切换")
                    .translation("config.cumulus_menus.client.menu.enable_menu_api")
                    .define("Enable Menu API", true);
            this.active_menu = builder
                    .comment("当前标题菜单标识")
                    .translation("config.cumulus_menus.client.menu.active_menu")
                    .define("Active Menu", "minecraft:minecraft");
            this.enable_menu_list_button = builder
                    .comment("在标题界面右上角显示菜单选择按钮")
                    .translation("config.cumulus_menus.client.menu.enable_menu_list_button")
                    .define("Enables menu selection button", true);
            builder.pop();
        }
    }

    public static final ForgeConfigSpec CLIENT_SPEC;
    public static final Client CLIENT;

    static {
        Pair<Client, ForgeConfigSpec> pair = new ForgeConfigSpec.Builder().configure(Client::new);
        CLIENT_SPEC = pair.getRight();
        CLIENT = pair.getLeft();
    }
}
