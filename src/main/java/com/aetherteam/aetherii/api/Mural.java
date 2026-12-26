package com.aetherteam.aetherii.api;
import com.aetherteam.aetherii.network.AetherIIPacketHandler;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

import javax.annotation.Nullable;

import com.aetherteam.aetherii.blockentity.MuralSection;
import com.aetherteam.aetherii.data.resources.registries.AetherIIMurals;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.Holder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ExtraCodecs;
import com.aetherteam.aetherii.compat.forge.CompatCodecs;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.TooltipFlag;

public record Mural(int width, int height, ResourceLocation assetId, Optional<Component> title) {
    public static final int MAX_SIZE = 4;

    public static final Codec<Mural> DIRECT_CODEC = RecordCodecBuilder.create(
        builder -> builder.group(
                Codec.intRange(1, MAX_SIZE).fieldOf("width").forGetter(Mural::width),
                Codec.intRange(1, MAX_SIZE).fieldOf("height").forGetter(Mural::height),
                ResourceLocation.CODEC.fieldOf("asset_id").forGetter(Mural::assetId),
                ExtraCodecs.COMPONENT.optionalFieldOf("title").forGetter(Mural::title)
            )
            .apply(builder, Mural::new)
    );
    public static final StreamCodec<FriendlyByteBuf, Mural> DIRECT_STREAM_CODEC = StreamCodec.of((b, v) -> {
        CompatCodecs.VAR_INT.encode(b, v.width());
        CompatCodecs.VAR_INT.encode(b, v.height());
        CompatCodecs.RESOURCE_LOCATION.encode(b, v.assetId());
        CompatCodecs.optional(AetherIIPacketHandler.TEXT).encode(b, v.title());
    }, b -> new Mural(CompatCodecs.VAR_INT.decode(b), CompatCodecs.VAR_INT.decode(b), CompatCodecs.RESOURCE_LOCATION.decode(b), CompatCodecs.optional(AetherIIPacketHandler.TEXT).decode(b)));
    public static final Codec<Holder<Mural>> CODEC = ResourceLocation.CODEC.xmap(
            id -> AetherIIMurals.MURALS_REGISTRY.get().getHolder(id).orElseThrow(),
            holder -> holder.unwrapKey().orElseThrow().location());
    public static final StreamCodec<FriendlyByteBuf, Holder<Mural>> STREAM_CODEC = StreamCodec.of((b, v) -> {
        b.writeBoolean(v.unwrapKey().isPresent());
        if (v.unwrapKey().isPresent()) b.writeResourceLocation(v.unwrapKey().get().location());
        else DIRECT_STREAM_CODEC.encode(b, v.value());
    }, b -> b.readBoolean() ? AetherIIMurals.MURALS_REGISTRY.get().getHolder(b.readResourceLocation()).orElseThrow()
            : Holder.direct(DIRECT_STREAM_CODEC.decode(b)));

    public Mural {
        checkSize(width, height);
    }

    public Mural(int width, int height, ResourceLocation assetId, @Nullable Component title) {
        this(width, height, assetId, Optional.ofNullable(title));
    }

    public Mural(int width, int height, ResourceLocation assetId) {
        this(width, height, assetId, Optional.empty());
    }

    public int area() {
        return this.width() * this.height();
    }

    public void checkOffset(int offsetX, int offsetY) {
        checkOffset(this.width(), this.height(), offsetX, offsetY);
    }

    public void addToTooltip(net.minecraft.world.level.Level context, Consumer<Component> tooltipAdder, TooltipFlag flag) {
        this.title().ifPresent(tooltipAdder);
        tooltipAdder.accept(Component.translatable("mural.dimensions", this.width(), this.height()));
    }

    public static void checkSize(int width, int height) {
        if (!((1 <= width && width <= MAX_SIZE) && (1 <= height && height <= MAX_SIZE))) {
            throw new IllegalArgumentException("Mural width/height must be between 1 and " + MAX_SIZE);
        }
    }

    public static void checkOffset(int width, int height, int offsetX, int offsetY) {
        if (!(0 <= offsetX && offsetX < width)) {
            throw new IllegalArgumentException("Mural offset X must be between 0 and " + (width - 1));
        }
        if (!(0 <= offsetY && offsetY < height)) {
            throw new IllegalArgumentException("Mural offset Y must be between 0 and " + (height - 1));
        }
    }

    public static Map<MuralSection, ResourceLocation> getPieces() {
        Map<MuralSection, ResourceLocation> pieces = new HashMap<>();
        var registry = AetherIIMurals.MURALS_REGISTRY.get();
        registry.getValues().forEach(mural -> {
            var muralReference = registry.getHolder(mural).orElseThrow();
            for (int x = 0; x < mural.width(); x++) {
                for (int y = 0; y < mural.height(); y++) {
                    MuralSection section = new MuralSection(muralReference, x, y);
                    ResourceLocation location = mural.assetId().withSuffix("_" + x).withSuffix("_" + y);
                    pieces.put(section, location);
                }
            }
        });
        return pieces;
    }
}
