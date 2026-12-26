package com.aetherteam.aetherii.item.components;

import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;

import com.mojang.serialization.Codec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.Style;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.TooltipProvider;

import java.util.Optional;
import java.util.function.Consumer;

public record EngravedDisc(ResourceKey<JukeboxSong> song) implements TooltipProvider {
    public static final Codec<EngravedDisc> CODEC = ResourceKey.codec(Registries.JUKEBOX_SONG).xmap(EngravedDisc::new, EngravedDisc::song);
    public static final StreamCodec<RegistryFriendlyByteBuf, EngravedDisc> STREAM_CODEC = StreamCodec.composite(ResourceKey.streamCodec(Registries.JUKEBOX_SONG), EngravedDisc::song, EngravedDisc::new);

    @Override
    public void addToTooltip(Item.TooltipContext context, Consumer<Component> consumer, TooltipFlag flag) {
        if (context.registries() != null) context.registries().lookupOrThrow(Registries.JUKEBOX_SONG).get(song).ifPresent(holder ->
                consumer.accept(ComponentUtils.mergeStyles(holder.value().description().copy(), Style.EMPTY.withColor(ChatFormatting.GRAY))));
    }

    public static Optional<Holder<JukeboxSong>> getSong(ItemStack stack, net.minecraft.core.HolderLookup.Provider registries) {
        EngravedDisc music = stack.get(AetherIIDataComponents.ENGRAVED_DISC);
        return music != null ? registries.lookupOrThrow(Registries.JUKEBOX_SONG).get(music.song()).map(holder -> holder) : Optional.empty();
    }
}
