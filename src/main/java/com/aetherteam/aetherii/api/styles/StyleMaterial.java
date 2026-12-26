package com.aetherteam.aetherii.api.styles;
import com.aetherteam.aetherii.network.AetherIIPacketHandler;

import com.aetherteam.aetherii.api.registries.AetherIIRegistries;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ExtraCodecs;
import com.aetherteam.aetherii.compat.forge.CompatCodecs;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

public record StyleMaterial(ResourceLocation assetId, Holder<Item> ingredient, Component description) {
    public static final Codec<StyleMaterial> DIRECT_CODEC = RecordCodecBuilder.create((instance) -> instance.group(
            ResourceLocation.CODEC.fieldOf("asset_id").forGetter(StyleMaterial::assetId),
            net.minecraft.core.registries.BuiltInRegistries.ITEM.holderByNameCodec().fieldOf("ingredient").forGetter(StyleMaterial::ingredient),
            ExtraCodecs.COMPONENT.fieldOf("description").forGetter(StyleMaterial::description)
    ).apply(instance, StyleMaterial::new));
    public static final StreamCodec<FriendlyByteBuf, StyleMaterial> DIRECT_STREAM_CODEC = StreamCodec.of((b, v) -> {
        CompatCodecs.RESOURCE_LOCATION.encode(b, v.assetId());
        AetherIIPacketHandler.holder(Registries.ITEM).encode(b, v.ingredient());
        AetherIIPacketHandler.TEXT.encode(b, v.description());
    }, b -> new StyleMaterial(CompatCodecs.RESOURCE_LOCATION.decode(b), AetherIIPacketHandler.holder(Registries.ITEM).decode(b), AetherIIPacketHandler.TEXT.decode(b)));
    public static final Codec<Holder<StyleMaterial>> CODEC = RegistryFileCodec.create(AetherIIRegistries.STYLE_MATERIAL, DIRECT_CODEC);
    public static final StreamCodec<FriendlyByteBuf, Holder<StyleMaterial>> STREAM_CODEC = AetherIIPacketHandler.holder(AetherIIRegistries.STYLE_MATERIAL, DIRECT_STREAM_CODEC);
}
