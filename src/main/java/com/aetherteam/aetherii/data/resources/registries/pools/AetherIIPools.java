package com.aetherteam.aetherii.data.resources.registries.pools;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.world.structure.pool.AetherPoolElement;
import com.mojang.datafixers.util.Either;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import com.aetherteam.aetherii.world.structure.type.AetherJigsawStructure.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

public class AetherIIPools {

    private static final Holder<StructureProcessorList> EMPTY = Holder.direct(new StructureProcessorList(List.of()));

    public static ResourceKey<StructureTemplatePool> createKey(String name) {
        return ResourceKey.create(Registries.TEMPLATE_POOL, ResourceLocation.fromNamespaceAndPath(AetherII.MODID, name));
    }

    public static void register(BootstapContext<StructureTemplatePool> context, String name, StructureTemplatePool value) {
        context.register(createKey(name), value);
    }

    public static Function<StructureTemplatePool.Projection, AetherPoolElement> aetherPool(String id) {
        return pool -> new AetherPoolElement(Either.left(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, id)), EMPTY, pool, Optional.of(LiquidSettings.IGNORE_WATERLOGGING), 96, 384, true);
    }
    public static Function<StructureTemplatePool.Projection, AetherPoolElement> aetherPool(String id, Holder<StructureProcessorList> processor) {
        return pool -> new AetherPoolElement(Either.left(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, id)), processor, pool, Optional.of(LiquidSettings.IGNORE_WATERLOGGING), 96, 384, true);
    }

    // 保留空气，供埋藏结构使用
    public static Function<StructureTemplatePool.Projection, AetherPoolElement> aetherPoolBuried(String id) {
        return pool -> new AetherPoolElement(Either.left(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, id)), EMPTY, pool, Optional.of(LiquidSettings.IGNORE_WATERLOGGING), 96, 384, false);
    }
    public static Function<StructureTemplatePool.Projection, AetherPoolElement> aetherPoolBuried(String id, Holder<StructureProcessorList> processor) {
        return pool -> new AetherPoolElement(Either.left(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, id)), processor, pool, Optional.of(LiquidSettings.IGNORE_WATERLOGGING), 96, 384, false);
    }

    // 允许在地表以下生成地下结构
    public static Function<StructureTemplatePool.Projection, AetherPoolElement> aetherPoolUnderground(String id) {
        return pool -> new AetherPoolElement(Either.left(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, id)), EMPTY, pool, Optional.of(LiquidSettings.IGNORE_WATERLOGGING), -32, 384, false);
    }
    public static Function<StructureTemplatePool.Projection, AetherPoolElement> aetherPoolUnderground(String id, Holder<StructureProcessorList> processor) {
        return pool -> new AetherPoolElement(Either.left(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, id)), processor, pool, Optional.of(LiquidSettings.IGNORE_WATERLOGGING), -32, 384, false);
    }

    // 替换空气并允许在深层洞穴生成
    public static Function<StructureTemplatePool.Projection, AetherPoolElement> aetherPoolCaves(String id) {
        return pool -> new AetherPoolElement(Either.left(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, id)), EMPTY, pool, Optional.of(LiquidSettings.IGNORE_WATERLOGGING), 24, 112, true);
    }
    public static Function<StructureTemplatePool.Projection, AetherPoolElement> aetherPoolCaves(String id, Holder<StructureProcessorList> processor) {
        return pool -> new AetherPoolElement(Either.left(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, id)), processor, pool, Optional.of(LiquidSettings.IGNORE_WATERLOGGING), 24, 112, true);
    }

    public static Function<StructureTemplatePool.Projection, AetherPoolElement> aetherPoolAquatic(String id) {
        return pool -> new AetherPoolElement(Either.left(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, id)), EMPTY, pool, Optional.of(LiquidSettings.APPLY_WATERLOGGING), -32, 384, true);
    }
    public static Function<StructureTemplatePool.Projection, AetherPoolElement> aetherPoolAquatic(String id, Holder<StructureProcessorList> processor) {
        return pool -> new AetherPoolElement(Either.left(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, id)), processor, pool, Optional.of(LiquidSettings.APPLY_WATERLOGGING), -32, 384, true);
    }
}
