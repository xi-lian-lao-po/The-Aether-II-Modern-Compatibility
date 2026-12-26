package com.aetherteam.aetherii.inventory.menu;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.AetherIITags;
import com.aetherteam.aetherii.inventory.AetherIIRecipeBookTypes;
import com.aetherteam.aetherii.inventory.menu.slot.AltarResultSlot;
import com.aetherteam.aetherii.recipe.recipes.item.AltarEnchantingRecipe;
import com.aetherteam.aetherii.recipe.set.AetherIIRecipePropertySets;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

public class AltarMenu extends RecipeBookMenu<SingleRecipeInput, AltarEnchantingRecipe> {
    private final Container container;
    private final ContainerData data;
    protected final Level level;

    public AltarMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(10), new SimpleContainerData(3));
    }

    public AltarMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(AetherIIMenuTypes.ALTAR.get(), containerId);
        checkContainerSize(container, 10);
        checkContainerDataCount(data, 3);
        this.container = container;
        this.data = data;
        this.level = playerInventory.player.level();

        // 祭坛
        this.addSlot(new Slot(container, 0, 51, 58)); // 输入
        int x = 51;
        int y = 26;
        Direction direction = Direction.WEST;
        for (int i = 1; i <= 8; i++) {
            this.addSlot(new Slot(container, i, x, y) {
                public static final ResourceLocation SLOT_FUEL = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "container/altar/slot_fuel");

                @Override
                public boolean mayPlace(ItemStack stack) {
                    return AltarMenu.this.isFuel(stack);
                }

                @Override
                public com.mojang.datafixers.util.Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
                    return com.mojang.datafixers.util.Pair.of(net.minecraft.world.inventory.InventoryMenu.BLOCK_ATLAS, SLOT_FUEL);
                }
            }); // 燃料
            if (i % 2 == 0) {
                direction = direction.getCounterClockWise();
            }
            x += (32 * direction.getStepX());
            y += (32 * direction.getStepZ());
        }
        this.addSlot(new AltarResultSlot(playerInventory.player, container, 9, 140, 58)); // 输出

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + 9 * (row + 1), 8 + col * 18, 132 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 132 + 58));
        }
        this.addDataSlots(data);
    }

    @Override
    public void fillCraftSlotsStackedContents(StackedContents itemHelper) {
        if (this.container instanceof StackedContentsCompatible contents) {
            contents.fillStackedContents(itemHelper);
        }
    }

    @Override
    public RecipeBookType getRecipeBookType() {
        return AetherIIRecipeBookTypes.ALTAR;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        ItemStack itemStack = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotIndex);
        if (slot != null && slot.hasItem()) {
            ItemStack slotStack = slot.getItem();
            itemStack = slotStack.copy();
            if (slotIndex == 9) {
                if (!this.moveItemStackTo(slotStack, 10, 46, true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(slotStack, itemStack);
            } else if (slotIndex > 8) {
                if (this.canProcess(slotStack)) {
                    if (!this.moveItemStackTo(slotStack, 0, 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (this.isFuel(slotStack)) {
                    if (!this.moveItemStackTo(slotStack, 1, 9, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (slotIndex >= 10 && slotIndex < 37) {
                    if (!this.moveItemStackTo(slotStack, 37, 46, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (slotIndex >= 37 && slotIndex < 46 && !this.moveItemStackTo(slotStack, 10, 37, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(slotStack, 10, 46, false)) {
                return ItemStack.EMPTY;
            }
            if (slotStack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
            if (slotStack.getCount() == itemStack.getCount()) {
                return ItemStack.EMPTY;
            }
            slot.onTake(player, slotStack);
        }
        return itemStack;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.container.stillValid(player);
    }

    protected boolean canProcess(ItemStack stack) {
        return AetherIIRecipePropertySets.ALTAR_INPUT.test(level.getRecipeManager(), stack);
    }

    public boolean isFuel(ItemStack stack) {
        return stack.is(AetherIITags.Items.ALTAR_FUEL);
    }

    public float getProcessingProgress() {
        int i = this.data.get(0);
        int j = this.data.get(1);
        return j != 0 && i != 0 ? Mth.clamp((float) i / (float) j, 0.0F, 1.0F) : 0.0F;
    }

    public int getFuelCount() {
        return this.data.get(2);
    }

    @Override
    public void handlePlacement(boolean useMaxItems, RecipeHolder<?> recipe, net.minecraft.server.level.ServerPlayer player) {
        if (recipe.value() instanceof AltarEnchantingRecipe) {
            super.handlePlacement(useMaxItems, recipe, player);
        }
    }

    @Override
    public void clearCraftingContent() {
        container.setItem(0, ItemStack.EMPTY);
    }

    @Override
    public boolean recipeMatches(RecipeHolder<AltarEnchantingRecipe> holder) {
        return holder.value().matches(new SingleRecipeInput(this.container.getItem(0)), level);
    }

    @Override
    public int getResultSlotIndex() { return 9; }
    @Override
    public int getGridWidth() { return 1; }
    @Override
    public int getGridHeight() { return 1; }
    @Override
    public int getSize() { return 10; }
    @Override
    public boolean shouldMoveToInventory(int slot) { return slot == 0; }
}
