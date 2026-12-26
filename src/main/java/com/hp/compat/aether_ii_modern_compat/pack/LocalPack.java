package com.hp.compat.aether_ii_modern_compat.pack;

import java.util.function.BooleanSupplier;
import com.hp.compat.aether_ii_modern_compat.AetherIIModernCompat;
import com.hp.compat.aether_ii_modern_compat.pack.convert.ClientAssetConverter;
import java.io.*;
import java.util.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.*;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.event.AddPackFindersEvent;

public final class LocalPack extends AbstractPackResources {
    private static BooleanSupplier hideTab = () -> false;

    public static void hideEmptyDungeonTabWhen(BooleanSupplier condition) {
        hideTab = Objects.requireNonNull(condition);
    }

    private final PackType type;
    private final AetherIIArchivePack contents;

    private LocalPack(String info, PackType type) {
        super(info, true);
        this.type = type;
        try {
            boolean hideEmptyDungeonTab = type == PackType.SERVER_DATA && hideTab.getAsBoolean();
            contents = new AetherIIArchivePack(FMLPaths.MODSDIR.get(), type == PackType.CLIENT_RESOURCES, hideEmptyDungeonTab);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot mount Aether II resources", e);
        }
    }

    public AetherIIArchivePack contents() { return contents; }

    public static void install(AddPackFindersEvent event) {
        PackType type = event.getPackType();
        var title = Component.literal("The Aether II");
        String id = AetherIIModernCompat.MOD_ID + "_" + type.getDirectory();
        event.addRepositorySource(out -> out.accept(Objects.requireNonNull(Pack.readMetaAndCreate(
                id, title, true, name -> new LocalPack(name, type), type, Pack.Position.BOTTOM, PackSource.BUILT_IN))));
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
