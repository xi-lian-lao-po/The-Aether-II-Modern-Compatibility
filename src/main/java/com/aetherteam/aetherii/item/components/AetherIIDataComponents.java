package com.aetherteam.aetherii.item.components;

import com.aetherteam.aetherii.compat.forge.AetherIIItemData.ComponentKey;
import com.mojang.serialization.Codec;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import java.util.UUID;
import static com.aetherteam.aetherii.compat.forge.AetherIIItemData.key;

public final class AetherIIDataComponents {
    // 实体和自定义注册表类型由所属分片传入原有编解码器，键名在此固定。
    public record Definition(String path) {
        public <T> ComponentKey<T> bind(Codec<T> codec) { return key(path,codec); }
    }

    public static final ComponentKey<Integer> BUNDLE_SELECTION = new ComponentKey<>(ResourceLocation.parse("aether_ii:bundle_selection"), Codec.INT, false);
    public static final Definition FEATHER_COLOR = new Definition("feather_color");
    public static final Definition MOA_EGG_TYPE = new Definition("moa_egg_type");
    public static final Definition MOA_VARIANT = new Definition("moa/variant");
    public static final ComponentKey<Integer> HEALING_STONE_CHARGES = key("healing_stone_charges", Codec.intRange(0, 5));
    public static final Definition ARMOR_STYLE = new Definition("armor_style");
    public static final Definition ARMOR_SET = new Definition("armor_set");
    public static final ComponentKey<Integer> DARTS_LOADED = key("darts_loaded", Codec.INT);
    public static final Definition BUILDUP_CONTENTS = new Definition("buildup_contents");
    public static final Definition ITEM_REINFORCEMENTS = new Definition("item_reinforcement");
    public static final Definition REINFORCEMENT_TIER = new Definition("reinforcement_tier");
    public static final Definition CHARMS = new Definition("charms");
    public static final Definition GUIDEBOOK_ENTRY_DATA = new Definition("guidebook_entry_data");
    public static final Definition MURAL_SECTION = new Definition("mural_section");
    public static final Definition MURAL = new Definition("mural");
    public static final ComponentKey<BlockState> BLOCK_STATE = key("block_state", BlockState.CODEC);
    public static final ComponentKey<UUID> COMPANION_UUID = key("companion_uuid", UUIDUtil.CODEC);
    public static final ComponentKey<CompoundTag> COMPANION_NBT = key("companion_tag", CompoundTag.CODEC);
    public static final ComponentKey<Boolean> MIMIC = key("mimic", Codec.BOOL);
    public static final Definition ENGRAVED_DISC = new Definition("engraved_disc");
    public static final Definition STORED_MUSIC = new Definition("stored_music");
    public static final Definition BROKEN_STACK = new Definition("broken_stack");
}
