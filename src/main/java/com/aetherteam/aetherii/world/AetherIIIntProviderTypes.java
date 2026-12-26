package com.aetherteam.aetherii.world;

import com.aetherteam.aetherii.AetherII;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.valueproviders.IntProviderType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class AetherIIIntProviderTypes {
    public static final DeferredRegister<IntProviderType<?>> INT_PROVIDER_TYPES =
            DeferredRegister.create(Registries.INT_PROVIDER_TYPE, AetherII.MODID);
    public static final DeferredHolder<IntProviderType<?>, IntProviderType<TrapezoidInt>> TRAPEZOID =
            INT_PROVIDER_TYPES.register("trapezoid", () -> () -> TrapezoidInt.CODEC);
}
