package com.aetherteam.aetherii.client.renderer.block.model.builder;

import com.aetherteam.aetherii.AetherII;
import com.google.gson.JsonObject;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.AbstractPackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraftforge.event.AddPackFindersEvent;

/** 将原包内嵌的树干几何独立为模型，保留中心和侧边的原版多部件选择。 */
public final class TrunkResources extends AbstractPackResources {
    private static final List<String> TRUNKS = List.of(
            "amberoot_trunk",
            "greatroot_trunk",
            "guardian_trunk",
            "infected_trunk",
            "mossy_wisproot_trunk",
            "skyroot_trunk",
            "stripped_amberoot_trunk",
            "stripped_greatroot_trunk",
            "stripped_guardian_trunk",
            "stripped_infected_trunk",
            "stripped_skyroot_trunk",
            "stripped_wisproot_trunk",
            "wisproot_trunk");
    private final Map<ResourceLocation, byte[]> files = new HashMap<>();

    private TrunkResources(String info) {
        super(info, true);
        for (String trunk : TRUNKS) {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "block/" + trunk);
            TrunkModelBuilder builder = new TrunkModelBuilder(id.withSuffix("_corner"), id.withSuffix("_corner_tall"));
            put("models/block/" + trunk + "_corners.json", builder.geometry());
            put("blockstates/" + trunk + ".json", TrunkModelBuilder.blockState(id.toString()));
        }
    }

    private void put(String path, JsonObject json) {
        files.put(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, path), json.toString().getBytes(StandardCharsets.UTF_8));
    }

    public static void install(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.CLIENT_RESOURCES) return;
        var title = Component.literal("天境二树干模型");
        event.addRepositorySource(out -> out.accept(Pack.readMetaAndCreate("aether_ii_trunk_models",
                title, true, TrunkResources::new, PackType.CLIENT_RESOURCES, Pack.Position.BOTTOM, PackSource.BUILT_IN)));
    }

    @Override
    public IoSupplier<InputStream> getRootResource(String... path) {
        if (path.length != 1 || !path[0].equals("pack.mcmeta")) return null;
        String filter = """
                {"pack":{"pack_format":15,"description":"天境二树干模型"},
                 "filter":{"block":[{"namespace":"aether_ii","path":"blockstates/(%s)[.]json"}]}}
                """.formatted(String.join("|", TRUNKS));
        return () -> new ByteArrayInputStream(filter.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public IoSupplier<InputStream> getResource(PackType type, ResourceLocation id) {
        byte[] content = files.get(id);
        return type == PackType.CLIENT_RESOURCES && content != null ? () -> new ByteArrayInputStream(content) : null;
    }

    @Override
    public void listResources(PackType type, String namespace, String directory, ResourceOutput out) {
        if (type != PackType.CLIENT_RESOURCES || !namespace.equals(AetherII.MODID)) return;
        files.forEach((id, bytes) -> {
            if (directory.isEmpty() || id.getPath().startsWith(directory + "/")) {
                out.accept(id, () -> new ByteArrayInputStream(bytes));
            }
        });
    }

    @Override
    public Set<String> getNamespaces(PackType type) {
        return type == PackType.CLIENT_RESOURCES ? Set.of(AetherII.MODID) : Set.of();
    }

    @Override
    public void close() {
        files.clear();
    }
}
