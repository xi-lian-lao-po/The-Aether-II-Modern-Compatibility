package com.aetherteam.aetherii.client.gui.screen.menu;

import java.util.function.BiConsumer;
import net.minecraft.client.gui.GuiGraphics;

public interface CustomBranding {
    boolean forEachLineBranding(boolean includeMC, boolean reverse, BiConsumer<Integer, String> lineConsumer, GuiGraphics guiGraphics, int i);

    boolean forEachAboveCopyrightLineBranding(BiConsumer<Integer, String> lineConsumer, GuiGraphics guiGraphics, int i);
}
