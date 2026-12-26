package com.aetherteam.aetherii.client.event.hooks;

import com.aetherteam.aetherii.client.AetherIIClientExtensions.ClientComponents;

import com.aetherteam.aetherii.compat.forge.AetherIIAttachments;

import com.aetherteam.aetherii.compat.forge.GuiSpriteHelper;

import com.aetherteam.aetherii.attachment.AetherIIDataAttachments;
import com.aetherteam.aetherii.block.AetherIIBlocks;
import com.aetherteam.aetherii.client.gui.component.guidebook.GuidebookButton;
import com.aetherteam.aetherii.client.gui.screen.guidebook.Guidebook;
import com.aetherteam.aetherii.client.gui.screen.guidebook.GuidebookEquipmentScreen;
import com.aetherteam.aetherii.client.renderer.item.tooltip.ClientCharmTooltip;
import com.aetherteam.aetherii.entity.monster.dungeon.boss.AetherBossMob;
import com.aetherteam.aetherii.item.components.Charms;
import com.aetherteam.aetherii.mixin.mixins.client.accessor.DeathScreenAccessor;
import com.aetherteam.aetherii.mixin.mixins.client.accessor.InventoryScreenAccessor;
import com.aetherteam.aetherii.mixin.mixins.client.accessor.MouseHandlerAccessor;
import com.aetherteam.aetherii.network.packet.serverbound.OpenGuidebookPacket;
import com.aetherteam.aetherii.network.packet.serverbound.OpenInventoryPacket;
import com.aetherteam.aetherii.network.packet.serverbound.OutpostRespawnPacket;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.datafixers.util.Either;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.BossEvent;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import com.aetherteam.aetherii.compat.forge.AetherIINetwork;

import javax.annotation.Nullable;
import java.util.*;

public class RenderHooks {
    private static final java.lang.reflect.Field INSIDE_PORTAL =
            net.minecraftforge.fml.util.ObfuscationReflectionHelper.findField(net.minecraft.world.entity.Entity.class, "f_19817_");

    private static boolean insidePortal(net.minecraft.world.entity.player.Player player) {
        try {
            return INSIDE_PORTAL.getBoolean(player) || player.level().getBlockStates(player.getBoundingBox().deflate(1.0E-7))
                    .anyMatch(state -> state.is(AetherIIBlocks.AETHER_PORTAL.get()));
        } catch (IllegalAccessException ex) {
            throw new IllegalStateException(ex);
        }
    }

    public static final Map<UUID, Integer> BOSS_EVENTS = new HashMap<>();
    public static Screen lastGuidebookScreen = null;
    public static boolean forceCloseGuidebook = false;

    public static Screen openStoredGuidebookScreen(Screen screen) {
        Screen newScreen = null;
        if (Minecraft.getInstance().player != null && !insidePortal(Minecraft.getInstance().player)) {
            if (screen instanceof InventoryScreen || screen instanceof CreativeModeInventoryScreen) {
                if (!forceCloseGuidebook && lastGuidebookScreen instanceof Guidebook guidebook) {
                    for (Guidebook.Tab tab : Guidebook.Tab.values()) {
                        Screen screenToOpen = tab.getScreen().apply(guidebook.getEquipmentMenu(), guidebook.getPlayerInventory());
                        if (lastGuidebookScreen.getClass() == screenToOpen.getClass()) {
                            newScreen = screenToOpen;
                        }
                    }
                }
            } else if (screen instanceof Guidebook) {
                forceCloseGuidebook = false;
            }
        }
        if (newScreen instanceof GuidebookEquipmentScreen) {
            AetherIINetwork.sendToServer(new OpenGuidebookPacket(ItemStack.EMPTY));
        }
        return newScreen;
    }

    @Nullable
    public static Button setupAccessoryButton(Screen screen) {
        Screen containerScreen = canCreateAccessoryButtonForScreen(screen);
        if (containerScreen != null) {
            Component message;
            ItemLike renderItem;
            if (containerScreen instanceof Guidebook) {
                message = Component.translatable("gui.aether_ii.guidebook.button.close");
                renderItem = Blocks.GRASS_BLOCK;
            } else {
                message = Component.translatable("gui.aether_ii.guidebook.button.open");
                renderItem = AetherIIBlocks.AETHER_GRASS_BLOCK.get();
            }
            return new GuidebookButton(renderItem, Button.builder(message, (button) -> {
                Minecraft minecraft = Minecraft.getInstance();
                LocalPlayer player = minecraft.player;
                if (player != null) {
                    ItemStack stack = player.containerMenu.getCarried();
                    player.containerMenu.setCarried(ItemStack.EMPTY);

                    if (containerScreen instanceof Guidebook guidebook) {
                        forceCloseGuidebook = true;
                        MouseHandlerAccessor handlerAccessor = (MouseHandlerAccessor) minecraft.mouseHandler;
                        handlerAccessor.aether_ii$setMouseGrabbed(true);
                        player.clientSideCloseContainer();
                        InventoryScreen inventory = new InventoryScreen(player);
                        InventoryScreenAccessor inventoryAccessor = (InventoryScreenAccessor) inventory;
                        handlerAccessor.aether_ii$setMouseGrabbed(false);
                        minecraft.setScreen(inventory);
                        inventoryAccessor.aether_ii$setXMouse(guidebook.getMouseX());
                        inventoryAccessor.aether_ii$setYMouse(guidebook.getMouseY());
                        player.inventoryMenu.setCarried(stack);
                        AetherIINetwork.sendToServer(new OpenInventoryPacket(stack));
                    } else {
                        AetherIINetwork.sendToServer(new OpenGuidebookPacket(stack));
                    }
                }
            }).pos((screen.width / 2) - 50, (screen.height / 2) + 101).size(100, 22));
        }
        return null;
    }

