package com.aetherteam.aetherii.item.components;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.RecordItem;

public record StoredMusic(Holder<Item> item, RecordItem song) {
    public static final Codec<StoredMusic> CODEC = RecordCodecBuilder.create((builder) -> builder.group(
            BuiltInRegistries.ITEM.holderByNameCodec().fieldOf("item").forGetter(StoredMusic::item),
            BuiltInRegistries.ITEM.byNameCodec().xmap(item -> (RecordItem) item, record -> record).fieldOf("song").forGetter(StoredMusic::song)
    ).apply(builder, StoredMusic::new));
    public static final StreamCodec<FriendlyByteBuf, StoredMusic> STREAM_CODEC = com.aetherteam.aetherii.compat.forge.CompatCodecs.fromCodec(CODEC);

    public Holder<SoundEvent> getSoundEvent() {
        return Holder.direct(SoundEvent.createVariableRangeEvent(this.song().getSound().getLocation()));
    }
}
