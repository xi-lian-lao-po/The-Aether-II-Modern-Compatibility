package com.aetherteam.aetherii.entity.variant;

import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

import java.util.Optional;

public final class VariantUtils {
    private VariantUtils() {}

    public static <T> Holder<T> getDefaultOrAny(RegistryAccess access, ResourceKey<T> key) {
        Registry<T> registry = access.registryOrThrow(ResourceKey.createRegistryKey(key.registry()));
        return registry.getHolder(key).or(() -> registry.holders().findFirst()).orElseThrow();
    }

    public static <T> void writeVariant(CompoundTag output, Holder<T> variant) {
        variant.unwrapKey().ifPresent(key -> output.putString("variant", key.location().toString()));
    }

    public static <T> Optional<Holder<T>> readVariant(CompoundTag input, RegistryAccess access, ResourceKey<Registry<T>> key) {
        ResourceLocation id = ResourceLocation.tryParse(input.getString("variant"));
        if (id == null) return Optional.empty();
        return access.registryOrThrow(key).getHolder(ResourceKey.create(key, id)).map(holder -> holder);
    }

    public static <T extends PriorityProvider<SpawnContext, ?>> Optional<Holder.Reference<T>> selectVariantToSpawn(
            SpawnContext context, ResourceKey<Registry<T>> key) {
        Registry<T> registry = context.level().registryAccess().registryOrThrow(key);
        return Util.getRandomSafe(PriorityProvider.select(registry.holders(), Holder::value, context), context.level().getRandom());
    }
}
