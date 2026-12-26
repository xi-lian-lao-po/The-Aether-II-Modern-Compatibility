package com.aetherteam.aetherii.client.gui.screen.menu;

import com.aetherteam.aetherii.client.gui.component.menu.AetherIIMenuButton;
import com.aetherteam.aetherii.client.sound.AetherIISoundEvents;
import com.aetherteam.aetherii.compat.cumulus.CumulusConfig;
import com.aetherteam.aetherii.compat.cumulus.client.gui.screen.DynamicMenuButton;
import com.aetherteam.aetherii.compat.cumulus.client.gui.screen.MenuTitleScreen;
import com.aetherteam.aetherii.mixin.mixins.client.accessor.TitleScreenAccessor;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.Music;
import net.minecraftforge.internal.BrandingControl;

public class AetherIITitleScreen extends MenuTitleScreen implements TitleScreenBehavior, CustomBranding {
    public static final Music MENU = new Music(AetherIISoundEvents.MUSIC_MENU.getHolder().orElseThrow(), 0, 0, true);
    private Map<Component, AbstractWidget> widgetsByName = new HashMap<>();

    public int buttonRows = 0;
    public int lastY = 0;

    public AetherIITitleScreen() {
        super();
        TitleScreenAccessor accessor = ((TitleScreenAccessor) this);
        accessor.aetherII$setFading(true);
        accessor.aetherII$setLogoRenderer(new AetherIILogoRenderer(false));
    }

    @Override
    protected void init() {
        TitleScreenAccessor accessor = (TitleScreenAccessor) this;
        this.buttonRows = 0;
        this.lastY = 0;
        super.init();
        if (this.minecraft != null) {
            accessor.aetherII$setSplash(null);
        }
        this.setupButtons();
        this.widgetsByName = this.children().stream().filter(e -> e instanceof AbstractWidget).map(e -> (AbstractWidget) e)
            .collect(Collectors.toMap(AbstractWidget::getMessage, e -> e, (first, other) -> first));
    }

    public void setupButtons() {
        for (Renderable renderable : this.renderables) {
            if (renderable instanceof AbstractWidget abstractWidget) {
                Component buttonText = abstractWidget.getMessage();
                if (TitleScreenBehavior.isImageButton(buttonText)) {
                    abstractWidget.visible = false; // 偏移确定前隐藏按钮，避免短暂显示在屏幕中央。
                }
            }
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        super.render(guiGraphics, mouseX, mouseY, partialTicks);
        int xOffset = CumulusConfig.CLIENT.enable_menu_api.get() && CumulusConfig.CLIENT.enable_menu_list_button.get() ? -62 : 0;
        for (GuiEventListener child : this.children()) {
            if (child instanceof AetherIIMenuButton aetherButton) { // 悬停时平滑向右移动天境风格的按钮。
                if (aetherButton.isMouseOver(mouseX, mouseY)) {
                    if (aetherButton.hoverOffset < 15) {
                        aetherButton.hoverOffset += 2;
                    }
                } else {
                    if (aetherButton.hoverOffset > 0) {
                        aetherButton.hoverOffset -= 2;
                    }
                }
            }
            if (child instanceof DynamicMenuButton dynamicMenuButton) {  // 有菜单按钮时增加图标按钮的左移距离。
                if (dynamicMenuButton.active) {
                    xOffset -= 24;
                }
            }
        }
        TitleScreenBehavior.super.handleImageButtons(this, xOffset);
        TitleScreenBehavior.super.handleEssentialButtonsForLeftMenu(this);

        guiGraphics.drawString(this.font, "The Aether II 26.1.2-ALPHA.4.2", 2, this.height - 10, 0xFFFF7575);
    }

    @Override
    public boolean forEachLineBranding(boolean includeMC, boolean reverse, BiConsumer<Integer, String> lineConsumer, GuiGraphics guiGraphics, int i) {
        BrandingControl.forEachLine(true, true, (brandingLine, branding) ->
                guiGraphics.drawString(font, branding, this.width - font.width(branding) - 1, this.height - (10 + (brandingLine + 1) * (font.lineHeight + 1)), 16777215 | i)
        );
        return true;
    }

    @Override
    public boolean forEachAboveCopyrightLineBranding(BiConsumer<Integer, String> lineConsumer, GuiGraphics guiGraphics, int i) {
        BrandingControl.forEachAboveCopyrightLine((brandingLine, branding) ->
                guiGraphics.drawString(font, branding, 1, this.height - (brandingLine + 1) * (font.lineHeight + 1), 16777215 | i)
        );
        return true;
    }

    // 修正天境菜单中的领域图标位置。
    @Override
    public void tick() {
    }

    /** 将主菜单按钮替换为天境风格的按钮。 此处已确定按钮类型，可安全转换。 */
    @Override
    @SuppressWarnings("unchecked")
    protected <T extends GuiEventListener & Renderable & NarratableEntry> T addRenderableWidget(T renderable) {
        if (renderable instanceof Button button) {
            if (TitleScreenBehavior.isMainButton(button.getMessage())) {
                AetherIIMenuButton aetherIIButton = new AetherIIMenuButton(this, button);
                Component buttonText = aetherIIButton.getMessage();

                this.buttonRows++;

                if (buttonText.equals(Component.literal("Makeship"))) {
                    aetherIIButton.makeshipButton = true;
                }

                // 设置按钮定位参数。
                aetherIIButton.buttonCountOffset = this.buttonRows;
                if (!aetherIIButton.makeshipButton) {
                    aetherIIButton.setX(16);
                    aetherIIButton.setY(50 + aetherIIButton.buttonCountOffset * 25);
                    aetherIIButton.setWidth(200);
                } else {
                    aetherIIButton.setX((int) ((this.width / 2.0F + (220.0F / 2.0F))));
                    aetherIIButton.setY(32);
                    aetherIIButton.setWidth(900 / 7);
                }
                return (T) super.addRenderableWidget(aetherIIButton);
            } else if (TitleScreenBehavior.isHiddenButton(button.getMessage())) {
                button.active = false;
                button.visible = false;
            }
        }
        return super.addRenderableWidget(renderable);
    }

    @Override
    public Map<Component, AbstractWidget> getWidgetsByName() {
        return this.widgetsByName;
    }
}
