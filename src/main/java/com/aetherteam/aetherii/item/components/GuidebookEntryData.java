package com.aetherteam.aetherii.item.components;

import com.aetherteam.aetherii.api.guidebook.BestiaryEntry;
import com.aetherteam.aetherii.api.guidebook.EffectsEntry;
import com.aetherteam.aetherii.api.guidebook.ExplorationEntry;
import com.aetherteam.aetherii.api.registries.AetherIIRegistries;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import java.util.List;

public record GuidebookEntryData(ResourceLocation registry, String name, List<String> values) {
    public static final Codec<GuidebookEntryData> CODEC = RecordCodecBuilder.create((builder) -> builder.group(
            ResourceLocation.CODEC.fieldOf("registry").forGetter(GuidebookEntryData::registry),
            Codec.STRING.fieldOf("name").forGetter(GuidebookEntryData::name),
            Codec.STRING.listOf().fieldOf("values").forGetter(GuidebookEntryData::values)
    ).apply(builder, GuidebookEntryData::new));
    public static final StreamCodec<FriendlyByteBuf, GuidebookEntryData> STREAM_CODEC = com.aetherteam.aetherii.compat.forge.CompatCodecs.fromCodec(CODEC);

    public static GuidebookEntryData bestiary(ResourceKey<BestiaryEntry> name) {
        return new GuidebookEntryData(AetherIIRegistries.BESTIARY_ENTRY.location(), name.location().toString(), List.of());
    }

    public static GuidebookEntryData bestiary(ResourceKey<BestiaryEntry> name, String... values) {
        return new GuidebookEntryData(AetherIIRegistries.BESTIARY_ENTRY.location(), name.location().toString(), List.of(values));
    }

    public static GuidebookEntryData effects(ResourceKey<EffectsEntry> name) {
        return new GuidebookEntryData(AetherIIRegistries.EFFECTS_ENTRY.location(), name.location().toString(), List.of());
    }

    public static GuidebookEntryData effects(ResourceKey<EffectsEntry> name, String... values) {
        return new GuidebookEntryData(AetherIIRegistries.EFFECTS_ENTRY.location(), name.location().toString(), List.of(values));
    }

    public static GuidebookEntryData exploration(ResourceKey<ExplorationEntry> name) {
        return new GuidebookEntryData(AetherIIRegistries.EXPLORATION_ENTRY.location(), name.location().toString(), List.of());
    }

    public static GuidebookEntryData exploration(ResourceKey<ExplorationEntry> name, String... values) {
        return new GuidebookEntryData(AetherIIRegistries.EXPLORATION_ENTRY.location(), name.location().toString(), List.of(values));
    }
}
