package com.hp.compat.aether_ii_modern_compat.pack;

import com.google.gson.*;
import com.hp.compat.aether_ii_modern_compat.AetherIIModernCompat;
import com.hp.compat.aether_ii_modern_compat.pack.convert.*;
import com.mojang.logging.LogUtils;
import java.io.*;
import java.nio.file.Path;
import java.util.*;
import org.hp.hpslib.archive.OriginalArchive;
import org.slf4j.Logger;
import static java.nio.charset.StandardCharsets.UTF_8;

public final class AetherIIArchivePack implements Closeable {
    @FunctionalInterface
    public interface Transform { byte[] read() throws IOException; }

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String TARGET_MOD = "aether_ii";
    private static final Map<String, String> NESTED = Map.of(
            "META-INF/jarjar/cumulus_menus-26.1.2-2.0.15-neoforge.jar", "assets/cumulus_menus/",
            "META-INF/jarjar/nitrogen_internals-26.1.2-1.3.5-neoforge.jar", "assets/nitrogen_internals/");
    private static final Set<String> ROOTS = Set.of("assets/aether_ii", "assets/minecraft",
            "data/aether_ii", "data/c", "data/minecraft", "data/neoforge");

    private final boolean client;
    private final OriginalArchive archive;
    private final SortedSet<String> sourcePaths;
    private final Map<String, byte[]> nestedAssets;
    private final TreeMap<String, Transform> converted = new TreeMap<>();
    private final Map<String, String> originals = new HashMap<>();
    private final SortedSet<String> paths;
    private final Set<String> namespaces;
    private final Map<String, byte[]> cache = new LinkedHashMap<>(64, 0.75f, true);
    private final int budget;
    private int used;
    private boolean retired;
    private int readers;
    private final ClientAssetConverter assets;
    private final ServerDataConverter data;

    public AetherIIArchivePack(boolean client) throws IOException {
        this(client, false);
    }

    public AetherIIArchivePack(Path mods, boolean client) throws IOException {
        this(client, false);
    }

    public AetherIIArchivePack(Path mods, boolean client, boolean hideEmptyDungeonTab) throws IOException {
        this(client, hideEmptyDungeonTab);
    }

    public AetherIIArchivePack(boolean client, boolean hideEmptyDungeonTab) throws IOException {
        this.client = client;
        budget = (client ? 24 : 12) << 20;
        archive = OriginalArchive.open(AetherIIModernCompat.MOD_ID, TARGET_MOD);
        try {
            String prefix = client ? "assets/" : "data/";
            var discovered = new TreeSet<String>();
            for (String path : archive.list(prefix)) {
                int slash = path.indexOf('/', prefix.length());
                if (slash < 0 || !ROOTS.contains(path.substring(0, slash))) {
                    throw new IOException("Unlisted path: " + path);
                }
                if (!discovered.add(path)) {
                    throw new IOException("Duplicate resource: " + path);
                }
            }
            Map<String, byte[]> nested = new LinkedHashMap<>();
            if (client) {
                for (var entry : NESTED.entrySet()) {
                    Map<String, byte[]> items = archive.readNestedAssets(entry.getKey(), entry.getValue());
                    for (var item : items.entrySet()) {
                        if (!discovered.add(item.getKey())) {
                            throw new IOException("Duplicate resource: " + item.getKey());
                        }
                        nested.put(item.getKey(), item.getValue());
                    }
                }
            }
            sourcePaths = Collections.unmodifiableSortedSet(discovered);
            nestedAssets = Collections.unmodifiableMap(nested);
            sourcePaths.forEach(path -> originals.put(path, path));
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
            LOGGER.info("Opened Aether II OriginalArchive via HPSlib (client={}, entries={}, nested={})",
                    client, sourcePaths.size(), nestedAssets.size());
        } catch (Throwable error) {
            archive.close();
            throw error;
        }
    }

    public ClientAssetConverter assets() { return Objects.requireNonNull(assets); }
    public ServerDataConverter data() { return Objects.requireNonNull(data); }
    public SortedSet<String> paths() { return paths; }
    public Set<String> namespaces() { return namespaces; }
    public SortedSet<String> sourcePaths() { return sourcePaths; }

    public InputStream metadata() {
        String text = "{\"pack\":{\"description\":\"The Aether II\",\"pack_format\":" + (client ? 34 : 48) + "}}";
        return new ByteArrayInputStream(text.getBytes(UTF_8));
    }

    // 每次打开都持有当前代的独立流。资源重载只退役旧代，音频读完后释放最后一个句柄。
    public InputStream openSource(String path) throws IOException {
        byte[] nested = nestedAssets.get(path);
        if (nested != null) {
            return new ByteArrayInputStream(nested);
        }
        if (!sourcePaths.contains(path)) {
            throw new FileNotFoundException(path);
        }
        synchronized (this) {
            if (retired) throw new IOException("Archive closed");
            readers++;
        }
        try {
            InputStream raw = archive.openStream(path);
            return new FilterInputStream(raw) {
                private boolean done;

                @Override
                public synchronized void close() throws IOException {
                    if (!done) {
                        done = true;
                        try { super.close(); } finally { release(); }
                    }
                }
            };
        } catch (Throwable failure) {
            release();
            throw failure;
        }
    }

    public JsonObject json(String path) throws IOException {
        try (var in = new InputStreamReader(openSource(path), UTF_8)) {
            return JsonParser.parseReader(in).getAsJsonObject();
        }
    }

    public void alias(String path, String source) {
        if (paths != null || !sourcePaths.contains(source) || originals.putIfAbsent(path, source) != null)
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
            return openSource(name);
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

    private synchronized void release() throws IOException {
        if (--readers == 0 && retired) archive.close();
    }

    @Override public void close() throws IOException {
        synchronized (cache) {
            cache.clear();
            used = 0;
        }
        synchronized (this) {
            if (!retired) {
                retired = true;
                if (readers == 0) archive.close();
            }
        }
    }
}
