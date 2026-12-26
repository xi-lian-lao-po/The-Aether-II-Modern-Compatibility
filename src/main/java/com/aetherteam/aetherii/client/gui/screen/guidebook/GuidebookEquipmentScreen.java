package com.aetherteam.aetherii.client.gui.screen.guidebook;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.attachment.AetherIIDataAttachments;
import com.aetherteam.aetherii.client.gui.GuidebookUtil;
import com.aetherteam.aetherii.client.gui.component.guidebook.GuidebookTab;
import com.aetherteam.aetherii.compat.forge.AetherIIAttachments;
import com.aetherteam.aetherii.compat.forge.AetherIINetwork;
import com.aetherteam.aetherii.compat.forge.GuiSpriteHelper;
import com.aetherteam.aetherii.inventory.menu.GuidebookEquipmentMenu;
import com.aetherteam.aetherii.inventory.menu.slot.CurrencySlot;
import com.aetherteam.aetherii.inventory.menu.slot.SaddlebagSlot;
import com.aetherteam.aetherii.item.AetherIIItems;
import com.aetherteam.aetherii.item.miscellaneous.CurrencyItem;
import com.aetherteam.aetherii.mixin.mixins.common.accessor.SlotAccessor;
import com.aetherteam.aetherii.network.packet.serverbound.ClearAccessoriesPacket;
import com.aetherteam.aetherii.network.packet.serverbound.ClearCurrencyPacket;
import com.aetherteam.aetherii.network.packet.serverbound.ClearItemPacket;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.joml.Quaternionf;

public class GuidebookEquipmentScreen extends AbstractContainerScreen<GuidebookEquipmentMenu> implements Guidebook {
    private static final ResourceLocation GUIDEBOOK_EQUIPMENT_LEFT_PAGE_PLAYER_LOCATION = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/gui/guidebook/equipment/guidebook_equipment_left_player.png");
    private static final ResourceLocation GUIDEBOOK_EQUIPMENT_LEFT_PAGE_MOA_LOCATION = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/gui/guidebook/equipment/guidebook_equipment_left_moa.png");
    private static final ResourceLocation GUIDEBOOK_EQUIPMENT_RIGHT_PAGE_LOCATION = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/gui/guidebook/equipment/guidebook_equipment_right.png");
    private static final ResourceLocation GUIDEBOOK_EQUIPMENT_RIGHT_PAGE_CREATIVE_LOCATION = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/gui/guidebook/equipment/guidebook_equipment_right_creative.png");
    private static final SimpleContainer DESTROY_ITEM_CONTAINER = new SimpleContainer(1);

    private final Inventory playerInventory;
    private final Component craftingTitle = Component.translatable("container.crafting");
    protected int craftingTitleLabelX;
    protected int craftingTitleLabelY;
    private float xMouse;
    private float yMouse;
    @Nullable
    private Slot destroyItemSlot;

    public GuidebookEquipmentScreen(GuidebookEquipmentMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.playerInventory = playerInventory;
        this.titleLabelX = 100;
        this.titleLabelY = 13;
        this.craftingTitleLabelX = 145;
        this.craftingTitleLabelY = 28;
        this.inventoryLabelX = 102;
        this.inventoryLabelY = 80;
    }

    @Override
    protected void init() {
        this.imageWidth = Guidebook.PAGE_WIDTH;
        this.imageHeight = Guidebook.PAGE_HEIGHT;
        super.init();
        this.initTabs(this);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        if (this.getMinecraft().player != null) {
            if (this.getMinecraft().player.isCreative() && this.destroyItemSlot == null) {
                this.destroyItemSlot = new Slot(DESTROY_ITEM_CONTAINER, 0, 127, 50);
                this.getMenu().slots.add(this.destroyItemSlot);
            } else if (!this.getMinecraft().player.isCreative() && this.destroyItemSlot != null) {
                this.getMenu().slots.remove(this.destroyItemSlot);
                this.destroyItemSlot = null;
            }
        }

        if (this.destroyItemSlot != null && this.isHovering(this.destroyItemSlot.x, this.destroyItemSlot.y, 16, 16, mouseX, mouseY)) {
            guiGraphics.renderTooltip(this.font, Component.translatable("inventory.binSlot"), mouseX, mouseY);
        }

        this.renderTooltip(guiGraphics, mouseX, mouseY);

        this.xMouse = (float) mouseX;
        this.yMouse = (float) mouseY;
    }

    private void renderCurrency(GuiGraphics graphics, Slot slot) {
        if (slot instanceof CurrencySlot currencySlot) {
            int x = slot.x;
            int y = slot.y;
            String itemCount;

            ItemStack itemStack = AetherIIItems.GLINT_COIN.get().getDefaultInstance();
            if (currencySlot.getAmount() <= 99) {
                itemCount = String.valueOf(currencySlot.getAmount());
            } else {
                itemCount = "99₊";
            }
            graphics.renderFakeItem(itemStack, x, y);
            var font = IClientItemExtensions.of(itemStack).getFont(itemStack, IClientItemExtensions.FontContext.ITEM_COUNT);
            graphics.renderItemDecorations(font != null ? font : this.font, itemStack, x, y, itemCount);

        }
    }

