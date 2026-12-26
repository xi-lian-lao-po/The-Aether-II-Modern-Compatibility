package com.aetherteam.aetherii.item;

import java.util.List;
import com.aetherteam.aetherii.api.ItemReinforcement;
import com.aetherteam.aetherii.api.Mural;
import com.aetherteam.aetherii.api.registries.AetherIIRegistries;
import com.aetherteam.aetherii.blockentity.MuralSection;
import com.aetherteam.aetherii.entity.passive.Moa;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import com.aetherteam.aetherii.item.components.*;
import com.aetherteam.aetherii.compat.forge.AetherIIItemData;
import com.aetherteam.aetherii.compat.forge.AetherIIItemData.ComponentKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import java.util.IdentityHashMap;
import java.util.Map;

public final class ItemDefaults {
    public static final ComponentKey<Moa.FeatherColor> FEATHER_COLOR = AetherIIDataComponents.FEATHER_COLOR.bind(Moa.FeatherColor.CODEC);
    public static final ComponentKey<MoaEggType> MOA_EGG_TYPE = AetherIIDataComponents.MOA_EGG_TYPE.bind(MoaEggType.CODEC);
    public static final ComponentKey<MoaVariant> MOA_VARIANT = AetherIIDataComponents.MOA_VARIANT.bind(MoaVariant.CODEC);
    public static final ComponentKey<ArmorStyle> ARMOR_STYLE = AetherIIDataComponents.ARMOR_STYLE.bind(ArmorStyle.CODEC);
    public static final ComponentKey<ArmorSet> ARMOR_SET = AetherIIDataComponents.ARMOR_SET.bind(ArmorSet.CODEC);
    public static final ComponentKey<BuildupContents> BUILDUP_CONTENTS = AetherIIDataComponents.BUILDUP_CONTENTS.bind(BuildupContents.CODEC);
    public static final ComponentKey<ResourceKey<ItemReinforcement>> ITEM_REINFORCEMENTS = AetherIIDataComponents.ITEM_REINFORCEMENTS.bind(ResourceKey.codec(AetherIIRegistries.ITEM_REINFORCEMENT));
    public static final ComponentKey<ReinforcementTier> REINFORCEMENT_TIER = AetherIIDataComponents.REINFORCEMENT_TIER.bind(ReinforcementTier.CODEC);
    public static final ComponentKey<Charms> CHARMS = AetherIIDataComponents.CHARMS.bind(Charms.CODEC);
    public static final ComponentKey<List<GuidebookEntryData>> GUIDEBOOK_ENTRY_DATA = AetherIIDataComponents.GUIDEBOOK_ENTRY_DATA.bind(GuidebookEntryData.CODEC.listOf());
    public static final ComponentKey<MuralSection> MURAL_SECTION = AetherIIDataComponents.MURAL_SECTION.bind(MuralSection.CODEC);
    public static final ComponentKey<Holder<Mural>> MURAL = AetherIIDataComponents.MURAL.bind(Mural.CODEC);
    public static final ComponentKey<EngravedDisc> ENGRAVED_DISC = AetherIIDataComponents.ENGRAVED_DISC.bind(EngravedDisc.CODEC);
    public static final ComponentKey<StoredMusic> STORED_MUSIC = AetherIIDataComponents.STORED_MUSIC.bind(StoredMusic.CODEC);
    public static final ComponentKey<BrokenStack> BROKEN_STACK = AetherIIDataComponents.BROKEN_STACK.bind(BrokenStack.CODEC);

    private static final Map<Item.Properties, Map<ComponentKey<?>, Object>> pending = new IdentityHashMap<>();
    private static final Map<Item, Map<ComponentKey<?>, Object>> defaults = new IdentityHashMap<>();

    public static <T> Item.Properties with(Item.Properties props, ComponentKey<T> key, T value) {
        pending.computeIfAbsent(props, ignored -> new java.util.HashMap<>()).put(key, value);
        return props;
    }

    // 物品构造期间尚无注册名，客户端扩展需要用工厂传入的路径选择渲染器。
    private static final ThreadLocal<String> registration = new ThreadLocal<>();
    public static String registrationPath() {
        return java.util.Objects.requireNonNullElse(registration.get(), "");
    }

    public static <I extends Item> I create(String path, Item.Properties props, java.util.function.Function<Item.Properties, I> factory) {
        I item;
        registration.set(path);
        try {
            item = factory.apply(props);
        } finally {
            registration.remove();
        }
        var values = pending.remove(props);
        if (values != null) defaults.put(item, Map.copyOf(values));
        return item;
    }

    public static boolean has(ItemStack stack, ComponentKey<?> key) {
        return key == MURAL_SECTION && stack.is(com.aetherteam.aetherii.block.AetherIIBlocks.MURAL.get().asItem()) || AetherIIItemData.has(stack, key) || defaults.getOrDefault(stack.getItem(), Map.of()).containsKey(key);
    }

    @SuppressWarnings("unchecked")
    public static <T> T get(ItemStack stack, ComponentKey<T> key) {
        if (AetherIIItemData.has(stack, key)) return AetherIIItemData.get(stack, key);
        if (key == MURAL_SECTION && stack.is(com.aetherteam.aetherii.block.AetherIIBlocks.MURAL.get().asItem())) return (T) MuralSection.defaultSection();
        return (T) defaults.getOrDefault(stack.getItem(), Map.of()).get(key);
    }

    public static <T> T getOrDefault(ItemStack stack, ComponentKey<T> key, T fallback) {
        T value = get(stack, key);
        return value == null ? fallback : value;
    }
}
