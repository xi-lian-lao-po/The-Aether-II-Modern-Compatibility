package com.aetherteam.aetherii.recipe.recipes;

import com.aetherteam.aetherii.recipe.AetherRecipeSerializer;
import com.mojang.serialization.Codec;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.random.WeightedEntry;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class OutputEntry {
    public static Codec<BaseEntry> ENTRY_CODEC = EntryType.CODEC.dispatch(BaseEntry::type, type -> type.codec.fieldOf("value").codec());
    public static StreamCodec<FriendlyByteBuf, BaseEntry> ENTRY_STREAM_CODEC = AetherRecipeSerializer.stream(ENTRY_CODEC);

    public record ListEntry(SimpleWeightedRandomList<BaseEntry> entries) implements BaseEntry {
        public static Codec<ListEntry> CODEC = SimpleWeightedRandomList.wrappedCodecAllowingEmpty(net.minecraft.util.ExtraCodecs.lazyInitializedCodec(() -> OutputEntry.ENTRY_CODEC)).xmap(ListEntry::new, ListEntry::entries);
        public static StreamCodec<FriendlyByteBuf, ListEntry> STREAM_CODEC = AetherRecipeSerializer.stream(CODEC);

        @Override
        public List<ItemStack> list() {
            List<ItemStack> stacks = new ArrayList<>();
            this.entries().unwrap().stream().map(WeightedEntry.Wrapper::getData).forEach((baseEntry) -> stacks.addAll(baseEntry.list()));
            return stacks;
        }

        @Override
        public ItemStack process(RandomSource random) {
            if (!this.entries().isEmpty()) {
                return this.entries().getRandomValue(random).map(entry -> entry.process(random)).orElse(ItemStack.EMPTY);
            } else {
                return ItemStack.EMPTY;
            }
        }

        @Override
        public EntryType type() {
            return EntryType.LIST;
        }
    }

    public record ItemEntry(ItemStack stack) implements BaseEntry {
        public static Codec<ItemEntry> CODEC = AetherRecipeSerializer.STACK.xmap(ItemEntry::new, ItemEntry::stack);
        public static StreamCodec<FriendlyByteBuf, ItemEntry> STREAM_CODEC = AetherRecipeSerializer.stream(CODEC);

        public ItemEntry(ItemLike itemLike) {
            this(new ItemStack(itemLike.asItem()));
        }

        @Override
        public List<ItemStack> list() {
            return List.of(this.stack().copy());
        }

        public ItemStack process(RandomSource random) {
            return this.stack().copy();
        }

        @Override
        public EntryType type() {
            return EntryType.ITEM;
        }
    }

    public record EmptyEntry() implements BaseEntry {
        public static Codec<EmptyEntry> CODEC = Codec.unit(new EmptyEntry());
        public static StreamCodec<FriendlyByteBuf, EmptyEntry> STREAM_CODEC = AetherRecipeSerializer.stream(CODEC);

        @Override
        public List<ItemStack> list() {
            return List.of();
        }

        public ItemStack process(RandomSource random) {
            return ItemStack.EMPTY;
        }

        @Override
        public EntryType type() {
            return EntryType.EMPTY;
        }
    }

    public interface BaseEntry {
        List<ItemStack> list();

        ItemStack process(RandomSource random);

        EntryType type();
    }

    public enum EntryType implements StringRepresentable {
        LIST(ListEntry.CODEC, ListEntry.STREAM_CODEC),
        ITEM(ItemEntry.CODEC, ItemEntry.STREAM_CODEC),
        EMPTY(EmptyEntry.CODEC, EmptyEntry.STREAM_CODEC);

        public static final StringRepresentable.EnumCodec<EntryType> CODEC = StringRepresentable.fromEnum(EntryType::values);
        public static final StreamCodec<FriendlyByteBuf, EntryType> STREAM_CODEC = AetherRecipeSerializer.stream(CODEC);
        final Codec<? extends BaseEntry> codec;
        final StreamCodec<FriendlyByteBuf, ? extends BaseEntry> streamCodec;

        EntryType(Codec<? extends BaseEntry> codec, StreamCodec<FriendlyByteBuf, ? extends BaseEntry> streamCodec) {
            this.codec = codec;
            this.streamCodec = streamCodec;
        }

        @Override
        public String getSerializedName() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }
}
