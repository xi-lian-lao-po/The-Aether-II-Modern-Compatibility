package com.aetherteam.aetherii.compat.forge;

import com.mojang.serialization.*;
import com.google.common.collect.MapMaker;
import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.*;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;

public final class AetherIIItemData {
    public static final String ROOT = "aether_ii_components";
    private static final Map<ItemStack,CompoundTag> TEMP = new MapMaker().weakKeys().makeMap();

    public record ComponentKey<T>(ResourceLocation id, Codec<T> codec, boolean persistent) {
        public ComponentKey(ResourceLocation id, Codec<T> codec) { this(id, codec, true); }
        public ComponentKey { Objects.requireNonNull(id); Objects.requireNonNull(codec); }
        public ComponentKey<T> get() { return this; }
    }

    public static <T> ComponentKey<T> key(String name, Codec<T> codec) {
        return new ComponentKey<>(ResourceLocation.fromNamespaceAndPath("aether_ii",name),codec);
    }

    private static CompoundTag table(ItemStack stack, ComponentKey<?> key, boolean create) {
        if (!key.persistent()) return create ? TEMP.computeIfAbsent(stack, k -> new CompoundTag()) : TEMP.get(stack);
        return create ? stack.getOrCreateTagElement(ROOT) : stack.getTagElement(ROOT);
    }

    public static boolean has(ItemStack stack, ComponentKey<?> key) {
        var tag = table(stack,key,false);
        return tag != null && tag.contains(key.id().toString());
    }
    public static <T> T get(ItemStack stack, ComponentKey<T> key) {
        return get(stack,key,NbtOps.INSTANCE);
    }
    public static <T> T get(ItemStack stack, ComponentKey<T> key, HolderLookup.Provider registries) {
        return get(stack,key,RegistryOps.create(NbtOps.INSTANCE,registries));
    }
    private static <T> T get(ItemStack stack, ComponentKey<T> key, DynamicOps<Tag> ops) {
        var table = table(stack,key,false);
        Tag tag = table == null ? null : table.get(key.id().toString());
        return tag == null ? null : CompatCodecs.require(key.codec().parse(ops,tag.copy()));
    }
    public static <T> T getOrDefault(ItemStack stack, ComponentKey<T> key, T fallback) {
        T value = get(stack,key);
        return value == null ? fallback : value;
    }
    public static <T> void set(ItemStack stack, ComponentKey<T> key, T value) {
        set(stack,key,value,NbtOps.INSTANCE);
    }
    public static <T> void set(ItemStack stack, ComponentKey<T> key, T value, HolderLookup.Provider registries) {
        set(stack,key,value,RegistryOps.create(NbtOps.INSTANCE,registries));
    }
    private static <T> void set(ItemStack stack, ComponentKey<T> key, T value, DynamicOps<Tag> ops) {
        if (value == null) { remove(stack,key); return; }
        Tag encoded = CompatCodecs.require(key.codec().encodeStart(ops,value));
        table(stack,key,true).put(key.id().toString(),encoded.copy());
    }
    public static void remove(ItemStack stack, ComponentKey<?> key) {
        CompoundTag table = table(stack,key,false);
        if (table == null) return;
        table.remove(key.id().toString());
        if (table.isEmpty()) {
            if (key.persistent()) stack.removeTagKey(ROOT);
            else TEMP.remove(stack);
        }
    }
    public static CompoundTag transientData(ItemStack stack) {
        return TEMP.getOrDefault(stack,new CompoundTag()).copy();
    }
    public static void readTransientData(ItemStack stack, CompoundTag data) {
        if (data.isEmpty()) TEMP.remove(stack);
        else TEMP.put(stack,data.copy());
    }
}
