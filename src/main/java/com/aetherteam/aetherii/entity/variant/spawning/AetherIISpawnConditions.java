package com.aetherteam.aetherii.entity.variant.spawning;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.entity.variant.SpawnCondition;
import com.mojang.serialization.MapCodec;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryBuilder;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

public class AetherIISpawnConditions {
    public static final DeferredRegister<MapCodec<? extends SpawnCondition>> SPAWN_CONDITION_TYPES = DeferredRegister.create(AetherII.id("spawn_condition_type"), AetherII.MODID);

    private static final Supplier<IForgeRegistry<MapCodec<? extends SpawnCondition>>> TYPES = SPAWN_CONDITION_TYPES.makeRegistry(RegistryBuilder::new);

    public static RegistryObject<MapCodec<LightCheck>> LIGHT = SPAWN_CONDITION_TYPES.register("light", () -> LightCheck.MAP_CODEC);
    public static RegistryObject<MapCodec<RandomCheck>> RANDOM = SPAWN_CONDITION_TYPES.register("random", () -> RandomCheck.MAP_CODEC);
}