    @Nullable
    private static Screen canCreateAccessoryButtonForScreen(Screen screen) {
        if (screen instanceof InventoryScreen || screen instanceof CreativeModeInventoryScreen || screen instanceof Guidebook) {
            return screen;
        }
        return null;
    }

    public static void storeGuidebookScreen(Screen screen) {
        if (screen instanceof Guidebook) {
            lastGuidebookScreen = screen;
        } else if (screen instanceof InventoryScreen || screen instanceof CreativeModeInventoryScreen) {
            lastGuidebookScreen = null;
        }
    }

    public static Button setupOutpostRespawnButton(Screen screen, List<GuiEventListener> listeners) {
        if (screen instanceof DeathScreen deathScreen) {
            if (!AetherIIAttachments.get(Minecraft.getInstance().player, AetherIIDataAttachments.OUTPOST_TRACKER).getCampfirePositions().isEmpty()) {
                Button outpostRespawnButton = Button.builder(Component.translatable("gui.aether_ii.deathScreen.outpost_respawn"), (button) -> {
                    AetherIINetwork.sendToServer(new OutpostRespawnPacket());
                    Minecraft.getInstance().player.respawn();
                    button.active = false;
                }).bounds(deathScreen.width / 2 - 100, deathScreen.height / 4 + 96, 200, 20).build();
                outpostRespawnButton.active = false;
                ((DeathScreenAccessor) deathScreen).aether$getExitButtons().add(outpostRespawnButton);
                for (GuiEventListener listener : listeners) {
                    if (listener instanceof Button button) {
                        if (button.getMessage().plainCopy().equals(Component.translatable("deathScreen.titleScreen"))) {
                            button.setPosition(button.getX(), button.getY() + 24);
                        }
                    }
                }
                return outpostRespawnButton;
            }
        }
        return null;
    }

    public static void addReinforcementTooltip(ItemStack stack, List<Component> components, TooltipFlag flag) {
        var tier = ClientComponents.get(stack, ClientComponents.REINFORCEMENT_TIER);
        if (tier != null) components.add(Math.min(1, components.size()),
                com.aetherteam.aetherii.item.components.ReinforcementTier.createReinforcementComponent(tier.getTierNumber()));
    }

    public static void addCharmTooltip(ItemStack itemStack, List<Either<FormattedText, TooltipComponent>> tooltipElements) {
        Component id = Component.literal(BuiltInRegistries.ITEM.getKey(itemStack.getItem()).toString()).withStyle(ChatFormatting.DARK_GRAY);
        int componentIndex = tooltipElements.size();

        for (int i = 0; i < tooltipElements.size(); i++) {
            Either<FormattedText, TooltipComponent> tooltips = tooltipElements.get(i);
            Optional<FormattedText> text = tooltips.left();
            if (text.isPresent() && text.get().getString().equals(id.getString())) {
                componentIndex = i;
            }
        }
        List<Charms.CharmHolder> charmHolders = Charms.getCharmsForItem(itemStack);
        if (charmHolders != null) {
            tooltipElements.add(componentIndex, Either.right(new ClientCharmTooltip.CharmTooltip(itemStack, charmHolders)));
        }
    }

    public static void drawBossHealthBar(GuiGraphics guiGraphics, int x, int y, LerpingBossEvent bossEvent) {
        int entityID = BOSS_EVENTS.get(bossEvent.getId());
        if (Minecraft.getInstance().level != null && Minecraft.getInstance().level.getEntity(entityID) instanceof AetherBossMob<?> aetherBossMob) {
            drawBar(guiGraphics, x + 2, y + 2, bossEvent, aetherBossMob);
            Component component = aetherBossMob.getBossName();
            int nameLength = Minecraft.getInstance().font.width(component);
            int nameX = Minecraft.getInstance().getWindow().getGuiScaledWidth() / 2 - nameLength / 2;
            int nameY = y - 9;
            guiGraphics.drawString(Minecraft.getInstance().font, component, nameX, nameY, -1);
        }
    }

    public static void drawBar(GuiGraphics guiGraphics, int x, int y, BossEvent bossEvent, AetherBossMob<?> aetherBossMob) {
        if (aetherBossMob.getBossBarBackgroundTexture() != null && aetherBossMob.getBossBarTexture() != null) {
            x -= 37; // 首领血条的默认偏移为 -91，此处需改为 -128。
            GuiSpriteHelper.blitSprite(guiGraphics, aetherBossMob.getBossBarBackgroundTexture(), 256, 16, 0, 0, x, y, 256, 16);
            int health = (int) (bossEvent.getProgress() * 256.0F);
            if (health > 0) {
                GuiSpriteHelper.blitSprite(guiGraphics, aetherBossMob.getBossBarTexture(), 256, 16, 0, 0, x, y, health, 16);
            }
        }
    }

    public static boolean isAetherBossBar(UUID uuid) {
        return BOSS_EVENTS.containsKey(uuid);
    }

    public static void offsetNameTag(net.minecraft.world.entity.Entity entityRenderState, PoseStack poseStack) {
        if (entityRenderState.getFirstPassenger() instanceof com.aetherteam.aetherii.entity.passive.Aerbunny) {
            poseStack.translate(0.0, 0.3, 0.0);
        }
    }
}
