package com.aetherteam.aetherii.compat.forge;

import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraftforge.registries.*;

public final class RegistryCompat {
    public static <T> DeferredRegister<T> create(IForgeRegistry<T> registry) {
        return DeferredRegister.create(registry,"aether_ii");
    }
    public static <T> DeferredRegister<T> create(ResourceKey<? extends Registry<T>> key) {
        return DeferredRegister.create(key,"aether_ii");
    }
    public static <T,V extends T> RegistryObject<V> register(DeferredRegister<T> registry,String id,Supplier<V> factory) {
        return registry.register(id,factory);
    }
}
