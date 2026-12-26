package com.aetherteam.aetherii.client.gui.screen.guidebook.discovery;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.api.guidebook.ExplorationEntry;
import com.aetherteam.aetherii.api.guidebook.GuidebookEntry;
import com.aetherteam.aetherii.api.registries.AetherIIRegistries;
import com.aetherteam.aetherii.attachment.AetherIIDataAttachments;
import com.aetherteam.aetherii.client.gui.component.guidebook.DescriptionButton;
import com.aetherteam.aetherii.client.gui.screen.guidebook.Guidebook;
import com.aetherteam.aetherii.client.gui.screen.guidebook.GuidebookDiscoveryScreen;
import com.aetherteam.aetherii.compat.forge.AetherIIAttachments;
import com.aetherteam.aetherii.compat.forge.GuiSpriteHelper;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class ExplorationSection extends DiscoverySection<ExplorationEntry, ExplorationEntry.Mutable> {
    private static final ResourceLocation UNDISCOVERED_ENTRY_SPRITE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "guidebook/effects/undiscovered");

    public ExplorationSection(RegistryAccess registryAccess, GuidebookDiscoveryScreen screen, Component title) {
        super(registryAccess, AetherIIRegistries.EXPLORATION_ENTRY, screen, title);
    }

    @Override
    public void initSection() {
        entries.clear();
        var player = Minecraft.getInstance().player;
        if (player != null) entries.addAll(AetherIIAttachments.get(player, AetherIIDataAttachments.GUIDEBOOK_DISCOVERY).getExplorationEntries());
        super.initSection();
        screen.addRenderableWidget(screen, new DescriptionButton(screen, screen.width / 2 + 155, screen.height / 2 + 35, Guidebook.MAGNIFYING_GLASS));
    }

    @Override
    protected List<ExplorationEntry.Mutable> getOrderedEntries() {
        return entries;
    }

    @Override
    public void renderInformation(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        var entry = getSelectedEntry();
        if (entry == null) return;
        var font = Minecraft.getInstance().font;
        if (isUnlocked(entry, GuidebookEntry.NAME.id())) {
            graphics.drawCenteredString(font, Component.translatable(entry.getName()), 88, 13, -1);
        }
        if (isUnlocked(entry, GuidebookEntry.ICON.id())) GuiSpriteHelper.blitSprite(graphics, entry.getIcon(), 72, 30, 32, 32);
        if (isUnlocked(entry, GuidebookEntry.DESCRIPTION_KEY.id())) {
            MultiLineLabel.create(font, Component.translatable(entry.getDescriptionKey()), 135, 9)
                    .renderLeftAligned(graphics, 21, 72, 9, -1);
        }
    }

    @Override
    public void renderBg(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {

    }

    @Override
    public void renderFoward(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {

    }

    @Override
    public void renderEntries(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderEntries(guiGraphics, mouseX, mouseY, partialTick);
        ExplorationEntry.Mutable hoveredEntry = this.getEntryFromSlot(mouseX, mouseY);
        int leftPos = 43;
        int topPos = 59;
        int i = 0;

        List<ExplorationEntry.Mutable> visibleEntries = this.getOrderedEntries().size() > this.maxSlots() ? this.getOrderedEntries().subList(Math.max(0, this.getSlotOffset()), Math.min(this.getSlotOffset() + this.maxSlots(), this.getOrderedEntries().size())) : this.getOrderedEntries();
        for (ExplorationEntry.Mutable entry : visibleEntries) {
            int x = i % 6;
            int y = i / 6;
            int slotX = leftPos + (x * 18);
            int slotY = topPos + (y * 18);

            var location = entry.getIcon();

            if (this.isUnlocked(entry, ExplorationEntry.ICON.id())) {
                GuiSpriteHelper.blitSprite(guiGraphics, location, slotX, slotY, 16, 16);
            } else {
                GuiSpriteHelper.blitSprite(guiGraphics, UNDISCOVERED_ENTRY_SPRITE, slotX, slotY, 16, 16);
            }

            boolean isHovered = hoveredEntry != null && entry.getEntry() == hoveredEntry.getEntry();
            boolean isSelected = this.selectedEntry != null && entry.getEntry() == this.selectedEntry.getEntry();

            if (isHovered || isSelected) {
                guiGraphics.fillGradient(slotX, slotY, slotX + 16, slotY + 16, -2130706433, -2130706433);
            }

            if (!this.isViewed(entry)) {
                GuiSpriteHelper.blitSprite(guiGraphics, Guidebook.EXCLAMATION, slotX, slotY, 3, 8);
            }

            i++;
        }
        this.renderScrollbar(guiGraphics);
        this.renderSlotTooltips(guiGraphics, mouseX, mouseY);
    }

    private void renderSlotTooltips(GuiGraphics guiGraphics, double mouseX, double mouseY) {
        ExplorationEntry.Mutable entry = this.getEntryFromSlot(mouseX, mouseY);
        if (entry != null) {
            int leftPagePos = ((this.screen.width + 2) / 2) - Guidebook.PAGE_WIDTH;
            int topPos = (this.screen.height - Guidebook.PAGE_HEIGHT) / 2;
            Component name = Component.translatable("gui.aether_ii.guidebook.discovery.entry.unknown");
            if (this.isUnlocked(entry, ExplorationEntry.SLOT_NAME.id())) {
                name = Component.translatable(entry.getSlotName());
            }
            List<Component> components = new ArrayList<>(List.of(name));
            if (this.isUnlocked(entry, ExplorationEntry.SLOT_SUBTITLE.id()) && entry.getSlotSubtitle().isPresent()) {
                components.add(Component.translatable(entry.getSlotSubtitle().get()).withStyle(ChatFormatting.GRAY).withStyle(ChatFormatting.ITALIC));
            }
            screen.setTooltipForNextRenderPass(components.stream().map(Component::getVisualOrderText).toList());
        }
    }

    @Override
    public boolean mouseClicked(double x, double y, int button, boolean original) {
        var entry = getEntryFromSlot(x, y);
        if (button != 0 || entry == null || !areAnyUnlocked(entry)) return original;
        selectedEntry = entry;
        updateViewed(entry);
        return true;
    }
}
