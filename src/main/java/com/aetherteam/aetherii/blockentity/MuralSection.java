package com.aetherteam.aetherii.blockentity;

import java.util.function.Consumer;
import com.aetherteam.aetherii.api.Mural;
import com.aetherteam.aetherii.data.resources.registries.AetherIIMurals;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;
import net.minecraft.world.item.TooltipFlag;

public record MuralSection(Holder<Mural> mural, int offsetX, int offsetY) {
    public static MuralSection defaultSection() {
        return new MuralSection(AetherIIMurals.TEST.getHolder().orElseThrow(), 0, 0);
    }
    public static final Codec<MuralSection> CODEC = RecordCodecBuilder.create((builder) -> builder.group(
            Mural.CODEC.fieldOf("id").forGetter(MuralSection::mural),
            Codec.INT.fieldOf("x").forGetter(MuralSection::offsetX),
            Codec.INT.fieldOf("y").forGetter(MuralSection::offsetY)
        )
        .apply(builder, MuralSection::new)
    );
    public static final StreamCodec<FriendlyByteBuf, MuralSection> STREAM_CODEC = com.aetherteam.aetherii.compat.forge.CompatCodecs.fromCodec(CODEC);

    public void addToTooltip(net.minecraft.world.level.Level context, Consumer<Component> tooltipAdder, TooltipFlag flag) {
        mural.value().title().ifPresent(tooltipAdder);
        tooltipAdder.accept(Component.translatable("mural.offset", this.offsetX(), this.offsetY()));
    }
}
