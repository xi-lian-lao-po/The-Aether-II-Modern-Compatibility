package com.aetherteam.aetherii.item.components;

import com.aetherteam.aetherii.item.ItemDefaults;
import com.mojang.serialization.Codec;
import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;
import net.minecraft.world.item.*;
import java.util.Optional;
import java.util.function.Consumer;

public record EngravedDisc(net.minecraft.resources.ResourceLocation song) {
    public static final Codec<EngravedDisc> CODEC = net.minecraft.resources.ResourceLocation.CODEC.xmap(EngravedDisc::new, EngravedDisc::song);
    public static final StreamCodec<FriendlyByteBuf, EngravedDisc> STREAM_CODEC = com.aetherteam.aetherii.compat.forge.CompatCodecs.fromCodec(CODEC);

    public void addToTooltip(net.minecraft.world.level.Level context, Consumer<Component> consumer, TooltipFlag flag) {
        consumer.accept(Component.translatable(net.minecraft.Util.makeDescriptionId("jukebox_song", song)).withStyle(ChatFormatting.GRAY));
    }

    public static Optional<net.minecraft.world.item.RecordItem> getSong(ItemStack stack, net.minecraft.core.HolderLookup.Provider registries) {
        return Optional.ofNullable(ItemDefaults.get(stack, ItemDefaults.ENGRAVED_DISC)).map(disc -> com.aetherteam.aetherii.data.resources.registries.AetherIIJukeboxSongs.record(disc.song()));
    }
}
