package com.aetherteam.aetherii.loot;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.mixin.mixins.common.accessor.ContextKeySetSetsAccessor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import java.util.function.Consumer;

public class AetherIILootContexts {
    public static LootContextParamSet init() {
        return STRIPPING;
    }

    public static net.minecraft.world.level.storage.loot.LootParams shearing(net.minecraft.server.level.ServerLevel level,
                                                                            net.minecraft.world.entity.Entity entity) {
        return new net.minecraft.world.level.storage.loot.LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, entity.position())
                .withParameter(LootContextParams.THIS_ENTITY, entity)
                .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.GIFT);
    }

    public static final LootContextParamSet STRIPPING = register("stripping", (builder) -> builder.required(LootContextParams.TOOL).build());

    private static LootContextParamSet register(String name, Consumer<LootContextParamSet.Builder> consumer) {
        LootContextParamSet.Builder lootcontextparamset$builder = new LootContextParamSet.Builder();
        consumer.accept(lootcontextparamset$builder);
        LootContextParamSet contextKeySet = lootcontextparamset$builder.build();
        ResourceLocation resourceLocation = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, name);
        LootContextParamSet contextKeySet1 = ContextKeySetSetsAccessor.getRegistry().put(resourceLocation, contextKeySet);
        if (contextKeySet1 != null) {
            throw new IllegalStateException("Loot table parameter set " + resourceLocation + " is already registered");
        } else {
            return contextKeySet;
        }
    }
}
