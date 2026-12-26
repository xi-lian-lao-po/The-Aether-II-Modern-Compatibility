package com.aetherteam.aetherii.entity.variant;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.entity.variant.spawning.LightCheck;
import com.aetherteam.aetherii.entity.variant.spawning.RandomCheck;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Predicate;

public interface SpawnCondition extends Predicate<SpawnContext> {
    Codec<SpawnCondition> CODEC = ResourceLocation.CODEC.partialDispatch("type", condition -> {
        if (condition instanceof BiomeCheck) return DataResult.success(ResourceLocation.withDefaultNamespace("biome"));
        if (condition instanceof LightCheck) return DataResult.success(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "light"));
        if (condition instanceof RandomCheck) return DataResult.success(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "random"));
        return DataResult.error(() -> "未知生成条件 " + condition);
    }, id -> switch (id.toString()) {
        case "minecraft:biome" -> DataResult.success(BiomeCheck.MAP_CODEC.codec());
        case AetherII.MODID + ":light" -> DataResult.success(LightCheck.MAP_CODEC.codec());
        case AetherII.MODID + ":random" -> DataResult.success(RandomCheck.MAP_CODEC.codec());
        default -> DataResult.error(() -> "未知生成条件 " + id);
    });

    MapCodec<? extends SpawnCondition> codec();
}
