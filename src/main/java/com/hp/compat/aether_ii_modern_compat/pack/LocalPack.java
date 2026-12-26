package com.hp.compat.aether_ii_modern_compat.pack;

import com.aetherteam.aetherii.AetherIIConfig;
import com.hp.compat.aether_ii_modern_compat.AetherIIModernCompat;
import com.hp.compat.aether_ii_modern_compat.pack.convert.ClientAssetConverter;
import java.io.*;
import java.util.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.*;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackCompatibility;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.world.flag.FeatureFlagSet;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.AddPackFindersEvent;

public final class LocalPack extends AbstractPackResources {
    private final PackType type;
    private final AetherIIArchivePack contents;

    private LocalPack(PackLocationInfo info, PackType type) {
        super(info);
        this.type = type;
        try {
            boolean hideEmptyDungeonTab = type == PackType.SERVER_DATA && AetherIIConfig.COMMON_SPEC.isLoaded()
                    && !AetherIIConfig.COMMON.experimental_dungeon_content.get();
            contents = new AetherIIArchivePack(FMLPaths.MODSDIR.get(), type == PackType.CLIENT_RESOURCES, hideEmptyDungeonTab);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot mount Aether II resources", e);
        }
    }

    public AetherIIArchivePack contents() { return contents; }

    public static void install(AddPackFindersEvent event) {
        PackType type = event.getPackType();
        var title = Component.literal("The Aether II");
        var info = new PackLocationInfo(AetherIIModernCompat.MOD_ID + "_" + type.getDirectory(),
                title, PackSource.BUILT_IN, Optional.empty());
        var supplier = new Pack.ResourcesSupplier() {
            @Override public PackResources openPrimary(PackLocationInfo location) {
                return new LocalPack(location, type);
            }
            @Override public PackResources openFull(PackLocationInfo location, Pack.Metadata metadata) {
                return openPrimary(location);
            }
        };
        var metadata = new Pack.Metadata(title, PackCompatibility.COMPATIBLE, FeatureFlagSet.of(), List.of(), false);
        event.addRepositorySource(out -> out.accept(new Pack(info, supplier, metadata,
                new PackSelectionConfig(true, Pack.Position.BOTTOM, true))));
    }

    @Override
    public IoSupplier<InputStream> getRootResource(String... path) {
        return path.length == 1 && path[0].equals("pack.mcmeta") ? contents::metadata : null;
    }

    @Override
    public IoSupplier<InputStream> getResource(PackType requested, ResourceLocation id) {
        String path = type.getDirectory() + "/" + id.getNamespace() + "/" + id.getPath();
        return requested == type && contents.paths().contains(path) ? () -> contents.open(path) : null;
    }

    @Override
    public void listResources(PackType requested, String namespace, String directory, ResourceOutput output) {
        if (requested != type) return;
        String base = type.getDirectory() + "/" + namespace + "/";
        String prefix = base + (directory.isEmpty() ? "" : directory + "/");
        for (String path : contents.paths().tailSet(prefix)) {
            if (!path.startsWith(prefix)) break;
            // 兼容包先于原版加载，后续物品目录扫描不能重新加入调色板。按路径读取仍保留原文件。
            if (directory.equals("textures/item") && ClientAssetConverter.isItemPalette(path)) continue;
            output.accept(ResourceLocation.fromNamespaceAndPath(namespace, path.substring(base.length())),
                    () -> contents.open(path));
        }
    }

    @Override
    public Set<String> getNamespaces(PackType requested) {
        return requested == type ? contents.namespaces() : Set.of();
    }

    @Override
    public void close() {
        try { contents.close(); } catch (IOException e) { throw new UncheckedIOException(e); }
    }
}
