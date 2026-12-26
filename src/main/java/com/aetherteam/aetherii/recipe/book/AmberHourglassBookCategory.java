package com.aetherteam.aetherii.recipe.book;

import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import java.util.function.IntFunction;

public enum AmberHourglassBookCategory implements StringRepresentable {
    RESTORATION(0, "restoration"),
    UNCRAFTING(1, "uncrafting");

    private static final IntFunction<AmberHourglassBookCategory> BY_ID = ByIdMap.continuous((e) -> e.id, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
    public static final StringRepresentable.EnumCodec<AmberHourglassBookCategory> CODEC = StringRepresentable.fromEnum(AmberHourglassBookCategory::values);
    public static final StreamCodec<net.minecraft.network.FriendlyByteBuf, AmberHourglassBookCategory> STREAM_CODEC = com.aetherteam.aetherii.compat.forge.CompatCodecs.fromCodec(CODEC);
    private final int id;
    private final String name;

    AmberHourglassBookCategory(int id, String name) {
        this.id = id;
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }
}
