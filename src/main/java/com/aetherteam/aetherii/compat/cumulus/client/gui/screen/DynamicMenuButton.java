package com.aetherteam.aetherii.compat.cumulus.client.gui.screen;

import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraftforge.common.ForgeConfigSpec;
import org.jetbrains.annotations.Nullable;

public class DynamicMenuButton extends Button {
    private final int originX;
    private List<ForgeConfigSpec.ConfigValue<Boolean>> displayConfigs = List.of();
    private List<ForgeConfigSpec.ConfigValue<Boolean>> offsetConfigs = List.of();
    public boolean enabled = true;

    public DynamicMenuButton(Button.Builder builder) {
        super(builder);
        this.originX = this.getX();
    }

    @Override
    public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        refresh();
        if (visible) super.renderWidget(guiGraphics, mouseX, mouseY, partialTicks);
    }

    public void refresh() {
        if (this.shouldRender()) {
            this.enabled = true;
            this.active = true;
            this.visible = true;
            this.setX(this.getOriginX() + gatherOffsets(this.offsetConfigs));

        } else {
            this.enabled = false;
            this.active = false;
            this.visible = false;
        }
    }

    private boolean shouldRender() {
        for (ForgeConfigSpec.ConfigValue<Boolean> value : this.displayConfigs) {
            if (!value.get()) {
                return false;
            }
        }
        return true;
    }

    private int gatherOffsets(@Nullable List<ForgeConfigSpec.ConfigValue<Boolean>> configs) {
        int offset = 0;
        if (configs != null) {
            for (ForgeConfigSpec.ConfigValue<Boolean> value : configs) {
                if (value.get()) {
                    offset -= 24;
                }
            }
        }
        return offset;
    }

    @SafeVarargs
    public final void setDisplayConfigs(ForgeConfigSpec.ConfigValue<Boolean>... displayConfigs) {
        this.displayConfigs = List.of(displayConfigs);
    }

    @SafeVarargs
    public final void setOffsetConfigs(ForgeConfigSpec.ConfigValue<Boolean>... offsetConfigs) {
        this.offsetConfigs = List.of(offsetConfigs);
    }

    public int getOriginX() {
        return this.originX;
    }
}
