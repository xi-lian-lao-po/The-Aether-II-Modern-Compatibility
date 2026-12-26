package com.aetherteam.aetherii.compat.nitrogen.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import java.util.*;
import java.util.stream.Collectors;

public record BlockPropertyPair(Block block, Optional<HashSet<Property.Value<?>>> properties) {
    public static final MapCodec<BlockPropertyPair> CODEC = RawPair.CODEC.flatXmap(raw -> {
        try {
            return DataResult.success(new BlockPropertyPair(raw.block(), raw.properties().map(map -> {
                HashSet<Property.Value<?>> values = new HashSet<>();
                map.forEach((name, value) -> values.add(parse(raw.block(), name, value)));
                return values;
            })));
        } catch (IllegalArgumentException e) {
            return DataResult.error(e::getMessage);
        }
    }, pair -> DataResult.success(new RawPair(pair.block(), pair.properties().map(set -> set.stream()
            .collect(Collectors.toMap(entry -> entry.property().getName(),
                    entry -> BlockStateRecipeUtil.getName(entry.property(), entry.value())))))));
    public static final StreamCodec<RegistryFriendlyByteBuf, BlockPropertyPair> STREAM_CODEC =
            StreamCodec.of(BlockStateRecipeUtil::writePair, BlockStateRecipeUtil::readPair);

    static Property.Value<?> parse(Block block, String name, String value) {
        Property<?> property = block.getStateDefinition().getProperty(name);
        if (property == null) throw new IllegalArgumentException("Unknown property " + name + " for " + block);
        return value(property, value);
    }

    private static <T extends Comparable<T>> Property.Value<T> value(Property<T> property, String text) {
        return new Property.Value<>(property, property.getValue(text).orElseThrow(
                () -> new IllegalArgumentException("Invalid value " + property.getName() + "=" + text)));
    }

    public static BlockPropertyPair of(Block block, Optional<HashSet<Property.Value<?>>> properties) {
        return new BlockPropertyPair(block, properties);
    }

    public static boolean matches(BlockState state, Block block, Optional<HashSet<Property.Value<?>>> properties) {
        return state.is(block) && propertiesMatch(state, properties);
    }

    public static boolean propertiesMatch(BlockState state, Optional<HashSet<Property.Value<?>>> properties) {
        return properties.isEmpty() || properties.get().stream().allMatch(v -> v.value().equals(state.getValues().get(v.property())));
    }

    public boolean matches(BlockState state) { return matches(state, block, properties); }
    public Holder<Block> typeHolder() { return block.builtInRegistryHolder(); }

    public record RawPair(Block block, Optional<Map<String, String>> properties) {
        public static final MapCodec<RawPair> CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                BuiltInRegistries.BLOCK.byNameCodec().fieldOf("block").forGetter(RawPair::block),
                ExtraCodecs.strictUnboundedMap(Codec.STRING, Codec.STRING).optionalFieldOf("properties").forGetter(RawPair::properties)
            ).apply(instance, RawPair::new)
        );
    }
}
