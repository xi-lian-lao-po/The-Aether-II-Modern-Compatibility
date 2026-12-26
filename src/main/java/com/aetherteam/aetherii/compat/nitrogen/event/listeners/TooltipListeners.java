package com.aetherteam.aetherii.compat.nitrogen.event.listeners;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

@EventBusSubscriber(modid = "aether_ii_modern_compat", value = Dist.CLIENT)
public class TooltipListeners {
    public static final Map<Holder<Item>, TooltipPredicate> PREDICATES = new HashMap<>();

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onTooltipCreationLowPriority(ItemTooltipEvent event) {
        Player player = event.getEntity();
        ItemStack itemStack = event.getItemStack();
        List<Component> itemTooltips = event.getToolTip();
        net.minecraft.world.level.Level context = player == null ? null : player.level();
        addAbilityTooltips(player, itemStack, itemTooltips, context);
    }

    public static void addAbilityTooltips(Player player, ItemStack stack, List<Component> components, net.minecraft.world.level.Level context) {
        for (int i = 1; i <= 5; i++) {
            String key = stack.getItem().getDescriptionId() + ".nitrogen_internals.ability.tooltip." + i;
            if (I18n.exists(key)) {
                Component component = Component.translatable(key);
                if (PREDICATES.containsKey(stack.getItemHolder())) {
                    component = PREDICATES.get(stack.getItemHolder()).override(player, stack, components, context, component);
                }
                if (i <= components.size()) {
                    components.add(i, component);
                } else {
                    components.add(component);
                }
            }
        }
    }

    @FunctionalInterface
    public interface TooltipPredicate {
        Component override(Player player, ItemStack stack, List<Component> components, net.minecraft.world.level.Level context, Component component);
    }
}
