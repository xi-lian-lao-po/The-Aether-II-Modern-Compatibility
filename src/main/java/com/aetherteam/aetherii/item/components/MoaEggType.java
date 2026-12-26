package com.aetherteam.aetherii.item.components;

import com.aetherteam.aetherii.entity.passive.Moa;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;

public record MoaEggType(Moa.KeratinColor keratinColor, Moa.EyeColor eyeColor, Moa.FeatherColor featherColor, Moa.FeatherShape featherShape) {
    public static final Codec<MoaEggType> CODEC = RecordCodecBuilder.create((builder) -> builder.group(
            Moa.KeratinColor.CODEC.fieldOf("keratin_color").forGetter(MoaEggType::keratinColor),
            Moa.EyeColor.CODEC.fieldOf("eye_color").forGetter(MoaEggType::eyeColor),
            Moa.FeatherColor.CODEC.fieldOf("feather_color").forGetter(MoaEggType::featherColor),
            Moa.FeatherShape.CODEC.fieldOf("feather_shape").forGetter(MoaEggType::featherShape)
    ).apply(builder, MoaEggType::new));
    public static final StreamCodec<FriendlyByteBuf, MoaEggType> STREAM_CODEC = com.aetherteam.aetherii.compat.forge.CompatCodecs.fromCodec(CODEC);

    public static final MoaEggType DEFAULT = new MoaEggType(Moa.KeratinColor.DEFAULT, Moa.EyeColor.DEFAULT, Moa.FeatherColor.DEFAULT, Moa.FeatherShape.DEFAULT);

    public static MoaEggType defaultType() {
        return DEFAULT;
    }
}
