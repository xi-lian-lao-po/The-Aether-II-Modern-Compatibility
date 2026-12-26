package com.aetherteam.aetherii.mixin.wrappers.client;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.compat.forge.AetherIIItemData;
import com.aetherteam.aetherii.item.ItemDefaults;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = "aether_ii_modern_compat", value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class AlternateItemModels {
    private static volatile Map<Item, ModelResourceLocation> broken = Map.of();
    private static volatile Map<Item, ModelResourceLocation> previews = Map.of();

    @SubscribeEvent
    public static void register(ModelEvent.RegisterAdditional event) {
        broken = registerModels(event, "_broken", List.of(
                "hammer_of_demolition", "sentry_boots", "neptune_boots", "neptune_chestplate",
                "neptune_gloves", "neptune_helmet", "neptune_leggings"));
        previews = registerModels(event, "_result", List.of(
                "irradiated_armor", "irradiated_chunk", "irradiated_tool", "irradiated_weapon"));
    }

    private static Map<Item, ModelResourceLocation> registerModels(ModelEvent.RegisterAdditional event,
                                                                   String suffix, List<String> names) {
        Map<Item, ModelResourceLocation> models = new HashMap<>();
        for (String name : names) {
            var id = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, name);
            var model = new ModelResourceLocation(id.withSuffix(suffix), "inventory");
            event.register(model);
            models.put(BuiltInRegistries.ITEM.get(id), model);
        }
        return Map.copyOf(models);
    }

    @Nullable
    public static ModelResourceLocation select(ItemStack stack) {
        var original = AetherIIItemData.get(stack, ItemDefaults.BROKEN_STACK);
        if (original != null) return broken.get(original.stack().getItem());
        var model = previews.get(stack.getItem());
        if (model == null) return null;
        // 仅替换配方展示用的物品，正常背包物品继续使用原模型。
        var name = stack.hasCustomHoverName() ? stack.getHoverName() : null;
        return name != null && name.getContents() instanceof TranslatableContents text
                && text.getKey().equals(stack.getItem().getDescriptionId() + "_result") ? model : null;
    }
}
