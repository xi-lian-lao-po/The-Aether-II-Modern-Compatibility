package com.aetherteam.aetherii.entity.ai.brain.sensor;

import com.aetherteam.aetherii.compat.forge.RegistryCompat;
import com.aetherteam.aetherii.entity.ai.brain.BurrukaiAi;
import com.aetherteam.aetherii.entity.ai.brain.KirridAi;
import com.aetherteam.aetherii.entity.ai.brain.TaegoreAi;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.ai.sensing.TemptingSensor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class AetherIISensorTypes {
    public static final DeferredRegister<SensorType<?>> SENSOR_TYPES = RegistryCompat.create(Registries.SENSOR_TYPE);

    public static final RegistryObject<SensorType<TemptingSensor>> TAEGORE_TEMPTATIONS = SENSOR_TYPES.register("taegore_temptations", () -> new SensorType<>(() -> new TemptingSensor(TaegoreAi.getTemptations())));
    public static final RegistryObject<SensorType<TemptingSensor>> BURRUKAI_TEMPTATIONS = SENSOR_TYPES.register("burrukai_temptations", () -> new SensorType<>(() -> new TemptingSensor(BurrukaiAi.getTemptations())));
    public static final RegistryObject<SensorType<TemptingSensor>> KIRRID_TEMPTATIONS = SENSOR_TYPES.register("kirrid_temptations", () -> new SensorType<>(() -> new TemptingSensor(KirridAi.getTemptations())));
}
