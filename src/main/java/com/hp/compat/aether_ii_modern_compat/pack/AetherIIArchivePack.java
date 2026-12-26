package com.hp.compat.aether_ii_modern_compat.pack;

import com.google.gson.*;
import com.hp.compat.aether_ii_modern_compat.loader.OriginalArchive;
import com.hp.compat.aether_ii_modern_compat.pack.convert.*;
import java.io.*;
import java.nio.file.Path;
import java.util.*;
import static java.nio.charset.StandardCharsets.UTF_8;

public final class AetherIIArchivePack implements Closeable {
    @FunctionalInterface
    public interface Transform { byte[] read() throws IOException; }

    private final boolean client;
    private final OriginalArchive archive;
    private final TreeMap<String, Transform> converted = new TreeMap<>();
    private final Map<String, String> originals = new HashMap<>();
    private final SortedSet<String> paths;
    private final Set<String> namespaces;
    private final Map<String, byte[]> cache = new LinkedHashMap<>(64, 0.75f, true);
    private final int budget;
    private int used;
    private final ClientAssetConverter assets;
    private final ServerDataConverter data;

    public AetherIIArchivePack(Path mods, boolean client) throws IOException {
        this(mods, client, false);
    }

    public AetherIIArchivePack(Path mods, boolean client, boolean hideEmptyDungeonTab) throws IOException {
        this.client = client;
        budget = (client ? 24 : 12) << 20;
        archive = OriginalArchive.open(mods, client);
        try {
            archive.entries().keySet().forEach(path -> originals.put(path, path));
            assets = client ? new ClientAssetConverter(this) : null;
            data = client ? null : new ServerDataConverter(this);
            // 只在实验内容关闭时让配方查看器跳过空页，保留原有创造栏注册及全部展示项。
            if (!client && hideEmptyDungeonTab) {
                generate("data/c/tags/creative_mode_tab/hidden_from_recipe_viewers.json", () -> """
                        {"replace":false,"values":["aether_ii:dungeon_blocks"]}
                        """.getBytes(UTF_8));
            }
            var all = new TreeSet<>(originals.keySet());
            all.addAll(converted.keySet());
            paths = Collections.unmodifiableSortedSet(all);
            var ns = new TreeSet<String>();
            for (String path : all) ns.add(path.split("/", 3)[1]);
            namespaces = Collections.unmodifiableSet(ns);
        } catch (Throwable error) {
            archive.close();
            throw error;
        }
    }

    public ClientAssetConverter assets() { return Objects.requireNonNull(assets); }
    public ServerDataConverter data() { return Objects.requireNonNull(data); }
    public SortedSet<String> paths() { return paths; }
    public Set<String> namespaces() { return namespaces; }
    public OriginalArchive archive() { return archive; }

    public InputStream metadata() {
        String text = "{\"pack\":{\"description\":\"The Aether II\",\"pack_format\":" + (client ? 34 : 48) + "}}";
        return new ByteArrayInputStream(text.getBytes(UTF_8));
    }

    public JsonObject json(String path) throws IOException {
        try (var in = new InputStreamReader(archive.stream(path), UTF_8)) {
            return JsonParser.parseReader(in).getAsJsonObject();
        }
    }

    public void alias(String path, String source) {
        if (paths != null || !archive.entries().containsKey(source) || originals.putIfAbsent(path, source) != null)
            throw new IllegalStateException("Invalid alias " + path);
    }

    public void generate(String path, Transform transform) {
        if (paths != null || converted.putIfAbsent(path, transform) != null)
            throw new IllegalStateException("Conflicting generated path " + path);
    }

    public InputStream open(String path) throws IOException {
        Transform transform = converted.get(path);
        if (transform == null) {
            String name = originals.get(path);
            if (name == null) throw new FileNotFoundException(path);
            return archive.stream(name);
        }
        synchronized (cache) {
            byte[] bytes = cache.get(path);
            if (bytes != null) return new ByteArrayInputStream(bytes);
        }
        byte[] bytes;
        try {
            bytes = transform.read();
        } catch (RuntimeException | IOException failure) {
            throw new IOException("Conversion failed: " + path, failure);
        }
        synchronized (cache) {
            if (bytes.length <= budget && !cache.containsKey(path)) {
                while (used + bytes.length > budget) {
                    var iterator = cache.values().iterator();
                    used -= iterator.next().length;
                    iterator.remove();
                }
                cache.put(path, bytes);
                used += bytes.length;
            }
        }
        return new ByteArrayInputStream(bytes);
    }

    @Override public void close() throws IOException {
        synchronized (cache) {
            cache.clear();
            used = 0;
        }
        archive.close();
    }
}
