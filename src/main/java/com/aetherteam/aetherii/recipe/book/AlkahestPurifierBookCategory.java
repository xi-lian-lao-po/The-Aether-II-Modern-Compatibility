package com.aetherteam.aetherii.recipe.book;

import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import java.util.function.IntFunction;

public enum AlkahestPurifierBookCategory implements StringRepresentable {
    ITEMS(0, "items"),
    BLOCKS(1, "blocks");

    private static final IntFunction<AlkahestPurifierBookCategory> BY_ID = ByIdMap.continuous((e) -> e.id, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
    public static final StringRepresentable.EnumCodec<AlkahestPurifierBookCategory> CODEC = StringRepresentable.fromEnum(AlkahestPurifierBookCategory::values);
    public static final StreamCodec<net.minecraft.network.FriendlyByteBuf, AlkahestPurifierBookCategory> STREAM_CODEC = com.aetherteam.aetherii.compat.forge.CompatCodecs.fromCodec(CODEC);
    private final int id;
    private final String name;

    AlkahestPurifierBookCategory(int id, String name) {
        this.id = id;
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }
}