    @Override
    protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        boolean superCall = true;
        if (this.hoveredSlot instanceof CurrencySlot currencySlot) {
            if (this.menu.getCarried().isEmpty() || this.getMenu().getCarried().getItem() instanceof CurrencyItem) {
                List<Component> componentList = new ArrayList<>();
                componentList.add(Component.translatable("gui.aether_ii.guidebook.equipment.pouch.tooltip.title"));
                componentList.add(Component.translatable("gui.aether_ii.guidebook.equipment.pouch.tooltip.description", currencySlot.getAmount()).withStyle(AetherIIItems.CURRENCY_NAME_COLOR));
                graphics.renderComponentTooltip(this.font, componentList, mouseX, mouseY);
                superCall = false;
            }
        }
        if (superCall) {
            super.renderTooltip(graphics, mouseX, mouseY);
        }
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        this.renderGuidebookSpread(this, guiGraphics, mouseX, mouseY, partialTick);
        int leftPos = this.leftPos;
        int topPos = this.topPos;
        int width = 124;
        int height = 70;
        int x0 = leftPos - 54;
        int y0 = topPos + 37;
        int x1 = x0 + width;
        int y1 = y0 + height;
        float centerX = (x0 + x1) / 2.0F;
        float centerY = (y0 + y1) / 2.0F;
        float xAngle = (float) Math.atan((centerX - mouseX) / 40.0F);
        float yAngle = (float) Math.atan((centerY - mouseY) / 40.0F);
        LivingEntity entity = this.minecraft.player;
        int size = 30;
        float offsetY = 0.1F;
        if (this.getMenu().getMoa() != null) {
            entity = this.getMenu().getMoa();
            size = 16;
            offsetY = this.getMenu().getMoa().isSitting() ? 0.05F : -0.4F;
        }
        renderEntityInInventoryFollowsAngle(guiGraphics, x0 - 22, y0, x1 - 22, y1, size, offsetY, xAngle, yAngle, 180.0F, entity);
        renderEntityInInventoryFollowsAngle(guiGraphics, x0 + 22, y0, x1 + 22, y1, size, offsetY, xAngle, yAngle, 0.0F, entity);

        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(leftPos, topPos, 0);
        for (Slot slot : this.menu.slots) {
            if (slot instanceof SaddlebagSlot saddlebagSlot && saddlebagSlot.isActive()) {
                ((SlotAccessor) slot).aether$setX(saddlebagSlot.originalX + calculateSlotOffset());
                GuiSpriteHelper.blitSprite(guiGraphics, Guidebook.SLOT_SPRITE, saddlebagSlot.x - 1, saddlebagSlot.y - 1, 18, 18);
            }
        }
        guiGraphics.pose().popPose();
    }

    public static void renderEntityInInventoryFollowsAngle(GuiGraphics graphics, int x0, int y0, int x1, int y1, int size, float offsetY, float xAngle, float yAngle, float entityRotation, LivingEntity entity) {
        Quaternionf rotation = new Quaternionf().rotateZ((float) Math.PI);
        Quaternionf xRotation = new Quaternionf().rotateX(yAngle * 20.0F * (float) (Math.PI / 180.0));
        rotation.mul(xRotation);
        GuidebookUtil.preview(graphics, entity, x0, y0, x1, y1, size, offsetY,
                entityRotation + xAngle * 20, xAngle * 20, entity.isFallFlying() ? 0 : -yAngle * 20, rotation, xRotation);
    }

    private int calculateSlotOffset() {
        if (this.getMenu().getMoa() != null) {
            int rowSize = this.getMenu().getMoa().getSaddlebagRowSize();
            return (8 - rowSize) * 9;
        }
        return 0;
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        for (Slot slot : this.menu.slots) {
            if (slot.isActive() && slot instanceof CurrencySlot) renderCurrency(guiGraphics, slot);
        }
        int xOffset = Minecraft.getInstance().player != null && Minecraft.getInstance().player.isCreative() ? 19 : 0;
        guiGraphics.drawString(this.font, this.craftingTitle, this.craftingTitleLabelX + xOffset, this.craftingTitleLabelY, 4210752, false);
        guiGraphics.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 4210752, false);
    }

    @Override
    public void renderGuidebookLeftPage(Screen screen, GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        Guidebook.super.renderGuidebookLeftPage(screen, guiGraphics, mouseX, mouseY, partialTick);
        this.renderStats(guiGraphics);
        guiGraphics.drawCenteredString(this.font, this.title, this.titleLabelX, this.titleLabelY, 0xffffffff);
    }

    private void renderStats(GuiGraphics guiGraphics) {
        if (this.getMenu().getMoa() != null) {
            int x = 49;
            int y = 94;

            GuiSpriteHelper.blitSprite(guiGraphics, Guidebook.HEARTS_SPRITE, x, y, 16, 16);
            guiGraphics.drawString(this.font, Component.literal(Mth.ceil(this.getMenu().getMoa().getHealth()) + "/" + Mth.ceil(this.getMenu().getMoa().getMaxHealth())), x + 18, y + 4, 0xffffffff, true);

            GuiSpriteHelper.blitSprite(guiGraphics, Guidebook.ARMOR_SPRITE, x + 54, y, 16, 16);
            guiGraphics.drawString(this.font, Component.literal(this.getMenu().getMoa().getArmorValue() + "/20"), x + 72, y + 4, 0xffffffff, true);
        } else {
            Player player = Minecraft.getInstance().player;
            int x = 49;
            int y = 112;

            GuiSpriteHelper.blitSprite(guiGraphics, Guidebook.HEARTS_SPRITE, x, y, 16, 16);
            guiGraphics.drawString(this.font, Component.literal(Mth.ceil(player.getHealth()) + "/" + Mth.ceil(player.getMaxHealth())), x + 18, y + 4, 0xffffffff, true);

            GuiSpriteHelper.blitSprite(guiGraphics, Guidebook.ARMOR_SPRITE, x + 54, y, 16, 16);
            guiGraphics.drawString(this.font, Component.literal(player.getArmorValue() + "/20"), x + 72, y + 4, 0xffffffff, true);
        }
    }

    @Override
    protected void slotClicked(@Nullable Slot slot, int slotId, int mouseButton, ClickType type) {
        if (this.getMinecraft().player != null && this.getMinecraft().gameMode != null) {
            boolean flag = type == ClickType.QUICK_MOVE;
            if (slot != null || type == ClickType.QUICK_CRAFT) {
                if (slot == null || slot.mayPickup(this.getMinecraft().player)) {
                    if (slot == this.destroyItemSlot && this.destroyItemSlot != null && flag) {
                        AetherIINetwork.sendToServer(new ClearAccessoriesPacket());
                        AetherIINetwork.sendToServer(new ClearCurrencyPacket());
                        AetherIIAttachments.get(Minecraft.getInstance().player, AetherIIDataAttachments.CURRENCY).setAmount(0);
                        for (int j = 0; j < this.getMinecraft().player.inventoryMenu.getItems().size(); ++j) {
                            this.getMinecraft().gameMode.handleCreativeModeItemAdd(ItemStack.EMPTY, j);
                        }
                        return;
                    } else {
                        if (slot == this.destroyItemSlot && this.destroyItemSlot != null) {
                            this.getMenu().setCarried(ItemStack.EMPTY);
                            AetherIINetwork.sendToServer(new ClearItemPacket());
                            return;
                        }
                    }
                }
            }
            super.slotClicked(slot, slotId, mouseButton, type);
        }
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop, int button) {
        for (Renderable renderable : this.renderables) {
            if (renderable instanceof GuidebookTab guidebookTab) {
                if (guidebookTab.isMouseOver(mouseX, mouseY)) {
                    return false;
                }
            }
        }
        return super.hasClickedOutside(mouseX, mouseY, guiLeft, guiTop, button);
    }

    @Override
    public ResourceLocation getLeftPageTexture() {
        if (this.getMenu().getMoa() != null) {
            return GUIDEBOOK_EQUIPMENT_LEFT_PAGE_MOA_LOCATION;
        } else {
            return GUIDEBOOK_EQUIPMENT_LEFT_PAGE_PLAYER_LOCATION;
        }
    }

    @Override
    public ResourceLocation getRightPageTexture() {
        if (Minecraft.getInstance().player != null && Minecraft.getInstance().player.isCreative()) {
            return GUIDEBOOK_EQUIPMENT_RIGHT_PAGE_CREATIVE_LOCATION;
        }
        return GUIDEBOOK_EQUIPMENT_RIGHT_PAGE_LOCATION;
    }

    @Override
    public GuidebookEquipmentMenu getEquipmentMenu() {
        return this.menu;
    }

    @Override
    public Inventory getPlayerInventory() {
        return this.playerInventory;
    }

    @Override
    public float getMouseX() {
        return this.xMouse;
    }

    @Override
    public float getMouseY() {
        return this.yMouse;
    }

    @Override
    public void switchTab() {
        this.getMenu().slots.remove(this.destroyItemSlot);
    }

    @Override
    public <T extends GuiEventListener & Renderable & NarratableEntry> T addRenderableWidget(Screen screen, T widget) {
        return this.addRenderableWidget(widget);
    }
}
